package dev.wildercord.cast.feel;

import dev.wildercord.spell.LessonPackRules;
import dev.wildercord.spell.Runes;
import dev.wildercord.spell.Secrets;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

import static dev.wildercord.cast.feel.RuneSound.Stage.*;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionalSoundTest {
    @Test void eachSecretOpensWithAnIdentifiableMaterial() {
        var openings = new HashSet<String>();
        for (var secret : Secrets.ALL) {
            var voice = RuneSound.held(secret.runes().stream().map(r -> r.id()).toList());
            assertNotNull(voice, secret.id());
            assertTrue(openings.add(voice.at(RELEASE)), secret.id());
            assertNotEquals(voice.at(RELEASE), voice.at(BROKEN));
        }
        assertEquals(10,openings.size());
    }

    @Test void aBrokenFocusCannotUseUpTheNextContact() {
        var mix = new MaterialSound.Budget();
        assertTrue(mix.take(1, "hold", MaterialSound.lane(READY)));
        assertTrue(mix.take(1, "pass", MaterialSound.lane(PASS)));
        assertFalse(mix.take(1, "fade", MaterialSound.lane(FADE)));
        assertTrue(mix.take(1, "break", MaterialSound.lane(BROKEN)));
        assertTrue(mix.take(1, "leave", MaterialSound.lane(RELEASE)));
        assertTrue(mix.take(1, "land", MaterialSound.lane(CONTACT)));
        assertFalse(mix.take(1, "echo", MaterialSound.lane(CONTACT)));
    }

    @Test void everyLessonSeparatesPlacementCompletionAndFailure() {
        for (var lesson : LessonPackRules.ALL) {
            var part = RuneSound.held(lesson.ids);
            assertEquals(part, RuneSound.of(lesson.rune.id()));
            assertEquals(3, new HashSet<>(List.of(part.at(RELEASE),part.at(CONTACT),part.at(BROKEN))).size());
        }
        var cut = RuneSound.of(Runes.EXCISE.id());
        assertEquals(3,new HashSet<>(List.of(cut.at(READY),cut.at(CONTACT),cut.at(BROKEN))).size());
        for (var effect : List.of(Runes.HARM,Runes.FROST,Runes.SHOCK)) {
            var relay = RuneSound.held(List.of(Runes.RELAY.id(),effect.id()));
            assertEquals(3,new HashSet<>(List.of(relay.at(READY),relay.at(RELEASE),relay.at(BROKEN))).size());
        }
    }
}
