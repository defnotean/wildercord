package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.GamesRoad;
import dev.wildercord.world.sites.oathhold.TrialPair;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.ExchangeRead.*;
import static dev.wildercord.aura.world.FencingPass.*;
import static org.junit.jupiter.api.Assertions.*;

class FencingGroundTest {
    private static FencingGround split(float step){
        float[] h=new float[100];
        for(int i=0;i<h.length;i++)if(i%10>=5)h[i]=step;
        return new FencingGround(h);
    }

    private static Vector3f sole(FighterRig.Pose pose,int side){
        var fit=FencerFit.school(pose.joints());
        String s=side>0?"right":"left";
        return new Vector3f(0,-5.73F,0).rotate(fit.angles().get("shin_"+s))
            .add(0,-7.35F,0).rotate(fit.angles().get("leg_"+s))
            .add(1.79F*side,14.54F-1.46F+pose.lift(),0)
            .add(fit.shifts().getOrDefault("leg_"+s,new Vector3f()));
    }

    @Test void aCarpetAndAStepHaveDifferentSupports(){
        var blocks=List.of(new AABB(0,0,0,1,.5,1),new AABB(.5,.5,0,1,1,1));
        assertEquals(8,FencingGround.highest(blocks,.25,.75));
        assertEquals(16,FencingGround.highest(blocks,.75,.25));
        var pass=new FencingPass(0,12,OPEN|16|48<<7|39<<14);
        var opening=pass.sample(0);
        for(int tread:new int[]{-8,-2,0,1,4,8}){
            var ground=split(tread);
            var pose=FighterRig.pose(opening,true,1,SwordMesh.practice(0,2),true,ground);
            assertEquals(tread,sole(pose,1).y,.01);
            assertEquals(0,sole(pose,-1).y,.01);
            assertTrue(FighterRig.planted(opening,true,1,ground));
        }
        assertFalse(FighterRig.planted(opening,true,1,split(Float.NaN)));
    }

    @Test void circlingAcrossTheCarpetLiftsBeforeTheShinCanHitTheEdge(){
        float[] tiles=new float[100];
        for(int x:new int[]{2,3,6,7})for(int z=2;z<=7;z++)tiles[x+10*z]=1;
        var ground=new FencingGround(tiles);
        for(int sign:new int[]{0,64})for(int lead:new int[]{0,16})for(int approach=0;approach<4;approach++){
            var pass=new FencingPass(7,12,OPEN|lead|sign|7|42<<7|61<<14|approach<<21);
            int cross=pass.beats().stream().filter(b->b.cue()==Cue.CROSS).findFirst().orElseThrow().tick();
            boolean rose=false,fell=false;
            float previous=0;
            for(int t=0;t<=cross;t++){
                var motion=pass.sample(t);
                boolean first=pass.leader()==12;
                float x=motion.x(first);
                float y=ground.stance(x,motion.z(first),4.79F);
                assertTrue(FighterRig.planted(motion,first,SectCast.INTERMEDIATE.height,ground));
                assertEquals(Math.abs(x)+4.79F>=8?1F:0F,y,1e-5);
                if(y>previous)rose=true;
                if(y<previous)fell=true;
                previous=y;
            }
            assertTrue(rose && fell);
        }
    }

    @Test void theBackFootWaitsUntilTheOtherTakesWeight(){
        var side=new Side(GuardPose.READY,0,24);
        var first=new Beat(0,side,side,Cue.STEP,null);
        var next=new Beat(8,new Side(GuardPose.READY,5,24),side,Cue.STEP,null);
        for(int sign:new int[]{-1,1}){
            Vector3f planted=null;
            for(int step=0;step<=16;step++){
                float u=(sign>0?.5F:0)+step/32F;
                var m=new Motion(first,next,u*u*(3-2*u),8*u,54,39);
                var p=FighterRig.pose(m,true,1,SwordMesh.practice(0,2),true);
                var world=sole(p,sign).add(m.x(true),0,m.z(true));
                if(planted==null)planted=world;
                assertEquals(0,world.distance(planted),.015);
                assertEquals(0,world.y,.006);
            }
        }
    }

    @Test void theLowGuardUsesTheFreeHandThenTakesTheLine(){
        int code=new Decision(Turn.RISE,false,true).apply(OPEN|16|48<<7|42<<14);
        var pass=new FencingPass(0,12,code);
        var low=pass.beats().stream().filter(b->b.reply().pose()==FencingPass.PROP).findFirst().orElseThrow();
        var m=pass.sample(low.tick());
        var p=FighterRig.pose(m,false,1,SwordMesh.practice(0,3),true);
        var fit=FencerFit.school(p.joints());
        var j=fit.angles();
        var arm=new Quaternionf(j.get("body")).mul(j.get("arm_left"));
        var palm=new Vector3f(-4.03F,9.26F,.12F)
            .add(fit.shifts().getOrDefault("arm_left",new Vector3f()))
            .rotate(j.get("body")).add(0,14.18F+p.lift(),0)
            .add(new Vector3f(0,-5.03F,-.12F).rotate(arm))
            .add(new Vector3f(0,-4.85F,-.24F).rotate(arm.mul(j.get("fore_left"))));
        assertTrue(palm.y>=0 && palm.y<=1.35,"palm "+palm);
        var catchAt=pass.beats().stream().filter(b->b.tick()>low.tick() && b.cue()==Cue.CROSS).findFirst().orElseThrow();
        var counter=pass.beats().stream().filter(b->b.tick()>catchAt.tick() && b.cue()==Cue.CROSS).findFirst().orElseThrow();
        assertEquals(GuardPose.LUNGE,counter.reply().pose());
        assertFalse(pass.sample(counter.tick()-.5F).initiator());
        assertTrue(counter.lead().z()>catchAt.lead().z());
    }

