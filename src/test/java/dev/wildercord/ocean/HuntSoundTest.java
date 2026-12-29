package dev.wildercord.ocean;

import java.util.HashSet;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.ocean.AbyssalHunt.*;
import static dev.wildercord.ocean.HuntSound.*;
import static org.junit.jupiter.api.Assertions.*;

class HuntSoundTest {
    private static final Vec3 MOUTH = new Vec3(-7, 4, 10);
    private static final Vec3 MARK = MOUTH.add(0, 0, 7);

    @Test void fifteenDistinctBeatsHaveAnAudibleLeadAndNoSimultaneousRetrigger() {
        int beats = 0;
        var sounds = new HashSet<String>();
        for (var hunt : AbyssalHunt.values()) {
            assertTrue(sounds.add(forBeat(hunt,false).key));
            assertTrue(sounds.add(forBeat(hunt,true).key));
            int previous = -3;
            for (int i=0; i<hunt.count(); i++) {
                int draw = drawAt(hunt,i);
                assertEquals(previous + 3, draw);
                assertTrue(hunt.impact(i)-draw >= 10,hunt+" late warning");
                assertTrue(hunt.impact(i)<hunt.duration());
                assertTrue(hunt.clipTime(draw+1)<.2F,hunt+" drawing against a release");
                previous = hunt.impact(i);
                beats++;
            }
        }
        assertEquals(15,beats);
        for (var voice : new HuntSound[]{CALL,ROAR,BREATH,HURT,DEATH}) assertTrue(sounds.add(voice.key));
        assertEquals(HuntSound.values().length,sounds.size());
    }

    @Test void rememberedAndNewMarksStayAttachedToTheActualNetAndLantern() {
        var track = Track.aim(MOUTH, MARK);
        var step = MARK.add(-3, 1, 1);
        for (var hunt : new AbyssalHunt[]{LANTERN, NET}) {
            for (int i=0; i<hunt.count(); i++) {
                var field = hunt.field(track,step,i);
                var expected = i==1 ? step : MARK;
                assertEquals(expected,forBeat(hunt,false).source(field,MOUTH));
                assertEquals(expected,forBeat(hunt,true).source(field,MOUTH.add(0,2,0)));
            }
        }
    }

    @Test void theBiteCanHitRockWhileTheTailAndTheRayKeepTheirOwnHeight() {
        var track = Track.aim(MOUTH,MARK);
        var shortRush = MOUTH.add(0,0,2.21);
        assertEquals(shortRush,JAW_SNAP.source(BITE.field(track,MARK,0),shortRush));
        assertEquals(MOUTH,JET_BREAK.source(HYDRO_BEAM.field(track,MARK,1),shortRush));
        assertEquals(MOUTH,TAIL_COIL.source(WHIP.field(track,MARK,0),shortRush));
        assertTrue(TAIL_WHIP.source(WHIP.field(track,MARK,1),shortRush).distanceTo(MOUTH.add(0,2.62,0)) < 1e-8);
        assertEquals(MOUTH,BREACH_DIVE.source(BREACH.field(track,MARK,0),MOUTH));
        assertEquals(MARK.add(0,-.5,0),BREACH_SURGE.source(BREACH.field(track,MARK,0),shortRush));
        assertEquals(MARK,BREACH_SURGE.source(BREACH.field(track,MARK,1),shortRush));
    }

    @Test void verticalAndCoincidentTracksKeepAllSoundPositionsFinite() {
        for (int y : new int[]{-10,0,10}) {
            var t = Track.aim(MOUTH,MOUTH.add(0,y,0));
            for (var a : AbyssalHunt.values()) for (int i=0; i<a.count(); i++) {
                var field = a.field(t,t.mark(),i);
                for (boolean release : new boolean[]{true,false})
                    assertTrue(Double.isFinite(forBeat(a,release).source(field,MOUTH).lengthSqr()));
            }
        }
    }
}
