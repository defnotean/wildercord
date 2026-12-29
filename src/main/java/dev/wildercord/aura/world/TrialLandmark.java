package dev.wildercord.aura.world;

import dev.wildercord.trials.KharvokBoss;
import dev.wildercord.trials.KharvokRules;
import dev.wildercord.trials.NyxaraBoss;
import dev.wildercord.trials.NyxaraRules;
import dev.wildercord.trials.TrialBoss;
import dev.wildercord.trials.TrialScore;
import dev.wildercord.trials.TrialStroke;
import dev.wildercord.trials.VaelkhorBoss;
import dev.wildercord.trials.VaelkhorRules;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The lip of Kharvok's chimney, the air displaced between Nyxara's two
 * wing ribs and the weight on Vaelkhor's clapper. Only sample a pose when
 * a sound actually starts. These markers are independent of all hit tests. */
public final class TrialLandmark {
    private TrialLandmark() {}
    private record Rig(OathSteel pose,float idle,float stride,Map<String,Vec3> soles) {}
    private static final Map<TrialScore,Optional<Rig>> RIGS=new ConcurrentHashMap<>();

    private static Optional<Rig> load(TrialScore score) {
        try {
            String name=score.name().toLowerCase(Locale.ROOT);
            var bones=switch(score) {
                case KHARVOK -> List.of("chimney");
                case NYXARA -> List.of("upper_left","upper_right");
                case VAELKHOR -> List.of("clapper");
            };
            Map<Integer,List<String>> manifest=new HashMap<>();
            for(int move=0;move<=8;move++) manifest.put(move,bones);
            if(score!=TrialScore.NYXARA) manifest.put(0,List.of(bones.getFirst(),TrialStroke.EDGE));
            if(score==TrialScore.KHARVOK)
                manifest.put(1,List.of("chimney","talon_left0","talon_right0"));
            var pose=new OathSteel("trials",name,switch(score) {
                case KHARVOK -> KharvokRules::moveKey;
                case NYXARA -> NyxaraRules::moveKey;
                case VAELKHOR -> VaelkhorRules::moveKey;
            },manifest);
            var clips=OathSteel.resource("animations/entity/trials/"+name+".animation.json").getAsJsonObject("animations");
            float idle=clips.getAsJsonObject("animation."+name+".idle").get("animation_length").getAsFloat();
            float stride=clips.getAsJsonObject("animation."+name+".stride").get("animation_length").getAsFloat();
            if(idle>0 && stride>0) return Optional.of(new Rig(pose,idle,stride,
                score==TrialScore.KHARVOK?soles():Map.of()));
        } catch(RuntimeException absent) {
            // Missing optional presentation data must never interrupt a trial.
            System.getLogger(TrialLandmark.class.getName()).log(System.Logger.Level.WARNING,
                "Using resting acoustic marker for "+score,absent);
        }
        return Optional.empty();
    }

    /** Derive contact points from the lowest corners of the bundled claws.
     * A slimmer replacement leg may have a completely different local pivot. */
    private static Map<String,Vec3> soles() {
        var bones=OathSteel.resource("models/entity/trials/kharvok.geo.json")
            .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        var points=new HashMap<String,Vec3>();
        for(var entry:bones) {
            var bone=entry.getAsJsonObject();
            String name=bone.get("name").getAsString();
            if(!name.equals("talon_left0") && !name.equals("talon_right0")) continue;
            var mesh=OathSteel.mesh(bone,OathSteel.vec(bone.get("pivot")),List.of(name));
            var corners=mesh.vertices();
            float y=Float.POSITIVE_INFINITY;
            for(int i=1;i<corners.length;i+=3) y=Math.min(y,corners[i]);
            int count=0;
            var sum=Vec3.ZERO;
            for(int i=0;i<corners.length;i+=3) if(corners[i+1]<=y+.001F) {
                sum=sum.add(corners[i],corners[i+1],corners[i+2]);
                count++;
            }
            if(count>0) points.put(name,sum.scale(1.0/count));
        }
        return Map.copyOf(points);
    }

    /** Called once during guardian attribute registration. First combat contact
     * must not have to open JSON resources on the server tick. */
    public static boolean prepare(TrialScore score) {
        return RIGS.computeIfAbsent(score,TrialLandmark::load).isPresent();
    }

    /** On the very first warning frame the renderer is still showing the
     * idle arm. Do not jump the intake forward to the loaded attack pose. */
    public static Vec3 ready(Mob boss,TrialStroke weapon,float yaw) {
        var score=weapon==TrialStroke.HAMMER?TrialScore.KHARVOK:TrialScore.VAELKHOR;
        var rig=RIGS.computeIfAbsent(score,TrialLandmark::load).orElse(null);
        if(rig==null) return boss.getBoundingBox().getCenter();
        var point=rig.pose.leading(0,TrialStroke.EDGE,yaw,boss.tickCount/20F%rig.idle);
        return boss.position().add(point);
    }

    /** Kharvok has six feet. Localize each existing stride beat to a planted
     * claw, without scheduling a sound for every moving joint. */
    public static Vec3 talon(KharvokBoss boss) {
        return boss.position().add(foot(boss.yBodyRot,boss.tickCount));
    }

