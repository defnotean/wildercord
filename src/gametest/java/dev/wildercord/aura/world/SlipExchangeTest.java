package dev.wildercord.aura.world;

import dev.wildercord.world.sites.masters.SparringTest;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** All three Dune lessons contain an outside step. Keep the actual
 * opening read. Track the first pair through a miss and the next real
 * crossing. Nudge one other pupil back into the line during a release. */
public final class SlipExchangeTest extends SparringTest {
    @Override protected String schoolName(){return "dune";}
    private long start;
    private int open,close,initialContacts,prior,stopRounds,stopContacts;
    private int frames,images,firstId,secondId,firstCode,secondCode;
    private boolean issued,stopped,crossed,wouldHit,complete;
    private SectMember sword,other;
    private AABB held,previous;
    private String picture;

    private BladeSweep sweep(SectMember actor,FencingPass pass,int age){
        boolean lead=pass.leader()==actor.seat();
        int code=actor.matchCode();
        float h=actor.person().height;
        var ground=actor.sparring().ground(actor);
        var steel=SwordMesh.practice(actor.school(),DiscipleForm.of(actor.person()).grade(actor.strength()));
        var end=PracticeLane.frame(pass.sample(age),lead,code,h,steel,ground);
        return PracticeLane.path(pass,age,lead,code,h,steel,ground,end);
    }

    private Vec3 planned(SectMember actor,FencingPass pass,FencingPass.Motion motion){
        boolean lead=pass.leader()==actor.seat();
        float x=motion.x(lead),z=motion.z(lead);
        float y=actor.sparring().ground(actor).stance(x,z,actor.getBbWidth()*8-.001F);
        return SectSparring.world(actor.matchMark(),actor.matchCode(),x,y,z);
    }

    private void follow(long now){
        picture=null;
        if(complete)return;
        var a=club[0];
        var b=club[1];
        if(a.matchStart()==0){
            if(start==0)return;
            check(wouldHit && crossed && frames==close-open,"incomplete release "+frames+" "+a.sparring().lastStop());
            check(a.sparring().rounds()==prior+1 && b.sparring().rounds()==prior+1,"no score after recovery");
            System.out.println("SLIP SCORED "+a.sparring().lastWinner()+" frames "+frames);
            complete=true;
            return;
        }
        var pass=a.sparring().observed(a);
        int age=(int)(now-a.matchStart());
        if(pass==null || !pass.answered())return;
        var move=pass.sample(age);
        boolean joined=false;
        if(start==0){
            if(!move.slipping() || move.since()!=0)return;
            start=a.matchStart();
            open=age;
            close=move.to().tick();
            sword=(a.seat()==pass.leader())==move.initiator()?a:b;
            other=sword==a?b:a;
            held=previous=other.getBoundingBox();
            initialContacts=a.sparring().contacts();
            prior=a.sparring().rounds();
            firstId=a.getId();secondId=b.getId();
            firstCode=a.matchCode();secondCode=b.matchCode();
            System.out.println("SLIP OPEN "+sword.person()+" and "+other.person()+" turn "+pass.turn()+
                " age "+open+" intent "+move.intentTime()+" through "+close);
        }else if(age<=close){
            check(a.matchStart()==start && age==open+frames+1,"skipped release");
            check(a.distanceToSqr(planned(a,pass,move))<.002 && b.distanceToSqr(planned(b,pass,move))<.002,
                "root drift");
            var path=sweep(sword,pass,age);
            var origin=Vec3.atBottomCenterOf(sword.matchMark());
            var here=other.getBoundingBox();
            check(path.touch(origin,previous,here)==null,"caught partner");
            check(a.sparring().contacts()==initialContacts,"false impact");
            var witness=path.touch(origin,held,held);
            if(!wouldHit && witness!=null){
                wouldHit=true;
                System.out.println("SLIP CLEAR "+age+" at "+witness.point()+" sub-tick "+witness.t()+
                    " pupil "+here.getCenter()+" left "+held.getCenter());
            }
            previous=here;
            frames++;
        }else if(!crossed && a.sparring().contacts()>initialContacts){
            check(wouldHit && other.getHealth()==other.getMaxHealth(),"failed recovery");
            crossed=joined=true;
            System.out.println("SLIP REJOIN "+age+" both blades met");
        }
        if(age>=open && age<=close+2 || joined){
            picture="dune_slip_"+(age-open);
            level.getServer().getPlayerList().getPlayers().getFirst().connection.send(
                new ClientboundSetTimePacket(now,java.util.Map.of()));
        }
    }

