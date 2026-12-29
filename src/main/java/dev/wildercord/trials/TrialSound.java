package dev.wildercord.trials;

import dev.wildercord.aura.world.TrialLandmark;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.content.WildercordSounds;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static java.util.Map.entry;

/** Server only. Every call belongs to a movement, an actual station use or
 * a committed hazard. No sound callback drives the encounter or schedules
 * another beat, so abandoning an exchange also stops its remaining sounds. */
enum TrialSound {
    STEP("yard_plant",1.1F,.72F),
    LIFT("earth_rattle",1.25F,.78F),
    BRACE("yard_plates",1.25F,.82F),
    SWING("wind_thump",1.65F,.73F),
    CLEAVE("yard_cut",1.65F,.83F),
    OBSTACLE("matter_strike",1.4F,.96F),
    PLANT("earth_drop",1.75F,.83F),
    FISSURE("matter_fracture",1.1F,1.06F),
    BITE("yard_check",1.55F,.81F),
    FOLLOW_THROUGH("yard_turn",1.08F,.87F),

    SHACKLES("earth_chain",1.6F,.76F),
    QUENCH("fire_steam",1.2F,1.13F),
    FREE("earth_snap",1.6F,.71F),
    SCALD("fire_blast",1.4F,.86F),
    MELTDOWN("matter_pyre",1.6F,.98F),
    VENTED("fire_out",1.35F,.96F),
    ERUPT("fire_meteor_hit",1.6F,.89F),

    PRISMS("matter_clear",1.7F,1.12F),
    ALIGN("arcane_glint_ping",1.2F,1.1F),
    SHATTER("matter_shatter",1.6F,1.02F),
    REFRACT("arcane_starfall",1.5F,.9F),
    ECLIPSE("void_hush_dome",1.5F,1.03F),
    FILTERED("arcane_glint",1.35F,1.07F),
    BLACKOUT("matter_warp",1.6F,1.09F),

    CONDUITS("matter_chime",1.8F,1.07F),
    TOLL_ONE("earth_ping",1.2F,.95F),
    TOLL_TWO("arcane_glint_ping",1.2F,.83F),
    TOLL_THREE("arcane_thrum",1.2F,1.08F),
    TOLL_LAST("arcane_gong",1.2F,1.16F),
    DAMPEN("storm_clamp",1.2F,.83F),
    SILENCE("arcane_mirror_crack",1.6F,.81F),
    OVERLOAD("matter_fork",1.4F,.99F),
    CATACLYSM("matter_charge",1.6F,.81F),
    GROUNDED("arcane_thrum_exhale",1.35F,.91F),
    RUPTURE("storm_boom",1.6F,.83F);

    final String key;
    private final float volume,pitch;

    TrialSound(String key,float volume,float pitch) {
        this.key=key;
        this.volume=volume;
        this.pitch=pitch;
    }

    // One warning, then one sound per release. Keep short middle notes distinct
    // even on the fastest patterns. The last beat has room for a longer decay.
    static final Map<String,List<String>> FIELDS=Map.ofEntries(
        entry("riveter",List.of("earth_ping","earth_snap","earth_clamp","earth_slam")),
        entry("slag_walk",List.of("fire_coals","earth_stomp","fire_whump","earth_quake")),
        entry("shear_press",List.of("earth_creak","earth_press","earth_crack")),
        entry("bellows_burst",List.of("matter_inhale","wind_muffle","fire_pyre")),

        entry("crescent_sever",List.of("arcane_flutter","wind_slash")),
        entry("starfall",List.of("arcane_glassrun","arcane_halo_zap","arcane_split","arcane_glassshatter")),
        entry("moon_shears",List.of("arcane_mirror","wind_snatch","wind_crash")),
        entry("silken_cage",List.of("life_stitch","storm_pluck","life_whip","life_bond_snap")),
        entry("lunar_dive",List.of("wind_soar_takeoff","storm_dive","wind_eddy")),

        entry("sentence",List.of("arcane_thrum","aura_iron_impact","storm_clamp","arcane_gong")),
        entry("vespers",List.of("arcane_stamp","arcane_thrum_exhale","storm_crack","arcane_toll")),
        entry("spires",List.of("earth_grind","earth_crack","earth_menhir_rise")),
        entry("tithe",List.of("matter_knock","arcane_stamp_burst","void_collect_suck","arcane_great_bell"))
    );

