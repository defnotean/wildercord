package dev.wildercord.monster;

import dev.wildercord.combat.Omen;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static dev.wildercord.monster.SandmawRules.*;
import static org.junit.jupiter.api.Assertions.*;

class FaultSandsTest {
    @Test void solidGroundAndMovingPlates() {
        var keys=new HashSet<String>();
        var materials=new HashSet<Omen>();
        int strikes=0;
        for(boolean hot:List.of(false,true))for(int id:PICKS) {
            var form=FaultSands.of(id,hot);
            if(form==null)continue;
            assertTrue(keys.add(form.clip()));
            assertTrue(FaultSands.force(id)>=5);
            assertEquals(hot?3:2,form.beats().size());
            int k=0;
            for(var b:form.beats()){
                int t=form.contact(k++);
                assertTrue(b.warning()>=15);
                assertEquals(1,form.clipTime(t),1e-4);
                assertEquals(b.pose(),form.clip(t));
                assertNotNull(b.omen());
                materials.add(b.omen());
                assertFalse(b.field().hits(2,0,4,false));
                int danger=0;
                for(int x=-20;x<=20;x++)for(int z=-20;z<=20;z++)
                    if(b.field().hits(.5*x,.5*z,0,false))danger++;
                assertTrue(danger>16 && danger<1400,form.clip());
                strikes++;
            }
        }
        assertEquals(10,keys.size());
        assertEquals(25,strikes);
        assertEquals(Set.of(Omen.DUNE,Omen.MAW,Omen.OBSIDIAN),materials);
    }

    @Test void splitWaveLeavesTheQuietEyeAndCrownPassesHigh() {
        var crash=FaultSands.of(SLAM,false);
        assertTrue(crash.beats().getFirst().field().hits(1.29,6.5,0,false));
        assertFalse(crash.beats().getFirst().field().hits(1.31,6.5,0,false));
        var wake=crash.beats().getLast().field();
        assertFalse(wake.hits(0,5.6,0,false));
        assertTrue(wake.hits(0,3.4,0,false));
        assertFalse(wake.hits(0,3.4,.96,false));
        var hot=FaultSands.of(QUILLS,true).beats();
        assertTrue(hot.getFirst().field().hits(0,6,0,false));
        assertFalse(hot.get(1).field().hits(0,6,0,false));
        assertTrue(hot.getLast().field().hits(0,6,0,false));
        assertFalse(hot.getLast().field().hits(0,6,0,true));
    }
}
