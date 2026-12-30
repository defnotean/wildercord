package dev.wildercord.cast.feel;

import dev.wildercord.cast.Cast;
import dev.wildercord.cast.Fx;
import dev.wildercord.cast.Scheduler;
import dev.wildercord.spell.RuneDef;
import dev.wildercord.spell.SpellPlan;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.cast.feel.RuneSound.Stage.*;

/** Spatial mixing on the server. A pulse is an audible opportunity, not
 * permission for every occupant, satellite, modifier and bolt to shout. */
public final class MaterialSound {
    private MaterialSound() {}
    private static final Map<ServerLevel,Room> ROOMS = new WeakHashMap<>();
    private static final int CELLS = 512;
    private record Cell(int x,int y,int z) {}
    record Mark(Vec3 from, long end) {}
    static final class Room {
        final Map<Cell,Budget> parts = new HashMap<>();
        final Map<String, java.util.ArrayDeque<Mark>> positions = new HashMap<>();
        private long last;

        /** Two projectiles in a fan can be either side of a chunk boundary.
         * De-duplicate by measured distance, while preserving distant fights. */
        boolean admit(long tick, Vec3 at, String id, Lane lane) {
            if (tick < last) {
                positions.clear();
                parts.clear();
                cleared = tick;
            }
            last = tick;
            var points = positions.computeIfAbsent(id, key -> new java.util.ArrayDeque<>());
            points.removeIf(m -> m.end <= tick);
            for (var m : points)
                if (Math.abs(m.from.y - at.y) < 4 && m.from.distanceToSqr(at) < 81) return false;
            var b = at(tick, at);
            if (b == null || !b.take(tick, id, lane)) return false;
            if (points.size() == 16) points.removeFirst();
            points.addLast(new Mark(at, tick + (lane == Lane.FLIGHT ? 14 : 4)));
            return true;
        }

        long cleared;
        Budget at(long tick, Vec3 p) {
            if (tick < cleared || tick - cleared >= 80 || parts.size() >= CELLS) {
                parts.entrySet().removeIf(e -> e.getValue().time > tick || e.getValue().time + 40 < tick);
                cleared = tick;
            }
            var cell = new Cell((int)Math.floor(p.x/10), (int)Math.floor(p.y/6), (int)Math.floor(p.z/10));
            if (parts.size() >= CELLS && !parts.containsKey(cell)) return null;
            return parts.computeIfAbsent(cell, k -> new Budget());
        }
    }

    /** Independent attack, body and detail slots. Leave the transient of
     * an impact audible even if a large formation spent all the detail. */
    enum Lane { RELEASE, IMPACT, BODY, DETAIL, FLIGHT }
    static final class Budget {
        private long time = -1;
        private final Map<String,Long> until = new HashMap<>();
        private final int[] used = new int[Lane.values().length];
        boolean take(long tick, String id, Lane lane) {
            long group = Math.floorDiv(tick, 5);
            if (tick < time) {
                until.clear();
                time = -1;
            }
            if (time < 0 || Math.floorDiv(time,5) != group) {
                java.util.Arrays.fill(used,0);
                until.values().removeIf(due -> due <= tick);
            }
            time = tick;
            int limit = switch (lane) {
                case BODY, DETAIL -> 2;
                default -> 1;
            };
            if (used[lane.ordinal()] >= limit || until.getOrDefault(id, Long.MIN_VALUE) > tick) return false;
            used[lane.ordinal()]++;
            until.put(id, tick + switch (lane) {
                case IMPACT, RELEASE -> 4;
                case DETAIL, BODY -> 6;
                case FLIGHT -> 18;
            });
            return true;
        }
    }

    private static boolean allowed(ServerLevel level, Vec3 at, String name, Lane lane) {
        if (Fx.muted()) return false;
        long t = level.getGameTime();
        return ROOMS.computeIfAbsent(level, k -> new Room()).admit(t, at, name, lane);
    }

    static boolean body(ServerLevel level, Vec3 at, String name) {
        return switch (dev.wildercord.content.WildercordSounds.part(name)) {
            case "arcane", "blood", "earth", "fire", "frost", "life", "storm",
                    "time", "void", "wind", "fieldfusion", "nextsignature", "root_carry" ->
                allowed(level, at, name, Lane.BODY);
            default -> true;
        };
    }

    private static void play(ServerLevel level, Vec3 at, RuneSound sound, RuneSound.Stage stage,
                             Lane lane, float volume, float pitch) {
        if (sound == null || volume <= 0 || Fx.muted()) return;
        String key = sound.at(stage);
        if (allowed(level, at, key, lane))
            Feels.sound(level, at, key, Math.min(.74F, volume), Math.clamp(sound.pitch()*pitch, .63F, 1.52F));
    }

    /** A secret, carried cast or master lesson with its own release clock.
     * The caller supplies a real action, never the entire recipe. The same
     * spatial limits apply to that action as to a normal spell segment. */
    public static boolean action(ServerLevel level, Vec3 at, RuneDef rune, RuneSound.Stage phase,
                                 float gain, float pitch) {
        var part = RuneSound.of(rune.id());
        if (part == null) return false;
        // Some disconnect hooks retire a pending action off the game thread.
        // A retired focus must never dispatch a late packet or mutate the mix.
        if (!level.getServer().isSameThread()) return true;
        play(level, at, part, phase, lane(phase), gain, pitch);
        return true;
    }

    static Lane lane(RuneSound.Stage phase) {
        return switch (phase) {
            case READY -> Lane.DETAIL;
            case RELEASE -> Lane.RELEASE;
            case PASS, FADE -> Lane.FLIGHT;
            case CONTACT -> Lane.IMPACT;
            case BROKEN -> Lane.BODY;
        };
    }