    @Test void restAndConsentChangeTheNextMoveWithoutChangingTheHouse(){
        var ready=new Student(60,67,65,58,75,74,51,6,Turn.RISE.ordinal(),false,0);
        var sore=new Student(60,67,65,58,75,74,51,6,Turn.RISE.ordinal(),false,25);
        var angry=new Student(60,67,65,58,75,74,-41,6,Turn.RISE.ordinal(),false,0);
        var shy=new Student(60,29,65,58,75,74,51,6,Turn.RISE.ordinal(),false,0);
        assertTrue(accepts(ready));assertFalse(accepts(sore));
        assertFalse(accepts(angry));assertFalse(accepts(shy));
        int code=OPEN|FencingPass.deal(4,2,351,12,60,61);
        int replay=approach(code,ready,ready,12,13);
        assertEquals(13,new FencingPass(4,12,replay).leader());
        assertEquals(3,replay>>21&3);
        assertEquals(0,(replay^code)&~(16|3<<21));
        var stop=new FencingPass(4,12,new Decision(Turn.RESET,false,true).apply(code));
        assertEquals(1,stop.beats().stream().filter(b->b.cue()==Cue.CROSS).count());
        assertFalse(stop.beats().stream().anyMatch(b->b.cue()==Cue.YIELD));
    }

    @Test void theArtistAndTheServerSeeTheSameHiltAndCrossingOnBothStreets(){
        var origin=new BlockPos(-29_000_000,17,29_000_000);
        int samples=0;
        for(var road:GamesRoad.values())for(int bout=0;bout<12;bout++){
            var pair=TrialPair.of(road,bout);
            var pass=pair.pass();
            for(int slot=0;slot<=1;slot++){
                var h=TrialPair.pupil(road,slot).height;
                var steel=SwordMesh.practice(TrialPair.house(road,slot),2);
                var mark=TrialPair.mark(origin,slot);
                int code=pair.bearingCode(slot);
                boolean lead=slot==pass.leader();
                for(float t=0;t<pass.duration();t+=.5F){
                    var m=pass.sample(t);
                    if(m.from().meet()==null || !m.bound() && m.since()>0)continue;
                    var frame=PracticeLane.frame(m,lead,code,h,steel,FencingGround.FLAT);
                    assertTrue(PracticeLane.aligned(m,lead,h,Vec3.atBottomCenterOf(mark),mark,code,steel,frame),
                        road+" "+bout+" "+t+" "+slot);
                    var pose=FighterRig.pose(m,lead,h,steel,true);
                    var fit=FencerFit.school(pose.joints());
                    var j=fit.angles();
                    var fist=new Quaternionf(j.get("body")).mul(j.get("arm_right"))
                        .mul(j.get("fore_right")).mul(j.get("hand_right"));
                    var hilt=pose.weapon().transformDirection(new Vector3f(0,0,-1));
                    assertEquals(1,fist.transform(new Vector3f(0,1,0)).dot(hilt),.0001);
                    samples++;
                }
            }
        }
        assertTrue(samples>1000);
    }

    @Test void theWholeCatchRemainsOnBothBladesAboveTheMat(){
        var mark=new BlockPos(31,84,-29);
        int count=0;
        for(int school=0;school<16;school++)for(int card=0;card<4;card++){
            int code=OPEN|16|7|58<<7|42<<14|card<<23;
            var pass=new FencingPass(school,12,new Decision(Turn.RISE,false,true).apply(code));
            for(int seat=12;seat<=13;seat++){
                float h=SectCast.at(seat).height;
                var blade=SwordMesh.practice(school,seat==12?2:3);
                var floor=split(1);
                for(float t=0;t<pass.duration();t+=.5F){
                    var m=pass.sample(t);
                    if(m.from().meet()==null || !m.bound() && m.since()!=0)continue;
                    boolean lead=pass.leader()==seat;
                    var frame=PracticeLane.frame(m,lead,code,h,blade,floor);
                    var origin=Vec3.atBottomCenterOf(mark);
                    assertTrue(PracticeLane.aligned(m,lead,h,origin,mark,code,blade,frame),
                        "mat "+school+" "+card+" "+t+" "+seat);
                    assertFalse(PracticeLane.aligned(m,lead,h,origin,mark,code,blade,frame.translate(.24F,0,0)));
                    count++;
                }
            }
        }
        assertTrue(count>5000);
    }
}
