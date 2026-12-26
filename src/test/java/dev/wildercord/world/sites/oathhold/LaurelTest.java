package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LaurelTest {
    @Test void everyOpponentHasAService(){
        var keys=new HashSet<Laurel>();
        for(var spec:OathholdQuestRules.JOBS)if(spec.category()==OathholdQuestRules.JobCategory.ARENA_BOUT){
            var seal=Laurel.forTarget(spec.targetKey());
            assertNotNull(seal);
            assertEquals(seal,Laurel.forHost(seal.host));
            assertTrue(keys.add(seal));
        }
        assertEquals(5,keys.size());
    }

    @Test void replayAndRewindCannotRefillTheDaysFavors(){
        var tally=Laurel.Tally.EMPTY;
        for(var k:Laurel.values()){
            assertFalse(tally.available(k,15));
            tally=tally.earn(k);
            assertTrue(tally.available(k,15));
            tally=tally.use(k,15);
            assertFalse(tally.earn(k).available(k,15));
            assertFalse(tally.available(k,14));
        }
        var tag=Laurel.Tally.CODEC.encodeStart(JsonOps.INSTANCE,tally).getOrThrow();
        assertEquals(tally,Laurel.Tally.CODEC.parse(JsonOps.INSTANCE,tag).getOrThrow());
        tally=tally.use(Laurel.EDGE,16);
        for(var k:Laurel.values()){
            assertEquals(k!=Laurel.EDGE,tally.available(k,16));
            assertTrue(tally.available(k,17));
        }
    }

    @Test void onlyTheInnerSandCanOpenABout(){
        var job=new OathholdQuests.ActiveJob("arena_fallen_squire","arena_bout","fallen_knight",1,0,
            14,45,"wildercord:blank_rune",840,118,-50,228,-50);
        assertTrue(Laurel.sand(job));
        assertTrue(Laurel.inside(job,250.5,119,-49.5,22));
        assertFalse(Laurel.inside(job,250.6,119,-49.5,22));
        assertFalse(Laurel.inside(job,228.5,118,-49.5,22));
        assertFalse(Laurel.inside(job,228.5,135,-49.5,22));
        assertFalse(Laurel.inside(job,228.5,109,-49.5,22));
        assertTrue(Laurel.inside(job,228,123,-49,34));
    }
}