    private void interrupt(long now){
        if(stopped)return;
        var a=club[2];
        var b=club[3];
        if(issued){
            check(a.matchStart()==0 && b.matchStart()==0,"continued compromised sweep");
            check(a.sparring().lastStop().startsWith("partner entered cut")
                && a.sparring().lastStop().equals(b.sparring().lastStop()),"stop "+a.sparring().lastStop());
            check(a.sparring().contacts()==stopContacts && a.sparring().rounds()==stopRounds,"false credit");
            check(a.getHealth()==a.getMaxHealth() && b.getHealth()==b.getMaxHealth(),"unsafe practice");
            System.out.println("SLIP STOP "+a.sparring().lastStop()+" contacts unchanged "+stopContacts);
            stopped=true;
            return;
        }
        if(a.matchStart()==0)return;
        var pass=a.sparring().observed(a);
        int age=(int)(now-a.matchStart());
        if(pass==null || !pass.answered())return;
        var m=pass.sample(age);
        if(!m.slipping() || m.since()<1)return;
        var attacker=(a.seat()==pass.leader())==m.initiator()?a:b;
        var pupil=attacker==a?b:a;
        var swath=sweep(attacker,pass,age+1);
        var origin=Vec3.atBottomCenterOf(attacker.matchMark());
        var old=planned(pupil,pass,pass.sample(m.from().tick()));
        var next=planned(pupil,pass,pass.sample(age+1));
        var finish=pupil.getBoundingBox().move(next.subtract(pupil.position()));
        check(swath.touch(origin,pupil.getBoundingBox(),finish)==null,"already obstructed");
        // Apply a real sub-block shove, only when it would spoil a clean
        // pass. No teleport, artificial damage, choice of winner or mark.
        for(double scale:new double[]{.75,1,1.15,1.26,1.4})for(float yaw:new float[]{0,.23F,-.23F,.49F,-.49F}){
            var shove=old.subtract(pupil.position()).multiply(1,0,1).scale(scale).yRot(yaw);
            if(shove.lengthSqr()<.02 || shove.lengthSqr()>.95)continue;
            var shifted=pupil.getBoundingBox().move(shove);
            if(shifted.getCenter().distanceToSqr(finish.getCenter())>.99)continue;
            var risk=swath.touch(origin,shifted,finish);
            if(risk==null)continue;
            stopContacts=a.sparring().contacts();
            stopRounds=a.sparring().rounds();
            pupil.move(MoverType.SELF,shove);
            check(pupil.getBoundingBox().getCenter().distanceToSqr(shifted.getCenter())<.0001,"shove blocked");
            System.out.println("SLIP NUDGE "+age+" "+pupil.person()+" "+shove+" threatened "+risk.point());
            issued=true;
            return;
        }
    }

    @Override protected boolean followAtSpeed(){
        view("dune_set",14.27,3.78,3.75,20,3.54,5.45);
        for(int t=0;t<520 && !world.getServer().computeOnServer(s->
                club[0].matchStart()!=0 || club[2].matchStart()!=0);t+=2)client.waitTicks(2);
        try{
            server(()->level.getServer().tickRateManager().setFrozen(true));
            client.waitTicks(4);
            for(int i=0;i<650 && !(complete && stopped);i++){
                long now=next();
                server(()->{
                    pairs();
                    follow(now);
                    interrupt(now);
                });
                if(picture!=null){
                    client.waitFor(mc->mc.level.getGameTime()==now &&
                        mc.level.getEntity(firstId) instanceof SectMember x &&
                        mc.level.getEntity(secondId) instanceof SectMember y &&
                        x.matchStart()==start && y.matchStart()==start &&
                        x.matchCode()==firstCode && y.matchCode()==secondCode,20);
                    client.takeScreenshot(TestScreenshotOptions.of(picture).disableCounterPrefix());
                    images++;
                }
            }
            check(stopped && complete && images>=frames+3,"unproven step "+stopped+" / "+complete+" / "+images);
        }finally{server(()->level.getServer().tickRateManager().setFrozen(false));}
        return true;
    }
}
