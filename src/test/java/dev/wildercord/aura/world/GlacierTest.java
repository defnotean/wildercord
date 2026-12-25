package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.FrostWyrmlingRules.*;
import static org.junit.jupiter.api.Assertions.*;

class GlacierTest {
    @Test void additionalBlowsAfterTheShellBreaks() {
        var names=new HashSet<String>();
        int count=0;
        for(boolean fierce:new boolean[]{false,true})for(int id=-1;id<=SHELL+1;id++){
            var form=Glacier.of(id,fierce);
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
        assertEquals(7,names.size());assertEquals(20,count);
        for(int move:new int[]{BITE,TAIL,GALE})
            assertEquals(1+Glacier.of(move,false).beats().size(),Glacier.of(move,true).beats().size());
        assertNull(Glacier.of(LANCES,false));
    }

    @Test void snowflakeTurnsHalfASpokeThenLeavesARouteThroughTheMiddle() {
        var spires=Glacier.of(LANCES,true).beats();
        for(int i=0;i<12;i++){
            double a=i*Math.PI/6;
            double x=5*Math.sin(a),z=5*Math.cos(a);
            assertEquals(i%2==0,spires.getFirst().field().hits(x,z,0,false));
            assertEquals(i%2==1,spires.get(1).field().hits(x,z,0,false));
            assertFalse(spires.getLast().field().hits(x,z,0,false));
            for(double r:new double[]{.4,1.7})assertTrue(spires.getLast().field().hits(r*x,r*z,0,false));
        }
    }

    @Test void lashAndPlumeHaveOppositeFootwork() {
        var tail=Glacier.of(TAIL,false).beats();
        assertTrue(tail.getFirst().field().hits(0,-4,0,false));
        assertFalse(tail.getFirst().field().hits(0,-4,1,false));
        assertFalse(tail.getFirst().field().hits(0,4,0,false));
        assertTrue(tail.getLast().field().hits(0,4,0,false));
        assertFalse(tail.getLast().field().hits(0,4,0,true));
    }
}
