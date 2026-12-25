package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.LanternBearerRules.*;
import static org.junit.jupiter.api.Assertions.*;

class BarrowTest {
    @Test void fourSongsGainAClosingNote() {
        var names=new HashSet<String>();
        int count=0;
        for(boolean roused:new boolean[]{false,true})for(int id=-1;id<=RITE+1;id++){
            var form=Barrow.of(id,roused);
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
        for(int move:new int[]{REAP,FLARE,BACKSWEEP,BREATH}){
            assertEquals(1+Barrow.of(move,false).beats().size(),Barrow.of(move,true).beats().size());
        }
    }

    @Test void jumpTheSpadeAndDuckTheCrook(){
        var reap=Barrow.of(REAP,false).beats();
        var spade=reap.getFirst().field();
        var crook=reap.getLast().field();
        assertTrue(spade.hits(0,3,0,true));
        assertFalse(spade.hits(0,3,1,false));
        assertTrue(crook.hits(0,3,0,false));
        assertFalse(crook.hits(0,3,0,true));
    }

    @Test void flareBurnsOutward(){
        var flare=Barrow.of(FLARE,true).beats();
        assertTrue(flare.getFirst().field().hits(1,0,0,false));
        assertFalse(flare.getFirst().field().hits(5,0,0,false));
        assertFalse(flare.get(1).field().hits(1,0,0,false));
        assertTrue(flare.get(1).field().hits(5,0,0,false));
        assertFalse(flare.get(1).field().hits(5,0,1,false));
        assertTrue(flare.getLast().field().hits(0,6,0,false));
        assertFalse(flare.getLast().field().hits(0,6,0,true));
    }
}
