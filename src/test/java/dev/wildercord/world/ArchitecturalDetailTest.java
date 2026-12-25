package dev.wildercord.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchitecturalDetailTest {
    @Test void localCoursesMeetAcrossChunksAndStayDistinct() {
        var seen = new HashSet<String>();
        for (var motif : ArchitecturalDetail.Motif.values()) {
            var cells = new StringBuilder();
            for (int y = 0; y < 6; y++) for (int x = -4; x < 4; x++) for (int z = -4; z < 4; z++) {
                int a = motif.relief(x,y,z);
                assertEquals(a, motif.relief(x+16,y+6,z-16));
                assertTrue(0 <= a && a <= 2);
                cells.append(a);
            }
            for (var layer : new String[]{"0","1","2"}) assertTrue(cells.indexOf(layer)>=0,motif.name());
            assertTrue(seen.add(cells.toString()),motif.name());
        }
    }
}
