package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.aura.world.WatchWeapon.Action.*;

class WatchPatrolTest {
    @Test void aVeteranCanHoldTheLineLongerButStillNeedsRelief(){
        assertTrue(WatchPatrol.fallback(false,50,12,40,20,0));
        assertFalse(WatchPatrol.fallback(true,50,12,40,20,0));
        assertTrue(WatchPatrol.fallback(true,99,5,40,20,2));
        assertTrue(WatchPatrol.fallback(false,50,28,40,90,0));
        assertFalse(WatchPatrol.fallback(false,50,28,40,90,1));
        assertFalse(WatchPatrol.fallback(true,50,28,40,90,0));
        assertTrue(WatchPatrol.fallback(false,5,16,40,40,0));
        assertFalse(WatchPatrol.fallback(false,95,16,40,40,0));
    }
    @Test void trainingAndNeighboursChangeTheChoice(){
        for(boolean ready:new boolean[]{false,true}){
            assertEquals(DRIVE,WatchPatrol.choose(ready,3,.66,POST,true,true));
            assertEquals(DRIVE,WatchPatrol.choose(ready,2,1,NONE,false,true));
            assertEquals(POST,WatchPatrol.choose(ready,3,1.2,DRIVE,true,true));
            assertEquals(THRUST,WatchPatrol.choose(ready,3,1.2,POST,true,true));
            assertEquals(THRUST,WatchPatrol.choose(ready,1,1.5,THRUST,false,true));
            assertEquals(THRUST,WatchPatrol.choose(ready,1,2.2,THRUST,false,false));
        }
        assertEquals(THRUST,WatchPatrol.choose(false,2,1.5,THRUST,false,false));
        assertEquals(SWING,WatchPatrol.choose(true,2,1.5,THRUST,false,false));
        assertEquals(SWING,WatchPatrol.choose(false,1,1.5,DRIVE,false,false));
    }
    @Test void peopleWithTheSameRankMakeDifferentCalls(){
        var steady=WatchPatrol.Manner.of(87,51,13);
        var hurried=WatchPatrol.Manner.of(47,71,88);
        var protective=WatchPatrol.Manner.of(36,85,65);
        assertEquals(WatchPatrol.Manner.STEADY,steady);
        assertEquals(WatchPatrol.Manner.IMPATIENT,hurried);
        assertEquals(WatchPatrol.Manner.PROTECTIVE,protective);
        assertTrue(steady.cover(false,0));
        assertFalse(hurried.cover(false,0));
        assertTrue(hurried.pause<steady.pause);
        assertTrue(protective.priority(95,0,true,false)<protective.priority(7,0,false,false));
        assertTrue(hurried.priority(95,0,true,false)>hurried.priority(7,0,false,false));
        for(var manner:WatchPatrol.Manner.values()){
            assertTrue(manner.priority(6,0,false,false)<manner.priority(3,1,true,false));
            assertTrue(manner.cover(true,0));
            assertFalse(manner.cover(true,1));
            assertNotEquals(manner.settled(false),manner.settled(true));
        }
    }
    @Test void aLiveRouteEndsAtTheActualPostOrTimesOut(){
        var p=new net.minecraft.world.phys.Vec3(53,218,47);
        var route=new WatchPatrol.Return(p,new UUID(9,3),3367);
        assertTrue(route.plausible(3366,p.add(16,-2,7)));
        assertFalse(route.plausible(3367,p));
        assertFalse(route.plausible(3100,p.add(29,0,0)));
        assertFalse(route.plausible(3100,p.add(0,7,0)));
        assertFalse(route.arrived(p.add(0,1,0)));
        assertFalse(route.arrived(p.add(2.1,0,0)));
        assertTrue(route.arrived(p.add(.57,.11,.4)));
    }
    @Test void retreatCannotCutBetweenTheThreatAndItsVictim(){
        var at=net.minecraft.world.phys.Vec3.ZERO;
        var threat=at.add(0,0,1.2);
        assertTrue(WatchPatrol.clearRear(at,threat,at.add(-3,0,-4)));
        assertTrue(WatchPatrol.clearRear(at,threat,at.add(3,0,0)));
        assertFalse(WatchPatrol.clearRear(at,threat,at.add(0,0,6)));
        assertFalse(WatchPatrol.clearRear(at,threat,at.add(0,3,-6)));
        assertFalse(WatchPatrol.clearRear(at,threat,at.add(0,0,-.7)));
    }
    @Test void theSameOfficerReturnsAndCanEarnExperience(){
        int natural=0;
        for(int i=1;i<=512;i++){
            UUID id=new UUID(48,i);
            assertEquals(WatchPatrol.veteran(id,0),WatchPatrol.veteran(id,3));
            if(WatchPatrol.veteran(id,0))natural++;
            assertTrue(WatchPatrol.veteran(id,4));
        }
        assertTrue(natural>64 && natural<155);
    }
}
