package dev.wildercord.aura.world;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.aura.world.LanternBearerRules.*;

/** One clock for the bone, its hanging blue fire, the hook and the
 * airborne cage. This tracks presentation only. The attack fields and
 * projectile launch vectors remain authoritative in LanternBearer. */
public final class LanternCarry {
    private LanternCarry(){}
    public static final float SIZE=.94F;
    private static final double UNIT=SIZE/16;
    private static final Vec3 PIVOT=new Vec3(23.3,30.37,-10);
    public record Action(String clip,float seconds,float weight){}

    private static Action timed(String name,float ticks,int warning){
        int tell=Math.max(1,warning);
        float t=ticks<=0?0:ticks<tell?ticks/tell:1+(ticks-tell)/20F;
        return new Action(name,t,Math.clamp(ticks/3,0,1));
    }

    public static @Nullable Action motion(int move,float ticks,int tell,boolean roused){
        var form=Barrow.of(move,roused);
        if(form!=null)return new Action(form.clip(ticks),form.clipTime(ticks),form.weight(ticks));
        return switch(move){
            case DORMANT,RISE,WATCH,BED -> null;
            case SNAGGED -> new Action("snag",Math.clamp(ticks,0,SNAG_TICKS)/20F,1);
            case RECOVER -> new Action("open",.77F+.08F*(float)Math.sin(ticks*.3),Math.clamp(ticks/3,0,1));
            case LIGHTS_OUT -> ticks>SNUFF_TELL?
                timed("m4",Math.max(0,(ticks-SNUFF_TELL)%LIGHTS_ROUND-LIGHTS_GONE),LIGHTS_GLIMMER):
                timed("snuff",ticks,tell);
            case GRAVES -> timed("grave",ticks,tell);
            case WISPS -> timed("orbit",ticks,tell);
            case RITE -> timed("rite",ticks,tell);
            case HOOK -> timed("hook",ticks,tell);
            case SHOVEL -> roused && ticks>tell+1?
                timed("spade",ticks-tell-1,SHOVEL_AGAIN-1):timed("spade",ticks,tell);
            default -> timed("m"+move,ticks,tell);
        };
    }

    private record Key(float time,Vec3 center){}
    private record Path(Key[] keys,boolean loop,float duration){
        Vec3 at(float second){
            if(loop && duration>0)second%=duration;
            int lo=0,hi=keys.length;
            while(lo+1<hi){
                int k=(lo+hi)>>>1;
                if(keys[k].time<=second)lo=k;
                else hi=k;
            }
            if(hi==keys.length)return keys[lo].center;
            var a=keys[lo];
            var b=keys[hi];
            double t=Math.clamp((second-a.time)/(b.time-a.time),0,1);
            return a.center.lerp(b.center,t);
        }
    }

    // Only one root-relative channel is kept. Loading the body or
    // evaluating the whole skeleton on a dedicated server is unnecessary.
    private static final class Curves {
        static final Map<String,Path> ALL=read();
        private static Map<String,Path> read(){
            var book=OathSteel.resource("animations/entity/overhaul/lantern_bearer.animation.json")
                .getAsJsonObject("animations");
            var found=new HashMap<String,Path>();
            for(var entry:book.entrySet()){
                var anim=entry.getValue().getAsJsonObject();
                var track=anim.getAsJsonObject("bones").getAsJsonObject("beacon");
                if(track==null || !track.has("position"))continue;
                var points=track.getAsJsonObject("position");
                var keys=new Key[points.size()];
                int i=0;
                for(var frame:points.entrySet()){
                    var p=OathSteel.vec(frame.getValue());
                    keys[i++]=new Key(Float.parseFloat(frame.getKey()),PIVOT.add(p.x,p.y,p.z));
                }
                Arrays.sort(keys,Comparator.comparingDouble(Key::time));
                String name=entry.getKey();
                if(keys.length>0)found.put(name.substring(name.lastIndexOf('.')+1),new Path(keys,
                    anim.get("loop").getAsBoolean(),anim.get("animation_length").getAsFloat()));
            }
            return Map.copyOf(found);
        }
    }

    static Vec3 authored(String clip,float sec){
        var path=Curves.ALL.get(clip);
        return path==null?PIVOT:path.at(sec);
    }

    private static Vec3 held(@Nullable Action pose,boolean walking,float age){
        if(pose!=null && pose.weight>=1)return authored(pose.clip,pose.seconds);
        var home=authored(walking?"walk":"idle",age/20);
        return pose==null?home:home.lerp(authored(pose.clip,pose.seconds),pose.weight);
    }

    /** Express the existing world-space orbit in local model pixels.
     * Depart after the lift. Keep the exact orbit through the final wisp
     * and settle back onto the hanger before the action changes. */
    public static Vec3 orbit(Action pose,float ticks,int tell,boolean roused,float yaw){
        int last=tell+((roused?WISP_COUNT_ROUSED:WISP_COUNT)-1)*WISP_EVERY;
        double blend=Math.clamp(Math.min((ticks-3)/5,(last+4-ticks)/4),0,1);
        if(blend<=0)return Vec3.ZERO;
        double angle=ticks*.9-Math.toRadians(yaw);
        var target=new Vec3(-Math.cos(angle)*1.1,4.1,-Math.sin(angle)*1.1).scale(1/UNIT);
        return target.subtract(authored(pose.clip,pose.seconds)).scale(blend*blend*(3-2*blend));
    }

    static Vec3 offset(int move,float ticks,int tell,boolean roused,float yaw,boolean walking,float age){
        var pose=motion(move,ticks,tell,roused);
        var p=held(pose,walking,age);
        if(move==WISPS && pose!=null)p=p.add(orbit(pose,ticks,tell,roused,yaw));
        double angle=Math.toRadians(yaw);
        double c=Math.cos(angle),s=Math.sin(angle);
        return new Vec3((-c*p.x+s*p.z)*UNIT,p.y*UNIT-3.23*(1-rise(move,ticks)),(-s*p.x-c*p.z)*UNIT);
    }
}
