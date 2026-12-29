package dev.wildercord.folk;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.KeeperGreeting.*;
import static org.junit.jupiter.api.Assertions.*;

class KeeperGreetingTest {
    private final UUID owner=new UUID(473,90),other=new UUID(473,91);

    @Test void waitsForRealDepartureAndAVisibleReturn(){
        var visit=new KeeperGreeting();
        assertFalse(visit.approach(owner,100,false,true));
        assertFalse(visit.approach(owner,105,true,false));
        assertFalse(visit.approach(owner,201,false,false));
        assertFalse(visit.approach(owner,600,false,true),"short absence behind a door");
        assertFalse(visit.approach(owner,615,true,false));
        assertFalse(visit.approach(owner,810,false,false),"still behind door");
        assertTrue(visit.approach(owner,820,false,true));
        assertFalse(visit.approach(owner,840,false,true),"a standing keeper isn't arriving twice");
    }
    @Test void noOldDepartureFromOwnerSwitchOrRepeatedRelease(){
        var visit=new KeeperGreeting();
        for(int lap=0;lap<24;lap++){
            long t=lap*400;
            assertFalse(visit.approach(owner,t,true,false));
            assertFalse(visit.approach(other,t+205,false,true));
            assertFalse(visit.approach(other,t+210,true,false));
            assertFalse(visit.approach(LifeHistory.NONE,t+370,false,true));
            assertFalse(visit.approach(owner,t+380,false,true));
        }
    }
    @Test void memoryAndCautionAlterWelcome(){
        var friend=new LifeHistory.Tie(owner,8,14,0,3,0,0,8,0,70);
        assertEquals(1,manner(friend,85,81));
        assertEquals(2,manner(friend,22,21));
        assertEquals(3,manner(friend,65,35));
        assertEquals(0,manner(new LifeHistory.Tie(owner,8,14,0,3,16,0,9,0,70),83,37));
        assertEquals(0,manner(new LifeHistory.Tie(owner,20,18,0,3,0,11,14,0,70),83,37));
        assertEquals(0,manner(new LifeHistory.Tie(owner,2,4,0,3,0,0,4,0,70),98,10));
    }
    @Test void clockIsFiniteAndMatchesLateObserversEvenInOldWorlds(){
        long now=5_100_005_082L;
        assertEquals(0,pulse(0,now,.25F));
        for(int style=1;style<=3;style++){
            long stamp=signal(now,style);
            assertEquals(0,pulse(stamp,now-1,.95F));
            assertEquals(0,pulse(stamp,now,0));
            for(int i=0;i<40;i++){
                float f=pulse(stamp,now+i,.5F);
                assertTrue(f>=0 && f<=1);
                assertEquals(pulse(signal(19,style),19+i,.5F),f);
            }
            assertEquals(0,pulse(stamp,now+38,0));
        }
        long playful=signal(now,3);
        assertEquals(1,pulse(playful,now+10,0));
        assertEquals(0,pulse(playful,now+20,0));
        assertTrue(pulse(playful,now+29,0)>.7);
        assertEquals(1,pulse(signal(now,2),now+19,0));
        assertEquals(0,pulse(signal(now,1),now+26,0));
    }
}
