package dev.wildercord.aura.world;

import dev.wildercord.cast.EncounterHearing;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.monster.FaultSands;
import dev.wildercord.monster.SandmawWyrm;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.monster.SandmawRules.*;

/** Keep the call at the moving mouth, the displaced material at the
 * frozen strike, and the reaction at an admitted victim. The grit
 * nozzle and hold position already have authoritative server sockets. */
public final class SandmawSound {
    private SandmawSound(){}

    record Note(String sound,String joint,float pitch){}
    private static Note voice(String name,String joint,float pitch){return new Note("sandmaw_"+name,joint,pitch);}
    private static Note ground(String name,float pitch){return new Note("matter_"+name,null,pitch);}

    /** Preparation followed by the committed beats of each carapace.
     * Mouth, flipping plates, left and right hooks, and shed material. */
    static final Map<String,List<Note>> STEPS=Map.of(
        "tusk_fault",List.of(voice("breath","throat",.92F),
            voice("bite","cowl",.85F),ground("slam",.89F)),
        "jawbreaker",List.of(voice("breath","cowl",1.14F),
            voice("bite","cowl",1.11F),voice("bite","throat",.82F),ground("fracture",1.07F)),
        "spine_crown",List.of(voice("quills","back",.81F),
            voice("quills","cowl",1.09F),ground("shard",1.18F)),
        "porcupine",List.of(voice("quills","throat",1.06F),
            voice("quills","cowl",.94F),voice("quills","back",1.2F),ground("shatter",.92F)),
        "cast_skin",List.of(voice("breath","throat",.84F),
            ground("crush",.82F),voice("quills","back",1.08F)),
        "iron_moult",List.of(voice("quills","back",.95F),
            ground("crush",1.04F),voice("quills","back",1.15F),ground("shard",.86F)),
        "half_turn",List.of(voice("breath","tusk_3",1.08F),
            voice("bite","tusk_3",1.08F),voice("bite","tusk_0",.93F)),
        "four_hooks",List.of(voice("breath","tusk_0",1.12F),
            voice("bite","tusk_0",1.14F),voice("bite","tusk_3",.92F),ground("slam",1.11F)),
        "scree_fall",List.of(voice("quills","cowl",.89F),
            ground("shatter",.91F),ground("scree",.94F)),
        "dune_break",List.of(voice("quills","cowl",1.16F),
            ground("shard",1.12F),ground("scree",1.07F),ground("shatter",.91F)));

    private static volatile CreatureLandmarks rig;

    static Note note(EncounterPattern form,int i){
        var notes=STEPS.get(form.clip());
        return notes==null || i< -1 || i+1>=notes.size()?null:notes.get(i+1);
    }

    public static synchronized boolean prepare(){
        if(rig==null){
            var manifest=new LinkedHashMap<String,List<String>>();
            manifest.put("idle",new ArrayList<>(List.of("cowl")));
            for(int move:PICKS)for(boolean hot:List.of(false,true)){
                var form=FaultSands.of(move,hot);
                if(form==null)continue;
                for(int i=-1;i<form.beats().size();i++){
                    var note=note(form,i);
                    if(note==null || note.joint==null)continue;
                    var clip=i<0?"idle":form.clip(form.contact(i));
                    var joints=manifest.computeIfAbsent(clip,k->new ArrayList<>());
                    if(!joints.contains(note.joint))joints.add(note.joint);
                }
            }
            rig=new CreatureLandmarks("sandmaw_wyrm",.91F,3.12F,manifest);
        }
        return rig.ready();
    }

    private static Vec3 socket(Vec3 origin,float yaw,String clip,float time,String joint){
        // The central lip of the cowl sits forward of the neck pivot.
        // Measure the dorsal quill and the last tooth on each hook
        // from their mesh. The dorsal pivot lies under the sand.
        var offset=switch(joint){
            case "cowl"->rig.point(clip,joint,time,yaw,0,9.25F,-12);
            case "back"->rig.point(clip,joint,time,yaw,-40.106F,17.038F,38.014F);
            case "tusk_0"->rig.point(clip,joint,time,yaw,4.686F,-6.15F,-13.88F);
            case "tusk_3"->rig.point(clip,joint,time,yaw,-4.685F,-6.15F,-13.88F);
            default->rig.point(clip,joint,time,yaw);
        };
        return origin.add(offset.x,Math.max(.12,offset.y),offset.z);
    }

    public static Vec3 resting(SandmawWyrm owner){
        if(rig==null)prepare();
        return socket(owner.position(),owner.yBodyRot,"idle",rig.idle(owner.tickCount),"cowl");
    }

    static Vec3 source(Note note,Vec3 base,float yaw,int ticks,EncounterPattern form,int i,StrikeCue released){
        if(note.joint==null){
            if(released==null)return base.add(0,.12,0);
            var area=released.field().areas().getFirst();
            double y=area.height()==StrikeField.Height.HIGH?1.61:.14;
            if(area instanceof StrikeField.Band b){
                double r=b.inner()>0?b.inner()+.3*(b.outer()-b.inner()):0;
                return released.point(b.x(),b.z()+r,y);
            }
            if(area instanceof StrikeField.Lane l)
                return released.point(l.x()+.34*(l.endX()-l.x()),l.z()+.34*(l.endZ()-l.z()),y);
            return released.origin().add(0,y,0);
        }
        if(rig==null)prepare();
        return i<0?socket(base,yaw,"idle",rig.idle(ticks),note.joint):
            socket(base,yaw,form.clip(form.contact(i)),form.clipTime(form.contact(i)),note.joint);
    }

    public static void carapace(ServerLevel level,SandmawWyrm owner,EncounterPattern form,
                                EncounterExchange.Contact hit){
        int i=hit==null?-1:hit.index();
        var note=note(form,i);
        if(note==null)return;
        var at=source(note,owner.position(),owner.yBodyRot,owner.tickCount,form,i,hit==null?null:hit.cue());
        float gain=hit==null?1.12F:.81F+.32F*(float)Math.min(1,hit.beat().share());
        play(level,owner,at,note.sound,gain,note.pitch);
    }

    public static void play(ServerLevel level,SandmawWyrm owner,Vec3 source,String key,float gain,float pitch){
        float voice=key.startsWith("sandmaw_")?1+((owner.getUUID().hashCode()&31)-15.5F)*.002F:1;
        EncounterHearing.play(level,owner,source,key,gain,pitch*voice);
    }

    /** Reuse the blade's distinction between metallic fittings and
     * stone. Loose sand and breakable glass have a different response
     * when struck by a travelling jet. This never edits the block. */
    public static String material(BlockState state){
        var type=state.getSoundType();
        if(type==SoundType.GLASS)return "matter_shard";
        if(type==SoundType.SAND)return "matter_sand";
        var surface=MasterSound.material(state);
        if(surface==MasterSound.Detail.SCRAPE_METAL)return "matter_strike";
        if(surface==MasterSound.Detail.SCRAPE_WOOD)return "matter_wood";
        if(surface==MasterSound.Detail.SCRAPE_SOIL || type==SoundType.GRAVEL)return "matter_grains";
        if(surface==MasterSound.Detail.SCRAPE_STONE || type==SoundType.STONE || type==SoundType.DEEPSLATE)
            return "matter_crunch";
        return "matter_scree";
    }
}
