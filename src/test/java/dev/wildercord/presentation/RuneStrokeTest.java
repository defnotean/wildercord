package dev.wildercord.presentation;

import dev.wildercord.spell.Runes;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class RuneStrokeTest {
    @Test void allBuiltinsHaveDistinctBoundedStrokes() {
        var seen = new HashSet<RuneStroke>();
        for (var rune : Runes.all()) {
            if (!rune.id().startsWith("wildercord:")) continue;
            RuneStroke stroke = RuneStroke.of(rune.id());
            assertNotNull(stroke, rune.id());
            assertTrue(seen.add(stroke), rune.id());
            for (var segment : stroke.lines()) {
                for (int i = 0; i <= 20; i++) {
                    var point = stroke.pose(segment.x(),segment.y(),i/20F);
                    assertTrue(Math.abs(point.x()) <= 1.5 && Math.abs(point.y()) <= 1.5 && Math.abs(point.depth()) <= 1.5, rune.id());
                }
            }
        }
        assertEquals(seen.size(), RuneStroke.count());
        assertNull(RuneStroke.of("addon:bolt"));
    }
}
