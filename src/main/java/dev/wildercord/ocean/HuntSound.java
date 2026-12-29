package dev.wildercord.ocean;

import dev.wildercord.content.WildercordSounds;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.ocean.DepthField.*;

/** Individual pressure sounds for the seven dives. Attack sounds are emitted
 * once per motion, whether the diver is caught, escapes or hides behind rock. */
enum HuntSound {
    JET_DRAW, JET_BREAK, EDDY_DRAW, EDDY_CRUSH, JAW_OPEN, JAW_SNAP,
    LURE_GLOW, LURE_BURST, NET_PULL, NET_CLOSE, BREACH_DIVE, BREACH_SURGE,
    TAIL_COIL, TAIL_WHIP, BREATH, HURT, DEATH, CALL, ROAR;

    final String key = "thalassor_" + name().toLowerCase(Locale.ROOT);

    static HuntSound forBeat(AbyssalHunt hunt, boolean release) {
        return switch (hunt) {
            case HYDRO_BEAM -> release ? JET_BREAK : JET_DRAW;
            case MAELSTROM -> release ? EDDY_CRUSH : EDDY_DRAW;
            case BITE -> release ? JAW_SNAP : JAW_OPEN;
            case LANTERN -> release ? LURE_BURST : LURE_GLOW;
            case NET -> release ? NET_CLOSE : NET_PULL;
            case BREACH -> release ? BREACH_SURGE : BREACH_DIVE;
            case WHIP -> release ? TAIL_WHIP : TAIL_COIL;
        };
    }

    /** Keep an audible warning on installations without this part of the kit. */
    SoundEvent sound() {
        var event = WildercordSounds.kit(key);
        if (event != null) return event;
        return switch (this) {
            case JET_DRAW, JAW_OPEN -> SoundEvents.GUARDIAN_ATTACK;
            case LURE_GLOW -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case EDDY_DRAW, NET_PULL, ROAR -> SoundEvents.ELDER_GUARDIAN_CURSE;
            case JAW_SNAP -> SoundEvents.PLAYER_ATTACK_STRONG;
            case BREATH, CALL -> SoundEvents.ELDER_GUARDIAN_AMBIENT;
            case HURT -> SoundEvents.ELDER_GUARDIAN_HURT;
            case DEATH -> SoundEvents.ELDER_GUARDIAN_DEATH;
            default -> SoundEvents.PLAYER_SPLASH;
        };
    }

    /** The next tell is already drawn when the previous beat hits. Its sound
     * follows the physical reload in AbyssalHunt.clipTime three ticks later.
     * Never queue work that can outlive an aborted dive. */
    static int drawAt(AbyssalHunt hunt, int beat) {
        return beat == 0 ? 0 : hunt.impact(beat - 1) + 3;
    }

    /** The lantern's second mark and the closing mesh can move once. Read the
     * committed volume, never a fresh player position. Only the jaw follows the
     * moving body, including a lunge cut short by collision. */
    Vec3 source(DepthField field, Vec3 mouth) {
        if (this == JAW_OPEN || this == JAW_SNAP) return mouth;
        var parts = field.volumes();
        var core = parts.get(parts.size() / 2);
        return switch (core) {
            case Shell shell -> shell.center();
            case Tube tube -> switch (this) {
                case JET_DRAW, JET_BREAK -> tube.from();
                case BREACH_DIVE -> mouth;
                default -> tube.from().lerp(tube.to(), .5);
            };
        };
    }

    /** Match the packet reach of the former 1.54 / 1.6 block-source sounds.
     * Give repeated beats an ascending intake, then a heavier terminal drop. */
    static void beat(ServerLevel level, ThalassorBoss boss, AbyssalHunt hunt, DepthField field,
                     int index, boolean release) {
        HuntSound cue = forBeat(hunt, release);
        Vec3 at = cue.source(field, boss.position().add(0,1.29,0));
        float bend = release ? .995F - .044F * index : .975F + .062F * index;
        cue.emit(level, boss, at, release ? 1.6F : 1.54F, bend);
    }

    static void transition(ServerLevel level, ThalassorBoss boss, int from, int to) {
        if (from == 0 || to <= from) return;
        var cue = to == 3 ? ROAR : CALL;
        cue.emit(level, boss, boss.position().add(0,1.29,0), 1.35F, 1F);
    }

    private void emit(ServerLevel level, ThalassorBoss boss, Vec3 at, float volume, float pitch) {
        if (boss.isSilent() || !boss.isAlive()) return;
        float individual = ((boss.getUUID().hashCode() & 15) - 7.5F) * .004F;
        level.playSound(null, at.x, at.y, at.z, sound(), SoundSource.HOSTILE, volume, pitch + individual);
    }
}
