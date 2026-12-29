package dev.wildercord.client.oathhold;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InPassingTest {
    @Test void makeRoomForWrappedLeadsAndAccessibilitySpacing(){
        assertEquals(52,InPassing.room(0,1,0));
        assertEquals(82,InPassing.room(4,1,0));
        assertEquals(73,InPassing.room(3,.5,1));
        for(int i=1;i<=12;i++)for(double scale:new double[]{.25,.65,1})for(double gap:new double[]{0,.1,.5,1})
            assertTrue(InPassing.room(i,scale,gap)>=40+9*i*scale*(1+gap));
    }
}
