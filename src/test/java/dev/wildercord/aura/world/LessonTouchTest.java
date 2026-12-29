package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class LessonTouchTest {
    private static int code(RoadForm f){
        return 1<<29|3<<6|f.actor.grade()<<4|f.cut.ordinal();
    }

    @Test void aMissALateRetryOrAnotherPassCannotClaimAStop(){
        var pupil=new Figure(Kind.TEACHER,school("ember"),1,0);
        var form=new RoadForm(pupil,Cut.SCYTHE,3,false,0);
        int offer=code(form);
        var touch=new BladeSweep.Touch(Vec3.ZERO,Vec3.ZERO,.575);
        assertNull(LessonTouch.recovery(form,offer));
        assertEquals(offer,LessonTouch.record(offer,form,form.contact,null));
        assertEquals(offer,LessonTouch.record(offer,form,form.launch,touch));
        assertEquals(offer,LessonTouch.record(offer,form,form.finish+1,touch));
        assertEquals(offer,LessonTouch.record(offer,form,form.contact,
            new BladeSweep.Touch(Vec3.ZERO,Vec3.ZERO,Double.NaN)));
        int stamp=LessonTouch.record(offer,form,form.contact,touch);
        assertNotEquals(offer,stamp);
        assertEquals(offer&511,stamp&511);
        assertTrue(SectCompany.lesson(stamp));
        assertEquals(stamp,LessonTouch.record(stamp,form,form.finish,touch));
        assertFalse(LessonGuard.applies(stamp,0,8,77));
        assertNull(LessonTouch.recovery(form,stamp & ~(1<<29)));
        assertNull(LessonTouch.recovery(new RoadForm(pupil,Cut.HEW,3,false,0),stamp));
        assertNull(LessonTouch.recovery(new RoadForm(new Figure(Kind.TEACHER,0),Cut.SCYTHE,3,false,0),stamp));
        var stop=LessonTouch.recovery(form,stamp);
        assertNotNull(stop);
        assertEquals(form.contact-1+touch.t(),stop.time(),1/128.);
        assertEquals(form.frame(stop.time(),true).weapon(),stop.frame(stop.time()+.5F).weapon());
        assertEquals(form.frame(form.launch,true).weapon(),stop.frame(form.launch).weapon());
        assertEquals(form.frame(form.length,true).weapon(),stop.frame(form.length).weapon());
    }

    private static boolean through(FighterRig.Pose pose,RoadForm f,AABB body){
        var world=new Matrix4f().rotationY(180*FighterRig.RAD).scale(f.actor.scale()/16).mul(pose.weapon());
        return new BladeSweep(f.actor.weapon(),List.of(world),f.actor.scale()).hits(Vec3.ZERO,body);
    }

    @Test void everyHeightAndSwordGradeKeepsTheRestingPointOutsideTheVisitorLane(){
        // The lesson accepts a level approach between sqrt(.85) and 2.62 blocks.
        var lane=new AABB(-.3,0,Math.sqrt(.85)-.3,.3,1.8,2.92);
        for(int school=0;school<16;school++)for(var seat:SectCast.ROLL)for(int grade=0;grade<4;grade++){
            var pupil=new Figure(Kind.TEACHER,school,grade,seat.ordinal());
            var form=new RoadForm(pupil,Cut.SCYTHE,3,false,0);
            var ready=form.frame(form.length,true);
            if(through(ready,form,lane))fail("resting point in the visitor's lane "+pupil);
        }
    }

    @Test void aVisitorWhoDidNotGuardSeesTheSameCheckedBladeUntilItClearsTheirSleeve(){
        int frames=0,pass=0,schoolMask=0;
        float worst=0;
        for(int school=0;school<16;school++)for(int grade:new int[]{0,3}){
            var pupil=new Figure(Kind.TEACHER,school,grade,(school+grade)%4);
            for(var cut:List.of(Cut.SCYTHE,Cut.ASCEND,Cut.RIPOSTE,pupil.decide(grade,false,false,false))){
                var form=new RoadForm(pupil,cut,3,false,0);
                double range=grade==0?2.21:1.65;
                var box=new AABB(-.3,0,range-.3,.3,1.8,range+.3);
                var body=box.deflate(.06);
                for(int tick=form.launch+1;tick<=form.finish;tick++){
                    var hit=form.sweep(tick,0,0,0).touch(Vec3.ZERO,box,box);
                    int stamp=LessonTouch.record(code(form),form,tick,hit);
                    var stop=LessonTouch.recovery(form,stamp);
                    if(hit==null){
                        assertNull(stop);
                        continue;
                    }
                    assertNotNull(stop);
                    assertTrue(stop.time()<=tick-1+hit.t() && tick-1+hit.t()-stop.time()<1/128.);
                    var seen=stop.frame(stop.time());
                    var prev=RoadGrip.fit(seen,form,stop.time(),stop);
                    assertEquals(form.frame(stop.time(),true).weapon(),seen.weapon());
                    for(float t=stop.time()+.125F;t<=form.length;t+=.125F){
                        var pose=stop.frame(t);
                        if(through(pose,form,body))fail("followed through a visitor "+pupil+" "+cut+" "+t);
                        if(pupil.weapon().lowest(pose.weapon())<-.015F)fail("floor contact "+pupil+" "+cut+" "+t);
                        var now=RoadGrip.fit(pose,form,t,stop);
                        for(String bone:List.of("arm_right","fore_right","hand_right","arm_left","fore_left"))
                            worst=Math.max(worst,1-Math.abs(prev.get(bone).dot(now.get(bone))));
                        prev=now;
                        frames++;
                    }
                    schoolMask|=1<<school;
                    pass++;
                    break;
                }
            }
        }
        double angle=2*Math.toDegrees(Math.acos(1-worst));
        System.out.println("LESSON SLEEVE "+pass+" touches "+frames+" eighths peak "+angle+" degrees");
        assertEquals(65535,schoolMask);
        assertTrue(pass>=95 && frames>6500);
        assertTrue(angle<38);
    }
}
