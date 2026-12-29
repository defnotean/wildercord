package dev.wildercord.cast.feel;

import dev.wildercord.spell.RuneFamily;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Physical material at each stage. The names come from the same paths as the spell book. */
public record RuneSound(RuneFamily family, float pitch, List<String> takes) {
    private static final Map<String, RuneSound> TABLE = read();
    public enum Stage { READY, RELEASE, PASS, CONTACT, FADE, BROKEN }

    public RuneSound {
        takes = List.copyOf(takes);
        if (pitch < .6F || pitch > 1.5F || !Float.isFinite(pitch)
                || takes.size() != (family == RuneFamily.EFFECT ? Stage.values().length : 1))
            throw new IllegalArgumentException("Invalid sound row " + takes);
    }

    public String at(Stage stage) {
        return "matter_" + takes.get(takes.size() == 1 ? 0 : stage.ordinal());
    }

    public static RuneSound of(String id) {
        return id == null ? null : TABLE.get(id);
    }

    public static int count() { return TABLE.size(); }

    /** Only the initial group. A gated payload never makes a sound during preparation. */
    public static RuneSound held(List<String> ids) {
        boolean shape = false;
        for (String id : ids) {
            RuneSound voice = of(id);
            if (voice == null) return null;
            switch (voice.family) {
                case EFFECT -> { return voice; }
                case LINK -> { return null; }
                case SHAPE -> {
                    if (shape) return null;
                    shape = true;
                }
                default -> { }
            }
        }
        return null;
    }

    /** One accent slot. Repeated modifiers win, ties follow the order in the book. */
    static RuneSound accent(Map<String,Integer> counts) {
        RuneSound best = null;
        int strength = 0;
        for (var entry : counts.entrySet()) {
            RuneSound s = of("wildercord:" + entry.getKey());
            if (s != null && s.family == RuneFamily.MODIFIER && entry.getValue() > strength) {
                strength = entry.getValue();
                best = s;
            }
        }
        return best;
    }

    private static Map<String,RuneSound> read() {
        Map<String,RuneSound> result = new HashMap<>();
        var source = Objects.requireNonNull(RuneSound.class.getResourceAsStream("/wildercord-acoustics.txt"));
        try (var reader = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8))) {
            for (String s; (s = reader.readLine()) != null;) {
                if (s.startsWith("#") || s.isBlank()) continue;
                List<String> parts = List.of(s.strip().split("\\s+"));
                RuneFamily type = RuneFamily.valueOf(parts.getFirst().toUpperCase(java.util.Locale.ROOT));
                int first = 2 + (type == RuneFamily.EFFECT ? Stage.values().length : 1);
                if (parts.size() <= first) throw new IllegalArgumentException("Missing rune " + s);
                var sound = new RuneSound(type, Integer.parseInt(parts.get(1)) * .01F, parts.subList(2, first));
                for (String path : parts.subList(first, parts.size()))
                    if (result.put("wildercord:" + path, sound) != null)
                        throw new IllegalArgumentException("Duplicate sound " + path);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Map.copyOf(result);
    }
}
