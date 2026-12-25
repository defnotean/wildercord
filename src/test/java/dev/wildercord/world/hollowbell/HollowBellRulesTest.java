package dev.wildercord.world.hollowbell;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.hollowbell.HollowBellRules.*;
import static org.junit.jupiter.api.Assertions.*;

class HollowBellRulesTest {
    @Test void cycleAndPhaseSwitch() {
        assertEquals(List.of(TOLL,CLAPPER,CHORD,CANON,VESPERS,SILENCE),java.util.stream.IntStream.range(0,6)
            .mapToObj(i->nextMove(i,false)).toList());
        assertEquals(List.of(CHORD,TOLL,CLAPPER,SILENCE,CANON,VESPERS),java.util.stream.IntStream.range(6,12)
            .mapToObj(i->nextMove(i,true)).toList());
        assertFalse(second(91,180));
        assertTrue(second(90,180));
        assertTrue(second(1,180));
        assertFalse(second(0,0));
        assertTrue(within(14,0,-14));
        assertFalse(within(14.1,0,0));
        assertFalse(within(0,6,0));
        assertNull(Peal.of(IDLE,false));
        assertEquals(0,damage(IDLE));
        assertEquals("idle",key(IDLE));
    }

    @Test void contactWindowsPowerAndEscapes() {
        var clips=new HashSet<String>();
        var poses=new HashSet<String>();
        var warnings=new HashSet<Omen>();
        int strikes=0;
        for(boolean hot:List.of(false,true))for(int i=1;i<=6;i++){
            var plan=Peal.of(i,hot);
            assertTrue(clips.add(plan.clip()));
            assertTrue(plan.recovery()>=24);
            assertTrue(plan.contact(0)>=32);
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
        assertEquals(Set.of(Omen.RESONANCE,Omen.CHIME),warnings);
    }

    private static EncounterPattern.Beat first(int move) {
        return Peal.of(move,false).beats().getFirst();
    }

    @Test void soundHasAnEyeAndCanChangeRegister() {
        var wave=first(TOLL).field();
        assertTrue(wave.hits(0,5,0,false));
        assertTrue(wave.hits(0,3,0,false));
        assertFalse(wave.hits(0,2,0,false));
        assertFalse(wave.hits(0,7,0,false));
        assertFalse(wave.hits(0,5,1,false));
        assertEquals(EncounterPattern.Anchor.MARK,first(CLAPPER).anchor());
        assertTrue(first(CLAPPER).field().hits(1,0,0,false));
        assertFalse(first(CLAPPER).field().hits(3,0,0,false));
        var overtone=Peal.of(CLAPPER,false).beats().getLast().field();
        assertTrue(overtone.hits(0,4,0,false));
        assertFalse(overtone.hits(0,4,0,true));
    }

    @Test void shutterTurnsACleanQuarterTurn() {
        var chord=Peal.of(CHORD,false);
        assertFalse(chord.beats().getFirst().field().hits(1.5,6,0,false));
        assertTrue(chord.beats().getFirst().field().hits(2.5,6,0,false));
        assertFalse(chord.beats().getLast().field().hits(6,1.5,0,false));
        assertTrue(chord.beats().getLast().field().hits(6,2.5,0,false));
        assertFalse(chord.beats().getFirst().field().hits(20,20,0,false));
    }
}
