package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.CounterAsk.*;
import static dev.wildercord.world.sites.oathhold.LastHeel.*;
import static org.junit.jupiter.api.Assertions.*;

class CounterAskTest {
    private static LastHeel loaf(long tick){
        return new LastHeel(19,tick,tick+6170,tick+7700,1,true,NONE,"",NONE,LOOK);
    }
    @Test void neitherAQuestionNorAnInterruptedOrStaleResponseCanMakeAPromise(){
        long now=8852;
        var purchase=loaf(now-94);
        for(int age=0;age<END+8;age++)
            assertEquals(age==REPLY,canAnswer(age,now,purchase,purchase,null,1),"age "+age);
        assertFalse(canAnswer(REPLY,now,purchase,null,null,1));
        assertFalse(canAnswer(REPLY,now,purchase,purchase,null,0));
        assertFalse(canAnswer(REPLY,now,purchase,purchase,loaf(now-111),1));
        assertFalse(canAnswer(REPLY,now,purchase,loaf(now-94),null,1));
        assertFalse(canAnswer(REPLY,now,purchase,purchase.finish(OWN),null,1));
        assertFalse(canAnswer(REPLY,purchase.bought()-1,purchase,purchase,null,1));
        assertFalse(canAnswer(REPLY,purchase.evening(),purchase,purchase,null,1));
    }
    @Test void lastNightsMealDoesNotOccupyTheNextEvening(){
        var today=loaf(8460);
        var yesterday=loaf(8460-CityHours.DAY);
        for(int state:new int[]{SHARED,ALONE,MISSED}){
            assertTrue(canAnswer(REPLY,8705,today,today,yesterday.finish(state),1));
            assertFalse(canAnswer(REPLY,8705,today,today,today.finish(state),1));
        }
        assertFalse(canAnswer(REPLY,8705,today,today,yesterday,1));
    }
}