    static Vec3 foot(float yaw,float ticks) {
        var rig=RIGS.computeIfAbsent(TrialScore.KHARVOK,TrialLandmark::load).orElse(null);
        if(rig==null) return Vec3.ZERO;
        // The front claws lead alternating tripods. Sample the centre of
        // the bottom face, not a more distant corner of the raised joint.
        float phase=ticks/20F%rig.stride;
        if(rig.soles.size()!=2) return Vec3.ZERO;
        var left=sole(rig,"talon_left0",yaw,phase);
        var right=sole(rig,"talon_right0",yaw,phase);
        var p=left.y<=right.y?left:right;
        return new Vec3(p.x,p.y,p.z);
    }

    private static Vector3f sole(Rig rig,String name,float yaw,float phase) {
        var p=rig.soles.get(name);
        return rig.pose.joint(1,name,yaw,phase)
            .transformPosition((float)p.x,(float)p.y,(float)p.z,new Vector3f());
    }

    /** World origin follows the same collision-limited stride as the actual boss. */
    public static Vec3 body(Mob boss) {
        if(!(boss instanceof TrialBoss trial)) return boss.getBoundingBox().getCenter();
        int move=trial.move();
        float elapsed=trial.elapsed(0);
        float yaw=boss.yBodyRot;
        TrialScore score;
        if(boss instanceof KharvokBoss k) {
            score=TrialScore.KHARVOK;
            if(move==KharvokRules.ANVIL_SHATTER) {
                yaw=k.aimYaw();
                if(boss.isAlive()) elapsed=TrialStroke.HAMMER.recoil(elapsed,k.strokeLimit());
            }
        } else if(boss instanceof VaelkhorBoss v) {
            score=TrialScore.VAELKHOR;
            if(move==VaelkhorRules.HALBERD_CLEAVE) {
                yaw=v.aimYaw();
                if(boss.isAlive()) elapsed=TrialStroke.HALBERD.recoil(elapsed,v.strokeLimit());
            }
        } else if(boss instanceof NyxaraBoss) score=TrialScore.NYXARA;
        else return boss.getBoundingBox().getCenter();
        return boss.position().add(offset(score,move,yaw,boss.tickCount,elapsed));
    }

    static Vec3 rest(TrialScore score,float yaw) {
        // Rest heights and offsets in the authored rig's sixteenths.
        var p=switch(score) {
            case KHARVOK -> new Vec3(0,50.9,0);
            case NYXARA -> new Vec3(0,42.74,.7);
            case VAELKHOR -> new Vec3(0,36.69,-10.82);
        };
        return p.scale(1.0/16).yRot((float)Math.toRadians(180-yaw));
    }

    /** Use exact rig samples during each action. During the brief cross-fades
     * interpolate the two world-space points without building a blended mesh. */
    static Vec3 offset(TrialScore score,int move,float yaw,float ticks,float elapsed) {
        var rig=RIGS.computeIfAbsent(score,TrialLandmark::load).orElse(null);
        if(rig==null || move<0 || move>8) return rest(score,yaw);
        int base=move==1?1:0;
        float idle=ticks/20F%(base==1?rig.stride:rig.idle);
        if(move<2 || elapsed<=0) return node(rig.pose,score,base,yaw,idle);
        float time,weight;
        var pattern=score.pattern(move);
        if(pattern!=null) {
            time=pattern.clipTime(elapsed);
            weight=pattern.weight(elapsed);
        } else if(move==2) {
            var stroke=score==TrialScore.KHARVOK?TrialStroke.HAMMER:TrialStroke.HALBERD;
            time=stroke.time(elapsed);
            weight=stroke.weight(elapsed);
        } else {
            int tell=move==3?16:switch(score) {
                case KHARVOK -> KharvokRules.MELTDOWN_TELL_TICKS;
                case NYXARA -> NyxaraRules.ECLIPSE_TELL_TICKS;
                case VAELKHOR -> VaelkhorRules.CATACLYSM_TELL_TICKS;
            };
            time=elapsed<tell?elapsed/tell:1+(elapsed-tell)/20F;
            weight=Math.min(1,elapsed/3);
        }
        var at=node(rig.pose,score,move,yaw,time);
        if(weight<.999F) at=node(rig.pose,score,base,yaw,idle).lerp(at,weight);
        return Double.isFinite(at.lengthSqr())?at:rest(score,yaw);
    }

    private static Vec3 node(OathSteel pose,TrialScore score,int clip,float yaw,float time) {
        var p=switch(score) {
            case KHARVOK -> pose.joint(clip,"chimney",yaw,time).transformPosition(0,13.9F,0,new Vector3f());
            case NYXARA -> {
                var left=pose.joint(clip,"upper_left",yaw,time).transformPosition(-12,.8F,-.3F,new Vector3f());
                var right=pose.joint(clip,"upper_right",yaw,time).transformPosition(12,.8F,-.3F,new Vector3f());
                yield left.lerp(right,.5F);
            }
            case VAELKHOR -> pose.joint(clip,"clapper",yaw,time).transformPosition(0,-4.42F,0,new Vector3f());
        };
        return new Vec3(p.x,p.y,p.z);
    }
}
