package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.HollowMatronRules.*;
import static org.junit.jupiter.api.Assertions.*;

class WebDanceTest {
    @Test void eachPairGainsAFinisher() {
        var names=new HashSet<String>();
        int count=0;
        for(boolean roused:new boolean[]{false,true})for(int id=-1;id<=ROUSE+1;id++){
            var form=WebDance.of(id,roused);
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
        assertEquals(6,names.size());assertEquals(15,count);
        for(int move:new int[]{BITE,SCYTHE,BRISTLE}){
            assertEquals(2,WebDance.of(move,false).beats().size());
            assertEquals(3,WebDance.of(move,true).beats().size());
        }
    }
    @Test void jawsAndBarbsCloseTheFirstGap(){
        for(int move:new int[]{BITE,BRISTLE}) {
            var dance=WebDance.of(move,false).beats();
            assertFalse(dance.getFirst().field().hits(0,4,0,false));
            assertTrue(dance.getLast().field().hits(0,4,0,false));
            for(double x:new double[]{-1.53,1.53})
                assertTrue(dance.getFirst().field().hits(x,4,0,false));
        }
    }
    @Test void scytheChangesHeight(){
        var pair=WebDance.of(SCYTHE,false).beats();
        assertTrue(pair.getFirst().field().hits(0,3,0,false));
        assertFalse(pair.getFirst().field().hits(0,3,0,true));
        assertTrue(pair.getLast().field().hits(0,3,0,true));
        assertFalse(pair.getLast().field().hits(0,3,1,false));
    }
}
