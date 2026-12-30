package dev.wildercord.aura.world;

import dev.wildercord.cast.EncounterHearing;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.monster.TimberMotion;
import dev.wildercord.monster.TimberRake;
import dev.wildercord.monster.TimbermaulBear;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.monster.TimbermaulRules.*;

/** The old bear's breath follows the jaw. A passing claw, a tree
 * landing across the trail and a body blow are three different sounds.
 * Keep rear feet and rolling trunks in their own part of the field. */
public final class TimberSound {
    private TimberSound(){}
    private static volatile CreatureLandmarks rig;
    private static final List<String> PARTS=List.of("jaw","paw_left","paw_right","heel_left","heel_right","hump");
    public static synchronized boolean prepare(){
        if(rig==null){
            var manifest=new LinkedHashMap<String,List<String>>();
            manifest.put("idle",PARTS);
            for(int i=1;i<=22;i++)manifest.put("m"+i,PARTS);
            rig=new CreatureLandmarks("timbermaul_bear",TimberRake.SCALE,3.44F,manifest);
        }
        return rig.ready();
    }
    static float pitch(UUID who){
        return 1+((who.hashCode()&63)-31.5F)*.0021F;
    }

    private static Vec3 point(String clip,float t,String joint,float yaw){
        return switch(joint){
            case "jaw"->rig.point(clip,joint,t,yaw,0,-1.5F,-8.5F);
            case "paw_left","paw_right"->rig.point(clip,joint,t,yaw,0,-5,-6);
            default->rig.point(clip,joint,t,yaw);
        };
    }
    static Vec3 socket(Vec3 base,float yaw,int tick,TimberMotion pose,String joint){
        if(rig==null)prepare();
        var offset=point("idle",rig.idle(tick),joint,yaw);
        if(pose.weight()>0)offset=offset.lerp(point(pose.clip(),pose.time(),joint,yaw),pose.weight());
        return base.add(offset.x,Math.max(.12,offset.y),offset.z);
    }
    public static Vec3 at(TimbermaulBear bear,String joint){
        var pose=TimberMotion.read(bear.move(),bear.side(),bear.tell(),bear.since(0),bear.roused());
        return socket(bear.position(),bear.yBodyRot,bear.tickCount,pose,joint);
    }
    public static void play(ServerLevel level,TimbermaulBear owner,Vec3 source,String key,float gain,float rate){
        float identity=key.startsWith("timbermaul_")?pitch(owner.getUUID()):1;
        EncounterHearing.play(level,owner,source,key,gain,rate*identity);
    }

    public static String footing(BlockState state){
        return SandmawSound.material(state);
    }

    public record Call(String key,float gain,float rate){}
    private static Call call(String key,float gain,float rate){return new Call("timbermaul_"+key,gain,rate);}
    public static Call warn(int move){
        return switch(move){
            case RAKE->call("effort",.85F,1.14F);
            case SNAP->call("breath",.91F,.97F);
            case CRUSH->call("growl",1.12F,.85F);
            case POUNCE->call("breath",1.09F,.83F);
            case CHARGE->call("bluff",1.21F,.86F);
            case LOG->new Call("matter_trunk",.97F,.84F);
            case DIG->new Call("matter_grains",.96F,.81F);
            case HUG->call("growl",1.21F,1.12F);
            case FELL->new Call("matter_strain",1.07F,.77F);
            case REND->call("bluff",1.12F,1.18F);
            case SPORES->new Call("matter_leaves",1.12F,.88F);
            case CROSSING->new Call("matter_snap",1.08F,.76F);
            case SCATTER->call("effort",1.08F,.86F);
            default->throw new IllegalArgumentException("Not an attacking move "+move);
        };
    }
    public static void warn(ServerLevel level,TimbermaulBear bear){
        var cue=warn(bear.move());
        String at=switch(bear.move()){
            case LOG,FELL->"paw_left";
            case DIG->"heel_right";
            case SPORES,CROSSING->"hump";
            default->"jaw";
        };
        play(level,bear,at(bear,at),cue.key,cue.gain,cue.rate*(bear.roused()?1.07F:1));
    }

    static String beat(int move,int index){
        return switch(move){
            case FELL->index==0?"matter_trunk":index==1?"matter_leaves":"matter_roll";
            case REND->index==2?"timbermaul_bite":"timbermaul_claw";
            case SPORES->index==0?"matter_billow":index==1?"matter_crunch":"matter_vine";
            case CROSSING->index==0?"matter_wood":index==1?"matter_fracture":"matter_trunk";
            case SCATTER->index==0?"matter_crush":index==1?"matter_grains":"matter_leaves";
            default->throw new IllegalArgumentException("Not a windthrow move "+move);
        };
    }

    /** The branch may have been marked on its target several beats ago.
     * Keep the impact on that mark even if the target has left it. */
    static Vec3 mark(StrikeCue cue){
        var patch=cue.field().areas().getFirst();
        double y=patch.height()==StrikeField.Height.HIGH?1.71:.17;
        if(patch instanceof StrikeField.Lane l)
            return cue.point((l.x()+l.endX())*.5,(l.z()+l.endZ())*.5,y);
        if(patch instanceof StrikeField.Band b)return cue.point(b.x(),b.z(),y);
        return cue.origin().add(0,y,0);
    }
    public static void branch(ServerLevel level,TimbermaulBear bear,EncounterExchange.Contact hit){
        int move=bear.move(),i=hit.index();
        String key=beat(move,i);
        Vec3 origin=move==REND?at(bear,i==0?"paw_right":i==1?"paw_left":"jaw"):
            move==SPORES && i==0?at(bear,"hump"):mark(hit.cue());
        play(level,bear,origin,key,.76F+.28F*(float)hit.beat().share(),.88F+i*.102F);
    }
}