    static TrialSound toll(long elapsed) {
        return switch((int)(elapsed/20)) {
            case 1 -> TOLL_ONE;
            case 2 -> TOLL_TWO;
            case 3 -> TOLL_THREE;
            default -> TOLL_LAST;
        };
    }

    static void field(ServerLevel level,Mob boss,EncounterExchange exchange,
                      EncounterExchange.@Nullable Contact release) {
        boolean opening=release==null;
        int note=opening?0:release.index()+1;
        var notes=FIELDS.get(exchange.pattern().clip());
        SoundEvent sound=notes!=null && note>=0 && note<notes.size()
            ?WildercordSounds.kit(notes.get(note)):null;
        if(sound==null) sound=opening?SoundEvents.BELL_BLOCK:SoundEvents.GENERIC_EXPLODE.value();
        // advance() can already have armed the next target by the time this
        // release is emitted. Only Contact holds the geometry just discharged.
        var cue=opening?exchange.warningCue():release.cue();
        float pitch=boss instanceof NyxaraBoss?1.08F:boss instanceof KharvokBoss?.93F:.98F;
        emit(level,boss,source(cue),sound,SoundSource.HOSTILE,opening?1.3F:1.5F,pitch);
    }

    /** Localize single sweeps midway along their lane. Rings and groups of
     * spokes resonate from their common mark, never once per victim or ray. */
    static Vec3 source(StrikeCue cue) {
        var areas=cue.field().areas();
        var area=areas.getFirst();
        double y=switch(area.height()) { case FLOOR -> .14; case HIGH -> 1.57; case FULL -> .86; };
        if(area instanceof StrikeField.Band ring) return cue.point(ring.x(),ring.z(),y);
        // The transverse lane of the hammer crack meets its stem halfway across.
        if((areas.size()==1 || cue.field()==TrialStroke.CRACK) && area instanceof StrikeField.Lane lane)
            return cue.point((lane.x()+lane.endX())*.5,(lane.z()+lane.endZ())*.5,y);
        return cue.point(0,0,y);
    }

    static String voiceKey(TrialScore score,String role) {
        return score.name().toLowerCase(Locale.ROOT)+"_"+role;
    }

    static @Nullable SoundEvent voice(TrialScore score,String role,@Nullable SoundEvent fallback) {
        var sound=WildercordSounds.kit(voiceKey(score,role));
        return sound!=null?sound:fallback;
    }

    /** Preserve Minecraft's hurt and death admission. Only registered voice
     * events move to the rig. Never dispatch a second client-local copy. */
    static boolean vocal(Mob boss,TrialScore score,@Nullable SoundEvent sound,float volume) {
        if(sound==null || sound!=voice(score,"breath",null) && sound!=voice(score,"hurt",null)
                && sound!=voice(score,"death",null)) return false;
        if(boss.level() instanceof ServerLevel level && !boss.isSilent()) {
            // At this point a death sound is legitimate even when health is zero.
            var at=TrialLandmark.body(boss);
            level.playSound(null,at.x,at.y,at.z,sound,SoundSource.HOSTILE,volume,1+drift(boss));
        }
        return true;
    }

    static void rise(ServerLevel level,Mob boss,TrialScore score,SoundEvent fallback) {
        var sound=voice(score,"rise",fallback);
        if(sound!=null) emit(level,boss,TrialLandmark.body(boss),sound,SoundSource.HOSTILE,1.3F,1F);
    }

    void call(ServerLevel level,Mob boss,SoundEvent fallback) {
        at(level,boss,TrialLandmark.body(boss),fallback);
    }

    void at(ServerLevel level,Mob boss,Vec3 point,SoundEvent fallback) {
        emit(level,boss,point,sound(fallback),SoundSource.HOSTILE,volume,pitch);
    }

    void station(ServerLevel level,Mob boss,BlockPos pos,SoundEvent fallback) {
        emit(level,boss,Vec3.atCenterOf(pos),sound(fallback),SoundSource.BLOCKS,volume,pitch);
    }

    private SoundEvent sound(SoundEvent fallback) {
        var sound=WildercordSounds.kit(key);
        return sound!=null?sound:fallback;
    }

    private static void emit(ServerLevel level,Mob boss,Vec3 at,SoundEvent sound,SoundSource category,
                             float volume,float pitch) {
        if(boss.isSilent() || !boss.isAlive()) return;
        level.playSound(null,at.x,at.y,at.z,sound,category,volume,pitch+drift(boss));
    }

    private static float drift(Mob boss) {
        return ((boss.getUUID().hashCode() & 15)-7.5F)*.003F;
    }
}
