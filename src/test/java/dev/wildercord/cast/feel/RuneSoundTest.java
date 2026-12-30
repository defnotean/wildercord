package dev.wildercord.cast.feel;

import com.google.gson.JsonParser;
import dev.wildercord.spell.RuneFamily;
import dev.wildercord.spell.Runes;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.Test;

import static dev.wildercord.cast.feel.MaterialSound.Lane.BODY;
import static dev.wildercord.cast.feel.MaterialSound.Lane.DETAIL;
import static dev.wildercord.cast.feel.MaterialSound.Lane.IMPACT;
import static dev.wildercord.cast.feel.MaterialSound.Lane.FLIGHT;
import static dev.wildercord.cast.feel.RuneSound.Stage.*;
import static org.junit.jupiter.api.Assertions.*;

class RuneSoundTest {
    @Test void aDistantFreezeHasItsOwnDetailAfterLaunch() {
        var mark = "matter_" + MarkHalos.firstMark(dev.wildercord.cast.Reactions.Mark.FROZEN);
        var spell = RuneSound.of(Runes.FROST.id());
        assertEquals("matter_shelf", mark);
        for (var stage : List.of(RELEASE, PASS, CONTACT)) assertNotEquals(spell.at(stage), mark);
    }

    @Test void everyBuiltInUsesRealCutsAndEveryCutHasAUse() throws Exception {
        var all = Runes.all().stream().filter(r -> r.id().startsWith("wildercord:")).toList();
        assertEquals(all.size(), RuneSound.count());
        var used = new HashSet<String>();
        for (var rune : all) {
            var sound = RuneSound.of(rune.id());
            assertNotNull(sound, rune.id());
            assertEquals(rune.family(), sound.family(), rune.id());
            for (var phase : RuneSound.Stage.values()) used.add(sound.at(phase));
        }
        try (var in = getClass().getResourceAsStream("/assets/wildercord/kit_sounds.json")) {
            var kit = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonObject("events");
            assertEquals(kit.keySet().stream().filter(k -> k.startsWith("matter_"))
                .collect(java.util.stream.Collectors.toSet()), used);
        }
        assertNull(RuneSound.of("other:fire"));
    }

    @Test void distinctMaterialsSurviveChangingThePitch() {
        var effects = new HashMap<List<String>,String>();
        var accents = new HashMap<String,HashMap<Float,String>>();
        for (var rune : Runes.all()) {
            if (!rune.id().startsWith("wildercord:")) continue;
            var voice = RuneSound.of(rune.id());
            if (voice.family() == RuneFamily.EFFECT) {
                var key = List.of(voice.at(READY), voice.at(RELEASE), voice.at(CONTACT));
                String other = effects.put(key, rune.id());
                assertNull(other, rune.id() + " repeats " + other + " " + key);
                assertNotEquals(voice.at(READY), voice.at(RELEASE), rune.id());
                assertNotEquals(voice.at(READY), voice.at(BROKEN), rune.id());
                assertNotEquals(voice.at(RELEASE), voice.at(PASS), rune.id());
                assertNotEquals(voice.at(RELEASE), voice.at(CONTACT), rune.id());
                assertNotEquals(voice.at(PASS), voice.at(CONTACT), rune.id());
                assertNotEquals(voice.at(CONTACT), voice.at(FADE), rune.id());
            } else {
                // Separate nearby accents by at least the normal +/-3% performance variation.
                var nearby = accents.computeIfAbsent(voice.family() + "/" + voice.at(RELEASE), k -> new HashMap<>());
                nearby.forEach((pitch, other) -> assertTrue(
                    Math.max(pitch, voice.pitch()) * .97F > Math.min(pitch, voice.pitch()) * 1.03F,
                    rune.id() + " overlaps " + other));
                nearby.put(voice.pitch(), rune.id());
            }
        }
    }

    @Test void chargeIsNotARequestToPlayThePayloadBehindALink() {
        assertNull(RuneSound.held(List.of("wildercord:self","wildercord:on_kill","wildercord:explode")));
        assertNull(RuneSound.held(List.of("other:unknown","wildercord:fire")));
        var s = RuneSound.held(List.of("wildercord:bolt","wildercord:split","wildercord:fire","wildercord:shock"));
        assertEquals("matter_light", s.at(READY));
        assertEquals("matter_wick", s.at(BROKEN));
        assertEquals("matter_surge", RuneSound.of("wildercord:undertow").at(CONTACT));
        assertEquals("matter_shelf", RuneSound.of("wildercord:glacier").at(CONTACT));
        assertEquals("matter_thunder", RuneSound.of("wildercord:lightning").at(FADE));
    }

