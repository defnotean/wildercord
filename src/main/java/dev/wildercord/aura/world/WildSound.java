package dev.wildercord.aura.world;

import dev.wildercord.cast.EncounterHearing;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** The noises of the body are distinct from an admitted collision.
 * Each row starts with its own warning. The other entries follow the
 * authored beats in order. A shorter phase simply stops at its last beat. */
enum WildSound {
    STAG("ashen_stag",1.065F,3.69F,Map.of(
        AshenStagRules.TOSS,List.of(
            call("jaw","aura_ashen_stag_snort",1.17F),
            call("antler_left","matter_snap",1.08F),
            call("antler_right","aura_ashen_stag_gore",.91F)),
        AshenStagRules.BUCK,List.of(
            call("hoof_left1","aura_ashen_stag_paw",1.08F),
            early("hoof_right1","aura_ashen_stag_kick",1,1),
            field("aura_ashen_stag_smoulder",.92F)),
        AshenStagRules.REAR,List.of(
            call("jaw","aura_ashen_stag_bellow",1.18F),
            call("hoof_left0","aura_ashen_stag_stomp",.86F),
            field("yard_fault",.86F),
            field("matter_coal",1.08F)))),
    WYRM("frost_wyrmling",.99F,3.67F,Map.of(
        FrostWyrmlingRules.BITE,List.of(
            call("jaw","aura_frost_wyrmling_snarl",1.08F),
            call("horn_left","matter_crunch",1.12F),
            early("jaw","aura_frost_wyrmling_bite",1.09F,1),
            field("aura_frost_wyrmling_frost",.96F)),
        FrostWyrmlingRules.TAIL,List.of(
            call("tail3","aura_frost_wyrmling_frost",.83F),
            early("tail3","aura_frost_wyrmling_tail",1.02F,5),
            call("wrist_right","matter_gust",.98F),
            field("matter_shard",1.06F)),
        FrostWyrmlingRules.GALE,List.of(
            call("throat","aura_frost_wyrmling_breath",1.05F),
            call("wrist_left","aura_frost_wyrmling_wing",.88F),
            call("wrist_right","matter_snap",.94F),
            call("jaw","matter_gust",1.13F),
            field("aura_frost_wyrmling_frost",1.17F)),
        FrostWyrmlingRules.LANCES,List.of(
            call("jaw","aura_frost_wyrmling_roar",1.07F),
            field("aura_frost_wyrmling_lance",1.08F),
            field("matter_crunch",.97F),
            field("matter_shard",.89F)))),
    MATRON("hollow_matron",.805F,3.2F,Map.of(
        HollowMatronRules.BITE,List.of(
            call("head","aura_hollow_matron_chitter",1.06F),
            call("palp_left","aura_hollow_matron_tear",.86F),
            early("fang_right","aura_hollow_matron_bite",1.13F,2),
            call("tip_left0","aura_hollow_matron_land",.84F)),
        HollowMatronRules.SCYTHE,List.of(
            call("head","aura_hollow_matron_hiss",1.16F),
            early("tip_left0","aura_hollow_matron_sweep",.91F,3),
            call("tip_right0","aura_hollow_matron_skitter",.96F),
            field("aura_hollow_matron_tear",1.16F)),
        HollowMatronRules.BRISTLE,List.of(
            call("chapel","aura_hollow_matron_creak",1.17F),
            call("brood0","aura_hollow_matron_spit",1.16F),
            call("brood6","aura_hollow_matron_tear",.89F),
            call("chapel","aura_hollow_matron_hiss",.87F)))),
    GRAVE("gravekeeper",.98F,4.12F,Map.of(
        SwordTombRules.SWEEP,List.of(
            call("spade","aura_tomb_sweep_ready",1.07F),
            call("spade","aura_tomb_sweep",.88F),
            call("chain_right","yard_plates",.81F)),
        SwordTombRules.THRUST,List.of(
            call("spade","aura_tomb_thrust_ready",.97F),
            call("spade","aura_tomb_thrust",1.06F),
            field("yard_fault",.94F)),
        SwordTombRules.HEEL,List.of(
            call("fist_right","aura_tomb_brace",1.14F),
            field("matter_slam",.83F),
            call("spade","aura_tomb_sweep",1.16F)),
        SwordTombRules.RITE,List.of(
            call("censer","matter_chime",.81F),
            field("matter_warp",.92F),
            field("matter_roll",.84F)))),
    LANTERN("lantern_bearer",LanternCarry.SIZE,4.6F,Map.of(
        LanternBearerRules.REAP,List.of(
            call("palm_right","yard_grip",.86F),
            early("staff","aura_lantern_bearer_reap",1.12F,5),
            call("beacon","aura_lantern_bearer_hook",.94F),
            field("matter_fracture",1.09F)),
        LanternBearerRules.BACKSWEEP,List.of(
            call("beacon","aura_lantern_bearer_chain",1.08F),
            field("matter_flare",.94F),
            call("staff","matter_snap",.87F),
            call("staff","aura_lantern_bearer_slam",1.06F)),
        LanternBearerRules.FLARE,List.of(
            call("beacon","matter_wick",.87F),
            call("beacon","aura_lantern_bearer_burst",.88F),
            field("matter_ash",.91F),
            field("matter_spit",1.12F)),
        LanternBearerRules.BREATH,List.of(
            call("skull","matter_inhale",.84F),
            call("skull","matter_gust",.92F),
            call("beacon","matter_pyre",1.12F),
            call("skull","matter_warp",1.21F),
            field("aura_lantern_bearer_burst",1.13F))));

