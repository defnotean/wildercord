package dev.wildercord.monster;

import java.util.HashSet;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.monster.GiantRules.Kind;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GiantArtsTest {
    @Test void theTwoPhasesUseSeparateJointTracksAndReachableFields() {
        var names=new HashSet<String>();
        for(Kind kind:Kind.values()){
            int[] picks=kind==Kind.MATRIARCH?GiantRules.Matriarch.PICKS:GiantRules.Bramble.PICKS;
            var moves=new HashSet<String>();
            for(boolean awake:new boolean[]{false,true}) {
                int contacts=0;
                for(int id:picks) {
                    var plan=GiantArts.of(kind,id,awake);
                    if(plan==null)continue;
                    assertTrue(names.add(plan.clip()));
                    assertEquals(awake?3:2,plan.beats().size());
                    for(int i=0;i<plan.beats().size();i++) {
                        contacts++;
                        var beat=plan.beats().get(i);
                        assertTrue(beat.warning()>=(i==0?16:14));
                        moves.add(beat.pose());
                        assertNotNull(beat.omen());
                        assertEquals(beat.pose(),plan.clip(plan.contact(i)));
                        assertEquals(1,plan.clipTime(plan.contact(i)),1e-6);
                        assertEquals(1,plan.weight(plan.contact(i)),1e-6);
                        boolean live=false,safe=false;
                        for(int x=-26;x<=26;x++)for(int z=-26;z<=26;z++) {
                            if(beat.field().hits(x*.5,z*.5,0,false))live=true;
                            else safe=true;
                        }
                        assertTrue(live && safe,plan.clip());
                    }
                }
                assertEquals(awake?15:10,contacts);
            }
            assertEquals(15,moves.size());
            assertNull(GiantArts.of(kind,0,true));
            assertNull(GiantArts.of(kind,Integer.MAX_VALUE,false));
        }
        assertEquals(30,names.size());
    }

    @Test void listenForTheHighNoteAndJumpTheLowOne() {
        var peal=GiantArts.of(Kind.ELDER,GiantRules.Bramble.FLOW,true);
        var high=peal.beats().getFirst().field();
        var low=peal.beats().get(1).field();
        assertTrue(high.hits(4.4,0,0,false));
        assertFalse(high.hits(4.4,0,0,true));
        assertTrue(low.hits(4.4,0,0,true));
        assertFalse(low.hits(4.4,0,1.15,false));
        assertFalse(high.hits(2,0,0,false));
    }

    @Test void aRootCommitsBeforeItChases() {
        assertTrue(GiantRules.Bramble.ROOT_LOCK>=8);
        assertTrue(GiantRules.Bramble.ROOT_LOCK<GiantRules.Bramble.ROOTS_TELL);
        assertTrue(GiantRules.Bramble.ROOT_STRAIGHT*GiantRules.Bramble.ROOT_SPEED
            > GiantRules.Bramble.ROOT_CATCH*3);
    }

    @Test void theSlalomUsesTheOriginalBearingEvenWhenTheCatHasMoved() {
        var three=GiantArts.of(Kind.MATRIARCH,GiantRules.Matriarch.MIRROR,true);
        for(var b:three.beats()) {
            assertEquals(EncounterPattern.Anchor.START,b.anchor());
            assertTrue(Math.hypot(b.stepAcross(),b.stepAlong())>3);
        }
        assertTrue(three.beats().get(0).field().hits(2,4,0,false));
        assertFalse(three.beats().get(1).field().hits(2,4,0,false));
    }
}
