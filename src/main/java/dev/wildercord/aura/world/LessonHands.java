package dev.wildercord.aura.world;

import dev.wildercord.aura.MastersArtAnimation;
import dev.wildercord.aura.MastersArtAnimation.Hand;
import dev.wildercord.aura.MastersArtAnimation.Joint;
import dev.wildercord.aura.MastersArtAnimation.Pose;
import dev.wildercord.aura.world.RoadForm.Cut;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.LessonGuard.ease;

/** Visitor's side of a controlled catch. Angles mirror with the usual
 * mastered-action renderer. No camera steering or alternate player rig.
 * Units are blocks in the visitor's own facing, positive to sword side. */
public final class LessonHands {
    private LessonHands(){}
    public record Target(float right,float up,float ahead){}
    public record Arm(Joint angle,float tilt,float edge){}
    public record Hold(Pose pose,float tilt){}
    static final float UNIT=.9375F/16;
    private static final float RAD=(float)Math.PI/180;

    public static Target target(Vec3 point,Vec3 foot,float yaw,boolean left,float size){
        var q=point.subtract(foot);
        float sn=(float)Math.sin(yaw*RAD),cs=(float)Math.cos(yaw*RAD);
        return new Target((float)(-q.z*sn-q.x*cs)*(left?-1:1)/size,
            (float)q.y/size,(float)(q.z*cs-q.x*sn)/size);
    }

    private static float line(Cut cut){
        return switch(cut){
            case ANSWER,SWITCH,HEAD,BELL -> -1;
            case PIERCE,BAIT,RIPOSTE -> -.35F;
            default -> 1;
        };
    }

    private static Pose stance(Cut cut,boolean low){
        float line=line(cut),up=LessonGuard.height(cut)-1.18F;
        return new Pose(1,new Joint(.07F-up*.22F,-.12F+.14F*line,-.036F*line),
            new Joint(.035F,.05F,-.015F*line),new Joint(-.82F-up,-.13F,-.22F),
            new Joint(-1.19F-up,-.39F,.31F),new Joint(-.36F,.16F,-.065F),
            new Joint(.26F,-.15F,.07F),low?.11F:.43F,-.16F,
            new Hand(-.30F,.26F+up*.54F,-.15F,-37,4,48+line*12));
    }

    /** Rigid vanilla arm and the real handheld display transform. Hilt
     * is (-1,8.561,-.673). A blade turned through tilt at its hilt is
     * (0,sin(10-tilt),-cos(10-tilt)). Solve the shoulder-to-contact
     * triangle, then use the remaining twist to stay close to guard. */
    static Arm solve(Cut cut,Target at,boolean low,boolean slim){
        Pose stance=stance(cut,low);
        var p=MastersArtAnimation.pivot(stance,-5,2,0,false);
        var r=new Vector3f(-at.right/UNIT-p.x()-(slim?.5F:0),
            1.501F*16-(at.up+(low?.125F:0))/UNIT-p.y(),-at.ahead/UNIT-p.z());
        float d2=r.lengthSquared();
        if(!(d2>16 && d2<425))return null;
        float fore=(float)Math.hypot(8.561,.673);
        // Keep the impact away from the crossguard and last pixel.
        float l=Math.clamp((float)Math.sqrt(Math.max(0,d2-66)),5,10.35F);
        float dot=(d2-(1+fore*fore)-l*l)/(2*l*fore);
        if(Math.abs(dot)>.985F)return null;
        float angle=(float)(Math.asin(dot)-Math.atan2(.673,8.561));
        float tilt=10-angle/RAD;
        if(tilt< -53 || tilt>78)return null;
        var reach=new Vector3f(-1,8.561F+l*(float)Math.sin(angle),-.673F-l*(float)Math.cos(angle));
        Joint preferred=stance.sword();
        var base=new Quaternionf().rotationZYX(preferred.z(),preferred.y(),preferred.x());
        var aim=new Quaternionf().rotationTo(base.transform(reach),r).mul(base);
        var v=aim.getEulerAnglesZYX(new Vector3f());
        if(!v.isFinite() || v.x< -2.32F || v.x>.22F || Math.abs(v.y)>1.26F || Math.abs(v.z)>1.35F)return null;
        var hilt=aim.transform(new Vector3f(-1,8.561F,-.673F));
        if(hilt.z+p.z()>-3)return null;
        return new Arm(new Joint(v.x,v.y,v.z),tilt,l);
    }

    /** The hand camera has its own 70-degree lens. Meet the same screen
     * point on the actual handheld sword, retaining the hilt near the
     * lower corner. The pose mirrors for left-handed play. */
    static Hand hand(float x,float y){
        float z=-.89F;
        var target=new Vector3f(Math.clamp(x,-.64F,.48F)*-z,Math.clamp(y,-.53F,.5F)*-z,z);
        var dir=new Vector3f(target).sub(.355F,-.30F,-.7F).normalize();
        var hilt=new Vector3f(target).fma(-.414F,dir);
        var turn=new Quaternionf().rotationTo(new Vector3f(0,.9396926F,.3420201F),dir);
        // Pixel 4.5 lies in the grip. Keep that point fixed while
        // applying the vanilla first-person display rotation and scale.
        var pivot=turn.transform(new Vector3f(1.13F/16,.2F-.21875F*.68F*1.328926F,
            1.13F/16-.21875F*.68F*.48369F));
        var angles=turn.getEulerAnglesYXZ(new Vector3f());
        return new Hand(hilt.x-.56F-pivot.x,hilt.y+.52F-pivot.y,hilt.z+.72F-pivot.z,
            angles.x/RAD,angles.y/RAD,angles.z/RAD);
    }

    public static Hold hold(RoadForm form,long signal,float tick,boolean low,boolean slim,Target at,
                            float screenX,float screenY){
        float accepted=LessonGuard.start(signal);
        if(accepted<0 || !Float.isFinite(tick) || tick<accepted || tick>=form.length)return null;
        float check=LessonGuard.check(signal);
        float close=check>=0?check:form.finish;
        float rise=ease((tick-accepted+.45F)/2.1F);
        float weight=rise*(1-ease((tick-close-2)/Math.max(1,Math.min(7,form.length-close-2))));
        if(!(weight>.001F))return null;
        var stance=stance(form.cut,low);
        var arm=at==null?null:solve(form.cut,at,low,slim);
        var hand=stance.hand();
        var angle=stance.sword();
        float tilt=0;
        if(arm!=null){
            float blend=ease((tick-check+1.35F)/1.9F);
            var catchView=hand(screenX,screenY);
            hand=new Hand(mix(hand.x(),catchView.x(),blend),mix(hand.y(),catchView.y(),blend),
                mix(hand.z(),catchView.z(),blend),mix(hand.pitch(),catchView.pitch(),blend),
                mix(hand.yaw(),catchView.yaw(),blend),mix(hand.roll(),catchView.roll(),blend));
            angle=new Joint(mix(angle.x(),arm.angle.x(),blend),mix(angle.y(),arm.angle.y(),blend),
                mix(angle.z(),arm.angle.z(),blend));
            tilt=arm.tilt*weight*blend;
        }
        return new Hold(new Pose(weight,stance.body(),stance.head(),angle,stance.guard(),stance.frontLeg(),
            stance.rearLeg(),stance.lower(),stance.forward(),hand),tilt);
    }

    private static float mix(float a,float b,float t){return a+(b-a)*t;}
}
