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
import static dev.wildercord.world.sites.oathhold.EighthTurn.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Take a turn with Mia at the inn, then teach the same four steps
 * at a real school. Game inputs move the player around the entire ring
 * and back and forth at the school. Transfers between sites only.
 * The school friend starts with eight points of familiarity. */
public final class BorrowedFeetTest extends CrewWalkTest {
    private SectMember pupil;
    private int xp,bond;
    private Vec3 from;
    private static final Vec3 HUB=new Vec3(86.5,170,134.5);

    private void closePage(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        try{client.waitTicks(2);}finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(4);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"still talking");
    }
    private void walk(Vec3 target){
        var at=client.computeOnClient(mc->mc.player.position());
        if(at.subtract(target).horizontalDistance()<.682)return;
        var keys=client.getInput();
        float theta=(float)toDegrees(atan2(at.x-target.x,target.z-at.z));
        client.runOnClient(mc->{mc.player.setYRot(theta);mc.player.setXRot(21);});
        keys.holdKey(o->o.keyUp);
        try{
            client.waitFor(mc->{
                var d=mc.player.position().subtract(target);
                mc.player.setYRot((float)toDegrees(atan2(d.x,-d.z)));
                return d.horizontalDistance()<.662;
            },62);
        }finally{keys.releaseKey(o->o.keyUp);}
    }
    private void follow(){
        client.waitFor(mc->circle(mc.player)!=null,42);
        var game=client.computeOnClient(mc->circle(mc.player));
        check(game.step()==0 && game.score()==0,"partner "+game);
        var here=client.computeOnClient(mc->mc.player.position().subtract(HUB));
        double a=atan2(here.x,here.z);
        double delta=IEEEremainder(game.angle(0)-a,2*PI);
        if(abs(delta)>.735){
            double bisect=a+delta*.38;
            walk(HUB.add(5.23*sin(bisect),0,5.23*cos(bisect)));
        }
        for(int i=0;i<8;i++){
            int n=i;
            var shoe=game.shoe(i);
            if(i>0)world.getServer().waitFor(s->level.getGameTime()>game.due(n-1)+GRACE,36);
            walk(shoe);
            client.waitTicks(3);
            var mark=game.shoe((i+1)%8);
            client.runOnClient(mc->{
                double heading=atan2(mc.player.getX()-mark.x,mark.z-mc.player.getZ());
                mc.player.setYRot((float)toDegrees(heading));
                mc.player.setXRot(13);
            });
            if(i==0 || i==2 || i==5 || i==7)picture("step_crossing_"+i);
            world.getServer().waitFor(s->level.getGameTime()>=game.due(n)+1,150);
            server(()->{
                var a1=circle(user());
                check(a1!=null && a1.hit(n),"crossing "+n+" "+a1+" at "+user().position()+" shoe "+shoe);
            });
        }
        client.waitFor(mc->circle(mc.player)==null,60);
        server(()->{
            check(card(user())==1 && selected(card(user()))==0 && user().totalExperience==xp+44,"Mia's turn "+card(user()));
            System.out.println("EIGHTH TURN all eight exchanges on foot "+user().position()+" "+game);
        });
    }
    private void atTheInn(){
        time(13138);
        street("innturn",0,70,181,217);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            xp=p.totalExperience;
            angle(level.getGameTime(),89.29,3.1,141.88,87,3.14,136);
        });
        loaded(86,0,134);
        client.waitTicks(23);
        picture("step_ennight");
        var f=ButtonFolk.get(49);
        meet(f.name(),"step_mia",c->c.buttonMaker()==f);
        pick(3);
        picture("step_invite");
        pick(1);
        picture("step_rules");
        pick(0);
        check(client.computeOnClient(mc->circle(mc.player)==null),"began during conversation");
        closePage();
        follow();
        meet(f.name(),"step_return",c->c.buttonMaker()==f);
        pick(3);
        picture("step_remember");
        pick(0);
        closePage();
        client.waitFor(mc->circle(mc.player)!=null,42);
        server(()->user().setGameMode(GameType.SPECTATOR));
        client.waitFor(mc->circle(mc.player)==null,42);
        server(()->check(user().totalExperience==xp+44 && known(card(user()))==1,"second visit"));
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
                m->m.isAlive() && m.address()==gate.asLong() && m.seat()<12 && m.rank().sword()
                    && m.plan().duty()==SectDuty.DRILL && m.duty()==SectDuty.DRILL
                    && m.plan().beat()==SectDay.Beat.NONE && m.matchStart()==0
                    && !m.gathering().active(level.getOverworldClockTime()) && !m.company().busy());
            check(all.size()>=2,"partner choices "+all.size());
            all.sort(java.util.Comparator.comparingInt(SectMember::seat));
            for(var a:all)for(int sign:new int[]{1,-1})for(double radius:new double[]{3.632,2.917,2.419,1.861}){
                var q=new Vec3(a.getX(),rint(a.getY()),a.getZ()+radius*sign);
                var plan=p.getBoundingBox().move(q.subtract(p.position()));
                if(!level.noCollision(p,plan.inflate(1.824,.0,.0).expandTowards(0,1.54,0)))continue;
                boolean base=true;
                for(int j=-2;j<=2;j++)if(level.noCollision(p,plan.move(j*.766,-.116,0)))base=false;
                if(!base)continue;
                p.teleportTo(level,q.x,q.y,q.z,Set.of(),sign>0?180:0,7,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                if(!p.hasLineOfSight(a))continue;
                pupil=a;from=q;
                Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
                System.out.println("BORROWED FEET "+pupil.person()+" "+from+" peer "+a.position());
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(p,a),"request");
                return;
            }
            throw new AssertionError("No clear school partner");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(11);
    }
    private int trust(){return Friendship.of(user(),pupil).affinity();}
    private void arrange(){
        pick(4);pick(3);
        picture("step_circle");
        pick(3);
        picture("step_teach");
        pick(0);
        picture("step_begin");
        server(()->{
            check(pupil.company().busy() && RibbonLesson.pose(pupil)==null,"reserved for the lesson");
            bond=trust();
        });
        closePage();
        world.getServer().waitFor(s->RibbonLesson.pose(pupil)!=null,52);
    }
    private void steps(){
        var a=world.getServer().computeOnServer(s->RibbonLesson.pose(pupil));
        check(a.style()==0,"the same turn");
        boolean north=world.getServer().computeOnServer(s->from.z>pupil.getZ());
        var input=client.getInput();
        for(int i=0;i<4;i++){
            int n=i;
            world.getServer().waitFor(s->level.getGameTime()>=a.beat(n)+10,87);
            Runnable release;
            switch(a.cue(i)){
                case LEFT->{
                    input.holdKey(o->o.keyLeft);
                    release=()->input.releaseKey(o->o.keyLeft);
                }
                case RIGHT->{
                    input.holdKey(o->o.keyRight);
                    release=()->input.releaseKey(o->o.keyRight);
                }
                case SPRING->{
                    input.holdKey(o->o.keyJump);
                    release=()->input.releaseKey(o->o.keyJump);
                }
                case BOW->{
                    input.holdKey(o->o.keyShift);
                    release=()->input.releaseKey(o->o.keyShift);
                }
                default->throw new AssertionError();
            }
            try{
                if(i<2){
                    int sign=(north?1:-1)*(i==0?-1:1);
                    client.waitFor(mc->(mc.player.getX()-from.x)*sign>.47,24);
                }else client.waitTicks(i==2?4:8);
            }finally{release.run();}
            world.getServer().waitFor(s->level.getGameTime()>=a.beat(n)+24,34);
            server(()->check(pupil.company().score()==n+1 && pupil.matchStart()==0,"reply "+a.cue(n)+" at "+user().position()));
            picture("step_school_"+i);
        }
        world.getServer().waitFor(s->!pupil.company().busy(),80);
        client.waitTicks(12);
        server(()->{
            check(trust()==bond+8 && Friendship.of(user(),pupil).shared(Friendship.Part.TURN),"shared "+bond+" -> "+trust());
            check(pupil.company().score()==4 && RibbonLesson.pose(pupil)==null,"ribbons returned");
            check(pupil.duty()!=SectDuty.LISTEN && !pupil.isSleeping(),"back to work "+pupil.duty());
            System.out.println("LESSON "+pupil.person()+" "+bond+" -> "+trust()+" "+pupil.duty());
        });
        picture("step_after");
    }
    @Override protected void record(){atTheInn();atTheSchool();arrange();steps();}
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && card(mc.player)==1 && circle(mc.player)==null,351);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                check(Friendship.of(p,pupil).affinity()==bond+8 && p.totalExperience==xp+44,"new day");
                check(known(card(p))==1 && selected(card(p))==0,"remember Mia");
            });
        }
    }
}
