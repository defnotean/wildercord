package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlaybillTest {
    @Test void theOtherStageKeepsItsOwnTime(){
        var origin=new BlockPos(-12028,2,5077);
        for(boolean boat:new boolean[]{false,true}){
            long start=10400000L-(boat?0:211);
            var first=Playbill.dark(origin);
            assertEquals(-1,first.since(boat,start));
            assertTrue(first.expired(start));
            assertSame(first,first.turn(boat,start+200));
            assertSame(first,first.turn(boat,start+316));
            assertNotSame(first,first.turn(boat,start+315));
            var good=first.turn(boat,start+201);
            assertEquals(origin,good.origin());
            assertFalse(good.expired(start+202));
            assertSame(good,good.turn(boat,start+295));
            assertEquals(95,good.since(boat,start+296));
            assertEquals(-1,good.since(!boat,start+296));
            assertEquals(-1,good.since(boat,start+520));
            assertTrue(good.expired(start+520));
            assertNotSame(good,good.turn(boat,start+741));
        }
    }

    @Test void aHundredAndFifteenTicksToAnswer(){
        for(boolean boat:new boolean[]{false,true}){
            int ticks=0;
            for(int i=-250;i<270;i++){
                int f=Playbill.phase(boat,i);
                assertTrue(0<=f && f<Playbill.LOOP);
                if(Playbill.cue(f))ticks++;
            }
            assertEquals(115,ticks);
        }
    }

    @Test void differentNightsAndBothMoorings(){
        for(int time:new int[]{0,11799,22900,24000,35799})assertFalse(Playbill.night(time));
        for(int time:new int[]{11800,16000,22899,35800})assertTrue(Playbill.night(time));
        var east=Playbill.dark(BlockPos.ZERO).lift(true,880);
        assertSame(east,east.lift(true,901));
        assertEquals(-1,east.ascent(false,901));
        var both=east.lift(false,900);
        assertEquals(411,both.ascent(true,1291));
        assertEquals(391,both.ascent(false,1291));
        assertEquals(-1,both.ascent(true,1400));
        assertFalse(both.expired(1400));
        assertTrue(both.expired(1420));
        assertNotSame(both,both.lift(true,1400));
    }
}
