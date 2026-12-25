package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.BellWardenRules.*;
import static org.junit.jupiter.api.Assertions.*;

class BelfryTest {
    @Test void fourSetPiecesChangeAfterTheBellSplits() {
        var names=new HashSet<String>();
        int count=0;
        for(boolean cracked:new boolean[]{false,true})for(int id=-1;id<=CRACK+1;id++){
            var form=Belfry.of(id,cracked);
            if(form==null)continue;
            assertTrue(names.add(form.clip()));
            int t=0;
            for(var beat:form.beats()){
                assertTrue(beat.warning()>=13);
                t+=beat.warning();
                assertEquals(beat.pose(),form.clip(t));
                assertEquals(1F,form.clipTime(t));
                assertNotNull(beat.omen());
                count++;
            }
        }
        assertEquals(8,names.size());assertEquals(22,count);
        for(int move:new int[]{SWING,LASH}){
            assertEquals(2,Belfry.of(move,false).beats().size());
            assertEquals(3,Belfry.of(move,true).beats().size());
        }
    }

    @Test void footworkThroughTheBreakAndItsReturn() {
        var blows=Belfry.of(HAMMER,false).beats();
        var keel=blows.getFirst().field();
        var breach=blows.get(1).field();
        var haul=blows.getLast().field();
        assertTrue(keel.hits(0,4,0,false));
        assertFalse(keel.hits(2,4,0,false));
        assertFalse(breach.hits(0,8,0,false));
        assertTrue(haul.hits(0,8,0,false));
        assertFalse(haul.hits(0,8,1,false));
        for(double side:new double[]{-3,3}) {
            assertTrue(breach.hits(side,8,0,false));
            assertFalse(haul.hits(side,8,0,false));
        }
    }

    @Test void theLastNoteAndCrosschainsPassOverCrouchingPlayers() {
        for(boolean split:new boolean[]{false,true}){
            var chorus=Belfry.of(PEAL,split).beats().getLast().field();
            assertTrue(chorus.hits(0,4,0,false));
            assertFalse(chorus.hits(0,4,0,true));
            var lash=Belfry.of(LASH,split).beats().getFirst().field();
            assertTrue(lash.hits(0,4,0,false));
            assertFalse(lash.hits(0,4,0,true));
        }
    }
}
