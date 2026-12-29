package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShortRoadTest {
    private static Vec3 walk(Vec3 remaining,boolean shy){
        for(int t=0;t<115;t++){
            var step=ShortRoad.stride(remaining,.153,shy);
            if(remaining.lengthSqr()<=6.25){
                assertEquals(Vec3.ZERO,step);
                return remaining;
            }
            assertEquals(0,step.y);
            assertTrue(step.length()>0 && step.length()<=.12);
            assertTrue(remaining.dot(step)>0);
            remaining=remaining.subtract(step);
        }
        throw new AssertionError("caller stopped outside speaking distance");
    }
    @Test void approachFromTheStreetAndFromAShortNavigationStop(){
        // From the reading-room road. Path navigation ended 3.307 blocks
        // away on the same line, outside the 2.5-block greeting.
        for(var d:new Vec3[]{new Vec3(-6,0,0),new Vec3(-3.30707,0,-.000005),new Vec3(2.6,.18,-3.7)}){
            var finalGap=walk(d,false);
            var reserved=walk(d,true);
            assertTrue(finalGap.length()>2.3 && reserved.length()>2.3);
            assertTrue(ShortRoad.stride(d,.153,true).length()<ShortRoad.stride(d,.153,false).length());
        }
    }
    @Test void theLastStepCannotCrossFloorsOrWalkIntoTheGuest(){
        for(var gap:new Vec3[]{new Vec3(1.67,0,0),new Vec3(2.5,0,0),Vec3.ZERO,new Vec3(4,1,1),
                new Vec3(-4,-.5,0),new Vec3(7,0,0)})
            assertEquals(Vec3.ZERO,ShortRoad.stride(gap,.153,true));
    }
}
