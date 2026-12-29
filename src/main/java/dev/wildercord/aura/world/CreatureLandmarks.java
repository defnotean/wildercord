package dev.wildercord.aura.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** A few pivots from the actual server resources. Pose data is optional
 * for sound and never participates in damage, movement or goal selection. */
final class CreatureLandmarks {
    private final float scale,period;
    private final List<String> clips;
    private final Map<String,List<String>> parts;
    private final OathSteel pose;

    CreatureLandmarks(String model,float size,float idle,Map<String,List<String>> joints){
        scale=size;
        period=idle;
        parts=Map.copyOf(joints);
        clips=new ArrayList<>(parts.keySet());
        var manifest=new HashMap<Integer,List<String>>();
        for(int i=0;i<clips.size();i++)manifest.put(i,parts.get(clips.get(i)));
        OathSteel sample=null;
        try{
            sample=new OathSteel("overhaul",model,clips::get,manifest);
        }catch(RuntimeException absent){
            System.getLogger(CreatureLandmarks.class.getName()).log(System.Logger.Level.WARNING,
                "Using resting sound positions for "+model,absent);
        }
        pose=sample;
    }

    boolean ready(){return pose!=null;}
    float idle(int ticks){return ticks/20F%period;}

    /** A sound at a moving joint can be heard even when an arena wall
     * has cut the owner's step short. Always add this to its real origin. */
    Vec3 point(String clip,String joint,float seconds,float yaw){
        return point(clip,joint,seconds,yaw,0,0,0);
    }
    Vec3 point(String clip,String joint,float seconds,float yaw,float x,float y,float z){
        if(pose==null || !parts.getOrDefault(clip,List.of()).contains(joint))
            return new Vec3(0,1.44,0);
        var p=pose.joint(clips.indexOf(clip),joint,yaw,seconds).transformPosition(x,y,z,new Vector3f());
        return new Vec3(p.x*scale,p.y*scale,p.z*scale);
    }
}
