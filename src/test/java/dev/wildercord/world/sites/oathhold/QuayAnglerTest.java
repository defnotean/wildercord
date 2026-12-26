package dev.wildercord.world.sites.oathhold;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class QuayAnglerTest {
    @Test void dock(){
        int count=0;
        for(var p:WillowBank.ALL){
            if(QuayAngler.at(p.lx(),p.ly(),p.lz())==null)continue;
            assertEquals(OathholdCitizenRules.Archetype.FISHMONGER_SAILOR,p.archetype());
            count++;
        }
        assertEquals(32,count);
    }

    @Test void trip(){
        long time=(1L<<34)+634;
        for(int i=0;i<4;i++)for(int j=0;j<3;j++){
            long code=QuayAngler.pack(time,i,j);
            assertEquals(time,QuayAngler.start(code));
            assertEquals(j,QuayAngler.fish(code));
            assertEquals(180+90*i,QuayAngler.yaw(code));
        }
        for(int i=0;i<8192;i++){
            assertTrue(QuayAngler.hours(2100,i));
            assertTrue(QuayAngler.hours(24121+2100,i));
            assertFalse(QuayAngler.hours(13940,i));
            assertTrue(QuayAngler.take(0,i)>0);
            assertEquals(0,QuayAngler.take(3,i));
        }
        assertTrue(QuayAngler.THROW<QuayAngler.WET && QuayAngler.WET<QuayAngler.BITE);
        assertTrue(QuayAngler.BITE<QuayAngler.LAND && QuayAngler.LAND<QuayAngler.CAST);
    }
}
