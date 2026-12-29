package dev.wildercord.aura.world;

import dev.wildercord.cast.EncounterHearing;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static dev.wildercord.aura.world.BellWardenRules.*;

/** Use the Bell-Warden's visible metals, the moving mouth of the bell
 * and the committed floor marks. No sound test can decide a hit. */
final class BelfrySound {
    private BelfrySound() {}

    enum Part {
        LEFT("knuckles_left"), RIGHT("knuckles_right"), SLEEVE("cuff_left"),
        TONGUE("tongue"), WATER("brine"), BRASS("bell"), SEAM(null), NET(null);
        final String bone;
        Part(String name){bone=name;}
    }

    enum Note {
        LIFT(Part.TONGUE,"aura_bell_warden_gather",1.42F,1),
        ARM(Part.SLEEVE,"yard_plates",1.49F,.81F),
        ROPE(Part.RIGHT,"thalassor_net_pull",1.28F,.78F),
        BREATH(Part.WATER,"matter_pool",1.38F,1.12F),

        AIR(Part.TONGUE,"aura_bell_warden_swing",1.27F,1),
        FIST(Part.LEFT,"matter_snap",1.45F,.95F),
        WAKE(Part.RIGHT,"yard_undertow",1.54F,1.08F),
        HAUL(Part.WATER,"thalassor_net_close",1.29F,.84F),
        DRIVE(Part.TONGUE,"aura_bell_warden_hammer",1.56F,.91F),
        SPLIT(Part.SEAM,"yard_fault",1.43F,.86F),
        LODGE(Part.TONGUE,"aura_bell_warden_slam",1.48F,1.05F),
        FLING(Part.RIGHT,"yard_glance",1.59F,.79F),
        DRAW(Part.NET,"thalassor_net_close",1.51F,1.12F),
        UP(Part.TONGUE,"aura_bell_warden_ring",1.29F,1.17F),
        RING(Part.TONGUE,"aura_bell_warden_ring",1.42F,.91F),
        ANSWER(Part.BRASS,"matter_chime",1.31F,.79F),
        LAST(Part.BRASS,"aura_bell_warden_toll",1.55F,1.09F),

        GRIT(Part.TONGUE,"yard_scrape_stone",.89F,.81F),
        TUG(Part.SLEEVE,"yard_plates",.86F,.87F),
        LOOSE(Part.TONGUE,"matter_knock",1.16F,.84F);

        final Part part;
        final String key;
        final float volume,pitch;
        Note(Part part,String key,float volume,float pitch){
            this.part=part;
            this.key=key;
            this.volume=volume;
            this.pitch=pitch;
        }
    }

    private static final List<Note> ARM=List.of(Note.ARM,Note.FIST,Note.WAKE,Note.HAUL);
    private static final List<Note> BLOW=List.of(Note.LIFT,Note.DRIVE,Note.SPLIT,Note.LODGE);
    private static final List<Note> ROPE=List.of(Note.ROPE,Note.FLING,Note.DRAW,Note.UP);
    private static final List<Note> CHOIR=List.of(Note.BREATH,Note.RING,Note.ANSWER,Note.LAST);
    private static final List<String> ACTS=List.of("idle","stuck","m4","m12","m7","m5","m6",
        "m16","m15","m13","m14","m11","m18");
    private static final float SIZE=1.01F;
    private static final int WIND=4; // peak of the swing take is at 200 ms

    static Note note(int move,int index){
        var row=switch(move){
            case SWING -> ARM;
            case HAMMER -> BLOW;
            case LASH -> ROPE;
            case PEAL -> CHOIR;
            default -> List.<Note>of();
        };
        return index>=-1 && index+1<row.size()?row.get(index+1):null;
    }

