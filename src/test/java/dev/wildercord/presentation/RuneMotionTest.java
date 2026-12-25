package dev.wildercord.presentation;

import dev.wildercord.spell.Runes;
import java.util.EnumSet;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RuneMotionTest {
    @Test void allBuiltinsHaveAUniqueMotionWithBoundedLanes() {
        var seen = new HashSet<RuneMotion>();
        var paths = EnumSet.noneOf(RuneMotion.Path.class);
        for (var rune : Runes.all()) {
            if (!rune.id().startsWith("wildercord:")) continue;
            var motion = RuneMotion.of(rune.id());
            assertNotNull(motion, rune.id());
            assertTrue(seen.add(motion), rune.id());
            paths.add(motion.flight());
            paths.add(motion.dispersal());
            for (var stage : RuneMotion.Stage.values()) {
                for (int i=0; i<motion.count(); i++) {
                    for (int frame=0; frame<=20; frame++) {
                        var p = motion.sample(stage,i,frame*.75F,frame/20F);
                        assertTrue(Math.abs(p.x())<=3 && Math.abs(p.y())<=3 && Math.abs(p.z())<=3, rune.id());
                        assertTrue(p.scale()>0 && p.scale()<=1 && Float.isFinite(p.rotation()), rune.id());
                        assertTrue(p.opacity()>=0 && p.opacity()<=1, rune.id());
                        if (frame==20 && stage==RuneMotion.Stage.IMPACT)
                            assertEquals(0F, p.opacity(), rune.id());
                    }
                }
            }
        }
        assertEquals(RuneMotion.size(),seen.size());
        assertEquals(EnumSet.allOf(RuneMotion.Path.class), paths);
        assertNull(RuneMotion.of("addon:fire"));
        assertNull(RuneMotion.of(null));
    }

    @Test void flightIsPeriodicIncludingReversedTurns() {
        for (var rune : Runes.all()) {
            var motion = RuneMotion.of(rune.id());
            if (motion==null) continue;
            for (int i=0; i<motion.count(); i++) {
                var a = motion.sample(RuneMotion.Stage.FLIGHT,i,3.375F,0F);
                var b = motion.sample(RuneMotion.Stage.FLIGHT,i,3.375F+Math.abs(motion.period()),1F);
                assertEquals(a.x(),b.x(),.00001F,rune.id());
                assertEquals(a.y(),b.y(),.00001F,rune.id());
                assertEquals(a.z(),b.z(),.00001F,rune.id());
                assertEquals(a.scale(),b.scale(),.00001F,rune.id());
                assertEquals(a.opacity(),b.opacity(),.00001F,rune.id());
                assertEquals(Math.sin(a.rotation()),Math.sin(b.rotation()),.00001,rune.id());
            }
        }
    }
}
