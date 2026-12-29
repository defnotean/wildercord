package dev.wildercord.cast;

import dev.wildercord.spell.SpellCompiler;
import java.util.List;
import org.junit.jupiter.api.Test;

import static dev.wildercord.spell.Runes.*;
import static org.junit.jupiter.api.Assertions.*;

class BladeSoundTest {
    @Test void onlyTheFirstReachingEffectsVoiceLeavesWithTheSlash() {
        var mixed = SpellCompiler.compile(List.of(SELF,HEAL,BOLT,FROST,SHOCK,DELAY,BOLT,FIRE)).root();
        assertSame(FROST,BladeCasting.payload(mixed));
        var late = SpellCompiler.compile(List.of(SELF,HEAL,DELAY,BOLT,FIRE)).root();
        assertNull(BladeCasting.payload(late));
        assertFalse(BladeCasting.rides(late));
        assertNull(BladeCasting.payload(SpellCompiler.compile(List.of(SELF,HEAL)).root()));
    }
}
