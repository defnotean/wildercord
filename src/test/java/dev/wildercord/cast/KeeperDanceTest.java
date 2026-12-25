package dev.wildercord.cast;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeField;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KeeperDanceTest {
    @Test void distinctContactsHaveCuesAndEscapes() {
        var clips=new HashSet<String>();
        int count=0;
        for(var keeper:List.of("tide_scribe","star_eater","storm_conductor","root_guardian")) {
            for(int id=1;id<=10;id++) {
                var action=KeeperDance.of(keeper,id);
                if(action==null) continue;
                assertTrue(clips.add(action.clip()));
                int at=0;
                for(var beat:action.beats()) {
                    count++;
                    assertTrue(beat.warning()>=11);
                    at+=beat.warning();
                    assertNotNull(beat.omen());
                    assertTrue(beat.pose().matches("m([1-9]|10)"));
                    assertEquals(beat.pose(),action.clip(at));
                    assertEquals(1F,action.clipTime(at));
                    assertEquals(1F,action.weight(at));
                    assertTrue(DungeonDanceTest.canReach(beat.field()));
                    assertTrue(escape(beat.field()),action.clip());
                }
                assertEquals(0F,action.weight(at+action.recovery()));
            }
            assertNull(KeeperDance.of(keeper,11));
            assertNull(KeeperDance.of(keeper,-1));
        }
        assertNull(KeeperDance.of("other",1));
        assertEquals(14,clips.size());
        assertEquals(36,count);
    }

    private boolean escape(StrikeField field) {
        for(int x=-8;x<=8;x++) for(int z=-8;z<=8;z++)
            if(x*x+z*z<=64 && !field.hits(x,z,0,false)) return true;
        return false;
    }

    @Test void breakingWaterLetsTheBottomAndAJumpEscape() {
        var first=KeeperDance.of("tide_scribe",TideScribeRules.BREAKER).beats().getFirst().field();
        assertTrue(first.hits(0,3,0,false));
        assertFalse(first.hits(0,3,1,false));
        assertFalse(first.hits(0,3,-1.6,false));
        assertTrue(first.hits(0,3,.4,false));
        assertFalse(first.hits(0,1,0,false));
        assertTrue(TideScribeRules.onTide(0,7));
        assertFalse(TideScribeRules.onTide(-7,7));
    }

    @Test void stepThroughTheGapsThenDropUnderTheSecondCorona() {
        var star=KeeperDance.of("star_eater",StarEaterRules.NOVA).beats();
        assertTrue(star.getFirst().field().hits(0,6,0,false));
        assertFalse(star.getLast().field().hits(0,6,0,false));
        assertTrue(star.get(1).field().hits(0,6,0,false));
        assertFalse(star.get(1).field().hits(0,6,0,true));
    }

    @Test void theSecondClawReachesTheOtherSideAndCanMiss() {
        var pair=KeeperDance.of("root_guardian",RootGuardianRules.LASH).beats();
        assertTrue(pair.getFirst().field().hits(-4,1,0,false));
        assertFalse(pair.getFirst().field().hits(4,1,0,false));
        assertTrue(pair.getLast().field().hits(4,1,0,false));
        assertFalse(pair.getLast().field().hits(4,1,0,true));
        assertEquals(EncounterPattern.Anchor.FOOT,pair.getLast().anchor());
    }
}
