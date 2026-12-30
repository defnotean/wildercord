package dev.wildercord.client.render;

import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.StreetGlance;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.WeakHashMap;

/** Keep the hands and the working pose. Eyes arrive ahead of the neck,
 * then the shoulders catch up. Release the glance over a few frames. */
record VisitorGaze(Vec3 relative,float bearing,float time,int seed,boolean seated,float fade) {
    static final RenderStateDataKey<VisitorGaze> KEY=RenderStateDataKey.create(()->"wildercord:visitor_gaze");

    // Render thread only. No references back to actors, clients or levels.
    private record Last(VisitorGaze pose,float age){}
    private static final WeakHashMap<OathholdCitizen,Last> last=new WeakHashMap<>();

    private static float ease(float x){
        x=Mth.clamp(x,0F,1F);
        return x*x*(3-2*x);
    }
    static float turn(long signal,float age,float actual){
        float start=StreetGlance.bearing(signal);
        if(StreetGlance.seated(signal))return start;
        return Mth.rotLerp(ease(age/7),start,actual);
    }
    static void capture(OathholdCitizen resident,LivingEntityRenderState v,float partial){
        long signal=resident.streetGlance();
        if(signal==0 && last.isEmpty())return;
        if(v.distanceToCameraSq>36*36)return;
        if(signal!=0 && resident.level().getEntity(StreetGlance.visitor(signal)) instanceof Player guest
                && guest.isAlive() && !guest.isSpectator() && guest.distanceToSqr(resident)<42.25){
            var d=guest.getEyePosition(partial).subtract(resident.getPosition(partial));
            float age=StreetGlance.elapsed(signal,resident.level().getGameTime())+partial;
            float yaw=turn(signal,age,resident.getYRot(partial));
            var look=new VisitorGaze(d,yaw,age,resident.getUUID().hashCode(),StreetGlance.seated(signal),1F);
            last.put(resident,new Last(look,v.ageInTicks));
            v.setData(KEY,look);
            return;
        }
        var saved=last.get(resident);
        if(saved==null)return;
        float delta=v.ageInTicks-saved.age;
        if(delta<0 || delta>=7){
            last.remove(resident);
            return;
        }
        float mix=1-ease(delta/7);
        var p=saved.pose;
        v.setData(KEY,new VisitorGaze(p.relative,Mth.rotLerp(mix,v.bodyRot,p.bearing),p.time,p.seed,p.seated,mix));
    }

    record Focus(float yaw,float pitch,BedrockGeoRig.Shift eyes){}
    Focus aim(Matrix4f socket,float unit,float yaw,float pitch,float eyes){
        // Convert the listener's eyes to the sampled, already animated
        // head frame. Include the rotation of the eyes about the neck.
        Vector3f d=relative.toVector3f().rotateY((bearing-180)*Mth.DEG_TO_RAD).div(unit);
        new Matrix4f(socket).invert().transformPosition(d);
        float h=(float)Math.hypot(d.x,d.z);
        float side=h<.3F?0:(float)Math.atan2(d.x,-d.z)*Mth.RAD_TO_DEG;
        float height=(float)Math.asin(Math.min(1,eyes/Math.max(.01F,d.length())));
        float down=(height-(float)Math.atan2(d.y,h))*Mth.RAD_TO_DEG;

        // A visitor behind the bench gets a sideways glance. Ease to
        // neutral across the blind angle instead of switching shoulders.
        float peripheral=ease((180-Math.abs(side))/39);
        float beat=(time+(seed&15))%(111+(seed>>>4&31));
        float pause=ease((beat-83)/8)*ease((109-beat)/10);
        float attend=fade*(1-(seated?.81F:.18F)*pause);
        float neck=ease((time-1)/(5.3F+.24F*(seed&7)))*attend;
        float nod=3.8F*ease((time-9)/3)*ease((18-time)/6);
        float turn=Mth.lerp(neck,yaw,Mth.clamp(side*.94F,-54F,54F)*peripheral);
        float tilt=Mth.lerp(neck,pitch,Mth.clamp(down*.966F+nod,-42F,32F)*peripheral);
        float quick=ease(time/2)*attend*peripheral;
        float x=Mth.clamp((side-turn)*.015F,-.151F,.151F)*quick;
        float y=Mth.clamp((tilt-down)*.009F,-.076F,.076F)*quick;
        return new Focus(turn,tilt,new BedrockGeoRig.Shift("iris_track",x*eyes/3.23F,y*eyes/3.23F,0));
    }
}
