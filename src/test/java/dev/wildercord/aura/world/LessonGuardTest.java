package dev.wildercord.aura.world;

import dev.wildercord.aura.MastersArtAnimation;
import dev.wildercord.aura.world.RoadForm.Cut;
import java.util.HashSet;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.LessonGuard.*;
import static org.junit.jupiter.api.Assertions.*;

class LessonGuardTest {
    private static final float RAD=(float)Math.PI/180;
    private RoadForm lesson(int school,Cut cut){
        return new RoadForm(new RoadForm.Figure(RoadForm.Kind.TEACHER,school,0,0),cut,1,false,0);
    }
    @Test void aSingleAcceptedTurnBelongsToOneVisitor(){
        for(int visitor:new int[]{1,-9,65539,Integer.MAX_VALUE}){
            long signal=raise(visitor,18);
            assertTrue(applies(1<<29,signal,visitor,1024));
            assertFalse(applies(0,signal,visitor,1024));
            assertFalse(applies(1<<29,signal,visitor,0));
            assertFalse(applies(1<<29,signal,visitor+1,1024));
            assertEquals(-1,vertex(signal));
            assertTrue(check(signal)<0);
            for(int corner:new int[]{-1,0,355,1422,65534}){
                long caught=stop(signal,237,corner);
                assertEquals(18,start(caught));
                assertEquals(visitor,guest(caught));
                assertEquals(237/8F,check(caught));
                assertEquals(corner,vertex(caught));
            }
        }
        assertEquals(-1,vertex(0));
        assertTrue(check(0)<0);
        for(var cut:Cut.values())if(cut!=Cut.WAVE){
            var f=lesson(0,cut);
            assertFalse(window(f,f.launch-6));
            assertTrue(window(f,f.launch-5));
            assertTrue(window(f,f.contact+1));
            assertFalse(window(f,f.contact+2));
            for(int t:new int[]{f.launch-5,f.contact+1}){
                var signal=raise(7,t);
                assertNull(LessonHands.hold(f,signal,t-.1F,false,false,null,0,0));
                assertNotNull(LessonHands.hold(f,signal,t+1,false,false,null,0,0));
                assertNull(LessonHands.hold(f,signal,f.length,false,false,null,0,0));
                assertEquals(f.frame(f.finish,true).weapon(),recover(f,f.finish,check(signal)).weapon());
            }
        }
        assertEquals(TrainingNotes.Outcome.CHECK,TrainingNotes.result(true,true,false,true,false));
        assertEquals(TrainingNotes.Outcome.PARRY,TrainingNotes.result(true,true,false,true,true));
        assertEquals(TrainingNotes.Outcome.SET,TrainingNotes.result(true,false,false,true,false));
    }

    @Test void theGuardMeetsTheSameVertexOnAllSixteenRacks(){
        var schools=new HashSet<Integer>();
        var crossings=new HashSet<Cut>();
        var foot=new Vec3(-29002112.5,82,28451501.5);
        var visitor=foot.add(0,0,2.21);
        var bounds=new AABB(-.3,0,-.3,.3,1.8,.3).move(visitor);
        for(int i=0;i<16;i++)for(var cut:new Cut[]{Cut.SCYTHE,Cut.RIPOSTE,Cut.HEW,Cut.ASCEND}){
            var f=lesson(i,cut);
            for(int t=f.launch+1;t<=f.finish;t++){
                var hit=f.sweep(t,0,0,0).touch(foot,bounds,bounds);
                if(hit==null)continue;
                for(boolean left:new boolean[]{false,true}){
                    long signal=select(f,raise(7,f.launch-5),(float)(t-1+hit.t()),foot,0,visitor,left,false,1);
                    Vec3 meet=place(f,foot,0,signal);
                    if(i==0 && !left && (cut==Cut.SCYTHE || cut==Cut.RIPOSTE))assertNotNull(meet,cut.toString());
                    if(meet==null)continue;
                    schools.add(i);
                    crossings.add(cut);
                    assertTrue(check(signal)<=t && check(signal)>=t-1.63F);
                    var teacher=recover(f,check(signal)+1,check(signal));
                    var point=new Matrix4f().rotateY((float)Math.PI).scale(f.actor.scale()/16)
                        .mul(teacher.weapon()).transformPosition(point(f.actor.weapon(),vertex(signal)));
                    assertEquals(0,foot.add(point.x,point.y,point.z).distanceTo(meet),.0001);
                    var at=LessonHands.target(meet,visitor,180,left,1);
                    var arm=LessonHands.solve(cut,at,false,false);
                    assertNotNull(arm);
                    var hold=LessonHands.hold(f,signal,check(signal)+1,false,false,at,0,0);
                    assertEquals(1,hold.pose().weight());
                    var shoulder=MastersArtAnimation.pivot(hold.pose(),-5,2,0,false);
                    var joint=hold.pose().sword();
                    // Independently apply 26.3 PlayerModel, the two layer
                    // turns, the authored hilt and the handheld display.
                    var blade=new Matrix4f().translation(shoulder.x(),shoulder.y(),shoulder.z())
                        .rotateZYX(joint.z(),joint.y(),joint.x()).rotateX(-90*RAD).rotateY(180*RAD)
                        .translate(1,2,-10).translate(0,-1.327F,1.439F).rotateX(hold.tilt()*RAD)
                        .transformPosition(new Vector3f(0,.98480775F,-.17364818F).mul(arm.edge()));
                    float unit=.9375F/16;
                    assertEquals(at.right(),-blade.x*unit,.0001);
                    assertEquals(at.up(),(1.501F*16-blade.y)*unit,.0001);
                    assertEquals(at.ahead(),-blade.z*unit,.0001);
                }
                break;
            }
        }
        assertEquals(16,schools.size());
        assertTrue(crossings.size()>=3,crossings.toString());
    }

    @Test void aGuardDoesNotTurnARealMissIntoAParry(){
        var form=lesson(4,Cut.HEW);
        var teacher=Vec3.ZERO;
        long signal=raise(12,form.launch-3);
        long outside=select(form,signal,form.contact,teacher,90,new Vec3(8,0,3),false,false,1);
        assertEquals(-1,vertex(outside));
        assertNull(place(form,teacher,90,outside));
        assertNull(LessonHands.solve(Cut.RIPOSTE,new LessonHands.Target(2,8,1),false,false));
        for(float x:new float[]{-.28F,0,.19F})for(float y:new float[]{-.45F,-.12F,.22F}){
            var hand=LessonHands.hand(x,y);
            var point=new Matrix4f().translation(.56F+hand.x(),-.52F+hand.y(),-.72F+hand.z())
                .rotateY(hand.yaw()*RAD).rotateX(hand.pitch()*RAD).rotateZ(hand.roll()*RAD)
                .translate(1.13F/16,.2F,1.13F/16).rotateY(-90*RAD).rotateZ(25*RAD)
                .scale(.68F).translate(-.5F,-.5F,-.5F);
            float along=4.5F/16+.414F/(.68F*(float)Math.sqrt(2));
            var at=point.transformPosition(new Vector3f(along,along,.5F));
            assertTrue(at.z<-.4F);
            assertEquals(x,at.x/-at.z,.0002);
            assertEquals(y,at.y/-at.z,.0002);
        }
    }
}
