package dev.wildercord.aura.world;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasterRiposteTest {
    private static final UUID A=new UUID(1,10), B=new UUID(1,11);
    private final MasterRiposte line=new MasterRiposte();
    private MasterRiposte.Stroke strike(long at){
        return line.weigh(A,at,0,true,1,30,5500,1);
    }

    @Test void anOpeningIsPersonalAndCannotBeBorrowedOrRepeated(){
        assertNull(strike(8));
        line.caught(A,10,0);
        assertNull(line.weigh(B,11,0,true,1,30,5500,1));
        assertNull(strike(10));
        assertNull(line.weigh(A,11,0,false,1,30,5500,1));
        assertNull(line.weigh(A,11,0,true,.91F,30,5500,1));
        assertNull(line.weigh(A,11,0,true,Float.NaN,30,5500,1));
        assertNull(line.weigh(A,11,0,true,1,0,5500,1));
        var turn=strike(12);
        assertEquals(1,turn.rank());
        assertEquals(363,turn.bonus(),.001);
        assertNull(strike(12));
        assertNull(strike(13));
        assertEquals(0,line.landedAt(A,12));
        line.landed(turn);
        assertEquals(1,line.landedAt(A,12));
        assertEquals(0,line.landedAt(A,13));
        assertNull(strike(14));
    }

    @Test void interruptionCoversTimeDamageNewCommitmentsAndDepartures(){
        line.caught(A,8,0);
        assertNull(strike(9+MasterRiposte.WINDOW));
        line.caught(A,82,0);
        assertNull(line.weigh(A,84,1,true,1,30,5500,1));
        assertNull(strike(85));
        line.caught(A,100,0);
        line.committed();
        assertNull(strike(101));
        line.caught(A,104,0);
        line.prune(Set.of(B));
        assertNull(strike(105));
        line.caught(A,108,0);
        line.interrupt(A);
        assertNull(strike(109));
    }

    @Test void onlyAdmittedReturnsBuildAChainAndItsPowerFades(){
        line.caught(A,1,0);
        assertEquals(1,strike(2).rank()); // denied by the native damage call
        for(int i=1;i<=6;i++){
            line.caught(A,70*i,0);
            var answer=strike(70*i+MasterRiposte.WINDOW);
            assertNotNull(answer);
            assertEquals(Math.min(i,3),answer.rank());
            assertTrue(answer.bonus()<=539.001);
            line.landed(answer);
        }
        line.caught(A,890,0);
        assertEquals(1,strike(897).rank());
    }

    @Test void neitherPartyHealthNorAnUnusuallyWeakWeaponCanMultiplyTheReward(){
        line.caught(A,1,0);
        var help=line.weigh(A,2,0,true,1,1000,8525,2);
        assertEquals(363,help.bonus(),.001);
        line.caught(A,70,0);
        assertEquals(26,line.weigh(A,71,0,true,1,2,5500,1).bonus(),.001);
    }
}
