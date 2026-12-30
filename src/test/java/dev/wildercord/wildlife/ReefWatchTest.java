package dev.wildercord.wildlife;

import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReefWatchTest {
    private static ReefWatch trained() { return ReefWatch.of(50, 60, 70, 60, 7, true, true, 80, 3); }

    @Test void currentOwnerMustHaveFinishedAPrivateRide() {
        var a = new UUID(1, 2);
        var b = new UUID(3, 4);
        assertFalse(ReefWatch.trained(a, a, a, 0));
        assertFalse(ReefWatch.trained(a, a, b, 3));
        assertFalse(ReefWatch.trained(a, b, a, 3));
        assertFalse(ReefWatch.trained(b, a, a, 3));
        assertTrue(ReefWatch.trained(a, a, a, 1));
    }

    @Test void separateTemperamentsAndPracticeChangeChoices() {
        var one = ReefWatch.of(50, 60, 70, 60, 1, false, false, 80, 3);
        var other = ReefWatch.of(20, 18, 17, 78, 1, false, false, 80, 2);
        assertNotEquals(one.side(), other.side());
        assertTrue(one.range() > other.range());
        assertTrue(one.alarm() > other.alarm());
        assertTrue(one.waitTicks() > other.waitTicks());
        assertTrue(one.pace() < other.pace());
        var later = trained();
        assertEquals(one.side(), later.side());
        assertTrue(later.range() > one.range() && later.range() <= 16);
        assertTrue(later.waitTicks() > one.waitTicks());
        assertTrue(later.pace() > one.pace());
        assertTrue(later.alarm() > one.alarm());
        assertTrue(ReefWatch.of(50, 60, 70, 60, 7, true, true, 12, 3).pace() < later.pace());
    }

    @Test void repeatedHarmChangesVoluntaryCallsUntilTrustRecovers() {
        assertTrue(ReefWatch.willing(-1, 0, false));
        assertTrue(ReefWatch.willing(-3, 11, false));
        assertFalse(ReefWatch.willing(-11, 22, false));
        assertTrue(ReefWatch.willing(0, 22, false));
        assertTrue(ReefWatch.willing(-11, 22, true));
    }

    @Test void alarmRequiresAHumanWithoutAirProtection() {
        var d = trained();
        assertFalse(d.alarm(300, 300, false));
        assertFalse(d.alarm(50, 50, false));
        assertFalse(d.alarm(0, 300, true));
        assertTrue(d.alarm(d.alarm(), 300, false));
        assertTrue(d.alarm(-8, 300, false));
        assertFalse(d.alarm(d.alarm() + 1, 300, false));
        assertFalse(ReefWatch.relieved(64, 68, true, false));
        assertFalse(ReefWatch.relieved(64, 68, false, true));
        assertFalse(ReefWatch.relieved(64, 64, true, true));
        assertTrue(ReefWatch.relieved(64, 68, true, true));
    }

    @Test void ownerSwimmingBackAloneDoesNotEarnARescue() {
        var start = new Vec3(0, 0, 6);
        assertFalse(ReefWatch.reached(start, start, start.add(1, 0, 0)));
        assertFalse(ReefWatch.reached(start, start.add(0, 0, -1), start.add(0, 0, -3)));
        assertFalse(ReefWatch.reached(start, new Vec3(0, .9, 1), Vec3.ZERO));
        assertTrue(ReefWatch.reached(start, new Vec3(0, .4, 1.9), Vec3.ZERO));
    }

    @Test void freeWaterBoardingKeepsTheDiversSpace() {
        int cases = 0, longest = 0;
        for (int seed = 0; seed < 2; seed++) for (boolean rushed : new boolean[]{true, false}) {
            var watch = ReefWatch.of(0, 100, 0, 0, 6, true, false, 0, seed);
            var view = new Vec3(0, 1, 0);
            for (int deg = 0; deg < 360; deg += 15) for (int pitch = -90; pitch <= 90; pitch += 15)
                for (double range : new double[]{3.6, 5.5, 12, watch.range()}) {
                    var start = Vec3.directionFromRotation(pitch, deg).scale(range);
                    var goal = watch.berth(start, Vec3.ZERO, view, watch.side());
                    assertTrue(goal.horizontalDistance() >= 1.76);
                    Vec3 at = start, momentum = Vec3.ZERO;
                    int i = 0;
                    for (; !ReefWatch.beside(at, Vec3.ZERO) && i < 157; i++) {
                        momentum = watch.stroke(at, goal, momentum, rushed);
                        assertTrue(momentum.length() < .34);
                        var next = at.add(momentum);
                        assertTrue(next.distanceToSqr(goal) < at.distanceToSqr(goal));
                        assertTrue(next.length() > 1.16, "collided " + start + " -> " + next);
                        at = next;
                    }
                    assertTrue(ReefWatch.reached(start, at, Vec3.ZERO), "missed " + start + " -> " + at);
                    if (rushed) assertTrue(i + ReefbackRules.BREATH_EVERY <= watch.alarm() + 1);
                    longest = Math.max(longest, i);
                    cases++;
                }
        }
        System.out.println("REEF " + cases + " clear-water approaches, longest " + longest + " ticks");
    }
}
