package dev.wildercord.world.sites.oathhold;

import java.util.HashMap;
import java.util.HashSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;

class LaneTripTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyCounterHasARealWorkerAndAVisitor(){
        var pairs=new HashMap<Lane,Integer>();
        var visits=new HashMap<Lane,LaneTrip>();
        var duties=new HashSet<OathholdCitizenRules.Archetype>();
        int count=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            var trip=at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(trip==null)continue;
            count++;
            duties.add(p.archetype());
            for(var l:trip.shops()){
                pairs.merge(l,trip.keeper()?1:2,Integer::sum);
                var first=visits.put(l,trip);
                if(first==null)continue;
                var seller=trip.keeper()?trip:first;
                var guest=trip.keeper()?first:trip;
                var a=seller.standingAt(new net.minecraft.core.BlockPos(seller.x(),2,seller.z()),l);
                var b=guest.standingAt(new net.minecraft.core.BlockPos(guest.x(),2,guest.z()),l);
                assertEquals(2*l.side(),b.getZ()-a.getZ());
                assertEquals(l.x(2),a.getX());
                assertEquals(l.x(2),b.getX());
                assertEquals(17*l.side(),guest.z()-seller.z());
                var sides=new HashSet<Boolean>();
                var seen=new HashSet<Integer>();
                for(int visit=0;visit<12;visit++){
                    long now=visit*CYCLE+740;
                    assertEquals(first.phase(now),trip.phase(now));
                    assertEquals(first.lane(now),trip.lane(now));
                    assertEquals(first.story(now),trip.story(now));
                    assertNotEquals(first.settles(now),trip.settles(now));
                    if(trip.lane(now).equals(l)){
                        sides.add(trip.settles(now));
                        seen.add(trip.story(now));
                    }
                }
                assertEquals(2,sides.size());
                assertEquals(3,seen.size());
            }
        }
        assertEquals(2996,count);
        assertEquals(12,duties.size());
        assertEquals(2418,pairs.size());
        for(var pair:pairs.entrySet())assertEquals(3,pair.getValue(),pair.getKey().toString());
        assertTrue(open(23999) && open(0) && open(27400));
        assertFalse(open(14500) || open(21200));
    }

    @Test void aLateArrivalHearsTheCorrectSpeaker(){
        var lines=new HashSet<String>();
        long tick=4_099_708_112L;
        for(var use:Lane.Use.values())for(int i=0;i<3;i++){
            long a=cue(tick,Act.CHAT,use,i,true);
            long b=cue(tick,Act.CHAT,use,i,false);
            assertEquals(tick,begin(a));
            assertEquals(use,craft(a));
            assertEquals(i,storyId(a));
            for(int j=0;j<TURNS;j++){
                int t=j*CHANGE+23;
                assertNotEquals(speaking(a,t),speaking(b,t));
                var phrase=WindowTalk.words(speaking(a,t)?a:b,t);
                assertFalse(phrase.isBlank());
                assertTrue(phrase.length()<=51,phrase);
                lines.add(phrase);
                assertEquals("",WindowTalk.words(speaking(a,t)?b:a,t));
            }
            assertEquals("",WindowTalk.words(a,TURNS*CHANGE));
            assertEquals("",WindowTalk.words(b,-1));
        }
        assertTrue(lines.size()>=184);
    }
}
