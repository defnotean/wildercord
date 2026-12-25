package dev.wildercord.wildlife;

import dev.wildercord.cast.MoveDeck;
import java.util.HashSet;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.wildlife.ShrineCatRules.Variant.*;

class ShrineKataTest {
    @Test void eachHouseGetsTwelveClipsAndEachPhaseHasItsOwnResponse(){
        var names=new HashSet<String>();
        for(var house:values()){
            var poses=new HashSet<String>();
            for(int k=1;k<=8;k++) {
                var plan=ShrineKata.of(house,k);
                assertNotNull(plan);
                assertTrue(names.add(plan.clip()));
                assertEquals(k>4?3:2,plan.beats().size());
                for(int i=0;i<plan.beats().size();i++){
                    var hit=plan.beats().get(i);
                    assertTrue(hit.warning()>=(i==0?18:14));
                    assertNotNull(hit.omen());
                    assertEquals(hit.pose(),plan.clip(plan.contact(i)));
                    assertEquals(1,plan.clipTime(plan.contact(i)),1e-6);
                    poses.add(hit.pose());
                }
            }
            assertEquals(12,poses.size());
            assertNull(ShrineKata.of(house,9));
        }
        assertEquals(32,names.size());
    }
    @Test void actionsAreReachableAndNeverRepeatedEvenWhenThePhaseChanges(){
        var rng=new Random(9371);
        for(var house:values()) {
            var history=new MoveDeck(3);
            var seen=new HashSet<Integer>();
            for(int i=0;i<300;i++) {
                double d=rng.nextDouble()*9;
                int k=ShrineKata.choose(house,history,d,i%3==1,rng.nextDouble());
                assertTrue(k>=1 && k<=8);
                assertEquals(i%3==1,ShrineKata.late(k));
                int base=ShrineKata.base(k);
                assertNotEquals(history.last(),base);
                seen.add(k);history.played(base);
            }
            assertEquals(8,seen.size());
            assertEquals(0,ShrineKata.choose(house,history,27,false,0));
            assertEquals(0,ShrineKata.choose(house,history,Double.NaN,false,0));
        }
    }
    @Test void bellLessonAndSunWheelHaveRealGaps(){
        var notes=ShrineKata.of(FREYA,5);
        assertFalse(notes.beats().getFirst().field().hits(1,3,1,false));
        assertFalse(notes.beats().get(1).field().hits(1,3,0,true));
        assertFalse(notes.beats().getLast().field().hits(1,1,0,false));
        var rays=ShrineKata.of(ODIE,8);
        double x=5*Math.sin(Math.toRadians(11)),z=5*Math.cos(Math.toRadians(11));
        assertTrue(rays.beats().getFirst().field().hits(x,z,0,false));
        assertFalse(rays.beats().get(1).field().hits(x,z,0,false));
        assertTrue(rays.beats().getLast().field().hits(0,0,0,false));
    }
}
