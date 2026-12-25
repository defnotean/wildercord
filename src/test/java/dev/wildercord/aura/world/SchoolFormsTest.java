package dev.wildercord.aura.world;

import dev.wildercord.combat.StrikeField;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static dev.wildercord.combat.StrikeField.draw;
import static org.junit.jupiter.api.Assertions.*;

class SchoolFormsTest {
    @Test
    void everyBeatIsWarnedReachableAndEscapable() {
        var ids=new HashSet<Integer>();
        var keys=new HashSet<String>();
        var readings=new HashSet<List<SchoolForms.Beat>>();
        var motions=EnumSet.noneOf(SchoolGesture.class);
        for (var t : MasterTechniques.all()) {
            ids.add(t.id());
            keys.add(t.key());
        }
        assertEquals(MastersRules.SCHOOLS*4,SchoolForms.all().size());
        for (var f : SchoolForms.all()) {
            var t=f.combo();
            assertTrue(ids.add(t.id()));
            assertTrue(keys.add(t.key()),t.key());
            assertSame(t,MasterTechniques.byId(t.id()));
            assertEquals((t.id()-SchoolForms.FIRST)/4,t.school());
            assertTrue(readings.add(f.beats()),t.key());
            assertEquals(f.beats().size(),t.strikes().size());
            int elapsed=0;
            double total=0;
            for (int i=0;i<f.beats().size();i++) {
                var b=f.beats().get(i);
                motions.add(b.motion());
                assertTrue(b.tell()>=(i==0?9:6));
                assertEquals(elapsed+=b.tell(),t.impact(i));
                total+=b.share();
                var motion=new BladeMotion(MastersRules.schoolId(f.school()),MasterAnimationRules.TECHNIQUE,
                    t.id(),t.lastImpact(),t.recovery(),0,t.impact(i));
                var path=motion.sweep(0,1,false);
                var origin=net.minecraft.world.phys.Vec3.ZERO;
                assertFalse(path.hits(origin,new net.minecraft.world.phys.AABB(-.3,0,4.5,.3,1.8,5.1)),t.key());
                var body=new net.minecraft.world.phys.AABB(-.3,0,1.75,.3,1.8,2.35);
                assertTrue(path.hits(origin,body),t.key()+" beat "+i+" never reached its intended target");
                if(b.plane()==SchoolForms.Plane.FLOOR)
                    assertFalse(path.hits(origin,body.move(0,1.1,0)),t.key()+" beat "+i+" cannot be jumped");
                if(b.plane()==SchoolForms.Plane.HIGH)
                    assertFalse(path.hits(origin,new net.minecraft.world.phys.AABB(-.3,0,1.75,.3,1.5,2.35)),t.key()+" beat "+i+" cannot be ducked");
            }
            assertTrue(total<=MasterTechniques.MAX_SHARE);
            assertTrue(t.recovery()>=7);
        }
        assertEquals(EnumSet.allOf(SchoolGesture.class),motions);
        assertNull(SchoolForms.byId(SchoolForms.FIRST-1));
        assertNull(SchoolForms.byId(SchoolForms.FIRST+64));
    }

    @Test
    void openerAndRotationRespectDisciplineRangeGuardAndLastTwoForms() {
        for (int n=0;n<MastersRules.SCHOOLS;n++) {
            int first=SchoolForms.FIRST+n*4;
            assertNull(SchoolForms.choose(n,42,100,0,0,0,1));
            assertNull(SchoolForms.choose(n,3,0,0,0,0,1));
            assertNull(SchoolForms.choose(n,Double.NaN,100,0,0,0,1));
            assertEquals(first,SchoolForms.choose(n,3,100,0,0,0,3).id());
            var seen=new HashSet<Integer>();
            for (int i=0;i<4;i++) {
                var next=SchoolForms.choose(n,3,100,1,first,first+1,i);
                assertEquals(n,next.school());
                seen.add(next.id());
            }
            assertEquals(Set.of(first+2,first+3),seen);
            for (int i=0;i<4;i++) {
                var next=SchoolForms.choose(n,3,100,2,first+(i+1)%4,first+(i+2)%4,i-2);
                assertEquals(first+i,next.id());
            }
        }
        assertNull(SchoolForms.choose(-1,2,100,0,0,0,1));
    }

    @Test
    void areasHonorCornersVerticalWindowsAndSafeCores() {
        var b=draw().ring(0,0,2,4);
        var donut=b.build();
        b.circle(0,0,1);
        assertFalse(donut.hits(0,0,0,false));
        assertTrue(donut.hits(0,2,0,false));
        assertTrue(donut.hits(3,0,0,true));
        assertFalse(donut.hits(3,0,2.6,false));
        assertFalse(donut.hits(3,0,Double.NaN,false));
        var cross=draw().floor().line(0,0,0,7,.91).high().line(0,0,5,5,.74).build();
        assertTrue(cross.hits(0,7,.4,true));
        assertFalse(cross.hits(0,7.01,0,false));
        assertFalse(cross.hits(0,5,.7,false));
        assertTrue(cross.hits(4,4,.7,true));
        assertFalse(cross.hits(4,4,0,true));
        assertFalse(cross.hits(.92,4,0,false));
        assertFalse(cross.hits(3,4.1,0,false));
        assertThrows(IllegalArgumentException.class,()->draw().build());
        assertThrows(IllegalArgumentException.class,()->draw().line(0,0,0,0,1));
        assertThrows(IllegalArgumentException.class,()->draw().spokes(0,0,14,0,1,6,.4));
        assertThrows(IllegalArgumentException.class,()->draw().ring(0,0,2,1));
    }
}
