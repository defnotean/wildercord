package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

/** A successful cut should leave one mark. A hard stop should not look
 * like a second unopposed swing through the person who checked it. */
class RoadDisengageTest {
    private static Vec3 foot(RoadForm form,int tick){
        var m=form.sample(tick);
        return new Vec3(-m.x(true)/16,0,-m.z(true)/16);
    }

    private static Matrix4f blade(Figure actor,FighterRig.Pose pose){
        return new Matrix4f().rotationY(180*FighterRig.RAD).scale(actor.scale()/16).mul(pose.weapon());
    }

    private static int release(Figure actor,Cut cut,float distance){
        var form=new RoadForm(actor,cut,3,distance<1.5F,0);
        var box=new AABB(-.3,0,distance-.3,.3,1.8,distance+.3);
        // Allow surface contact. Check for visible penetration of the
        // other fighter even if they have no room to recoil.
        var core=box.deflate(.06);
        for(int tick=form.launch+1;tick<=form.finish;tick++){
            var from=foot(form,tick-1);
            var step=foot(form,tick).subtract(from);
            var hit=form.stride(tick,0,step).touch(from,box,box);
            if(hit==null)continue;
            var end=from.add(WeaponPath.Landing.stop(step,hit));
            var weapon=actor.weapon();
            for(var kind:RoadRecovery.Stop.values()){
                var stop=new RoadRecovery(form,RoadRecovery.encode(tick,hit.t(),kind));
                var at=stop.time();
                var start=stop.frame(at);
                assertEquals(form.frame(at,true).weapon(),start.weapon());
                var last=RoadGrip.fit(start,form,at,stop);
                var prev=blade(actor,start);
                boolean clear=!new BladeSweep(weapon,List.of(prev),actor.scale()).hits(end,core);
                var id=actor+" "+cut+" "+distance+" "+kind;
                for(float t=at+.25F;t<form.length+.25F;t+=.25F){
                    var pose=stop.frame(t);
                    var next=blade(actor,pose);
                    if(clear){
                        if(new BladeSweep(weapon,List.of(prev,next),actor.scale()).hits(end,core))
                            fail(id+" crossed the opponent twice at "+t);
                    }else if(!new BladeSweep(weapon,List.of(next),actor.scale()).hits(end,core)){
                        clear=true;
                    }
                    if(!clear && t>=at+5)fail(id+" failed to release at "+t);
                    assertTrue(weapon.lowest(pose.weapon())>=-.015F,id);
                    var now=RoadGrip.fit(pose,form,t,stop);
                    for(var joint:last.entrySet()){
                        var q=now.getOrDefault(joint.getKey(),new Quaternionf());
                        if(!(Math.abs(joint.getValue().dot(q))>.886F))
                            fail(id+" jumped at "+t+" "+joint.getKey());
                    }
                    prev=next;
                    last=now;
                }
                assertEquals(form.frame(form.length,true).weapon(),stop.frame(form.length).weapon());
            }
            return RoadRecovery.Stop.values().length;
        }
        return 0;
    }

    @Test void theRestingWeaponClearsTheWielderAndTheCentreOfTheLane(){
        // The travel rigs use a common pelvis and neck. Keep tests in
        // sixteenths, with conservative boxes inside the cloth and head.
        for(var kind:Kind.values())for(int i=0;i<(kind==Kind.HUNTER?1:MastersRules.SCHOOLS);i++){
            var actor=new Figure(kind,i);
            var form=new RoadForm(actor,Cut.HEAD,3,true,0);
            var pose=form.frame(form.length,true);
            var chest=new Matrix4f().translation(0,11.4F+pose.lift(),0).rotate(pose.joints().get("body"));
            var face=new Matrix4f(chest).translate(0,11.85F,0).rotate(pose.joints().get("head"));
            var rightHand=pose.weapon();
            for(var part:List.of(
                    new Volume(chest.invert(),new AABB(-4,.5,-2.9,4,11.5,2.9)),
                    new Volume(face.invert(),new AABB(-3.6,0,-3.6,3.6,7,3.6)),
                    new Volume(new Matrix4f().scale(actor.scale()),new AABB(-5,0,-68,5,28,-7.7)))){
                var blade=new BladeSweep(actor.weapon(),List.of(part.inverse.mul(rightHand)),16);
                assertFalse(blade.hits(Vec3.ZERO,part.box),actor+" "+part.box);
            }
        }
    }

    private record Volume(Matrix4f inverse,AABB box){}

    @Test void theFallenCrownAndHunterRecoverOutsideTheOpponent(){
        int count=0;
        for(float d:new float[]{.81F,1.35F,2.21F,3.11F}){
            for(int i=0;i<MastersRules.SCHOOLS;i++){
                var fallen=new Figure(Kind.CROWN,i);
                for(var cut:List.of(Cut.ANSWER,Cut.BELL,Cut.RIPOSTE,Cut.BAIT))
                    count+=release(fallen,cut,d);
            }
            for(var cut:List.of(Cut.BELL,Cut.HEAD))
                count+=release(new Figure(Kind.HUNTER,0),cut,d);
        }
        assertTrue(count>=1000,"too few weapon contacts "+count);
    }

    @Test void theTravellersRollIntoTheirOwnSchoolGuards(){
        int count=0;
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var teacher=new Figure(Kind.TEACHER,i);
            for(float d:new float[]{.81F,1.35F,2.21F,3.11F}){
                count+=release(teacher,Cut.RIPOSTE,d);
                count+=release(teacher,teacher.decide(2,false,false,true),d);
                if(teacher.decide(3,false,false,false)==Cut.ANSWER ||
                        teacher.decide(0,false,false,false)==Cut.ANSWER)
                    count+=release(teacher,Cut.ANSWER,d);
            }
        }
        assertTrue(count>=490,"too few teacher contacts "+count);
    }
}
