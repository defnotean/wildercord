package dev.wildercord.world.sites.masters;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.LessonGuard;
import dev.wildercord.aura.world.LessonTouch;
import dev.wildercord.aura.world.RoadForm;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectCompany;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Same visitor and partner before and after the save is reopened.
 * The lesson is offered through the conversation UI. No planted scores,
 * practice clocks, player motion or damage callbacks during a pass. */
public final class ReturnLessonTest extends BuildingGallery {
    private SectMember pupil,other;
    private AABB bounds;
    private Friendship.Memory first,corrected;
    private LifeHistory.Tie tie;
    private int lessons;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private Friendship.Memory memory(){return Friendship.of(user(),pupil);}
    @Override protected int fieldOfView(){return 78;}
    @Override protected int distance(){return 10;}

    @Override protected void verify(){
        bounds=new AABB(pos(-82,-1,-31),pos(82,13,33));
        find();
    }
    private void find(){
        pupil=other=null;
        for(var m:level.getEntitiesOfClass(SectMember.class,bounds)){
            if(m.person()==SectCast.NOVICE)pupil=m;
            if(m.person()==SectCast.RUNNER)other=m;
        }
        check(pupil!=null && other!=null,"missing classmates");
    }
    private void photo(String name){
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("return_"+name).disableCounterPrefix());
    }
    private void key(int n){
        client.getInput().pressKey(InputConstants.KEY_1+n-1);
        client.waitTicks(7);
    }
    private void read(String phrase){
        String text=client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?
            c.getNarrationMessage().getString():"closed");
        check(text.contains(phrase),phrase+" missing from "+text);
    }
    private void leave(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(8);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"page did not close");
    }
    private void ask(){ask(2.21);}
    private void ask(double distance){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
            p.teleportTo(level,pupil.getX(),pupil.getY(),pupil.getZ()+distance,Set.<Relative>of(),180,distance<1?19:7,false);
        });
        client.waitTicks(20);
        client.getInput().pressKey(o->o.keyUse);
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen,25);
        client.waitTicks(8);
        key(5);
        key(1);
    }
    private void accept(){
        read("Shall we try the return?");
        server(()->check(!pupil.company().busy() && Knock.free(user(),other),"question reserved a partner"));
        key(2);
        read("Put the sword away");
        server(()->check(pupil.company().with(user()) && !Knock.free(user(),other),"missing lease"));
        leave();
    }
    private record Pass(long when,RoadForm form){}
    private Pass opening(int turn){
        var s=world.getServer();
        s.waitFor(server->pupil.company().round()==turn && SectCompany.lesson(pupil.matchCode()),118);
        return s.computeOnServer(server->new Pass(pupil.matchStart(),SectCompany.move(pupil,pupil.matchCode())));
    }
    private void block(Pass pass){
        long cue=pass.when+pass.form.launch-5;
        world.getServer().waitFor(s->level.getGameTime()>=cue,63);
        client.getInput().holdKey(o->o.keyShift);
        try{client.waitTicks(3);}
        finally{client.getInput().releaseKey(o->o.keyShift);}
    }
    private void calm(){
        world.getServer().waitFor(s->!pupil.company().busy(),145);
        server(()->check(!pupil.company().busy() && pupil.matchStart()==0 && pupil.lessonHands()==0
            && Knock.free(user(),other),"release"));
    }

    private void leaveAGap(){
        ask();
        read("Three safe passes");
        leave();
        var firstPass=opening(0);
        check(firstPass.form.cut==RoadForm.Cut.SCYTHE,"different first cut");
        int id=pupil.getId();
        client.waitFor(mc->mc.level.getEntity(id) instanceof SectMember f &&
            f.matchStart()==firstPass.when && SectCompany.lesson(f.matchCode()) &&
            mc.level.getGameTime()>=firstPass.when+firstPass.form.launch/3,40);
        client.runOnClient(mc->{
            var f=(SectMember)mc.level.getEntity(id);
            var move=SectCompany.move(f,f.matchCode());
            int t=(int)(mc.level.getGameTime()-f.matchStart());
            check(move.cut==firstPass.form.cut && t<move.launch,"missed the pupil's preparation "+t);
            var hand=move.frame(t,true).weapon();
            check(hand.isFinite() && !move.dangerous(t),"early or invalid strike");
            System.out.println("LESSON LOAD "+move.actor.method()+" "+move.cut+" tick "+t+" launch "+move.launch);
        });
        photo("preparation");
        var s=world.getServer();
        s.waitFor(server->LessonTouch.recovery(firstPass.form,pupil.matchCode())!=null,40);
        int code=s.computeOnServer(server->pupil.matchCode());
        var stop=LessonTouch.recovery(firstPass.form,code);
        check(stop!=null && stop.time()>=firstPass.form.launch && stop.time()<=firstPass.form.finish,
            "no sleeve check on the unguarded cut");
        client.waitFor(mc->mc.level.getEntity(id) instanceof SectMember f &&
            f.matchStart()==firstPass.when && f.matchCode()==code,12);
        client.runOnClient(mc->{
            var f=(SectMember)mc.level.getEntity(id);
            var move=SectCompany.move(f,f.matchCode());
            var seen=LessonTouch.recovery(move,f.matchCode());
            check(seen!=null && seen.time()==stop.time() && f.lessonHands()==0 && LessonGuard.teacher(mc.player)==null,
                "the visitor parried a touch or saw a different pass");
            float t=mc.level.getGameTime()-f.matchStart();
            check(t<=move.length && seen.frame(t).weapon().isFinite(),"missed the checked return "+t);
            System.out.println("LESSON SLEEVE "+move.actor.method()+" "+move.cut+" checked "+seen.time()+" viewed "+t);
        });
        photo("sleeve");
        s.waitFor(server->level.getGameTime()>=firstPass.when+firstPass.form.finish+1,52);
        server(()->check(pupil.lessonHands()==0 && pupil.matchCode()==code && pupil.company().score()==0
            && user().getHealth()==user().getMaxHealth(),"a soft point granted a parry or hurt a visitor"));
        photo("caught");
        block(opening(1));
        block(opening(2));
        calm();
        server(()->{
            first=memory();
            check(first.practiceNote().equals("yard/SCYTHE/TOUCH"),"wrong correction "+first);
            tie=Life.toward(pupil,Life.identity(user()));
            lessons=pupil.life().lessons();
        });
    }
    private void pinned(){
        // The pupil can ask for space while blocked. Removing the wall
        // lets the same invitation resume without a second click.
        ask(.82);
        var s=world.getServer();
        var start=s.computeOnServer(server->pupil.position());
        var guest=s.computeOnServer(server->user().position());
        check(guest.distanceTo(start)<.91,"the visitor was already at range");
        var behind=s.computeOnServer(server->pupil.blockPosition().north().above());
        var old=s.computeOnServer(server->level.getBlockState(behind));
        check(old.isAir(),"fixture needs clear headroom behind the mat "+behind);
        try{
            server(()->level.setBlockAndUpdate(behind,Blocks.STONE.defaultBlockState()));
            accept();
            client.waitTicks(38);
            server(()->check(pupil.position().distanceTo(start)<.015 && pupil.company().busy() &&
                pupil.matchStart()==0 && pupil.company().round()==0 && pupil.lessonHands()==0 && first.equals(memory()),
                "retreated through a blocked wall or proceeded without room"));
            photo("wall");
        }finally{
            server(()->level.setBlockAndUpdate(behind,old));
        }
        opening(0);
        server(()->{
            var back=pupil.position().subtract(start);
            check(back.z<-.58 && back.length()<.74 && Math.abs(back.y)<.05 &&
                user().position().distanceTo(guest)<.035,"no grounded step "+back+" visitor "+user().position());
            check(pupil.company().score()==0 && pupil.lessonHands()==0 && first.equals(memory()),"early progress");
            System.out.println("LESSON ROOM stepped "+back+" gap "+user().distanceTo(pupil));
        });
        photo("room");
        server(()->user().setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY));
        calm();
        server(()->check(first.equals(memory()),"interrupted lesson counted"));
    }

    private void declineAndStop(){
        ask();
        read("I owe you another try.");
        photo("offer");
        leave();
        server(()->check(!pupil.company().busy() && first.equals(memory()),"declining changed progress"));
        pinned();
    }
    private void stepAndMark(){
        var jacket=world.getServer().computeOnServer(s->pupil.position().add(0,pupil.getBbHeight()*.62,0));
        boolean old=client.computeOnClient(mc->mc.options.keyUp.isDown());
        try{
            client.runOnClient(mc->mc.options.keyUp.setDown(true));
            client.waitTicks(4);
        }finally{
            client.runOnClient(mc->mc.options.keyUp.setDown(old));
        }
        client.waitTicks(2);
        client.runOnClient(mc->{
            var aim=jacket.subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance())));
        });
        client.waitTicks(2);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(4);
    }
    private void workItOut(){
        ask();
        accept();
        var missed=opening(0);
        check(missed.form.cut==RoadForm.Cut.SCYTHE,"forgot last lesson");
        var second=opening(1);
        check(second.form.cut==missed.form.cut,"no repeat after an actual touch");
        block(second);
        long checkAt=second.when+second.form.finish+1;
        world.getServer().waitFor(s->level.getGameTime()>=checkAt,52);
        server(()->{
            check(LessonGuard.vertex(pupil.lessonHands())>=0,"soft check");
            System.out.println("RETURN CATCH "+pupil.lessonHands()+" at "+level.getGameTime());
        });
        // Holding distance alone cannot claim the opening.
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(2);
        server(()->check(!pupil.words().getString().contains("You found it"),"standing return"));
        stepAndMark();
        server(()->{
            check(pupil.words().getString().contains("You found it"),"no return "+user().position()+" "+pupil.position());
            System.out.println("RETURN MARK "+user().position()+" gap "+user().distanceTo(pupil)+" tick "+level.getGameTime());
        });
        photo("mark");
        var third=opening(2);
        check(third.form.cut!=second.form.cut,"failed to change line");
        photo("changed");
        calm();
        server(()->{
            corrected=memory();
            check(corrected.practiceNote().startsWith("return/SCYTHE/TOUCH/SCYTHE/PARRY/") &&
                corrected.practiceNote().endsWith("/2"),"lost personal outcome "+corrected);
            check(corrected.practices()==first.practices() && corrected.defences()==first.defences()
                && corrected.affinity()==first.affinity() && lessons==pupil.life().lessons(),"reward repeated");
            check(tie.equals(Life.toward(pupil,Life.identity(user()))),"repeated relationship gain");
            check(Friendship.of(user(),other).practiceNote().isEmpty(),"wrong classmate");
            check(user().getMainHandItem().getDamageValue()==0 && user().getHealth()==user().getMaxHealth()
                && pupil.getHealth()==pupil.getMaxHealth(),"damage during controlled return");
            System.out.println("RETURN MEMORY "+corrected);
        });
    }

    @Override protected void record(){
        var court=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("return",SchoolCourtPiece.campus(court,-6),-6);
        client.runOnClient(mc->{
            mc.options.guiScale().set(3);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.resizeGui();
        });
        client.waitTicks(70);
        leaveAGap();
        declineAndStop();
        workItOut();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(45);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                find();
                check(corrected.equals(memory()) && !pupil.company().busy(),"save lost the lesson");
            });
            ask();
            read("When I repeated my low sweep");
            read("marked my jacket");
            photo("reunion");
            leave();
        }
    }
}
