package dev.wildercord.world.sites.oathhold;

import java.util.HashMap;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.CounterQueue.*;
import static org.junit.jupiter.api.Assertions.*;

class CounterQueueTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void aTurnCannotClaimAnAdjacentFloorOrSurviveAnInterruption(){
        var site=new BlockPos(71,45,167);
        var a=new CounterQueue();
        var b=new CounterQueue();
        a.arrive(site,456,22);
        b.arrive(site,457,18);
        assertTrue(a.earlier(b));
        assertFalse(b.earlier(a));
        assertTrue(a.live(site,458));
        assertFalse(a.live(site.above(),458));
        assertFalse(a.live(site.north(),458));
        assertFalse(a.live(site,455));
        assertFalse(a.live(site,470),"missing heartbeat");
        assertTrue(a.expired(772));
        b.arrive(site,456,18);
        assertTrue(b.earlier(a));
        a.grant(457);
        assertTrue(a.earlier(b),"a later visitor cannot take an active place");
        assertTrue(a.serving());
        assertFalse(a.expired(564));
        a.grant(564);
        assertTrue(a.expired(607),"rechecking the spot cannot extend the lease");
        a.clear();
        assertFalse(a.live(site,457));
        assertFalse(a.serving());
        assertFalse(a.waiting());
        a.arrive(site,459,22);
        assertTrue(b.earlier(a));
    }

    @Test void serviceMovesThePersonOnOnlyAfterTheyGetWhatTheyCameFor(){
        assertEquals(WASH,next(WASH,0,false));
        assertEquals(BREAKFAST,next(WASH,0,true));
        assertEquals(RECOVER,next(WASH,1,true));
        for(var meal:new CityHours.Task[]{BREAKFAST,DINNER,SUPPER}){
            int bit=portion(meal);
            assertEquals(RECOVER,next(meal,bit,true));
            assertEquals(RECOVER,next(meal,7,false));
            assertEquals(meal,next(meal,7^bit,true));
            assertEquals(meal,next(meal,0,false));
        }
        for(var task:new CityHours.Task[]{SHOP,SLEEP,MAKE,DUTY,TALK,VISIT,RELIEF})
            assertSame(task,next(task,7,true));
    }

    @Test void crowdedMorningAndLunchBudgetsLeaveTimeForTheNextVisitor(){
        var pumps=new HashMap<Integer,Integer>();
        var kitchens=new HashMap<Integer,Integer>();
        int protectedCount=0,covered=0;
        for(var h:CivicRoads.all()){
            var role=Archetype.ofId(h.role);
            var hours=CityHours.make(h,new UUID(311,h.post),52,33,59,false,role.essential);
            if(!hours.commute().personal()){protectedCount++;continue;}
            covered++;
            pumps.merge(h.wash.end(),1,Integer::sum);
            kitchens.merge(h.dinner.end(),1,Integer::sum);
        }
        for(var h:CivicRoads.all()){
            if(pumps.getOrDefault(h.wash.end(),0)>1)assertTrue(allowance(h.wash,false)>=82);
            if(kitchens.getOrDefault(h.dinner.end(),0)>1)assertTrue(allowance(h.dinner,true)>=126);
            assertTrue(allowance(h.wash,false)<=164);
            assertTrue(allowance(h.dinner,true)<=252);
        }
        int busiest=pumps.values().stream().mapToInt(n->n).max().orElseThrow();
        long five=pumps.values().stream().filter(n->n>=5).count();
        int kitchen=kitchens.values().stream().mapToInt(n->n).max().orElseThrow();
        System.out.println("QUEUE "+covered+" potential days "+protectedCount+" protected, "+five+
            " wash stops used by at least five, up to "+busiest+" at one, up to "+kitchen+" per kitchen");
        assertTrue(covered>11000 && protectedCount>1100 && five>5 && kitchen>1);
    }
}
