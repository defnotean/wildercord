package dev.wildercord.client.oathhold;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KitePoseTest {
    @Test void bothHandsUseOneBridle(){
        for(int i=0;i<=320;i++)for(boolean sun:new boolean[]{true,false}){
            var a=KitePose.at(i,sun,-1);
            var b=KitePose.at(i,sun,1);
            assertEquals(-a.x(),b.x(),.0001);
            assertEquals(a.y(),b.y(),.0001);
            assertEquals(a.z(),b.z(),.0001);
            assertTrue(b.x()>.17 && b.y()<2.01 && b.z()<0);
            if(i>5)assertTrue(b.y()>1.78);
        }
    }
    @Test void differentWeightOnCrossing(){
        var a=KitePose.at(9,true,1);
        var b=KitePose.at(9,false,1);
        assertTrue(a.y()>b.y() && b.leg()>a.leg());
        assertTrue(KitePose.at(1,true,1).y()<a.y());
    }
}
