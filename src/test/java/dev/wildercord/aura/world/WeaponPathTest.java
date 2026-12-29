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

    @Test void gripAndTipDisagreeOnArrivalEvenInsideOneSubstep(){
        // Hand and guard on the same export. The first quad reaches the
        // visitor later. Reversing the file must not change the witness.
        float[] points={0,-.05F,0, 0,.05F,0, 0,.05F,1, 0,-.05F,1,
            .625F,-.05F,0, .625F,.05F,0, .625F,.05F,1, .625F,-.05F,1};
        var p=new Vec3(28_500_000,82,-29_940_000);
        var box=new AABB(.875,.9,.2,.938,1.1,.8).move(p);
        var poses=List.of(new Matrix4f().translation(0,1,0),new Matrix4f().translation(1,1,0));
        BladeSweep.Touch first=null;
        for(int[] order:List.of(new int[]{0,3,6,9,12,15,18,21},new int[]{12,15,18,21,0,3,6,9})){
            var arm=new BladeSweep(points,order,poses,4);
            var hit=arm.touch(p,box,box);
            assertNotNull(hit);
            assertEquals(.25,hit.t(),1e-7);
            assertEquals(p.x+.875,hit.point().x,1.e-7);
            assertEquals(p.x+.25,hit.socket().x,1.e-7);
            if(first!=null)assertEquals(first,hit);
            first=hit;
            // The same instant against a rising step. An end-of-frame
            // ray from the breastplate would come from the wrong side.
            var chest=WeaponPath.chest(p,p.add(.8,1,-.5),2,hit);
            assertEquals(0,p.add(.2,1.45,-.125).distanceTo(chest),1.e-7);
        }
    }

    @Test void everyCompactPassCatchesAnOpponentCrossingTheHiltBetweenObservations(){
        var foot=new Vec3(-28_000_101,74,29_001_000);
        int samples=0,between=0;
        for(var house:OathForm.House.values())for(int action:new int[]{OathForm.CHECK,OathForm.GIVE_GROUND}){
            var rig=OathSteel.forHouse(house);
            var form=new OathForm(house,action);
            int tell=form.warning(0,false);
            for(float yaw:new float[]{0,83.7F,-153.25F})for(int age=tell+1;age<=form.through(tell);age++){
                var step=OathForm.direction(yaw).forward().scale(form.distance(age,tell)-form.distance(age-1,tell));
                var sweep=rig.sweep(form,tell,0,age,yaw,step);
                var hand=rig.joint(form,0,yaw,form.time(age-.5F,tell));
                var crossing=foot.add(hand.m30(),hand.m31(),hand.m32()).add(step.scale(.5));
                var run=new Vec3(3.25,.84,0);
                var old=AABB.ofSize(crossing.subtract(run.scale(.5)),.6,1.8,.6);
                var now=old.move(run);
                var hit=sweep.touch(foot,old,now);
                String where=form+" age "+age+" yaw "+yaw;
                assertNotNull(hit,where);
                assertTrue(hit.t()>=0 && hit.t()<=1,where);
                assertTrue(old.move(run.scale(hit.t())).inflate(.00001).contains(hit.point()),where);
                assertTrue(sweep.bounds(foot).inflate(.00001).contains(hit.point()),where);
                if(!sweep.hits(foot,old) && !sweep.hits(foot,now)){
                    assertTrue(hit.t()>0 && hit.t()<1,where);
                    between++;
                }
                samples++;
            }
        }
        assertEquals(144,samples);
        assertTrue(between>40,"between poses "+between);
    }

    @Test void aRoadFighterCarriesTheHandOverTheStepWithoutChangingLevelReach(){
        var foot=new Vec3(4_512_717.5,96,-5_143_911.5);
        for(int school=0;school<16;school++){
            var figure=new RoadForm.Figure(RoadForm.Kind.TEACHER,school);
            var form=new RoadForm(figure,RoadForm.Cut.RIPOSTE,3,false,9);
            for(int t=form.launch+1;t<=form.finish;t++){
                var flat=new Vec3(.75,0,-.31);
                var old=form.sweep(t,46,flat.x,flat.z).bounds(foot.add(flat));
                var now=form.stride(t,46,flat).bounds(foot);
                assertEquals(0,old.getCenter().distanceTo(now.getCenter()),.00001);
                assertEquals(old.getYsize(),now.getYsize(),.00001);
                var climbing=form.stride(t,46,flat.add(0,.92,0)).bounds(foot);
                assertTrue(climbing.minY>=now.minY-.00001 && climbing.maxY<=now.maxY+.92001);
                var at=form.frame(t-.5F,false).weapon();
                var grip=new Matrix4f().rotationY(134*FighterRig.RAD)
                    .scale(figure.scale()/16).mul(at);
                var hand=foot.add(.375,.46,-.155).add(grip.m30(),grip.m31(),grip.m32());
                assertTrue(climbing.inflate(.0001).contains(hand));
            }
        }
    }
}
