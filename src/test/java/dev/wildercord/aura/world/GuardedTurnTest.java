package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.LessonGuard.*;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class GuardedTurnTest {
    @Test void aRaisedGuardHoldsTheChosenCrossingThenBothArmsReleaseWithoutAnotherCut(){
        int frames=0,bindings=0,schools=0;
        double worst=0;
        var visitor=new Vec3(0,0,2.21);
        var body=new AABB(-.3,0,-.3,.3,1.8,.3).move(visitor);
        var core=body.deflate(.06);
        for(int school=0;school<16;school++)for(int grade:new int[]{0,3}){
            var actor=new Figure(Kind.TEACHER,school,grade,(school+grade)%4);
            for(var cut:List.of(Cut.SCYTHE,Cut.HEW,Cut.RIPOSTE,Cut.ASCEND,Cut.BELL,Cut.HEAD)){
                var form=new RoadForm(actor,cut,4,false,0);
                long ready=raise(93,form.launch-5);
                assertNull(recovery(form,check(ready)));
                for(int tick=form.launch+1;tick<=form.finish;tick++){
                    var hit=form.sweep(tick,0,0,0).touch(Vec3.ZERO,body,body);
                    if(hit==null)continue;
                    long signal=select(form,ready,(float)(tick-1+hit.t()),Vec3.ZERO,0,visitor,grade==0,false,1);
                    if(vertex(signal)>=0){
                        schools|=1<<school;
                        bindings++;
                    }
                    float at=check(signal);
                    var release=recovery(form,at);
                    assertNotNull(release);
                    assertEquals(at,release.time());
                    var held=form.frame(at,true);
                    var previous=RoadGrip.fit(held,form,at,release);
                    assertEquals(held.weapon(),release.frame(at+HOLD).weapon());
                    assertEquals(form.frame(form.length,true).weapon(),release.frame(form.length).weapon());
                    for(float t=at+.125F;t<=form.length;t+=.125F){
                        var pose=release.frame(t);
                        if(t<=at+HOLD)assertEquals(held.weapon(),pose.weapon());
                        if(t>at+HOLD+1 && pose.weapon().equals(held.weapon()))fail("frozen edge "+actor+" "+cut);
                        var world=new Matrix4f().rotationY(180*FighterRig.RAD).scale(actor.scale()/16).mul(pose.weapon());
                        if(new BladeSweep(actor.weapon(),List.of(world),actor.scale()).hits(Vec3.ZERO,core))
                            fail("entered visitor after a parry "+actor+" "+cut+" "+t);
                        if(actor.weapon().lowest(pose.weapon())<-.015F)fail("hit floor "+actor+" "+cut+" "+t);
                        var now=RoadGrip.fit(pose,form,t,release);
                        for(String bone:List.of("arm_right","fore_right","hand_right","arm_left","fore_left"))
                            worst=Math.max(worst,1-Math.abs(previous.get(bone).dot(now.get(bone))));
                        previous=now;
                        frames++;
                    }
                    break;
                }
            }
        }
        double angle=2*Math.toDegrees(Math.acos(1-worst));
        System.out.println("LESSON RELEASE "+bindings+" crossings "+frames+" eighths peak "+angle+" degrees");
        assertEquals(65535,schools);
        assertTrue(bindings>=170 && frames>15000);
        assertTrue(angle<42);
    }
}
