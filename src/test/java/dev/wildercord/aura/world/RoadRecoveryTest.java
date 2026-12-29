package dev.wildercord.aura.world;

import static dev.wildercord.aura.world.RoadForm.*;
import static dev.wildercord.aura.world.RoadRecovery.Stop.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

class RoadRecoveryTest {
    @Test void impactEffectsCannotLeakToAnotherTargetOrSurviveARejectedHit(){
        var point=new RoadCombat.Contact();
        var first=new BladeSweep.Touch(new Vec3(11,2,3),Vec3.ZERO,.2);
        var next=new BladeSweep.Touch(new Vec3(4,5,6),Vec3.ZERO,.6);
        assertNull(point.take(1));
        point.begin(1,first);
        assertNull(point.take(2));
        assertEquals(first.point(),point.take(1));
        assertNull(point.take(1));
        point.begin(2,next);
        point.clear();
        assertNull(point.take(1));
        assertNull(point.take(2));
        point.begin(1,first);
        point.begin(2,next);
        assertNull(point.take(1));
        assertEquals(next.point(),point.take(2));
    }

    @Test void firstContactStaysInsideTheOriginalAttackAction(){
        for(var stop:RoadRecovery.Stop.values())for(int t=1;t<=45;t++)for(double u:new double[]{0,.1734,.5,.999998,1}){
            int mark=RoadRecovery.encode(t,u,stop);
            int old=0xba5d;
            int network=old|(mark<<16);
            assertTrue(mark>0 && network>=0);
            assertEquals(old,network&0xffff);
            assertEquals(stop,RoadRecovery.kind(network>>>16));
            float at=RoadRecovery.time(network>>>16);
            assertTrue(at<=t-1+u && t-1+u-at<1./128);
        }
    }

    private static Vec3 root(RoadForm form,int tick){
        var step=form.sample(tick);
        return new Vec3(-step.x(true)/16,0,-step.z(true)/16);
    }

    private static boolean passes(RoadForm form,Matrix4f blade,Vec3 base,AABB box){
        var world=new Matrix4f().rotationY((float)Math.PI).scale(form.actor.scale()/16).mul(blade);
        return new BladeSweep(form.actor.weapon(),List.of(world),form.actor.scale()).hits(base,box);
    }

    @Test void aCheckedStrokeStopsAtTheGolemInsteadOfFollowingTheMissThroughIt(){
        int matched=0;
        var box=new AABB(-.7,0,1.93,.7,2.7,3.33);
        for(var who:List.of(new Figure(Kind.CROWN,school("gale")),new Figure(Kind.HUNTER,school("hollow")))){
            var form=new RoadForm(who,who.kind()==Kind.CROWN?Cut.HEW:Cut.RUSH,3,false,0);
            for(int tick=form.launch+1;tick<=form.finish;tick++){
                var foot=root(form,tick-1);
                var end=root(form,tick);
                var touch=form.stride(tick,0,end.subtract(foot)).touch(foot,box,box);
                if(touch==null)continue;
                matched++;
                var move=new RoadRecovery(form,RoadRecovery.encode(tick,touch.t(),PLATE));
                var hit=move.time();
                assertEquals(form.frame(hit,true).weapon(),move.frame(hit+.31F).weapon());
                assertEquals(form.frame(form.length,true).weapon(),move.frame(form.length).weapon());
                int before=0,after=0,late=0;
                for(int t=tick;t<=form.length;t++){
                    if(passes(form,form.frame(t,false).weapon(),root(form,t),box))before++;
                    if(passes(form,move.frame(t).weapon(),end,box)){
                        after++;
                        if(t>=hit+4)late++;
                    }
                }
                System.out.println("ROAD SURFACE "+who.kind()+" at "+hit+" before "+before+" after "+after+" late "+late);
                assertTrue(before>=4 && after<before && late==0);
                break;
            }
        }
        assertEquals(2,matched);
    }

    private static Vector3f foot(FighterRig.Pose pose,String side){
        var thigh=pose.joints().get("leg_"+side);
        var shin=new Quaternionf(thigh).mul(pose.joints().get("shin_"+side));
        return new Vector3f(0,-5.79F,0).rotate(thigh).add(new Vector3f(0,-4.29F,0).rotate(shin))
            .add(0,11.7F+pose.lift(),0);
    }

