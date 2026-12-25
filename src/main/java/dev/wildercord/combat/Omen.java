package dev.wildercord.combat;

import dev.wildercord.cast.Sigils;
import dev.wildercord.content.LightOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.combat.StrikeField.Height;

/**
 * The world reacts to a committed strike. Send one bounded description for
 * each occupied area instead of a storm of individual particles. The field
 * supplies the actual radii, orientation and gaps. Only the client touches
 * surface textures. Warnings never replace blocks, even for a single tick.
 * The ordinal is part of the wire format. Append new materials at the end.
 */
public enum Omen {
    FAULT, MAGMA, RIVET, SLAG, PINCER, VENT,
    ECLIPSE, METEOR, MOTH, SILK, MOON,
    GILT, VERDICT, BELL, SPIRE, TITHE,
    SURGE, MAELSTROM, JAWS, LURE, NET, BREACH, FIN,
    KILN, CINDER, CHAIN, INK, FOLIO, QUILL, TIME, BLOOM, ICE, STATIC,
    SHADE, SAND, GALE, TIDE, ANVIL, STAR, PETAL, BRIAR, BONE,
    VENOM, SPORE, RIFT, CRYSTAL, BLOOD, OATH, SUN, HOUND, ASH, STORM,
    GRAVE, LANTERN, APPARITION, GOSSAMER,
    RESONANCE, CHIME, FLUE, GLAZE, SHERD,
    DUNE, OBSIDIAN, MAW, JUNGLE, VIPER,
    TAIGA, CLAW, CALDERA, WILLOW, HOARFROST,
    PAPER, HEARTH, SUZU, NIGHTFALL,
    KEEP, PENNON, SQUALL, AURORA,
    FISSURE, PLUNDER, VOTIVE, REFLECTION,
    MOWN, ROOTCUT, TAILSPIN, PAWFALL, RETRIEVE, CLOD, COLLAR, BAY, SCENT, FLANK;

    private static final Omen[] BY_ID=values();
    public static Omen material(LightOption packet) {
        int id=(int)packet.yaw();
        return id>=0 && id<BY_ID.length?BY_ID[id]:FAULT;
    }

    public static Omen of(LivingEntity owner,String clip) {
        return switch(clip) {
            case "anvil_shatter" -> MAGMA;
            case "riveter" -> RIVET;
            case "slag_walk" -> SLAG;
            case "shear_press" -> PINCER;
            case "bellows_burst" -> VENT;
            case "crescent_sever" -> ECLIPSE;
            case "starfall" -> METEOR;
            case "moon_shears" -> MOTH;
            case "silken_cage" -> SILK;
            case "lunar_dive" -> MOON;
            case "halberd_cleave" -> GILT;
            case "sentence" -> VERDICT;
            case "vespers" -> BELL;
            case "spires" -> SPIRE;
            case "tithe" -> TITHE;
            default -> switch(BuiltInRegistries.ENTITY_TYPE.getKey(owner.getType()).getPath()) {
                case "cinder_warden" -> KILN;
                case "archivist" -> FOLIO;
                case "kharvok" -> MAGMA;
                case "nyxara" -> MOTH;
                case "vaelkhor" -> GILT;
                case "mojito" -> HOUND;
                default -> FAULT;
            };
        };
    }

    public static Omen water(String clip) {
        return switch(clip) {
            case "maelstrom_spin" -> MAELSTROM;
            case "bite_lunge" -> JAWS;
            case "lantern_drop" -> LURE;
            case "ribbon_net" -> NET;
            case "breach" -> BREACH;
            case "tail_whip" -> FIN;
            default -> SURGE;
        };
    }

    public void path(ServerLevel level,Vec3 from,Vec3 to,double half,Height height,int color,int life,boolean hit) {
        send(level,LightOption.SCAR,from,to.subtract(from),half,height,color,life,hit);
    }

