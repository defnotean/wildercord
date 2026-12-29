package dev.wildercord.aura.world;

import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A small layer over an individual's authored drill. The trailing boot
 * rolls around its toe, with a fresh knee solve. The sword lesson turns
 * about the radius of the forearm. Hand and socket share the movement.
 *
 * This object belongs to one mesh. Its sampling scratch is reused in
 * the same synchronized section as the armature and its blade sockets.
 */
public final class PracticeAdjustment {
    private static final String[] END={"",".heel_up",".heel_down",".open_hand",".catch_wrap"};
    private static final float THIGH=7.35F, SHIN=5.73F, HEIGHT=1.46F;
    public static int variants(){return END.length-1;}
    public static String clip(String base,int stage){
        return stage>0 && stage<END.length?base+END[stage]:base;
    }

    private final int head,leg,shin,boot,fore,grip,hand;
    private final float toe,beat;
    private final Quaternionf calf=new Quaternionf(),sole=new Quaternionf(),pivot=new Quaternionf(),
        aim=new Quaternionf(),bend=new Quaternionf(),turn=new Quaternionf();
    private final Vector3f thigh=new Vector3f(),lower=new Vector3f(),axis=new Vector3f(),
        mark=new Vector3f(),joint=new Vector3f(),next=new Vector3f();

    private PracticeAdjustment(Map<String,Integer> names,float toe,float beat){
        this.beat=beat;
        this.toe=toe;
        head=names.get("head");
        leg=names.get("leg_left");
        shin=names.get("shin_left");
        boot=names.get("foot_left");
        fore=names.get("fore_right");
        hand=names.get("hand_right");
        grip=names.get("grip_right");
    }

    /** A differently rigged skin may still play the original form. */
    public static PracticeAdjustment bind(String path,Map<String,Integer> names,Map<String,float[]> pivots,float toe){
        if(!(toe>=2 && toe<=3.7F))return null;
        for(var key:new String[]{"head","leg_left","shin_left","foot_left","fore_right","hand_right","grip_right","kit_steel"})
            if(!names.containsKey(key) || !pivots.containsKey(key))return null;
        if(!at(pivots.get("leg_left"),-1.79F,14.54F,0) || !at(pivots.get("shin_left"),-1.79F,7.19F,0)
                || !at(pivots.get("foot_left"),-1.79F,HEIGHT,0) || !at(pivots.get("fore_right"),4.03F,18.41F,0)
                || !at(pivots.get("hand_right"),4.03F,13.56F,-.24F) || !at(pivots.get("grip_right"),4.03F,13.56F,-.24F)
                || !at(pivots.get("kit_steel"),4.03F,13.56F,-.24F))return null;
        for(var pupil:SectCast.ROLL)if(pupil.rank.sword() && path.endsWith("/"+pupil.rig()+".animation.json"))
            return new PracticeAdjustment(names,toe,DiscipleForm.of(pupil).hit(0));
        return null;
    }

    private static boolean at(float[] p,float x,float y,float z){
        return p.length>=3 && Math.abs(p[0]-x)<.01F && Math.abs(p[1]-y)<.01F && Math.abs(p[2]-z)<.01F;
    }

    private static float pulse(float t,float open,float peak,float close){
        if(t<=open || t>=close)return 0;
        float d=t<=peak?(t-open)/(peak-open):(close-t)/(close-peak);
        return d*d*(3-2*d);
    }

    /** The fraction is sampled from the same eased real-time form for the
     * model, current blade and every historic trail point. Both attempts
     * close before the stroke, leaving its authored release intact. */
    public void sample(Quaternionf[] angles,float fraction,float blend,int stage){
        float t=fraction/beat;
        if(!(t>0 && t<1 && blend>0))return;
        switch(stage){
            case CourtCoach.LIGHT_HEEL->{
                float h=blend*pulse(t,.045F,.55F,.935F);
                if(h>0)heel(angles,.378F*h);
                angles[head].rotateX(-.196F*blend*pulse(t,.014F,.34F,.74F));
            }
            case CourtCoach.SET_HEEL->{
                float h=blend*pulse(t,.025F,.195F,.51F);
                if(h>0)heel(angles,.104F*h);
                angles[head].rotateX(-.10F*blend*pulse(t,.01F,.21F,.51F));
            }
            case CourtCoach.OPEN_HAND->{
                float h=blend*pulse(t,.075F,.58F,.945F);
                wrist(angles,.49F*h,-.183F*h);
                angles[head].rotateY(-.177F*h).rotateX(-.079F*h);
            }
            case CourtCoach.SET_HAND->{
                float h=blend*pulse(t,.05F,.32F,.69F);
                float close=blend*pulse(t,.43F,.635F,.905F);
                wrist(angles,.228F*h-.115F*close,-.08F*h+.115F*close);
                angles[head].rotateY(-.093F*h);
            }
        }
    }

    private void wrist(Quaternionf[] q,float roll,float flex){
        if(roll==0 && flex==0)return;
        // Twist exactly through the two measured pivots, then turn both
        // siblings at the same point. Preserve the original hilt angle
        // relative to the fingers, even for a strongly canted grip.
        axis.set(0,-4.85F,-.24F).normalize();
        q[fore].rotateAxis(roll,axis.x,axis.y,axis.z);
        turn.rotationX(flex);
        q[hand].premul(turn);
        q[grip].premul(turn);
    }

    private void heel(Quaternionf[] q,float tilt){
        // Work relative to the pelvis. This preserves an authored step,
        // including a moving root or a stride high on a stair.
        calf.set(q[leg]).mul(q[shin]);
        sole.set(calf).mul(q[boot]);
        pivot.set(sole).rotateX(-tilt);
        thigh.set(0,-THIGH,0).rotate(q[leg]);
        lower.set(0,-SHIN,0).rotate(calf);
        mark.set(0,-HEIGHT,-toe).rotate(sole).add(thigh).add(lower);
        next.set(0,-HEIGHT,-toe).rotate(pivot);
        axis.set(mark).sub(next);
        float length=axis.length();
        if(length>=THIGH+SHIN || length<=THIGH-SHIN)return;
        axis.div(length);
        float along=(length*length+THIGH*THIGH-SHIN*SHIN)/(2*length);
        float away=(float)Math.sqrt(Math.max(0,THIGH*THIGH-along*along));
        joint.set(thigh).fma(-thigh.dot(axis),axis);
        if(joint.lengthSquared()<.0001F){
            joint.set(-.35F,.14F,-1);
            joint.fma(-joint.dot(axis),axis);
            if(joint.lengthSquared()<.0001F)return;
        }
        joint.normalize(away).fma(along,axis);
        next.set(axis).mul(length).sub(joint);
        // Transport, rather than discard, twist from the authored leg.
        aim.rotationTo(thigh,joint).mul(q[leg]).normalize();
        bend.rotationTo(lower,next).mul(calf).normalize();
        q[leg].set(aim);
        q[shin].set(aim).conjugate().mul(bend);
        q[boot].set(bend).conjugate().mul(pivot);
    }
}
