package dev.wildercord.world.kilnwidow;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.kilnwidow.KilnWidowRules.*;
import static org.junit.jupiter.api.Assertions.*;

class KilnWidowRulesTest {
    @Test void cycleAndPhaseSwitch() {
        assertEquals(List.of(DRAFT,SLAG,SWEEP,PINCERS,SPALL,BOIL),java.util.stream.IntStream.range(0,6)
            .mapToObj(i->nextMove(i,false)).toList());
        assertEquals(List.of(SWEEP,BOIL,DRAFT,SPALL,SLAG,PINCERS),java.util.stream.IntStream.range(6,12)
            .mapToObj(i->nextMove(i,true)).toList());
        assertFalse(second(91,180));
        assertTrue(second(90,180));
        assertTrue(second(1,180));
        assertFalse(second(0,0));
        assertTrue(within(14,0,-14));
        assertFalse(within(14.1,0,0));
        assertFalse(within(0,6,0));
        assertNull(Firing.of(IDLE,false));
        assertEquals(0,damage(IDLE));
        assertEquals("idle",key(IDLE));
    }

    @Test void contactWindowsPowerAndEscapes() {
        var clips=new HashSet<String>();
        var poses=new HashSet<String>();
        var warnings=new HashSet<Omen>();
        int strikes=0;
        for(boolean hot:List.of(false,true))for(int i=1;i<=6;i++){
            var plan=Firing.of(i,hot);
            assertTrue(clips.add(plan.clip()));
            assertTrue(plan.recovery()>=24);
            assertTrue(plan.contact(0)>=30);
            assertTrue(damage(i)>=5 && damage(i)<=7);
            assertNotEquals("idle",key(i));
            int j=0;
            for(var note:plan.beats()){
                assertTrue(note.warning()>=16);
                int t=plan.contact(j++);
                assertEquals(note.pose(),plan.clip(t));
                assertEquals(1,plan.clipTime(t),.001F);
                assertEquals(1,plan.weight(t),.001F);
                assertTrue(note.pose().matches("m([1-9]|1[012])"));
                assertNotNull(note.omen());
                warnings.add(note.omen());
                poses.add(note.pose());
                assertFalse(note.field().hits(0,0,5,false));
                int safe=0,hazard=0;
                for(int u=-24;u<=24;u++)for(int v=-24;v<=24;v++) {
                    if(note.field().hits(u*.5,v*.5,0,false))hazard++; else safe++;
                }
                assertTrue(hazard>=6 && safe>=40,plan.clip()+" "+j);
                strikes++;
            }
        }
        assertEquals(34,strikes);
        assertEquals(12,poses.size());
        assertEquals(Set.of(Omen.FLUE,Omen.GLAZE,Omen.SHERD),warnings);
    }

    private static EncounterPattern.Beat first(int move) {
        return Firing.of(move,false).beats().getFirst();
    }

    @Test void reheatingMovesTheIntakeAndLeavesTheAshPitFree() {
        var intake=first(DRAFT).field();
        var hot=Firing.of(DRAFT,true).beats().getFirst().field();
        assertFalse(intake.hits(0,0,0,false));
        assertFalse(intake.hits(0,5,0,false));
        assertTrue(intake.hits(4,5,0,false));
        assertFalse(hot.hits(4,5,0,false));
        assertTrue(hot.hits(-4,5,0,false));
        assertFalse(hot.hits(-4,5,4,false));
    }

    @Test void theGlazeStaysWhereItFellAndHotAirPassesOverADuckedHead() {
        var slag=first(SLAG);
        assertEquals(EncounterPattern.Anchor.MARK,slag.anchor());
        assertTrue(slag.field().hits(SLAG_RADIUS,0,0,false));
        assertFalse(slag.field().hits(SLAG_RADIUS+.2,0,0,false));
        assertEquals(EncounterPattern.Anchor.MARK,Firing.of(SLAG,false).beats().getLast().anchor());
        var draft=first(SWEEP).field();
        assertFalse(draft.hits(-1.72,5,0,false));
        assertTrue(draft.hits(-4.5,5,0,false));
        assertFalse(draft.hits(-4.5,5,0,true));
        assertFalse(draft.hits(4.5,5,0,false));
        assertTrue(Firing.of(SWEEP,false).beats().getLast().field().hits(4.5,5,0,false));
    }
}
