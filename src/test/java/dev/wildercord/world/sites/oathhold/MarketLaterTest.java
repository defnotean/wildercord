package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Temperament;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.TOWNSFOLK;
import static org.junit.jupiter.api.Assertions.*;

class MarketLaterTest {
    @Test void stillHasToFinishTheJobEvenWhenTheSunIsStoppedOrMoved(){
        long now=6281,sky=3140;
        var later=Later.after(now,sky,1210,44);
        assertNotNull(later);
        assertEquals(172,later.delay());
        assertEquals(0,later.chance(now+171,sky+220,DUTY));
        assertEquals(1038,later.chance(now+172,sky,DUTY));
        assertEquals(910,later.chance(now+172,sky+300,DUTY));
        assertEquals(910,later.chance(now+300,sky+172,DUTY));
        assertEquals(0,later.chance(now+172,sky-1,DUTY));
        assertEquals(0,later.remaining(now-1,sky,DUTY));
        assertEquals(MINIMUM,later.chance(now+694,sky,DUTY));
        assertEquals(0,later.chance(now+695,sky,DUTY));
        assertEquals(0,later.chance(now+222,sky+695,DUTY));
        for(var task:CityHours.Task.values())if(task!=DUTY){
            assertEquals(0,later.chance(now+210,sky+210,task));
            assertEquals(0,later.remaining(now+31,sky+31,task));
        }
        assertNull(Later.after(now,sky,MINIMUM+171,44));
        var times=new HashSet<Integer>();
        for(int salt=-700;salt<=700;salt++)times.add(Later.after(now,sky,1210,salt).delay());
        assertEquals(87,times.size());
    }
    @Test void aRealRoundTripCanLeaveRoomToSitElsewhereWithoutExtendingTheShift(){
        var h=CivicRoads.find(-41,1,615,TOWNSFOLK);
        var id=new UUID(388,119);
        var c=CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),false,false);
        int gap=room(c,3140,DUTY,false);
        var clock=Later.after(0,3140,gap,c.salt(3140));
        assertNotNull(clock);
        assertEquals(172,clock.delay());
        // The two fifteen and sixteen block walks use different seats.
        var back=clock.backAtWork(2*118+32,3408);
        assertNotNull(back);
        assertEquals(0,back.chance(300,3440,DUTY));
        int second=back.chance(352,3492,DUTY);
        assertTrue(second-2*125-64>480);
        assertEquals(gap,second+352);
        assertNull(clock.backAtWork(674,3814));
        assertNull(clock.backAtWork(819,3959));
        assertEquals(0,clock.chance(818,3958,DUTY));
    }
}
