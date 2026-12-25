package dev.wildercord.trials;

import dev.wildercord.aura.world.OathForm;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrialSteelTest {
    @Test void rehearsalsOnlySampleTheArmedFrames(){
        for(var arm:TrialStroke.values()){
            for(int i=0;i<=arm.tell;i++){
                assertFalse(arm.armed(i));
                assertTrue(arm.future(i)>arm.tell && arm.future(i)<arm.through);
                assertEquals(1,arm.weight(arm.future(i)));
                assertEquals(0,arm.travel(i,3));
                if(i>0)assertTrue(arm.future(i)>arm.future(i-1));
            }
            assertEquals(0,arm.weight(0));
            assertEquals(0,arm.weight(arm.duration));
            assertThrows(IllegalArgumentException.class,()->arm.sweep(arm.tell,0,Vec3.ZERO));
            assertThrows(IllegalArgumentException.class,()->arm.sweep(arm.through+1,0,Vec3.ZERO));
            assertEquals(3,arm.travel(arm.through,3),1.e-5);
            for(int i=1;i<=arm.duration;i++){
                assertTrue(arm.time(i)>arm.time(i-1));
                if(arm.armed(i))assertEquals(1,arm.weight(i));
                assertTrue(arm.travel(i,2)>=arm.travel(i-1,2));
            }
        }
    }

    private boolean cuts(TrialStroke arm,float yaw,float stride,double side,double distance,double y){
        Vec3 forward=OathForm.direction(yaw).forward();
        Vec3 start=new Vec3(28_000_000,131,-24_000_000);
        Vec3 feet=start.add(forward.scale(distance)).add(forward.z*side,y,-forward.x*side);
        var target=new AABB(feet.x-.3,feet.y,feet.z-.3,feet.x+.3,feet.y+1.8,feet.z+.3);
        for(int t=arm.tell+1;t<=arm.through;t++){
            Vec3 at=start.add(forward.scale(arm.travel(t-1,stride)));
            Vec3 by=forward.scale(arm.travel(t,stride)-arm.travel(t-1,stride));
            if(arm.sweep(t,yaw,by).hits(at,target))return true;
        }
        return false;
    }

    @Test void measuredMetalConnectsThroughTheAdvertisedRangeWithoutFillingAnArc(){
        for(var arm:TrialStroke.values())for(float yaw:new float[]{0,37,90,137,180,270}){
            for(double distance:new double[]{2.6,3,3.5,4.5,5.7,6.6}){
                float step=arm.reach(distance);
                String at=arm+" at "+distance+" heading "+yaw;
                assertTrue(cuts(arm,yaw,step,0,distance,0),at);
                assertFalse(cuts(arm,yaw,step,0,-distance,0),at);
                assertFalse(cuts(arm,yaw,step,0,distance,6),at);
                assertFalse(cuts(arm,yaw,step,5,distance,0),at);
            }
            assertFalse(cuts(arm,yaw,0,0,5.7,0),"blocked charge "+arm);
        }
        assertFalse(cuts(TrialStroke.HALBERD,0,0,0,1.79,0));
        assertTrue(cuts(TrialStroke.HALBERD,0,0,1.85,2.7,0));
        assertFalse(cuts(TrialStroke.HAMMER,0,0,1.85,2.7,0));
    }

    @Test void forgeFractureGivesASecondIndependentJumpWindow(){
        var gap=KharvokRules.FRACTURE_TELL_TICKS;
        assertTrue(gap>10);
        assertTrue(TrialStroke.HAMMER.duration>TrialStroke.HAMMER.through+gap);
        for(var zone:TrialStroke.CRACK.areas())
            assertEquals(dev.wildercord.combat.StrikeField.Height.FLOOR,zone.height());
        assertTrue(TrialStroke.CRACK.hits(3.1,2.32,0,false));
        assertFalse(TrialStroke.CRACK.hits(3.1,2.32,.82,false));
        assertFalse(TrialStroke.CRACK.hits(3.1,4,0,false));
    }
}