    // Build once on the server attribute path. Each live sample evaluates
    // only the short chain to one joint. The renderer lives on the client.
    private record Rig(OathSteel pose,float period) {}
    private static final Rig RIG=load();
    static boolean prepare(){return RIG!=null;}
    private static Rig load(){
        try{
            String id="drowned_bell_warden";
            var parts=new ArrayList<String>();
            for(var p:Part.values())if(p.bone!=null)parts.add(p.bone);
            var manifest=new HashMap<Integer,List<String>>();
            for(int i=0;i<ACTS.size();i++)manifest.put(i,parts);
            var pose=new OathSteel("overhaul",id,ACTS::get,manifest);
            float period=OathSteel.resource("animations/entity/overhaul/"+id+".animation.json")
                .getAsJsonObject("animations").getAsJsonObject("animation."+id+".idle")
                .get("animation_length").getAsFloat();
            if(period>0)return new Rig(pose,period);
        }catch(RuntimeException absent){
            System.getLogger(BelfrySound.class.getName()).log(System.Logger.Level.WARNING,
                "Using resting sound positions for the Bell-Warden",absent);
        }
        return null;
    }

    static Vec3 offset(Part part,String clip,float yaw,float seconds){
        int index=ACTS.indexOf(clip);
        if(RIG==null || index<0 || part.bone==null)return new Vec3(0,2.35,0);
        // Centre of the bronze weight, 14.5 model pixels below the hinge.
        float y=part==Part.TONGUE?-14.5F:0;
        var p=RIG.pose.joint(index,part.bone,yaw,seconds).transformPosition(0,y,0,new Vector3f());
        return new Vec3(p.x*SIZE,p.y*SIZE,p.z*SIZE);
    }

    static Vec3 source(Part part,Vec3 body,float yaw,String clip,float seconds,StrikeCue cue){
        if(cue!=null && (part==Part.SEAM || part==Part.NET)){
            for(var area:cue.field().areas()){
                if(part==Part.SEAM && area instanceof StrikeField.Lane lane)
                    return cue.point(lane.x(),lane.z(),.09);
                if(part==Part.NET && area instanceof StrikeField.Band net)
                    return cue.point(net.x(),net.z(),.14);
            }
        }
        return body.add(offset(part,clip,yaw,seconds));
    }

    private static void at(ServerLevel level,DrownedBellWarden boss,Note sound,
                           String clip,float seconds,StrikeCue cue){
        if(sound==null)return;
        var at=source(sound.part,boss.position(),boss.yBodyRot,clip,seconds,cue);
        float pitch=sound.pitch*(boss.cracked()?1.045F:1F);
        EncounterHearing.play(level,boss,at,sound.key,sound.volume,pitch);
    }

    static void open(ServerLevel level,DrownedBellWarden boss){
        float t=RIG==null?0:boss.tickCount/20F%RIG.period;
        at(level,boss,note(boss.move(),-1),"idle",t,null);
    }

    static int swing(EncounterPattern form){return form.contact(0)-WIND;}

    static void air(ServerLevel level,DrownedBellWarden boss,EncounterPattern form,long elapsed){
        if(boss.move()==SWING && elapsed==swing(form))
            at(level,boss,Note.AIR,form.clip(elapsed),form.clipTime(elapsed),null);
    }

    static void release(ServerLevel level,DrownedBellWarden boss,EncounterPattern form,EncounterExchange.Contact hit){
        int frame=form.contact(hit.index());
        at(level,boss,note(boss.move(),hit.index()),form.clip(frame),form.clipTime(frame),hit.cue());
    }

    /** One body reaction per confirmed beat, even if a crowd entered it. */
    static void received(ServerLevel level,DrownedBellWarden boss,LivingEntity victim,EncounterExchange.Contact hit){
        String key=boss.move()==PEAL && hit.index()==0?"matter_breath":
            victim.getArmorValue()>=8?"yard_plates":"yard_check";
        float weight=(float)Math.min(1,hit.beat().share());
        float pitch=1.13F-weight*.27F+(boss.cracked()?.04F:0);
        EncounterHearing.play(level,boss,victim.getBoundingBox().getCenter(),key,.29F+weight*.28F,pitch);
    }

    /** The weight stays pinned while the cuff and shell strain at
     * .26, .61, 1.20 and 1.80 seconds. Keep the pauses between pulls. */
    static Note effort(int age){
        return switch(age){
            case 5,24 -> Note.TUG;
            case 12 -> Note.GRIT;
            case STUCK_TICKS -> Note.LOOSE;
            default -> null;
        };
    }

    static void stuck(ServerLevel level,DrownedBellWarden boss,int age){
        at(level,boss,effort(age),"stuck",age/20F,null);
    }
}
