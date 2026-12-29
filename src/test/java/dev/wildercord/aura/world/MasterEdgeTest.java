package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.MasterHitReceipt.matchesBlade;
import static org.junit.jupiter.api.Assertions.*;

final class MasterEdgeTest {
    private record Source(int tick,int owner){}
    private record Target(int id){}

    @Test void matchingTickAndOwnerDoNotTurnAFieldOrSecondProjectileIntoSteel(){
        var player=new Target(17);
        var blade=new Source(9,4);
        var crescent=new Source(9,4);
        assertEquals(blade,crescent);
        assertTrue(matchesBlade(true,player,player,blade,blade));
        assertFalse(matchesBlade(true,player,player,blade,crescent));
        assertFalse(matchesBlade(false,player,player,blade,blade));
        assertFalse(matchesBlade(true,player,new Target(17),blade,blade));
        assertFalse(matchesBlade(true,null,null,blade,blade));
        assertFalse(matchesBlade(true,player,player,null,null));
    }

    @Test void ordinaryDamageMeasurementNeverGrantsBladeCreditEvenAfterANestedFailure(){
        assertThrows(IllegalStateException.class,()->MasterHitReceipt.measure(null,null,()->{
            assertFalse(MasterHitReceipt.parried(null,null));
            return MasterHitReceipt.measure(null,null,()->{
                assertFalse(MasterHitReceipt.parried(null,null));
                throw new IllegalStateException("interrupted attack");
            }).netHealthLost();
        }));
        assertFalse(MasterHitReceipt.parried(null,null));
        var result=MasterHitReceipt.measure(null,null,()->7f);
        assertEquals(7,result.netHealthLost());
        assertFalse(result.damaging());
    }
}
