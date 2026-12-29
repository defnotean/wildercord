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
