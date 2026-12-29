package dev.wildercord.aura.world;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WeaponPathTest {
    private static BladeSweep arm(float dx,float y){
        // A piece of the face along z. There is no tip sphere.
        return new BladeSweep(new float[]{0,-.05F,0, 0,.05F,0, 0,.05F,1, 0,-.05F,1},new int[]{0,3,6,9},
            List.of(new Matrix4f().translation(0,y,0),new Matrix4f().translation(dx,y,0)),5);
    }
    private static AABB body(Vec3 foot,double x,double height){
        return new AABB(-.2+x,0,.3,.2+x,height,.7).move(foot);
    }
    @Test void crossingAndTravellingWithTheEdgeAreDifferentAtEitherOrigin(){
        for(var p:List.of(Vec3.ZERO,new Vec3(-29999872.91,148.23,29999873.42))){
            var a=body(p,-1,1.8);
            var b=body(p,1,1.8);
            var edge=arm(0,1);
            assertFalse(edge.hits(p,a));
            assertFalse(edge.hits(p,b));
            var w=edge.touch(p,a,b);
            assertNotNull(w);
            assertEquals(p.x,w.point().x,1e-5);
            assertEquals(p.z,w.socket().z,1e-5);
            assertTrue(w.t()>=.3999 && w.t()<=.6001);
            assertNotNull(arm(2,1).touch(p,b,b));
            // The destination box covers the old sword, but the
            // player kept the same one-block lead the whole tick.
            assertNull(arm(-1,1).touch(p,b,body(p,0,1.8)));
            assertNotNull(arm(-1,1).touch(p,body(p,0,1.8),a));
        }
    }
    @Test void tinyTargetsCanPassThroughTheMiddleOfASingleFacet(){
        float[] face={0,-1,-1,0,1,-1,0,.2f,1};
        for(double at:new double[]{.013,.12345,.37,.50001,.845,.998}){
            var blade=new BladeSweep(face,new int[]{0,3,6,6},List.of(
                    new Matrix4f(),new Matrix4f().translation(1,0,0)),4);
            var foot=new Vec3(25_000_000,74,-28_000_000);
            var box=AABB.ofSize(foot.add(at,.21,.22),.0001,.0002,.0001);
            assertTrue(blade.hits(foot,box));
            var t=blade.touch(foot,box,box);
            assertNotNull(t);
            assertEquals(at-.00005,t.t(),1e-7);
            assertEquals(foot.x+t.t(),t.point().x,1e-7);
            assertTrue(box.inflate(1e-7).contains(t.point()));
            var miss=box.move(0,.5,.63);
            assertFalse(blade.hits(foot,miss));
            assertNull(blade.touch(foot,miss,miss));
            assertNull(blade.touch(foot,box,box.move(1,0,0)));
        }
    }

    @Test void rotatingFacesMustShareTheSamePlaceAndTime(){
        // At x=.5, the top vertex is halfway along the straight chord
        // from +Y to +Z. A diagonal across the swept strip would fill
        // the wrong side of this motion.
        var turn=new BladeSweep(new float[]{0,0,0,0,1,0,0,1,.02f,0,0,.02f},
                new int[]{0,3,6,9},List.of(new Matrix4f(),
                new Matrix4f().translation(1,0,0).rotateX((float)Math.PI/2)),4);
        var contact=AABB.ofSize(new Vec3(.5,.23,.24),.002,.002,.002);
        var air=AABB.ofSize(new Vec3(.5,.1,.4),.002,.002,.002);
        assertTrue(turn.hits(Vec3.ZERO,contact));
        var p=turn.touch(Vec3.ZERO,contact,contact);
        assertNotNull(p);
        assertEquals(.5,p.t(),.00101);
        assertFalse(turn.hits(Vec3.ZERO,air));
        assertNull(turn.touch(Vec3.ZERO,air,air));
    }

    @Test void dodgingDownLowBeforeTheEdgeArrives(){
        Vec3 p=Vec3.ZERO;
        var edge=arm(0,1.66F);
        var a=body(p,-1.8,1.8);
        var b=body(p,.4,1.4);
        assertNull(edge.touch(p,a,b));
        assertNotNull(edge.touch(p,a,body(p,.4,1.8)));
        assertNull(edge.touch(p,a.move(0,2,0),b.move(0,2,0)));
    }
    @Test void multipleAttackersShareOnePreviousPoseAndNoTrailAcrossATeleport(){
        var step=new WeaponPath.Step();
        var a=body(Vec3.ZERO,-1,1.8);
        var b=body(Vec3.ZERO,.7,1.8);
        assertSame(a,step.see("court",7,a));
        assertSame(a,step.see("court",8,b));
        assertSame(a,step.see("court",8,b));
        assertSame(a,step.see("harbour",9,a));
        assertSame(b,step.see("harbour",11,b));
        var jump=a.move(0,0,10);
        assertSame(jump,step.see("harbour",12,jump));
        assertSame(jump,step.see("harbour",12,jump));
    }
}