    private static Vector3f palm(FighterRig.Pose pose){
        var chest=pose.joints().get("body");
        var upper=new Quaternionf(chest).mul(pose.joints().get("arm_right"));
        var lower=new Quaternionf(upper).mul(pose.joints().get("fore_right"));
        return new Vector3f(6.25F,9.85F,.12F).rotate(chest).add(0,11.4F+pose.lift(),0)
            .add(new Vector3f(0,-4.73F,-.12F).rotate(upper)).add(new Vector3f(0,-4.05F,-.24F).rotate(lower));
    }

    @Test void anEarlyCatchLandsAndALateCatchNeverFoldsTheArmThroughTheShoulder(){
        var limbs=List.of("arm_right","fore_right","arm_left","fore_left","leg_left","leg_right","shin_left","shin_right");
        for(boolean near:new boolean[]{false,true})for(var form:List.of(
                new RoadForm(new Figure(Kind.TEACHER,school("thunder")),Cut.HEW,4,near,0),
                new RoadForm(new Figure(Kind.TEACHER,school("starlit")),Cut.PIERCE,4,near,0),
                new RoadForm(new Figure(Kind.CROWN,school("gale")),Cut.BAIT,3,near,0),
                new RoadForm(new Figure(Kind.HUNTER,school("hollow")),Cut.RUSH,1,near,0))){
            for(var stop:RoadRecovery.Stop.values())for(float at:new float[]{
                    form.launch,form.launch+.48F,form.launch+1.5625F,form.finish-.125F}){
                var move=new RoadRecovery(form,RoadRecovery.encode((int)at+1,at-(int)at,stop));
                var last=move.frame(move.time());
                for(float t=move.time()+.25F;t<form.length;t+=.25F){
                    var next=move.frame(t);
                    for(String limb:limbs){
                        float d=Math.abs(next.joints().get(limb).dot(last.joints().get(limb)));
                        // q and -q are the same joint. Keep even a hard
                        // block below a 75 degree turn per quarter tick.
                        assertTrue(d>.79335F,form.cut+" "+stop+" at "+at+" "+limb+" jumped at "+t);
                    }
                    if(t>=at+5 && form.cut==Cut.HEW)
                        assertTrue(Math.min(foot(next,"left").y,foot(next,"right").y)<1.64F,"both boots airborne");
                    last=next;
                }
            }
        }
    }

    private static float slide(FighterRig.Pose a,FighterRig.Pose b,String side){
        // Airborne contact may still descend to the ground.
        return foot(a,side).sub(foot(b,side)).mul(1,0,1).length();
    }

    @Test void theGripStaysOnTheBladeAndOneLegSupportsEachRecovery(){
        float maxSlide=0,maxGrip=0,maxStep=0,lowest=100;
        String bad="",badGrip="",badStep="";
        int count=0;
        for(var kind:Kind.values())for(int i=0;i<(kind==Kind.HUNTER?1:16);i++){
            var who=new Figure(kind,kind==Kind.HUNTER?6:i);
            for(int n=0;n<8;n++){
                var cut=who.decide(n,n>3,n==3,n==6);
                var form=new RoadForm(who,cut,3,n%2==0,0);
                var move=new RoadRecovery(form,RoadRecovery.encode(form.contact-1+n%3,.37,RoadRecovery.Stop.values()[n%4]));
                var last=move.frame(move.time());
                for(float t=move.time()+.25F;t<=form.length;t+=.25F){
                    var pose=move.frame(t);
                    assertTrue(pose.weapon().isFinite());
                    for(var q:pose.joints().values())assertTrue(q.isFinite());
                    var grip=pose.weapon().getTranslation(new Vector3f());
                    float err=palm(pose).distance(grip);
                    if(err>maxGrip){maxGrip=err;badGrip=who+" "+cut+" "+t;}
                    float slide=Math.min(slide(pose,last,"right"),slide(pose,last,"left"));
                    if(slide>maxSlide){maxSlide=slide;bad=who+" "+cut+" "+t;}
                    float step=last.weapon().getTranslation(new Vector3f()).distance(grip);
                    if(step>maxStep){maxStep=step;badStep=who+" "+cut+" "+t;}
                    lowest=Math.min(lowest,who.weapon().lowest(pose.weapon()));
                    last=pose;
                    count++;
                }
            }
        }
        System.out.println("ROAD RECOVERY "+count+" quarter frames, max support drift "+maxSlide+" "+bad+
            " grip "+maxGrip+" "+badGrip+" step "+maxStep+" "+badStep+" clearance "+lowest);
        assertTrue(lowest>=-.01F);
        assertTrue(maxGrip<.015F);
        assertTrue(maxSlide<.025F);
        assertTrue(maxStep<3);
    }
}
