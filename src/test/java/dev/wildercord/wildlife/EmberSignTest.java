package dev.wildercord.wildlife;

import org.junit.jupiter.api.Test;
import static dev.wildercord.wildlife.EmberSign.*;
import static org.junit.jupiter.api.Assertions.*;

class EmberSignTest {
    @Test void clocksMirrorBothSidesAndSettleWithoutCarryingMotionAcrossALoad() {
        long start = 4598475617L;
        for (int act : new int[]{GROOM, CALL, SCENT, WAIT, TOGETHER}) {
            long a = begin(start, act, 1), b = begin(start, act, -1);
            assertEquals(act, action(a));
            assertEquals(act, action(b));
            assertEquals(NONE, read(a, start - 1, .75F));
            assertEquals(NONE, read(a, start + 210, 0));
            for (int t = 0; t < 168; t++) {
                var x = read(a, start + t, .5F);
                var y = read(b, start + t, .5F);
                assertEquals(x.bank(), -y.bank(), .001);
                assertEquals(x.flick(), -y.flick(), .001);
                assertTrue(x.bow() >= 0 && x.bow() <= 1 && x.watch() >= 0 && x.watch() <= 1);
                assertEquals(x.rest(), y.rest(), .001);
            }
        }
    }

    @Test void interruptionFadesTheTuckAndTheTilt() {
        var a = read(begin(100, WAIT, 1), 116, 0);
        assertTrue(a.rest() > .9F && a.bank() > .7F);
        for (int t = 0; t < 9; t++) {
            var next = a.step(NONE);
            assertTrue(Math.abs(next.bank() - a.bank()) <= .181);
            assertTrue(Math.abs(next.rest() - a.rest()) <= .141);
            assertEquals((next.rest() + a.rest()) * .5F, a.between(next, .5F).rest(), .0001);
            a = next;
        }
        assertEquals(NONE, a);
    }
}
