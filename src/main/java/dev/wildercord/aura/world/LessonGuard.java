package dev.wildercord.aura.world;

import dev.wildercord.aura.world.RoadForm.Cut;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Accepted guard on a friendly partner's clock. A crossing is selected
 * only AFTER WeaponPath has admitted a real, unobstructed touch. A
 * sidestep, an early signal or a short cut cannot cause a deflection.
 *
 * The transient signal carries guest ID, acceptance tick, eighth-tick
 * sample and the index of a vertex on that partner's own practice blade.
 * No point is guessed from the school or the nominal range. An unarmed
 * timing exercise has no metal crossing and keeps its own result.
 */
public final class LessonGuard {
    private LessonGuard(){}
    public static boolean window(RoadForm form,int tick){
        return tick>=form.launch-5 && tick<=form.contact+1;
    }
    static long raise(int id,int age){
        if(age<0 || age>62)throw new IllegalArgumentException("guard tick");
        return (long)id<<32 | (long)(age+1)<<25;
    }
    static long stop(long signal,int sample,int vertex){
        if(signal==0 || sample<0 || sample>=511 || vertex< -1 || vertex>=65535)throw new IllegalArgumentException("bind");
        return signal&0xfffffffffe000000L | (sample+1)<<16 | vertex+1;
    }
    public static int guest(long signal){return (int)(signal>>32);}
    public static int start(long signal){return ((int)(signal>>25)&63)-1;}
    public static float check(long signal){return (((int)(signal>>16)&511)-1)/8F;}
    public static int vertex(long signal){return ((int)signal&65535)-1;}

    // Client ticks alone maintain this weak index. A discarded actor can
    // never be held by its partner, nor can two visitors pick up one pose.
    private static final WeakHashMap<Avatar,Integer> PARTNERS=new WeakHashMap<>();
    static void link(SectMember m){
        long signal=m.lessonHands();
        if(signal!=0 && m.level().getEntity(guest(signal)) instanceof Avatar visitor)
            PARTNERS.put(visitor,m.getId());
    }
    public static SectMember teacher(Avatar visitor){
        var id=PARTNERS.get(visitor);
        if(id==null)return null;
        if(visitor.level().getEntity(id) instanceof SectMember m && m.isAlive()
                && applies(m.matchCode(),m.lessonHands(),visitor.getId(),m.matchStart()) && visitor.distanceToSqr(m)<36)
            return m;
        PARTNERS.remove(visitor);
        return null;
    }
    static boolean applies(int code,long signal,int visitor,long turn){
        return signal!=0 && turn!=0 && SectCompany.lesson(code) && guest(signal)==visitor;
    }

    public static Vector3f point(SwordMesh blade,int index){
        var points=blade.vertices();
        if(index<0 || index>=points.length/3)return null;
        return new Vector3f(points[index*3],points[index*3+1],points[index*3+2]);
    }
    static Matrix4f frame(RoadForm form,float tick,float yaw){
        return new Matrix4f().rotationY((180-yaw)*FighterRig.RAD)
            .scale(form.actor.scale()/16).mul(form.frame(tick,false).weapon());
    }
    public static Vec3 place(RoadForm form,Vec3 foot,float yaw,long signal){
        var point=point(form.actor.weapon(),vertex(signal));
        if(point==null)return null;
        frame(form,check(signal),yaw).transformPosition(point);
        return foot.add(point.x,point.y,point.z);
    }

    static float height(Cut cut){
        return switch(cut){
            case BELL,HEAD,HEW,SNARE -> 1.41F;
            case SCYTHE,ASCEND,RUSH -> 1.05F;
            default -> 1.24F;
        };
    }

