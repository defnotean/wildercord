package dev.wildercord.aura.world;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class RoadReplyTest {
    private static long signal(long when){
        return RoadGuard.pack(when,.938,new Vec3(-1.2,32.8,-5.6),true);
    }

    @Test void onlyOneOpponentAndOneContactCanOwnTheReply(){
        long mark=signal(50);
        var turn=new RoadReply(173,50,mark);
        assertTrue(turn.measured());
        assertTrue(turn.belongsTo(173,97,mark));
        assertFalse(turn.belongsTo(173,98,mark));
        assertFalse(turn.belongsTo(173,49,mark));
        assertFalse(turn.belongsTo(174,57,mark));
        assertFalse(turn.belongsTo(173,57,signal(51)));
        assertFalse(turn.initiative(174,57,mark,3));
        assertFalse(turn.initiative(173,57,signal(51),3));
        assertFalse(new RoadReply(173,50,signal(49)).measured());
        assertFalse(new RoadReply(173,50,RoadGuard.pack(50,.23,new Vec3(1,15,-5),false)).measured());
        var ordinary=new RoadReply(173,50,51);
        assertTrue(ordinary.belongsTo(173,78,51));
        assertFalse(ordinary.initiative(173,57,51,3));
    }

    @Test void allRanksMustFirstRecoverAndThenLetTheOpeningGo(){
        long mark=signal(8500);
        var turn=new RoadReply(81,8500,mark);
        for(int rank=1;rank<=3;rank++){
            int earliest=13-rank*2;
            for(int beat=-1;beat<=48;beat++)
                assertEquals(beat>=earliest && beat<earliest+7,
                    turn.initiative(81,8500+beat,mark,rank));
        }
    }

    @Test void theReceptionFinishesOnTheFirstCounterPoseAcrossAllSixteenCoats(){
        float drift=0,turn=0;
        for(int i=0;i<16;i++){
            var actor=new Figure(Kind.CROWN,i);
            var guard=new RoadGuard(actor,signal(850));
            var cut=new RoadForm(actor,actor.decide(2,true,true,false),3,false,0);
            assertEquals(Cut.RIPOSTE,cut.cut);
            assertEquals(12,cut.launch);
            var end=guard.frame(6);
            var start=cut.frame(0,true);
            assertEquals(end.lift(),start.lift(),.001F);
            for(var joint:end.joints().entrySet()){
                var d=joint.getValue().dot(start.joints().get(joint.getKey()));
                turn=Math.max(turn,1-Math.abs(d));
            }
            for(float station:new float[]{0,actor.weapon().reach()}){
                var p=end.weapon().transformPosition(new Vector3f(0,0,-station));
                var q=start.weapon().transformPosition(new Vector3f(0,0,-station));
                drift=Math.max(drift,p.distance(q));
            }
        }
        System.out.println("ROAD RETURN seam weapon "+drift+" rotation error "+turn);
        assertTrue(drift<.001F && turn<.00001F);
    }

    private static Vec3 foot(RoadForm form,int t){
        var m=form.sample(t);
        return new Vec3(-m.x(true)/16,0,-m.z(true)/16);
    }

    private static AABB target(RoadForm form,int t,double range,double slip){
        double shift=Math.clamp(t,0,form.launch)*slip;
        return new AABB(-.32,0,-.32,.32,2.05,.32).move(shift,0,range);
    }

    private static int touched(RoadForm form,double range,double slip){
        for(int t=1;t<=form.length;t++){
            if(!form.dangerous(t))continue;
            var from=foot(form,t);
            var prior=foot(form,t-1);
            var sweep=form.stride(t,0,from.subtract(prior));
            if(sweep.touch(prior,target(form,t-1,range,slip),target(form,t,range,slip))!=null)return t;
        }
        return -1;
    }

    @Test void steppingOffTheCommittedLineReallyAvoidsTheReply(){
        int cases=0;
        for(int school=0;school<16;school++){
            var actor=new Figure(Kind.CROWN,school);
            var form=new RoadForm(actor,Cut.RIPOSTE,3,false,0);
            for(double d:new double[]{2.35,2.66,2.82,3.12}){
                int hit=touched(form,d,0);
                assertTrue(hit>form.launch && hit<=form.finish);
                // A full step begun as soon as the cut is committed
                // clears the outside. A shallow one still crosses steel.
                assertEquals(-1,touched(form,d,.21));
                assertTrue(touched(form,d,.1)>form.launch);
                assertTrue(touched(form,d,-.1)>form.launch);
                cases++;
            }
        }
        System.out.println("ROAD RETURN "+cases+" reachable cuts, "+(2*cases)+" short steps caught, "+cases+" early escapes");
    }
}
