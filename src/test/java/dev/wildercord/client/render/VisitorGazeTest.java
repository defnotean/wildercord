package dev.wildercord.client.render;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class VisitorGazeTest {
    @Test void theHeadTracksTheGuestInTheAnimatedFrame(){
        float unit=.061F;
        for(float yaw:new float[]{0,90,180,270}){
            var socket=new Matrix4f().translate(.3F,22.5F,-.52F).rotateZ(.18F).rotateX(.21F);
            var world=socket.transformPosition(new Vector3f(16,14,-38)).mul(unit)
                .rotateY((float)Math.toRadians(180-yaw));
            var d=new Vec3(world.x,world.y,world.z);
            var a=new VisitorGaze(d,yaw,8,1,true,1).aim(socket,unit,0,0,3.23F);
            assertEquals(21.47,a.yaw(),.08);
            assertEquals(-13.98,a.pitch(),.1);
            assertTrue(a.eyes().x()>0 && a.eyes().y()>0);
            assertEquals("iris_track",a.eyes().joint());
        }
    }

    @Test void eyesGoFirstAndTheReaderReturnsToThePage(){
        var d=new Vec3(-2,1,3);
        var head=new Matrix4f().translate(0,18,0);
        var early=new VisitorGaze(d,0,2,0,true,1).aim(head,.05F,0,0,3.23F);
        var pause=new VisitorGaze(d,0,95,0,true,1).aim(head,.05F,0,0,3.23F);
        var full=new VisitorGaze(d,0,9,0,true,1).aim(head,.05F,0,0,3.23F);
        var back=new VisitorGaze(d,0,55,0,true,0).aim(head,.05F,2,4,3.23F);
        assertTrue(early.eyes().x()>full.eyes().x());
        assertTrue(full.yaw()>27 && early.yaw()<7 && pause.yaw()<7);
        assertEquals(2,back.yaw());
        assertEquals(4,back.pitch());
        assertEquals(0,Math.abs(back.eyes().x()));
    }

    @Test void noFlippingBehindASeatOrLookingStraightThroughTheBody(){
        for(double x:new double[]{-.01,0,.01}){
            var d=new Vec3(x,-1,-1);
            var a=new VisitorGaze(d,0,29,3,true,1).aim(new Matrix4f(),.05F,0,0,3.23F);
            assertEquals(0,a.yaw(),.08);
        }
        var b=new VisitorGaze(Vec3.ZERO,0,12,3,true,1).aim(new Matrix4f(),.05F,0,0,3.23F);
        assertTrue(Float.isFinite(b.pitch()));
        assertTrue(Math.abs(b.pitch())<=42);
    }
}
