package dev.wildercord.aura.world;

import dev.wildercord.folk.LifeHistory;
import java.util.HashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.DiscipleLife.Mood.*;
import static org.junit.jupiter.api.Assertions.*;

class LowBraceTest {
    private static ExchangeRead.Student student(int rounds,int rest,int skill,int hurt){
        return new ExchangeRead.Student(skill,rest,63,61,72,59,42,rounds,0,false,hurt);
    }
    private static LifeHistory.Tie tie(int familiar,int resentment,int fear){
        return new LifeHistory.Tie(LifeHistory.NONE,12,8,51,6,resentment,fear,familiar,0,0);
    }

    @Test void confidenceMustBelongToTheActualPartnerAndSurviveTheDay(){
        var pupil=student(3,82,45,0);
        var known=tie(3,0,0);
        assertTrue(LowBrace.ready(pupil,known,CONTENT,0));
        assertFalse(LowBrace.ready(pupil,tie(0,0,0),GLAD,8));
        assertFalse(LowBrace.ready(student(0,82,45,0),known,CONTENT,4));
        assertFalse(LowBrace.ready(student(3,35,45,0),known,CONTENT,4));
        assertFalse(LowBrace.ready(student(3,82,45,13),known,CONTENT,4));
        assertFalse(LowBrace.ready(student(3,82,15,0),known,CONTENT,4));
        assertFalse(LowBrace.ready(pupil,tie(6,5,0),CONTENT,3));
        assertFalse(LowBrace.ready(pupil,tie(6,0,8),CONTENT,3));
        assertFalse(LowBrace.ready(pupil,known,PROUD,0));
        assertTrue(LowBrace.ready(pupil,known,PROUD,2));
        var first=student(1,82,45,0);
        assertFalse(LowBrace.ready(first,tie(2,0,0),CONTENT,0));
        assertTrue(LowBrace.ready(first,tie(2,0,0),GLAD,0));
    }

    private static int lesson(boolean together,int direction,boolean led,int force){
        int setup=ExchangeRead.OPEN|(together?LowBrace.TOGETHER:0)|direction<<23|
            (direction%2==0?16:0)|force<<7|(100-force)<<14;
        int code=new ExchangeRead.Decision(ExchangeRead.Turn.RISE,led,true).apply(setup);
        assertEquals(together,(code&LowBrace.TOGETHER)!=0);
        assertFalse(SectCompany.lesson(code));
        assertEquals(direction,code>>23&3);
        return code;
    }

    private static FighterRig.Pose pose(FencingPass pass,float time,boolean lead){
        var person=SectCast.at(pass.leader()^(lead?0:1));
        return FighterRig.pose(pass.sample(time),lead,person.height,SwordMesh.practice(0,2),true);
    }
    private static void held(RoadRecovery.Print start,FighterRig.Pose now){
        var end=RoadRecovery.footprint(now,start.sign());
        assertEquals(start.x(),end.x(),.0001);
        assertEquals(start.y(),end.y(),.0001);
        assertEquals(start.z(),end.z(),.0001);
    }

    @Test void theKneeCompressesWithBothSolesStillAndTheEarlierRiseCannotChooseTheWinner(){
        for(boolean wins:new boolean[]{false,true}){
            var first=new FencingPass(0,12,lesson(false,0,wins,68));
            var known=new FencingPass(0,12,lesson(true,0,wins,68));
            assertEquals(first.catchAt(),known.catchAt());
            assertEquals(first.loadAt(),known.loadAt());
            assertEquals(first.freeAt(),known.freeAt());
            assertEquals(first.winner(),known.winner());
            assertEquals(first.duration(),known.duration());
            for(var pass:new FencingPass[]{first,known}){
                var meet=pass.sample(pass.catchAt());
                float through=meet.to().tick();
                assertEquals(meet.from().meet(),meet.to().meet());
                for(boolean lead:new boolean[]{true,false}){
                    var capture=pose(pass,pass.catchAt(),lead);
                    var left=RoadRecovery.footprint(capture,-1);
                    var right=RoadRecovery.footprint(capture,1);
                    for(float t=pass.catchAt();t<=through;t+=.125F){
                        var current=pose(pass,t,lead);
                        held(left,current);
                        held(right,current);
                    }
                    assertTrue(pose(pass,through,lead).lift()<capture.lift()-.25F);
                }
                var check=pose(pass,pass.catchAt(),false);
                assertTrue(LowBrace.secure(check));
                var loose=new HashMap<>(check.joints());
                loose.put("hand_left",new Quaternionf(loose.get("hand_left")).rotateZ(.8F));
                assertFalse(LowBrace.secure(new FighterRig.Pose(check.lift(),loose,check.weapon())));
                assertFalse(LowBrace.secure(new FighterRig.Pose(check.lift()+1,check.joints(),check.weapon())));
            }
            int turn=first.sample(first.loadAt()-.5F).from().tick();
            assertTrue(pose(known,turn,false).lift()-pose(first,turn,false).lift()>1);
        }
    }