    /** Only audible movement can lead a beat. Onsets are measured from
     * the local recordings. The damage reaction always waits for a hit. */
    record Cue(String joint,String key,float pitch,int before) {}
    private static Cue call(String joint,String key,float pitch){return new Cue(joint,key,pitch,0);}
    private static Cue early(String joint,String key,float pitch,int before){return new Cue(joint,key,pitch,before);}
    private static Cue field(String key,float pitch){return call(null,key,pitch);}

    final String model;
    final float idle;
    final Map<Integer,List<Cue>> moves;
    private final float scale;
    private volatile CreatureLandmarks rig;

    WildSound(String model,float scale,float idle,Map<Integer,List<Cue>> moves){
        this.model=model;
        this.scale=scale;
        this.idle=idle;
        this.moves=moves;
    }

    EncounterPattern form(int move,boolean changed){
        return switch(this){
            case STAG->WildDance.glade(move,changed);
            case WYRM->Glacier.of(move,changed);
            case MATRON->WebDance.of(move,changed);
            case GRAVE->WildDance.tomb(move,changed?SwordTombRules.ROUSED_WINDUP:SwordTombRules.WINDUP);
            case LANTERN->Barrow.of(move,changed);
        };
    }

    Cue cue(int move,int index){
        var row=moves.get(move);
        return row!=null && index>=-1 && index+1<row.size()?row.get(index+1):null;
    }

    private static void include(Map<String,List<String>> manifest,String clip,Cue cue){
        if(cue==null || cue.joint==null)return;
        var joints=manifest.computeIfAbsent(clip,k->new java.util.ArrayList<>());
        if(!joints.contains(cue.joint))joints.add(cue.joint);
    }

    /** During attribute registration, only read the joints that actually
     * carry sound in each pose. A resource failure leaves the fight intact. */
    synchronized boolean prepare(){
        if(rig==null){
            var manifest=new LinkedHashMap<String,List<String>>();
            for(int move:moves.keySet()){
                include(manifest,"idle",cue(move,-1));
                for(boolean phase:new boolean[]{false,true}){
                    var form=form(move,phase);
                    if(form==null)continue;
                    for(int i=0;i<form.beats().size();i++)
                        include(manifest,form.clip(form.contact(i)),cue(move,i));
                }
            }
            rig=new CreatureLandmarks(model,scale,idle,manifest);
        }
        return rig.ready();
    }

