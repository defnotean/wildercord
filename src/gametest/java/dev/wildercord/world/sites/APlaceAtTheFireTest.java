package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.*;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Make a print of each living subject, take them back to the three gates
 * and invite an Ember friend to see their favourite. Supply an existing
 * friendship, a lit campfire and the same study field as UnderTheStars. */
public final class APlaceAtTheFireTest extends UnderTheStarsTest {
    private SectMember pupil;
    private WildCamp want;
    private BlockPos camp;
    private int bond,power,meals,food,peers;
    private long began;
    private String reply;

    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
    }

    private void album(){
        gate(0);time(2824);
        arrive(WildCamp.STAG);
        talk(FieldHand.guide(WildCamp.STAG),"book",2);
        client.waitFor(mc->SixPrints.read(mc.player).open(),88);
        field();
        for(var c:WildCamp.ALL)study(c);
        carry(Items.AIR);
        server(()->user().setGameMode(GameType.SPECTATOR));
        for(var c:WildCamp.ALL){
            if(c.slot()>0 && c.slot()%2==0)gate(c.slot());
            arrive(c);
            talk(FieldHand.guide(c),"bind_"+c.slot(),2);
            client.waitFor(mc->SixPrints.read(mc.player).done(c),90);
        }
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer prints close"));
        client.waitFor(mc->!SixPrints.read(mc.player).open(),87);
    }

    private void atTheSchool(){
        time(2181);
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        server(()->{
            var p=user();
            p.teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),421);
        client.waitTicks(68);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            var all=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(68,15,68),
                m->m.isAlive() && m.address()==gate.asLong() && m.seat()<12 && !m.life().full() && m.rank().sword()
                    && m.plan().duty()==SectDuty.DRILL && m.duty()==SectDuty.DRILL
                    && m.plan().beat()==SectDay.Beat.NONE && m.matchStart()==0
                    && !m.gathering().active(level.getOverworldClockTime()) && !m.company().busy());
            check(!all.isEmpty(),"partner choices "+all.size());
            all.sort(java.util.Comparator.comparingInt(SectMember::seat));
            for(var a:all)for(int sign:new int[]{1,-1})for(int side:new int[]{1,-1})for(double radius:new double[]{2.464,2.139,2.729,2.983}){
                var q=new Vec3(a.getX()+side*.846,rint(a.getY()),a.getZ()+radius*sign);
                var plan=p.getBoundingBox().move(q.subtract(p.position()));
                if(!level.noCollision(p,plan.inflate(1.824,.0,.0).expandTowards(0,1.54,0)))continue;
                boolean base=true;
                for(int j=-2;j<=2;j++)if(level.noCollision(p,plan.move(j*.766,-.116,0)))base=false;
                if(!base)continue;
                var pos=a.blockPosition().offset(side*2,0,0);
                if(!level.isEmptyBlock(pos) || !level.getBlockState(pos.below()).isSolid() ||
                    !level.noCollision(new AABB(pos).expandTowards(0,2,0)))continue;
                camp=pos;
                p.teleportTo(level,q.x,q.y,q.z,Set.of(),sign>0?180:0,7,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                if(!p.hasLineOfSight(a))continue;
                pupil=a;
                Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
                System.out.println("INVITATION "+pupil.person()+" at "+q+" peer "+a.position()+" fire "+camp);
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(p,a),"request");
                return;
            }
            throw new AssertionError("No clear school partner");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(11);
    }
    private void ask(){
        pick(4);pick(3);
        picture("circle");
        pick(3);
        picture("wish");
        pick(0);
        picture("why");
        pick(1);
        server(()->{
            want=pupil.favouriteAnimal();
            check(pupil.company().walking() && pupil.company().with(user()),"walk reserved");
            check(SixPrints.read(user()).open() && SixPrints.read(user()).choice()==want,"guest");
            bond=Friendship.of(user(),pupil).affinity();
            power=pupil.strength();meals=pupil.life().meals();food=pupil.food();
            peers=pupil.friends().affinity(pupil.person().friend());
            level.setBlockAndUpdate(camp,CAMPFIRE.defaultBlockState());
        });
        closePage();
        client.waitFor(mc->SixPrints.lit(mc.level.getBlockState(camp)) && SixPrints.read(mc.player).choice()==want,90);
    }
    private void supper(){
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(6);
            client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atBottomCenterOf(camp).add(0,.166,0)));
            client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && b.getBlockPos().equals(camp),74);
            keys.pressKey(o->o.keyUse);
            client.waitFor(mc->SixPrints.fire(mc.player)!=null,94);
            server(()->{
                var p=user();
                began=SixPrints.fire(p).began();
                check(SixPrints.fire(p).seats()==SixPrints.Fire.pair(camp,p.position(),pupil.position()),"seated together");
                var memory=Friendship.of(p,pupil);
                check(memory.shared(Friendship.Part.WISH) && memory.shared(Friendship.Part.STARS) &&
                    memory.affinity()==bond+9,"personal wish "+memory);
                check(pupil.strength()==power+1 && pupil.food()>food && pupil.life().meals()==meals+1,"lesson and snack");
                check(pupil.friends().affinity(pupil.person().friend())==min(100,peers+2),"company");
                check(pupil.words().getString().contains("You remembered!"),"response "+pupil.words());
            });
        }finally{keys.releaseKey(o->o.keyShift);}
        client.waitFor(mc->SixPrints.fire(mc.player)!=null && SixPrints.fire(mc.player).seats()!=0,61);
        var seat=world.getServer().computeOnServer(s->pupil.position());
        client.runOnClient(mc->{
            mc.gui.hud.getChat().clearMessages(false);
            WalkingVisitor.turn(mc,seat.lerp(Vec3.atBottomCenterOf(camp),.464).add(0,1.194,0));
        });
        client.waitTicks(6);
        roll("guest",181,(j,t)->{
            long age=t-began;
            if(age>=24 && age<=47)check(pupil.duty()==SectDuty.SOCIAL,"watching");
            if(age>=69 && age<=83)
                check(!pupil.words().getString().contains("You remembered!") && pupil.speechEnd()>t,"saw the animal");
            if(age>=79 && age<=96)check(pupil.duty()==SectDuty.EAT,"meal");
            if(age>=130 && age<=146){
                check(pupil.duty()==SectDuty.SOCIAL && (pupil.guestAtFire()&3)==3,"show the hand");
                reply=pupil.words().getString();
                check(!reply.isBlank() && !reply.contains("You remembered!"),"another thought");
            }
        });
        client.waitTicks(24);
        server(()->{
            check(reply!=null && pupil.company().walking() && pupil.company().with(user()),"resume our walk");
            check(pupil.guestAtFire()==0 && pupil.duty()!=SectDuty.EAT && pupil.life().meals()==meals+1,"finished supper");
            System.out.println("INVITATION "+want+" trust "+bond+" to "+Friendship.of(user(),pupil).affinity()+
                " strength "+power+" to "+pupil.strength()+" food "+food+" to "+pupil.food()+" reply "+reply);
            pupil.mobInteract(user(),InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(user(),pupil),"another conversation");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(10);
        pick(4);pick(3);
        picture("memory");
        pick(3);
        picture("remember");
        leave();
    }
    @Override protected void exposure(String title,int frame,long tick){
        if(!"guest".equals(title) || (frame!=15 && frame!=51 && frame!=124))return;
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        try{
            client.runOnClient(mc->{
                mc.gui.hud.getChat().clearMessages(false);
                if(hidden)mc.gui.hud.toggle();
            });
            client.waitTicks(2);
            client.takeScreenshot(net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
                .of("thought_"+frame).disableCounterPrefix());
        }finally{
            if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
            client.waitTicks(2);
        }
    }
    @Override protected void record(){album();atTheSchool();ask();supper();}
    @Override protected void afterClose(TestWorldSave save){
        var id=pupil.getUUID();
        try(var opened=save.open()){
            client.waitFor(mc->mc.player!=null && SixPrints.read(mc.player).choice()==want,426);
            var host=opened.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(id) instanceof SectMember,454);
            host.runOnServer(s->{
                var a=(SectMember)level.getEntity(id);
                var memory=Friendship.of(user(),a);
                check(memory.affinity()>=bond+9 && memory.shared(Friendship.Part.WISH),"kept the memory");
                check(a.favouriteAnimal()==want && a.strength()>=power+1 && a.life().meals()==meals+1,"lesson saved");
                System.out.println("INVITATION same friend remembers "+want+" after restart.");
            });
        }
    }
}