    private record Hand(Vector3f palm,Quaternionf facing){}
    private static Hand glove(FighterRig.Pose pose){
        var fitted=FencerFit.school(pose.joints());
        var j=fitted.angles();
        var spine=j.get("body");
        var upper=new Quaternionf(spine).mul(j.get("arm_left"));
        var lower=new Quaternionf(upper).mul(j.get("fore_left"));
        var palm=new Vector3f(-4.03F,9.26F,.12F)
            .add(fitted.shifts().getOrDefault("arm_left",new Vector3f()))
            .rotate(spine).add(0,14.18F+pose.lift(),0)
            .add(new Vector3f(0,-5.03F,-.12F).rotate(upper))
            .add(new Vector3f(0,-4.85F,-.24F).rotate(lower));
        return new Hand(palm,lower.mul(j.get("hand_left")));
    }

    @Test void theSupportingGloveFindsTheActualHaftAndUnwindsWithoutAFlip(){
        int locked=0,steps=0;
        float gap=0,travel=0,turn=0;
        var origin=new BlockPos(-29_120_001,89,27_000_161);
        for(int school=0;school<16;school++)for(int direction=0;direction<4;direction++)
        for(int grade=0;grade<4;grade++)for(int option=0;option<4;option++){
            int code=lesson((option&1)!=0,direction,(option&2)!=0,grade*33);
            var pass=new FencingPass(school,12+(direction&2),code);
            var other=BlockPos.containing(SectSparring.world(origin,code,0,0,-24));
            var front=SectCast.at(pass.leader());
            var back=SectCast.at(pass.leader()^1);
            var blade=SwordMesh.practice(school,grade);
            var sword=SwordMesh.practice(school,3-grade);
            float[] a=new float[100],b=new float[100];
            for(int i=0;i<100;i++){
                float slab=switch((direction+school)%4){case 0->-8;case 1->8;case 2->1;default->0;};
                a[i]=i%10<5?slab:0;
                b[i]=i%10<5?0:slab;
            }
            var l=new FencingGround(a);
            var r=new FencingGround(b);
            Hand last=null;
            for(float t=pass.sample(pass.catchAt()-.25F).from().tick();t<=pass.freeAt();t+=.25F){
                var m=pass.sample(t);
                var hold=FighterRig.pose(m,false,back.height,blade,true,r);
                var glove=glove(hold);
                if(last!=null){
                    travel=Math.max(travel,last.palm.distance(glove.palm));
                    float angle=2*(float)Math.acos(Math.min(1,Math.abs(last.facing.dot(glove.facing))));
                    turn=Math.max(turn,angle);
                }
                last=glove;
                steps++;
                if(t<pass.catchAt())continue;
                var x=LiftBind.edge(m,true,front.height,sword,l,code,origin,Vec3.ZERO);
                var y=LiftBind.edge(m,false,back.height,blade,r,code^(2<<23),other,Vec3.ZERO);
                assertNotNull(x);
                assertNotNull(y);
                assertEquals(0,x.point().distanceTo(y.point()),.003);
                if(t>pass.loadAt())continue;
                assertTrue(LowBrace.secure(hold));
                var wrap=hold.weapon().transformPosition(new Vector3f(0,0,LowBrace.WRAP));
                gap=Math.max(gap,glove.palm.distance(wrap));
                var curl=new Vector3f(0,-1,0).rotate(glove.facing);
                assertTrue(curl.dot(hold.weapon().transformDirection(new Vector3f(0,0,1)))>.999F);
                locked++;
            }
        }
        System.out.println("LOW BRACE "+locked+" joined of "+steps+" poses, gap "+gap+
            " quarter tick hand travel "+travel+" rotation "+turn);
        assertTrue(locked>30000);
        assertTrue(gap<.0001F && travel<2.6F && turn<.40F);
    }
}