    /** A wedge of ground with a real blind side. Angles are measured
     * from its locked direction, including sectors crossing north. */
    public void fan(ServerLevel level,Vec3 at,Vec3 aim,double inner,double outer,double halfDegrees,
                    Height height,int color,int life,boolean hit) {
        if(halfDegrees<=0 || !Double.isFinite(halfDegrees) || !(aim.horizontalDistanceSqr()>0)) return;
        if(halfDegrees>=180) field(level,at,inner,outer,height,color,life,hit);
        else send(level,LightOption.FIELD,at,new Vec3(inner,Math.atan2(aim.z,aim.x),-Math.toRadians(halfDegrees)),
            outer,height,color,life,hit);
    }

    public void field(ServerLevel level,Vec3 at,double inner,double outer,Height height,int color,int life,boolean hit) {
        send(level,LightOption.FIELD,at,new Vec3(inner,0,0),outer,height,color,life,hit);
    }

    /** A kiln's blocked arcs are real openings. Two unsigned halves fit
     * exactly in two floats, including sector 31. */
    public static void kiln(ServerLevel level,Vec3 at,double inner,double outer,boolean[] sectors,int color,int life,boolean hit) {
        if(sectors.length!=32) throw new IllegalArgumentException("Expected 32 kiln sectors");
        int bits=0;
        for(int i=0;i<32;i++) if(sectors[i]) bits|=1<<i;
        if(bits!=0) KILN.send(level,LightOption.FIELD,at,new Vec3(inner,bits&65535,bits>>>16),
            outer,Height.FLOOR,color,life,hit);
    }

    /** A sandstorm has a passable strip down its forward half. */
    public static void sandstorm(ServerLevel level,Vec3 at,Vec3 aim,double gap,double radius,int color,int life,boolean hit) {
        SAND.send(level,LightOption.FIELD,at,new Vec3(0,Math.atan2(aim.z,aim.x),gap),
            radius,Height.FULL,color,life,hit);
    }

    public void tube(ServerLevel level,Vec3 from,Vec3 to,double radius,int color,int life,boolean hit) {
        send(level,LightOption.TUBE,from,to.subtract(from),radius,Height.FULL,color,life,hit);
    }

    public void shell(ServerLevel level,Vec3 at,double inner,double outer,int color,int life,boolean hit) {
        send(level,LightOption.SHELL,at,new Vec3(inner,0,0),outer,Height.FULL,color,life,hit);
    }

    private void send(ServerLevel level,int kind,Vec3 at,Vec3 extent,double width,Height height,int color,int life,boolean hit) {
        if(!Double.isFinite(at.lengthSqr())) return;
        var packet=new LightOption(kind,color&0xffffff,(float)extent.x,(float)extent.y,(float)extent.z,
            (float)width,ordinal(),height.ordinal(),hit?1:0,Math.clamp(life,2,160));
        if(valid(packet)) Sigils.send(level,packet,at);
    }

    /** A short lease for monster spells that turn during anticipation.
     * Replacements share one clock, even while their footprints move.
     * The ground clears on its own if the caster dies or gets interrupted. */
    public static final int REFRESH=4;

    public static int windAge(LightOption packet) {
        if(!packet.warning() || !(packet.roll()<0))return 0;
        return Math.clamp(Math.round(-packet.roll())-1,0,Math.clamp(packet.lifetime()-1,0,159));
    }

    public static int expires(LightOption packet) {
        int total=Math.clamp(packet.lifetime(),1,160);
        return packet.warning() && packet.roll()<0?Math.min(total,windAge(packet)+REFRESH):total;
    }

    public static boolean valid(LightOption packet) {
        if(!packet.warning() || !Float.isFinite(packet.width()+packet.a()+packet.b()+packet.c()
                +packet.yaw()+packet.pitch()+packet.roll())
            || packet.width()<=0 || packet.width()>64 || packet.lifetime()<1 || packet.lifetime()>160)
            return false;
        if(!packet.stretch()) return packet.a()>=0 && packet.a()<packet.width();
        double length=new Vec3(packet.a(),packet.b(),packet.c()).lengthSqr();
        return length>.000001 && length<=96*96;
    }
}
