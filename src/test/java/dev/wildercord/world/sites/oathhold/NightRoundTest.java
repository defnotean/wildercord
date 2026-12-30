package dev.wildercord.world.sites.oathhold;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CivicRoads.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.CITY_WATCHMAN;
import static org.junit.jupiter.api.Assertions.*;

class NightRoundTest {
    @Test void marigoldPatrolLivesInTownSpaceAndReturnsBeforeTea(){
        var h=find(-62,1,658,CITY_WATCHMAN);
        var round=NightRound.forPost(h);
        assertNotNull(round);
        assertEquals(h.post,round.path.step(0));
        assertEquals(new BlockPos(262,74,-187),at(new BlockPos(302,73,-820),round.path.end()));
        var timings=new HashSet<Integer>();
        for(int i=0;i<48;i++){
            UUID id=new UUID(652,i);
            var clock=CityHours.make(h,id,58,56,47,false,false);
            assertTrue(clock.night());
            for(int d=0;d<7;d++){
                long today=clock.dawn()+24000L*d;
                var trip=round.hours(clock,today);
                assertEquals(clock.free(today)?BEAT:LANTERN,round.duty(clock,today+trip.check(),BEAT));
                assertEquals(BEAT,round.duty(clock,today+trip.end(),BEAT));
                if(!clock.free(today)){
                    timings.add(trip.check());
                    assertEquals(WATCH,round.duty(clock,today+trip.out(),BEAT));
                    assertEquals(WATCH,round.duty(clock,today+trip.back(),BEAT));
                    int walk=CivicCommute.walk(round.path,0,clock.pace());
                    assertTrue(trip.back()-trip.check()>walk+130,trip.toString());
                    assertTrue(trip.end()-trip.back()>=walk);
                    for(int t=trip.out();t<trip.end();t+=11)
                        assertEquals(BEAT,clock.plan(today+t,false,false,32,40,0));
                }
            }
            assertEquals(BEAT,round.duty(CityHours.make(h,id,58,56,47,true,false),13000,BEAT));
        }
        assertTrue(timings.size()>100);
    }

    @Test void everyNewRoadIsFlatConnectedAndBelongsToJustOneCrossing(){
        var goals=new HashSet<Integer>();
        int watch=0,night=0;
        for(var home:all()){
            var round=NightRound.forPost(home);
            if(home.role.equals("watchman")){
                watch++;
                if(Math.floorMod(CityHours.mix(home.post),8)<3)night++;
            }
            if(round==null)continue;
            assertEquals("watchman",home.role);
            var path=round.path;
            assertEquals(home.post,path.step(0));
            assertTrue(goals.add(path.end()));
            var cells=new HashSet<Integer>();
            for(int i=0;i<=path.last();i++){
                assertTrue(cells.add(path.step(i)));
                assertEquals(y(home.post),y(path.step(i)));
                if(i>0)assertEquals(1,local(path.step(i-1)).distManhattan(local(path.step(i))));
            }
            assertFalse(path.stair(0));
        }
        assertEquals(776,watch);
        assertEquals(272,night);
        assertEquals(183,goals.size());
        assertEquals(goals.size(),NightRound.size());
    }

    @Test void ignoreMissingSheetsAndRejectCyclicOrMisassignedRoads()throws IOException{
        assertNull(NightRound.forPost(null));
        assertTrue(NightRound.parse(new BufferedReader(new StringReader("# empty\n"))).isEmpty());
        for(String row:new String[]{"-62 1 658 "+"EW".repeat(14),"-62 1 658 "+"E".repeat(60),
            "-62 1 658 "+"Q".repeat(21),"1 1 1 "+"E".repeat(24)}){
            assertThrows(IOException.class,()->NightRound.parse(new BufferedReader(new StringReader(row))));
        }
    }
}