    @Test void tensionBelongsToTheBindingAndBreaksOnce() throws Exception {
        var root = RuneSound.of("wildercord:rootsnare");
        assertEquals("matter_cinch", root.at(READY));
        assertEquals("matter_unravel", root.at(BROKEN));
        assertEquals("matter_trunk", root.at(CONTACT));
        assertEquals(root.at(BROKEN), RuneSound.of("wildercord:starlight_tether").at(BROKEN));
        try (var in = getClass().getResourceAsStream("/assets/wildercord/sounds.json")) {
            var bank = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            assertEquals(3, bank.getAsJsonObject("matter_cinch").getAsJsonArray("sounds").size());
            assertEquals(4, bank.getAsJsonObject("matter_unravel").getAsJsonArray("sounds").size());
        }
    }

    @Test void modifierTiesUseBookOrder() {
        var m = new LinkedHashMap<String,Integer>();
        m.put("split", 1);
        m.put("quicken", 1);
        m.put("modded", 3);
        assertEquals("matter_spit", RuneSound.accent(m).at(READY));
        m.put("quicken", 2);
        assertEquals("matter_notch", RuneSound.accent(m).at(READY));
    }

    @Test void aSplitBetweenTwoVolumesDoesNotRepeatTheSameTake() {
        var room = new MaterialSound.Room();
        var p = new net.minecraft.world.phys.Vec3(-.1, 5, -.4);
        assertTrue(room.admit(1, p, "ash", FLIGHT));
        assertFalse(room.admit(2, p.add(.5,1,1), "ash", FLIGHT));
        assertTrue(room.admit(2, p.add(12,0,0), "ash", FLIGHT));
        assertTrue(room.admit(2, p.add(0,6,0), "ash", FLIGHT));
        assertTrue(room.admit(30, p, "ash", FLIGHT));
        assertTrue(room.admit(1, p, "ash", FLIGHT));
    }

    @Test void threatAndInterruptedChargeCannotSpendReleaseOrImpactSlots() {
        var room = new MaterialSound.Room();
        var at = net.minecraft.world.phys.Vec3.ZERO;
        for (int i=0; i<6; i++) {
            var id = "warning-" + i;
            boolean admitted = room.admit(4, at, id, BODY) || room.admit(4, at, id, DETAIL);
            assertEquals(i<4, admitted);
        }
        assertTrue(room.admit(4, at, "flare", MaterialSound.Lane.RELEASE));
        assertTrue(room.admit(4, at, "spit", IMPACT));
        assertFalse(room.admit(4, at, "shard", IMPACT));
        // A clock correction within this same five-tick interval resets every lane.
        assertTrue(room.admit(1, at, "warning-0", BODY));
        assertTrue(room.admit(1, at, "flare", MaterialSound.Lane.RELEASE));
        assertTrue(room.admit(1, at, "spit", IMPACT));
        var budget = new MaterialSound.Budget();
        assertTrue(budget.take(4, "shard", IMPACT));
        assertTrue(budget.take(1, "shard", IMPACT));
    }

    @Test void thirtyCreaturesDoNotDrownOutTheActualImpact() {
        var room = new MaterialSound.Budget();
        assertTrue(room.take(0,"sweep",DETAIL));
        assertTrue(room.take(0,"shard",DETAIL));
        for (int i=0;i<30;i++) assertFalse(room.take(3,"tick"+i,DETAIL));
        assertTrue(room.take(4,"clack",BODY));
        assertFalse(room.take(4,"clack",IMPACT));
        assertTrue(room.take(4,"thud",IMPACT));
        assertTrue(room.take(4,"wind",FLIGHT));
        assertTrue(room.take(4,"boom",MaterialSound.Lane.RELEASE));
        assertFalse(room.take(4,"blast",MaterialSound.Lane.RELEASE));
        assertFalse(room.take(5,"wind",FLIGHT));
        assertTrue(room.take(22,"wind",FLIGHT));
        assertTrue(room.take(1,"wind",FLIGHT));
    }
}
