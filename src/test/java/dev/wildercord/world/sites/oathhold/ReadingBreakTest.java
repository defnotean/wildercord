package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadingBreakTest {
    private final CivicCommute work=new CivicCommute(0,0,480,980,1350,1290,350);
    private CityHours.Rhythm rhythm(int id){
        return new CityHours.Rhythm(id,0,0,work,6120,10500,1340,16400,148,false,false,false,false);
    }
    @Test void aGapCanFitAVisitOnlyWithEnoughTimeToComeHome(){
        int room=ReadingBreak.room(rhythm(0),12630,28,31,3,0,null);
        assertTrue(room>850);
        assertEquals(0,ReadingBreak.duration(room,room/2,82,76));
        int length=ReadingBreak.duration(room,167,82,76);
        assertTrue(length>330 && length+334+64<=room);
        // Supper starts at 15728. Keep 350 ticks for getting ready and
        // require a full 32-tick observation before promising the chair.
        assertEquals(412,ReadingBreak.room(rhythm(0),14898,28,31,3,0,null));
        assertEquals(0,ReadingBreak.room(rhythm(0),14899,28,31,3,0,null));
        assertEquals(0,ReadingBreak.room(rhythm(0),12630,28,31,3,8,null));
        assertEquals(0,ReadingBreak.room(rhythm(0),12630,72,31,3,0,null));
        assertEquals(0,ReadingBreak.room(rhythm(0),12630,28,81,3,0,null));
        assertEquals(0,ReadingBreak.room(rhythm(0),12630+24000,28,31,3,0,null));
    }
    @Test void finishingShoppingIsDifferentFromAbandoningIt(){
        var h=rhythm(0);
        assertEquals(SHOP,h.plan(3600,false,false,28,31,1));
        assertEquals(0,ReadingBreak.room(h,3600,28,31,1,0,null));
        assertTrue(ReadingBreak.room(h,3600,28,31,1,0,SHOP)>0);
        assertEquals(0,ReadingBreak.room(h,5820,28,31,1,0,SHOP));
        assertEquals(0,ReadingBreak.room(h,6100,28,31,1,0,null));
        assertEquals(0,ReadingBreak.room(h,6100,28,31,3,2,null));
        assertTrue(ReadingBreak.room(h,6100,28,31,3,0,null)>0);
    }
    @Test void neighboursKeepDifferentPacesAndTimeOff(){
        var place=CivicRoads.find(-35,1,631,OathholdCitizenRules.Archetype.STREET_SWEEPER);
        assertNotNull(place);
        var waits=new java.util.HashSet<Integer>();
        int opportunities=0;
        for(int i=0;i<64;i++){
            var c=CityHours.make(place,new UUID(491,i),49,60,51,false,false);
            long when=(long)c.weekDay()*24000+c.dawn()+13120;
            waits.add(ReadingBreak.after(c.salt(when),49));
            int amount=ReadingBreak.room(c,when,26,35,3,0,null);
            if(amount>0){
                opportunities++;
                assertTrue(c.free(when));
                assertTrue(c.phase(when)+amount<c.wakeful()-672);
            }
        }
        assertTrue(waits.size()>40);
        assertTrue(opportunities>18);
    }
}
