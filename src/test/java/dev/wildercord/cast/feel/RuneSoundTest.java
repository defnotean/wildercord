package dev.wildercord.cast.feel;

import com.google.gson.JsonParser;
import dev.wildercord.spell.Runes;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.Test;

import static dev.wildercord.cast.feel.MaterialSound.Lane.*;
import static dev.wildercord.cast.feel.RuneSound.Stage.*;
import static org.junit.jupiter.api.Assertions.*;

class RuneSoundTest {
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
