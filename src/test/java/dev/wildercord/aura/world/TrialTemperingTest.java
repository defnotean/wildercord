package dev.wildercord.aura.world;

import dev.wildercord.monster.TemperingRules;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

final class TrialTemperingTest {
    private final UUID one=new UUID(412,1),two=new UUID(412,2),onlooker=new UUID(412,3);
    private final Map<UUID,Integer> pressure=Map.of(one,0,two,15,onlooker,32);

    @Test void bystanderCannotRaiseHealthOrDamage(){
        int read=TemperingRules.trialThreat(Set.of(one),pressure::get);
        assertEquals(0,read);
        assertEquals(2200,MastersRules.health(1)*TemperingRules.health(read),1.e-6);
        assertEquals(1,TemperingRules.damage(read),1.e-6);
    }

    @Test void joiningAddsPartyHealthOnceAndTakesTheStrongestMember(){
        var roster=new LinkedHashSet<>(Set.of(one,two));
        var seen=new HashSet<UUID>();
        int threat=TemperingRules.trialThreat(roster,id->{
            assertTrue(seen.add(id));
            return pressure.get(id);
        });
        assertEquals(roster,seen);
        assertEquals(15,threat);
        assertEquals(5500,MastersRules.health(1)*TemperingRules.health(threat),1.e-6);
        assertEquals(8525,MastersRules.health(2)*TemperingRules.health(threat),1.e-6);
        assertEquals(1.75,TemperingRules.damage(threat),1.e-6);
        roster.remove(two);
        roster.add(onlooker);
        assertEquals(15,threat);
        assertEquals(32,TemperingRules.trialThreat(roster,pressure::get));
    }

    @Test void independentOfOrderAndClampedAtTheWorldLimits(){
        var ordered=new LinkedHashSet<UUID>();
        ordered.add(two);ordered.add(one);
        assertEquals(15,TemperingRules.trialThreat(ordered,pressure::get));
        assertEquals(32,TemperingRules.trialThreat(ordered,id->Integer.MAX_VALUE));
        assertEquals(0,TemperingRules.trialThreat(ordered,id->Integer.MIN_VALUE));
        assertEquals(0,TemperingRules.trialThreat(Set.of(),id->{throw new AssertionError("empty lobby");}));
    }
}