    /** A held charge, or the immediate collapse of that particular charge. */
    public static boolean hold(ServerLevel level, Vec3 at, List<String> ids, boolean broken) {
        RuneSound voice = RuneSound.held(ids);
        if (voice == null) return false;
        play(level, at, voice, broken ? BROKEN : READY, broken ? Lane.IMPACT : Lane.DETAIL, broken ? .46F : .435F, 1);
        return true;
    }

    /** One snapped Cord at the actual drop point. The creature's own
     * death voice takes the foreground, including for elites. */
    public static void unravel(ServerLevel level, Vec3 at, boolean adept) {
        if (allowed(level, at, "matter_unravel", Lane.DETAIL))
            Feels.sound(level, at, "matter_unravel", adept ? .64F : .53F, adept ? .78F : .93F);
    }

    /** Prefer a body slot for a visible threat. If both are taken, compete
     * with detail instead. Neither preparation nor interruption may spend
     * the one actual release or impact slot, even in a crowded fight. */
    public static boolean intent(ServerLevel level, Vec3 hand, List<String> ids, boolean broken) {
        if (ids.isEmpty()) return false;
        RuneSound lead = RuneSound.held(ids);
        // A custom Cord without a recorded lead still has physical tension.
        String name = lead == null ? (broken ? "matter_unravel" : "matter_cinch")
                : lead.at(broken ? BROKEN : READY);
        if (allowed(level, hand, name, Lane.BODY) || allowed(level, hand, name, Lane.DETAIL))
            Feels.sound(level, hand, name, broken ? .49F : .73F, lead == null ? 1F : lead.pitch());
        return true;
    }

    static boolean shape(ServerLevel level, Vec3 at, Feel feel, float volume, float pitch) {
        RuneSound sound = RuneSound.of(feel.shapeId());
        if (sound == null) return false;
        var effect = RuneSound.of(feel.effectId());
        if (effect == null || !sound.at(RELEASE).equals(effect.at(RELEASE)))
            play(level, at, sound, RELEASE, Lane.DETAIL, .29F*volume*feel.band().volume, .65F + .35F*pitch);
        return true;
    }

    static void fresh(ServerLevel level, Vec3 at, String take) {
        String name = "matter_" + take;
        if (allowed(level, at, name, Lane.DETAIL)) Feels.sound(level, at, name, .163F, 1.057F);
    }

    static void modifier(ServerLevel level, Vec3 at, Map<String,Integer> counts) {
        play(level, at, RuneSound.accent(counts), RELEASE, Lane.DETAIL, .195F, 1);
    }

    public static boolean link(ServerLevel level, Vec3 at, String id, boolean passed) {
        var sound = RuneSound.of(id);
        if (sound == null) return false;
        play(level, at, sound, RELEASE, Lane.BODY, passed ? .285F : .185F, passed ? 1 : .71F);
        return true;
    }

    /** Actual segment release, including mobs, echoes and a conditional
     * payload that just passed. Never preview later groups during a charge. */
    public static void release(Cast cast, SpellPlan.Segment segment, Cast.Trigger origin) {
        if (cast.passive || Fx.muted()) return;
        for (var group : segment.groups) {
            if (group.effects.isEmpty()) continue;
            var lead = RuneSound.of(group.effects.getFirst().effect.id());
            if (lead == null) return;
            var feel = cast.feel(group);
            Vec3 at = origin.pos();
            float weight = feel.band().volume;
            float pitch = (float)(1.075 - .085*feel.scale());
            play(cast.level, at, lead, RELEASE, Lane.RELEASE, .62F*weight, pitch);
            // Complex spells have one second timbre, chosen by mana share.
            if (!feel.accent().isEmpty()) {
                String colour = group.effects.getFirst().effect.element().equals(feel.element()) ? feel.accent() : feel.element();
                for (var effect : group.effects) {
                    if (!effect.effect.element().equals(colour)) continue;
                    play(cast.level, at, RuneSound.of(effect.effect.id()), READY, Lane.DETAIL, .18F*weight, pitch);
                    break;
                }
            }
            return;
        }
    }

    static void flight(ServerLevel level, Vec3 at, Feel feel, int tick) {
        if (tick < 3 || (tick-3) % 22 != 0) return;
        play(level, at, RuneSound.of(feel.effectId()), PASS, Lane.FLIGHT, .214F*feel.band().volume, 1.07F);
    }

    /** Only physical collision is known. Never signal a heal, kill, status
     * or refund here. Those accents remain with their actual owner. */
    static boolean contact(ServerLevel level, Vec3 at, Feel feel, double size, boolean authored) {
        if (feel == null || Fx.muted()) return false;
        var sound = RuneSound.of(feel.effectId());
        if (sound == null) return false;
        String id = sound.at(CONTACT);
        if (!allowed(level, at, id, Lane.IMPACT)) return true;
        float v = (float)Math.clamp(size, .36, 1.12)*feel.band().volume;
        Feels.sound(level, at, id, (authored ? .24F : .42F)*v, sound.pitch());
        if (size >= .8 && feel.band() != Band.S) {
            int delay = sound.at(FADE).equals("matter_thunder") ? 11 : 6;
            Scheduler.later(delay, () -> {
                if (level.hasChunkAt(net.minecraft.core.BlockPos.containing(at)))
                    play(level, at, sound, FADE, Lane.FLIGHT, .19F*v, .93F);
            });
        }
        return true;
    }
}
