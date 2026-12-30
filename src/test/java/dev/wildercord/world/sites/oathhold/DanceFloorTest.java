package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DanceFloorTest {
    private static final Vec3 POST=new Vec3(-47.5,170,628.5);
    private static AABB body(Vec3 p,double width){
        return new AABB(p.x-width*.5,p.y,p.z-width*.5,p.x+width*.5,p.y+1.8,p.z+width*.5);
    }
    private static Vec3 onBeat(int tick){
        var beat=DancersBow.REMI.step(tick);
        return POST.add(beat.x(),0,beat.z());
    }
    @Test void playBothReportedCrossingsForAnEntireDance(){
        for(var pet:new Vec3[]{new Vec3(-47.7011014,170,625.2766742),new Vec3(-45.9438667,170,625.9562747)}){
            var box=body(pet,.6);
            var current=onBeat(0);
            int avoided=0,regular=0;
            for(int tick=1;tick<=Mummer.CYCLE;tick++){
                var gap=onBeat(tick).subtract(current);
                var wanted=gap.scale(Math.min(1,.182/Math.max(.001,gap.horizontalDistance())));
                var step=DanceFloor.around(body(current,.6),box,wanted);
                if(step!=wanted)avoided++;
                assertTrue(step.horizontalDistance()<=.1820001);
                current=current.add(step);
                assertFalse(body(current,.6).intersects(box.inflate(.087)),pet+" beat "+tick);
                if(current.distanceToSqr(onBeat(tick))<.0001)regular++;
            }
            assertTrue(avoided>=4 && regular>510,"avoided "+avoided+" regular "+regular);
        }
    }
    @Test void somebodySitsMidStepAndSomeoneIsUpstairs(){
        var first=body(Vec3.ZERO,.6);
        var guest=first.move(.53,0,0);
        var approaching=new Vec3(.125,0,0);
        assertTrue(DanceFloor.around(first,guest,approaching).x<0);
        var leaving=approaching.scale(-1);
        assertSame(leaving,DanceFloor.around(first,guest,leaving));
        assertSame(approaching,DanceFloor.around(first,guest.move(0,2.1,0),approaching));
        assertSame(approaching,DanceFloor.around(first,guest.move(.71,0,0),approaching));
    }
}
