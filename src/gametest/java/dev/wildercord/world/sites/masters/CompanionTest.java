package dev.wildercord.world.sites.masters;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.world.sites.oathhold.Knock;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.aura.world.SectCompany;
import dev.wildercord.aura.world.LessonGuard;
import dev.wildercord.aura.world.AuraWorld;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

/** A real visitor answers a story, helps, shares food, fences, walks
 * and returns after restarting to the same household. */
public final class CompanionTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> roll=new EnumMap<>(SectCast.class);
    private AABB bounds;
    private SectMember friend;
    private Friendship.Memory saved;
    private int initial,levelled,food;

    @Override protected int fieldOfView(){return 78;}
    @Override protected int distance(){return 10;}
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private Friendship.Memory memory(){return Friendship.of(user(),friend);}
    private void hold(Item item,int n){user().setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(item,n));}

    @Override protected void verify(){
        bounds=new AABB(pos(-82,-1,-31),pos(82,13,33));
        dev.wildercord.aura.world.VisitSupplies.check();
        discover();
        friend=roll.get(SectCast.NOVICE);
        initial=friend.strength();
    }

    private void discover(){
        roll.clear();
        for(var m:level.getEntitiesOfClass(SectMember.class,bounds))roll.put(m.person(),m);
        check(roll.size()==21,"class "+roll.size());
    }

    private void runStory(){
        meet(SectCast.NOVICE);
        read("hello","breakfast");
        key(1);
        key(1);
        key(1);
        key(2);
        read("answer","kitchen");
        key(3);
        key(6);
        read("favor","Wheat");
        key(1);
        server(()->{
            check(memory().request()==2,"choice");
            hold(Items.WHEAT,3);
            user().getMainHandItem().set(DataComponents.CUSTOM_NAME,Component.literal("Reserved for seed"));
        });
        key(1);
        read("protected","ordinary");
        server(()->{
            check(!memory().shared(Part.HELP) && user().getMainHandItem().getCount()==3,"named item consumed");
            hold(Items.WHEAT,3);
        });
        key(2);
        key(6);
        read("confirmed","Wheat");
        server(()->System.out.println("COMPANY DELIVERY "+user().getMainHandItem()+" "+user().getMainHandItem().getComponentsPatch()));
        key(1);
        read("favor_done","Ma");
        server(()->{
            check(memory().shared(Part.HELP) && user().getMainHandItem().getCount()==2,"payment");
            check(friend.strength()>initial && memory().affinity()==34,"learning "+memory());
            food=friend.food();
            check(!friend.life().full(),"full before gift");
            hold(Items.BREAD,2);
        });
        key(2);
        read("company","Friend");
        key(3);
        read("meal","Bread");
        key(1);
        read("thanks","Bread");
        server(()->{
            check(memory().gifts()==1 && user().getMainHandItem().getCount()==1,"meal");
            check(friend.food()>food,"actual nutrition "+food+" to "+friend.food());
        });
        key(1);
        key(3);
        read("enough","already");
        key(1);
        key(5);
        read("secret","swim");
        key(2);
        key(4);
        read("ties","other half");
        key(1);
        read("table","bun");
        key(2);
        key(5);
        read("record","Trust");
        leave();
        server(()->check(friend.duty()==SectDuty.EAT,"did not eat "+friend.duty()));
        client.waitTicks(48);
    }

    private void release(long start,int turn){
        int actor=world.getServer().computeOnServer(server->friend.getId());
        long held=world.getServer().computeOnServer(server->friend.lessonHands());
        float at=LessonGuard.check(held);
        check(at>=0 && LessonGuard.vertex(held)>=0,"lost teacher's crossing before release");
        client.waitFor(mc->mc.level.getGameTime()-start>=at+5,15);
        client.runOnClient(mc->{
            var pupil=(SectMember)mc.level.getEntity(actor);
            check(pupil!=null && pupil.matchStart()==start && pupil.lessonHands()==held,"changed pass during return");
            var form=SectCompany.move(pupil,pupil.matchCode());
            var release=LessonGuard.recovery(form,at);
            float t=mc.level.getGameTime()-start;
            check(release!=null && t<form.length && t>at+LessonGuard.HOLD,"missed release "+form.cut+" "+at+" "+t);
            check(release.frame(t).weapon().isFinite() &&
                !release.frame(t).weapon().equals(form.frame(at,true).weapon()),"still pressed through release");
            System.out.println("PARTNER RELEASE "+form.cut+" held "+at+" now "+t+" rest "+form.length);
        });
        client.takeScreenshot(TestScreenshotOptions.of("company_release_"+turn).disableCounterPrefix());
    }

    private void practice(){
        scale(3);
        meet(SectCast.NOVICE);
        server(()->hold(Items.IRON_SWORD,1));
        key(5);
        key(1);
        read("lesson","Three safe passes");
        leave();
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        int crossings=0;
        for(int i=0;i<3;i++){
            int turn=i;
            long start=0;
            for(int j=0;j<96 && start==0;j++){
                client.waitTicks(1);
                start=world.getServer().computeOnServer(s->friend.company().round()==turn
                    && SectCompany.lesson(friend.matchCode())?friend.matchStart():0L);
            }
            check(start>0,"no turn "+turn);
            var form=world.getServer().computeOnServer(s->SectCompany.move(friend,friend.matchCode()));
            long cue=start+form.launch-5;
            if(i==0){
                client.getInput().pressKey(o->o.keyShift);
                client.waitTicks(3);
                server(()->check(friend.lessonHands()==0,"guarded before the cue"));
            }
            world.getServer().waitFor(s->level.getGameTime()>=cue,60);
            if(i!=1)client.getInput().holdKey(o->o.keyShift);
            try{
                client.waitTicks(3);
                client.takeScreenshot(TestScreenshotOptions.of("company_pass_"+turn).disableCounterPrefix());
            }finally{
                if(i!=1)client.getInput().releaseKey(o->o.keyShift);
            }
            boolean bound=false;
            if(i==1){
                long late=start+form.contact+2;
                world.getServer().waitFor(s->level.getGameTime()>=late,36);
                client.getInput().pressKey(o->o.keyShift);
                client.waitTicks(2);
                server(()->check(friend.lessonHands()==0,"late guard rewrote contact"));
            }else{
                int actor=world.getServer().computeOnServer(s->friend.getId());
                for(int j=0;j<14;j++){
                    boolean crossed=client.computeOnClient(mc->mc.level.getEntity(actor) instanceof SectMember pupil
                        && LessonGuard.teacher(mc.player)==pupil && LessonGuard.vertex(pupil.lessonHands())>=0);
                    if(crossed){
                        bound=true;
                        crossings++;
                        client.waitTicks(1);
                        break;
                    }
                    client.waitTicks(1);
                }
                server(()->{
                    var signal=friend.lessonHands();
                    System.out.println("PARTNER RETURN "+form.cut+" "+LessonGuard.start(signal)+
                        " sample "+LessonGuard.check(signal)+" corner "+LessonGuard.vertex(signal));
                });
            }
            client.takeScreenshot(TestScreenshotOptions.of("company_touch_"+turn).disableCounterPrefix());
            if(bound)release(start,turn);
        }
        check(crossings>=1,"no physical guard on either accepted turn");
        client.waitTicks(62);
        client.runOnClient(mc->{if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        server(()->{
            System.out.println("COMPANY TRAIN "+memory()+" "+friend.strength());
            check(memory().practices()==1 && memory().defences()==2,"practice "+memory());
            check(!friend.company().busy() && friend.matchStart()==0 && friend.lessonHands()==0,"activity remained");
            check(user().getHealth()==user().getMaxHealth() && friend.getHealth()==friend.getMaxHealth(),"training damage");
            check(friend.strength()>=initial+5,"too little practice");
        });
    }

    private boolean booked(){
        return !Knock.free(user(),roll.get(SectCast.ELDER)) && Knock.free(user(),friend);
    }

    private void memories(){
        var book=Life.history(friend);
        var who=Life.identity(user());
        check(book.memories().stream().anyMatch(m->m.other().equals(who) && m.what()==Event.TRAINED
            && m.subject().startsWith("yard/")),"missing private lesson "+book.memories());
        check(book.memories().stream().anyMatch(m->m.other().equals(who) && m.what()==Event.TRIP
            && m.subject().startsWith("walk/")),"missing private walk "+book.memories());
    }

    private void walk(){
        meet(SectCast.NOVICE);
        key(5);
        key(2);
        read("walk","short walk");
        // Read longer than a lease. Stay at the lectern until the
        // visitor closes the page. Then decline before earning a step.
        client.waitTicks(257);
        server(()->check(booked() && friend.company().walking() && memory().walks()==0,"lost the reader"));
        leave();
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(9);
        server(()->check(Knock.free(user(),roll.get(SectCast.ELDER))
            && !friend.company().busy() && memory().walks()==0,"lost the way to leave"));
        if(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen))leave();
        meet(SectCast.NOVICE);
        key(5);
        key(2);
        leave();

        // Five short walks down the aisle on the same ground as the
        // pupil. Turn back to hear each reply. No teleport or path override.
        var start=world.getServer().computeOnServer(s->user().position());
        var old=client.computeOnClient(mc->new boolean[]{mc.options.keyUp.isDown(),mc.options.keyShift.isDown()});
        try{
            for(int i=1;i<=5;i++){
                client.runOnClient(mc->{
                    mc.player.setYRot(-90);
                    mc.player.setXRot(4);
                    mc.options.keyUp.setDown(true);
                });
                client.waitTicks(18);
                var eye=world.getServer().computeOnServer(s->friend.position().add(0,1.12,0));
                client.runOnClient(mc->{
                    mc.options.keyUp.setDown(false);
                    var d=eye.subtract(mc.player.getEyePosition());
                    mc.player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
                    mc.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
                });
                client.waitTicks(15);
                if(i==3)client.takeScreenshot(TestScreenshotOptions.of("company_stroll").disableCounterPrefix());
                server(()->check(booked() && friend.company().walking() && friend.distanceToSqr(user())<60,
                    "lost guest "+friend.position()+" "+user().position()));
            }
            client.runOnClient(mc->mc.options.keyShift.setDown(true));
            client.waitTicks(28);
        }finally{
            client.runOnClient(mc->{
                mc.options.keyUp.setDown(old[0]);
                mc.options.keyShift.setDown(old[1]);
            });
        }
        world.getServer().waitFor(s->!friend.company().busy(),280);
        server(()->{
            check(user().position().distanceTo(start)>14 && friend.position().distanceTo(start)>12,"no shared path");
            check(memory().walks()==1 && Knock.free(user(),roll.get(SectCast.ELDER)),"walk "+memory());
            memories();
            System.out.println("COMPANY WALK "+memory()+" "+friend.position());
        });
        client.waitTicks(124);
    }

    @Override protected void record(){
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"ember",-12);
        mount("companion",SchoolCourtPiece.campus(upper,-6),-6);
        scale(4);
        client.waitTicks(70);
        runStory();
        practice();
        walk();
        meet(SectCast.NOVICE);
        key(6);
        key(1);
        read("gift","shard");
        key(1);
        read("inscription","river");
        leave();
        server(()->{
            saved=memory();
            check(saved.shared(Part.PACK) && saved.affinity()>=62,"keepsake");
            int count=0;
            for(var stack:user().getInventory().getNonEquipmentItems()){
                if(stack.is(AuraWorld.AURA_SHARD) && stack.has(DataComponents.LORE))count++;
            }
            check(count==1,"gift "+count);
            check(Friendship.of(user(),roll.get(SectCast.RUNNER)).affinity()==0,"shared with another pupil");
            levelled=friend.strength();
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(45);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                discover();
                friend=roll.get(SectCast.NOVICE);
                check(saved.equals(memory()),"memory after reload "+memory());
                memories();
                check(friend.strength()>=levelled && !friend.company().busy(),"progress after reload");
            });
            meet(SectCast.NOVICE);
            key(5);
            read("reunion","Close friend");
            leave();
            System.out.println("COMPANY RETURN "+saved);
        }
    }

    private void scale(int n){
        client.runOnClient(mc->{mc.options.guiScale().set(n);mc.resizeGui();});
        client.waitTicks(7);
    }

    private void meet(SectCast who){
        server(()->{
            var m=roll.get(who);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,m.getX(),m.getY(),m.getZ()+2.21,Set.<Relative>of(),180,7,false);
        });
        client.waitTicks(20);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(12);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"speak to "+who);
    }

    private void read(String snap,String phrase){
        String message=client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen book?
            book.getNarrationMessage().getString():"closed");
        check(message.contains(phrase),snap+" "+message);
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("company_"+snap).disableCounterPrefix());
    }

    private void key(int choice){
        client.getInput().pressKey(InputConstants.KEY_1+choice-1);
        client.waitTicks(7);
    }

    private void leave(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(15);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"closed");
    }

}
