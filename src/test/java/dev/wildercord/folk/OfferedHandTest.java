package dev.wildercord.folk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OfferedHandTest {
    @Test void waryAndOutgoingDogsCanChooseDifferently(){
        assertTrue(OfferedHand.forward(67,70,33,0,0,true));
        assertFalse(OfferedHand.forward(12,24,92,0,0,true));
        assertFalse(OfferedHand.forward(46,52,50,0,0,true));
        assertTrue(OfferedHand.forward(46,52,50,5,0,true));
        assertFalse(OfferedHand.forward(67,70,33,42,25,true));
        assertFalse(OfferedHand.forward(67,70,33,-8,0,true));
    }
    @Test void settleByTheShortTurnEvenIfTheHandIsBehind(){
        for(float target:new float[]{-179,-87,10,45,178}){
            float yaw=182;
            for(int t=0;t<42;t++){
                var next=OfferedHand.settle(yaw,target);
                assertTrue(Math.abs(next-yaw)<=10.001);
                yaw=next;
            }
            assertEquals(0,net.minecraft.util.Mth.wrapDegrees(target-yaw),.02);
        }
    }
    @Test void easeToAStopWithRoomForTheMuzzle(){
        for(double size:new double[]{.21,.38,.56}){
            assertEquals(0.,OfferedHand.pace(size-.2,size));
            assertEquals(0.,OfferedHand.pace(size+.034,size));
            assertTrue(OfferedHand.pace(size+.24,size)<OfferedHand.pace(size+.5,size));
            assertEquals(.73,OfferedHand.pace(size+1,size));
        }
    }
    @Test void evenTheLastShortStepsFitInTheBow(){
        // Approximate the speed controller over level, dry ground. Do
        // not allow a stride that only reaches the palm after release.
        for(double speed:new double[]{.27,.3,.34})for(double distance:new double[]{.09,.18,.47,1.13,1.8}){
            double gap=distance,carry=0;
            for(int n=0;n<46;n++){
                double stride=speed*OfferedHand.pace(.75+gap,.75);
                double delta=carry+stride*stride*.98;
                gap-=delta;
                carry=delta*.546;
                if(carry<.003)carry=0;
            }
            assertTrue(Math.abs(gap)<.05,()->"initial gap "+distance+" speed "+speed);
        }
    }
    @Test void anOpenInvitationIsRequiredEvenForAnOldFriend(){
        for(int trust=-100;trust<=100;trust++)
            assertFalse(OfferedHand.forward(100,100,0,trust,0,false));
    }
}
