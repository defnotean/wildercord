package dev.wildercord.world.sites.trials;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class TrialMasonryTest {
    @Test void shellStaysOutsideCombatAndKeepsTheDoorOpen() {
        var shapes = new HashSet<Map<Integer,TrialMasonry.Material>>();
        for (var trial : TrialMasonry.values()) {
            var cells = new TreeMap<Integer,TrialMasonry.Material>();
            trial.draw((m,x,y,z) -> {
                assertTrue(0<=x && x<=40 && -6<=y && y<=25 && 0<=z && z<=40);
                assertTrue(Math.hypot(x-20,z-20)>=19.2);
                assertFalse(z<=4 && x>=18 && x<=22);
                cells.put((y+6)*41*41+z*41+x,m);
            });
            assertTrue(cells.size()>1500);
            assertTrue(cells.containsValue(TrialMasonry.Material.LIGHT));
            assertTrue(shapes.add(cells));
            var partitioned = new TreeMap<Integer,TrialMasonry.Material>();
            for (int i=8; i>=0; i--) {
                int chunk = i;
                trial.draw((m,x,y,z) -> {
                    if (z/16*3+x/16==chunk) partitioned.put((y+6)*41*41+z*41+x,m);
                });
            }
            assertEquals(cells,partitioned);
        }
    }
}
