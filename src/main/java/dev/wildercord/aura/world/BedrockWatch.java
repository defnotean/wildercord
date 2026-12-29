package dev.wildercord.aura.world;

import dev.wildercord.aura.world.WatchWeapon.Action;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.GuardDetail;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** Sample the real combat choreography for clients that only render a
 * vanilla carrier. None of these points take part in damage admission. */
public final class BedrockWatch {
    private BedrockWatch(){}
    public enum Beat { READY, LOAD, STRIKE, SIGNAL, FALL_BACK }
    public record Frame(Beat beat,int tint,List<Vec3> offsets){}

    public static boolean active(Mob mob,UUID viewer){
        if(!mob.isAlive() || mob.isSleeping())return false;
        if(mob instanceof OathholdCitizen watch && watch.archetype()==Archetype.CITY_WATCHMAN){
            return watch.guardCue()!=0 || viewer.equals(GuardDetail.subject(mob));
        }
        return mob instanceof OathForm.Knight k && (k.move()>0 || viewer.equals(GuardDetail.subject(mob)));
    }

    public static @Nullable Frame read(Mob actor,UUID viewer,long now){
        if(actor instanceof OathholdCitizen watch && watch.guardCue()!=0)
            return watch(watch.guardCue(),now,watch.style(),watch.getYRot());
        if(actor instanceof OathForm.Knight k && k.move()>0){
            var form=k.form();
            float age=form.counter()?k.answer(0):k.elapsed(0);
            int tell=form.counter()?OathForm.ANSWER_TELL:k.tell();
            return knight(form,age,tell,actor.getYRot());
        }
        // Only the addressee sees the watchman's summons. Never disclose
        // a warrant or a suspect's location to a spectator.
        if(!viewer.equals(GuardDetail.subject(actor)) || ((now+actor.getId())&6)!=0)return null;
        return new Frame(Beat.SIGNAL,0xffc261,List.of(new Vec3(0,actor.getBbHeight()+.12,0)));
    }

    static @Nullable Frame watch(long cue,long now,int style,float facing){
        Action move=Action.of(cue);
        int age=Action.age(now,cue);
        if(move==Action.NONE || age<0 || age>=move.duration)return null;
        Beat beat=switch(move){
            case THRUST,DRIVE,SWING->move.active(age)?Beat.STRIKE:age<=move.first?Beat.LOAD:Beat.READY;
            case STUMBLE,YIELD,STAND->Beat.FALL_BACK;
            case SIGNAL->Beat.SIGNAL;
            default->Beat.READY;
        };
        // A walking escort needs only a faint glint. During the cut, mark
        // the ferrule, shaft and the two distinct cutting surfaces.
        if(move==Action.WALK && (age&6)!=0)return null;
        int tint=switch(beat){
            case STRIKE->0xfff2bb;
            case LOAD->0xff913e;
            case SIGNAL->0xffbf49;
            case FALL_BACK->0x93b6c2;
            case READY->Action.veteran(cue)?0x73e3cf:0x92c0ec;
        };
        var pose=WatchWeapon.fromCue(cue,age,1);
        var grip=pose.world(move==Action.WALK?facing:Action.bearing(cue),CityDress.height(Archetype.CITY_WATCHMAN,style));
        Vec3 point=point(grip,0,23.2F);
        if(beat==Beat.SIGNAL)return new Frame(beat,tint,List.of(point,point.add(0,.33,0)));
        if(beat==Beat.FALL_BACK || move==Action.WALK)return new Frame(beat,tint,List.of(point));
        return new Frame(beat,tint,List.of(point,point(grip,4.6F,14),point(grip,0,4),point(grip,0,-15)));
    }
    private static Vec3 point(Matrix4f matrix,float x,float y){
        var p=matrix.transformPosition(x,y,-1.12F,new Vector3f());
        return new Vec3(p.x,p.y,p.z);
    }

    static @Nullable Frame knight(OathForm form,float age,int tell,float yaw){
        if(!form.damage() || age<0 || !Float.isFinite(age) || tell<1 || age>form.through(tell))return null;
        int i=form.stroke(age,tell);
        // A combination has a real lull between strokes. Follow the
        // blade through it, but stop showing an active edge.
        int start=form.start(tell,i);
        Beat beat=age<=start || age>start+form.span()?Beat.LOAD:Beat.STRIKE;
        // Spells already pass through the bridge's OmenScatter translation.
        if(form.bone(i)==null)return null;
        var rig=OathSteel.forHouse(form.house());
        var tip=rig.leading(form,i,yaw,form.time(age,tell));
        if(beat==Beat.LOAD)return new Frame(beat,form.house().tint,List.of(tip));
        return new Frame(beat,0xfff2bb,List.of(tip,
            rig.leading(form,i,yaw,form.time(Math.max(start,age-.75F),tell))));
    }
}
