package dev.wildercord.aura.world;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class LessonSpaceTest {
    @Test void theActualChamberDecidesWhetherToStep(){
        int blocked=0,free=0;
        // Every participating height and weapon grade, at world-border precision.
        var foot=new Vec3(-29_101_001.5,182,29_122_310.5);
        for(int school=0;school<16;school++)for(var seat:SectCast.ROLL)for(int grade=0;grade<4;grade++){
            var actor=new Figure(Kind.TEACHER,school,grade,seat.ordinal());
            var cut=new RoadForm(actor,Cut.SWITCH,3,false,0);
            var guest=foot.add(0,0,1.1);
            var lane=new AABB(-.3,0,-.3,.3,1.8,.3).move(guest);
            boolean crowded=LessonSpace.crowded(cut,foot,0,lane);
            if(crowded){
                blocked++;
                var step=LessonSpace.stride(foot,guest);
                assertFalse(LessonSpace.crowded(cut,foot.add(step),0,lane));
            }else free++;
            assertFalse(LessonSpace.crowded(new RoadForm(actor,Cut.SCYTHE,3,false,0),foot,0,lane));
            assertFalse(LessonSpace.crowded(cut,foot,0,lane.move(0,0,1.11)));
        }
        System.out.println("LESSON ROOM "+blocked+" crowded shoulders, "+free+" already clear");
        assertTrue(blocked>900 && free>100);
    }

    @Test void aSingleStepHasAPlantAndNeverSlidesBehindThePartner(){
        for(int angle=0;angle<360;angle+=15){
            var pupil=new Vec3(15.98,12,-16.02);
            var direction=new Vec3(0,0,1).yRot((float)Math.toRadians(-angle));
            var student=pupil.add(direction.scale(.82)).add(0,.13,0);
            var travel=LessonSpace.stride(pupil,student);
            assertTrue(travel.dot(direction)<-.69);
            assertEquals(0,travel.y,0);
            assertTrue(travel.length()<=.711);
            Vec3 last=pupil;
            for(int tick=1;tick<=LessonSpace.BEATS;tick++){
                var here=pupil.add(travel.scale(LessonSpace.pace(tick)));
                assertTrue(here.distanceTo(student)>last.distanceTo(student));
                assertTrue(here.distanceTo(last)<.16);
                last=here;
            }
            assertEquals(pupil.add(travel),last);
            assertEquals(1,LessonSpace.pace(600));
        }
        assertEquals(Vec3.ZERO,LessonSpace.stride(Vec3.ZERO,Vec3.ZERO));
        assertEquals(Vec3.ZERO,LessonSpace.stride(Vec3.ZERO,new Vec3(2.7,0,0)));
    }
}
