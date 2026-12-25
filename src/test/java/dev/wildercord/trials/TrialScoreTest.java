package dev.wildercord.trials;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeField;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrialScoreTest {
    @Test
    void bothPhasesVisitAllFiveWeaponActionsAndTheInterrupt() {
        var unique=new HashSet<String>();
        var shapes=new HashSet<List<StrikeField>>();
        for(var score : TrialScore.values()) {
            for(boolean second : List.of(false,true)) {
                var seen=new HashSet<Integer>();
                for(int i=0;i<32;i++) {
                    int move=score.move(i,second);
                    assertTrue(move>=2 && move<=8);
                    seen.add(move);
                    assertEquals(move,switch(score) {
                        case KHARVOK -> KharvokRules.nextAttack(i,second);
                        case NYXARA -> NyxaraRules.nextAttack(i,second);
                        case VAELKHOR -> VaelkhorRules.nextAttack(i,second);
                    });
                }
                assertEquals(second?7:6,seen.size(),score.name());
                assertTrue(seen.contains(3));
                assertEquals(second,seen.contains(4));
            }
            for(int move=0;move<=9;move++) {
                var action=score.pattern(move);
                if(move==2 && score!=TrialScore.NYXARA) {
                    assertNull(action);
                    var arm=score==TrialScore.KHARVOK?TrialStroke.HAMMER:TrialStroke.HALBERD;
                    assertTrue(unique.add(arm.clip));
                    assertEquals(arm.clip,score==TrialScore.KHARVOK?KharvokRules.moveKey(move):VaelkhorRules.moveKey(move));
                    continue;
                }
                if(move!=2 && (move<5 || move>8)) {
                    assertNull(action);
                    continue;
                }
                assertNotNull(action);
                assertTrue(unique.add(action.clip()));
                assertTrue(shapes.add(action.beats().stream().map(EncounterPattern.Beat::field).toList()));
                assertEquals(action.clip(),switch(score) {
                    case KHARVOK -> KharvokRules.moveKey(move);
                    case NYXARA -> NyxaraRules.moveKey(move);
                    case VAELKHOR -> VaelkhorRules.moveKey(move);
                });
                assertEquals(0,action.weight(0),.001);
                assertEquals(0,action.weight(action.duration()),.001);
                int last=0;
                for(int i=0;i<action.beats().size();i++) {
                    var beat=action.beats().get(i);
                    last+=beat.warning();
                    assertTrue(beat.warning()>=10);
                    assertEquals(last,action.contact(i));
                    assertEquals(1,action.clipTime(last),1.e-5);
                    assertEquals(1,action.weight(last),1.e-5);
                    assertTrue(action.clipTime(last-1)<1);
                    assertTrue(action.clipTime(last+1)>1);
                    assertEquals(i,action.current(last-.5F));
                    var field=beat.field();
                    // There must be a real escape without leaving the court.
                    boolean safe=false,unsafe=false;
                    for(int x=-10;x<=10;x++) for(int z=-10;z<=10;z++) {
                        boolean hit=field.hits(x,z,0,false);
                        safe|=!hit;
                        unsafe|=hit;
                    }
                    assertTrue(safe && unsafe,action.clip());
                }
                assertEquals(last+action.recovery(),action.duration());
            }
        }
        assertEquals(15,unique.size());
    }

    @Test
    void fissureCrescentAndBellWaveHaveDifferentDodges() {
        var fault=TrialStroke.CRACK;
        assertTrue(fault.hits(.4,6.5,0,false));
        assertFalse(fault.hits(.4,6.5,.8,false));
        assertFalse(fault.hits(.42,3.62,.8,false));
        assertTrue(fault.hits(3,2.32,0,false));
        var crescent=TrialScore.NYXARA.pattern(2).beats().getFirst().field();
        assertTrue(crescent.hits(-6,0,0,false));
        assertFalse(crescent.hits(-6,0,0,true));
        var bell=TrialScore.VAELKHOR.pattern(6).beats();
        for(int i=0;i<bell.size();i++) {
            double r=new double[]{3,7,12}[i];
            for(int j=0;j<bell.size();j++) {
                var wave=bell.get(j).field();
                assertEquals(i==j,wave.hits(r,0,0,false));
                assertFalse(wave.hits(r,0,.84,false));
            }
        }
    }
}
