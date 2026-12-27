package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.WheelClock.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class WheelTest {
    @Test void twoPlacesAtEachStopForYears(){
        for(long start:new long[]{0,720,54000,3_600_000_000L,27_000_000_000L}){
            start-=start%BEAT;
            for(int i=0;i<12;i++){
                long t=start+i*BEAT;
                int seat=next(t);
                assertEquals(seat,next(t+ROUND));
                assertEquals(2.24,floorY(phase(t,seat)),.001);
                assertEquals(38.24,floorY(phase(t+ROUND/2,seat)),.001);
                assertEquals(18,x(phase(t+ROUND/4,seat)),.001);
                assertEquals(-18,x(phase(t+3*ROUND/4,seat)),.001);
            }
        }
    }
}