    /** A travelling ring must speak from its active band, not its safe
     * middle. The winter court uses the same first tooth and inside ring
     * centreline as growLances. The silk cross speaks at the frozen mark. */
    private Vec3 ground(int move,StrikeCue cue){
        var area=cue.field().areas().getFirst();
        if(area instanceof StrikeField.Fan fan){
            double r=fan.inner()+.28*(fan.outer()-fan.inner());
            return cue.point(fan.x()+fan.across()*r,fan.z()+fan.along()*r,.12);
        }
        if(area instanceof StrikeField.Lane lane){
            if(this==MATRON)return cue.origin().add(0,1.12,0);
            // Leave room for eighth-block packet quantisation at the
            // convergence of the two frozen wakes.
            double f=this==WYRM && move==FrostWyrmlingRules.LANCES?.05:this==LANTERN?.29:.965;
            return cue.point(lane.x()+f*(lane.endX()-lane.x()),lane.z()+f*(lane.endZ()-lane.z()),.16);
        }
        if(area instanceof StrikeField.Band band){
            double r=band.inner()==0?0:band.inner()+.15*(band.outer()-band.inner());
            if(this==WYRM && move==FrostWyrmlingRules.LANCES)
                return cue.point(band.x()+band.outer()*.54,band.z(),.18);
            return cue.point(band.x(),band.z()+r,.13);
        }
        return cue.origin().add(0,.18,0);
    }

    Vec3 source(int move,Cue cue,Vec3 body,float yaw,int ticks,EncounterPattern form,int age,StrikeCue mark){
        if(cue.joint==null)return mark==null?body.add(0,1,0):ground(move,mark);
        if(rig==null)prepare();
        String clip=age==0?"idle":form.clip(age);
        float seconds=age==0?rig.idle(ticks):form.clipTime(age);
        // These two bones pivot about the grip. Follow the actual cutting
        // surface in local model pixels, including the crook's rotation.
        if(this==GRAVE && cue.joint.equals("spade"))
            return body.add(rig.point(clip,cue.joint,seconds,yaw,3.26F,15.015F,0));
        if(this==LANTERN && cue.joint.equals("staff"))
            return body.add(rig.point(clip,cue.joint,seconds,yaw,0,-33.63F,0));
        return body.add(rig.point(clip,cue.joint,seconds,yaw));
    }

    /** One persistent timbre per creature, with restrained variation.
     * The largest timing shift for the five-tick tail is below 10 ms. */
    private static float voice(Mob owner){
        return 1+((owner.getUUID().hashCode()&15)-7.5F)*.004F;
    }

    void open(ServerLevel level,Mob owner,int move){
        var cue=cue(move,-1);
        if(cue==null)return;
        var pos=source(move,cue,owner.position(),owner.yBodyRot,owner.tickCount,null,0,null);
        EncounterHearing.play(level,owner,pos,cue.key,1.52F,cue.pitch*voice(owner));
    }

    void play(ServerLevel level,Mob owner,int move,EncounterExchange action,
              EncounterExchange.Contact released,long elapsed){
        var form=action.pattern();
        int i=released==null?form.current(elapsed):released.index();
        var cue=cue(move,i);
        if(cue==null || (released==null)!=(cue.before>0) || elapsed!=form.contact(i)-cue.before)return;
        var mark=released==null?null:released.cue();
        var at=source(move,cue,owner.position(),owner.yBodyRot,owner.tickCount,form,(int)elapsed,mark);
        float gain=(float)(1.16+.38*Math.min(1,form.beats().get(i).share()));
        EncounterHearing.play(level,owner,at,cue.key,gain,cue.pitch*voice(owner));
    }

    /** One reaction for the first admitted victim per beat. Never
     * infer it from being inside a field or from a predicted collision. */
    void received(ServerLevel level,Mob owner,int move,LivingEntity victim,EncounterExchange.Contact contact){
        boolean coated=this==MATRON && (move==HollowMatronRules.BRISTLE ||
            move==HollowMatronRules.BITE && contact.index()==1);
        var key=coated?"aura_hollow_matron_splat":victim.getArmorValue()>=8?"yard_plates":"yard_check";
        float hit=(float)Math.min(1,contact.beat().share());
        EncounterHearing.play(level,owner,victim.getBoundingBox().getCenter(),key,.31F+.29F*hit,1.11F-.21F*hit);
    }
}
