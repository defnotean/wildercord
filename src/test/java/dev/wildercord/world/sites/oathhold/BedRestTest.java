package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BedRestTest {
    private static CityHours.Rhythm shift(int dawn){
        return new CityHours.Rhythm(72,dawn,1,CivicCommute.fixed(1050,1280),5650,10172,
            1300,16400,143,dawn==9500,false,false,false);
    }
    @Test void onlyTheFirstVerifiedNightBelongsToTheSleeper(){
        for(int dawn:new int[]{9,9500,23418}){
            var clock=shift(dawn);
            long wake=24000L+dawn,bed=wake-220;
            assertTrue(clock.sleeping(bed));
            assertFalse(clock.sleeping(wake));
            var onTime=new BedRest(bed,523);
            assertEquals(30,onTime.settle(50,clock,wake+8,751,false));
            assertEquals(0,onTime.awake(11,751));
            assertEquals(1,onTime.awake(11,909));
            var days=new BedRest(bed,523);
            assertEquals(30,days.settle(50,clock,wake+48008,48751,false));
            assertEquals(11,days.awake(11,48751));
            assertEquals(4,days.awake(4,48751));
        }
    }
    @Test void noExtraCreditFromARepeatedSaveFrozenSkyOrChangingTheDate(){
        var clock=shift(750);
        var night=new BedRest(21600,500);
        int fatigue=94;
        for(int t=501;t<=610;t++){
            fatigue=night.settle(fatigue,clock,21600,t,true);
            assertEquals(94-(t-500)/11,fatigue);
            assertEquals(fatigue,night.settle(fatigue,clock,21600,t,true));
        }
        assertEquals(84,night.settle(fatigue,clock,24760,615,false));
        assertEquals(84,new BedRest(21600,500).settle(84,clock,21400,1300,true));
        assertEquals(84,new BedRest(21600,500).settle(84,clock,23000,486,true));
        assertEquals(84,new BedRest(8400,500).settle(84,clock,9800,1900,false));
    }
    @Test void previousSavesAllowOnlyTheKnownPartOfTheGap(){
        assertNull(BedRest.saved(0,-1,1400));
        assertNull(BedRest.saved(18400,-1,0));
        assertNull(BedRest.saved(-1,-1,101));
        assertNull(BedRest.saved(18400,-1,Long.MAX_VALUE));
        var clock=shift(600);
        assertEquals(54,BedRest.saved(19800,-1,510).settle(54,clock,19935,645,true));
        assertEquals(44,BedRest.saved(19800,-1,510).settle(54,clock,20158,868,true));
        assertEquals(22,BedRest.saved(19800,510,510).settle(54,clock,20158,868,true));
        assertEquals(0,BedRest.saved(19800,510,510).settle(54,clock,24200,4910,true));
    }
}