    /** Select a reachable point from the last few already swept samples.
     * Work in the visitor's frame. The foil is checked before its edge
     * enters the student's coat. Every candidate is an indexed corner. */
    static long select(RoadForm form,long signal,float age,Vec3 foot,float yaw,Vec3 visitor,
                       boolean left,boolean low,float size){
        int last=Math.min(510,(int)Math.floor(age*8));
        long answer=stop(signal,last,-1);
        var blade=form.actor.weapon();
        float[] steel=blade.vertices();
        int[] corners=blade.weapon();
        var away=foot.subtract(visitor);
        double range=away.horizontalDistance();
        if(!(range>.2) || !(size>.25F))return answer;
        double sin=away.x/range,cos=away.z/range;
        double best=Double.POSITIVE_INFINITY;
        var q=new Vector3f();
        for(int j=last;j>=Math.max(form.launch*8,last-4);j--){
            var pose=frame(form,j/8F,yaw);
            for(int i:corners){
                if(steel[i+2]>-3 || i/3>=65535)continue;
                pose.transformPosition(q.set(steel[i],steel[i+1],steel[i+2]));
                double x=away.x+q.x,z=away.z+q.z;
                double right=(sin*z-cos*x)*(left?-1:1)/size;
                double depth=(sin*x+cos*z)/size;
                double up=(away.y+q.y)/size;
                if(depth<.37 || depth>1.12 || Math.abs(right)>.47 || up<.62 || up>1.81)continue;
                double cost=square(depth-.74)+square(right+.03)*.87+
                    square(up-height(form.cut)+(low?.09:0))*.51+.009*(last-j);
                if(cost>=best)continue;
                var target=new LessonHands.Target((float)right,(float)up,(float)depth);
                if(LessonHands.solve(form.cut,target,low,false)==null)continue;
                best=cost;
                answer=stop(signal,j,i/3);
            }
        }
        return answer;
    }
    private static double square(double d){return d*d;}

    private static boolean clear(SectMember m,Vec3 from,Vec3 to){
        return m.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m))
            .getType()==HitResult.Type.MISS;
    }

    static long check(SectMember teacher,ServerPlayer visitor,RoadForm form,int tick,BladeSweep.Touch touch){
        long signal=teacher.lessonHands();
        float age=(float)(tick-1+Math.clamp(touch.t(),0,1));
        long soft=stop(signal,(int)Math.floor(age*8),-1);
        var toward=teacher.position().subtract(visitor.position()).multiply(1,0,1).normalize();
        if(!visitor.getMainHandItem().is(ItemTags.SWORDS) || visitor.isUsingItem()
                || visitor.getLookAngle().dot(toward)<.48)return soft;
        long found=select(form,signal,age,teacher.position(),teacher.getYRot(),visitor.position(),
            visitor.getMainArm()==HumanoidArm.LEFT,visitor.isCrouching(),visitor.getScale());
        Vec3 contact=place(form,teacher.position(),teacher.getYRot(),found);
        if(contact==null)return soft;
        var grip=frame(form,check(found),teacher.getYRot());
        var socket=teacher.position().add(grip.m30(),grip.m31(),grip.m32());
        return clear(teacher,teacher.getEyePosition(),socket) && clear(teacher,socket,contact)
            && clear(teacher,visitor.getEyePosition(),contact)?found:soft;
    }

    static float ease(float x){
        float s=Math.clamp(x,0,1);
        return s*s*(3-2*s);
    }

    public static final float HOLD=2.4F;

    /** The blade is already at its chosen vertex when the brakes go on.
     * Keep both hands there through the crossing, then let the tip rise
     * away. The original release and the feint must not play backwards. */
    public static @org.jspecify.annotations.Nullable RoadRecovery recovery(RoadForm form,float check){
        if(!form.actor.practice() || !Float.isFinite(check) || check<form.launch || check>form.finish)return null;
        int signal=RoadRecovery.encode((int)check+1,check-(int)check,RoadRecovery.Stop.CHECK);
        return signal==0?null:new RoadRecovery(form,signal,true);
    }

    public static FighterRig.Pose recover(RoadForm form,float t,float check){
        var stop=recovery(form,check);
        return stop==null?form.frame(t,true):stop.frame(t);
    }
}
