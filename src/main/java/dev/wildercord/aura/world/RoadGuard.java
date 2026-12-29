package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The receiving fighter's half of a real road exchange. The existing
 * recoil clock carries the local contact at quarter-pixel precision.
 * Ordinary positive timestamps still describe unpaired deflections. */
public final class RoadGuard {
    final RoadForm.Figure who;
    final long signal;
    private final GuardPose guard,catchAt,carry;
    private final boolean hard;
    private final RoadRecovery.Print left,right;
    // 34 clock bits, 6 sub-tick bits, X/Z/Y, parry and marker.
    private static final long CLOCK=(1L<<34)-1,PARRY=1L<<62;
    static long pack(long now,double fraction,Vec3 local,boolean parry){
        if(now<0 || now>=CLOCK || !Double.isFinite(local.lengthSqr()+fraction))return now+1;
        long x=Math.round(local.x*4)+64,y=Math.round(local.y*4)+32,z=Math.round(local.z*4)+64;
        if(x<0 || x>127 || z<0 || z>127 || y<0 || y>255)return now+1;
        long sub=Math.round(Math.clamp(fraction,0,1)*63);
        return Long.MIN_VALUE|(parry?PARRY:0)|(y<<54)|(z<<47)|(x<<40)|(sub<<34)|(now+1);
    }

    static long time(long signal){return (signal<0?signal&CLOCK:signal)-1;}
    static boolean parry(long signal){return (signal&PARRY)!=0;}
    public static float advance(long signal){return signal<0?1-(signal>>>34&63)/63F:0;}
    static FencingPass.Anchor point(long signal){
        return new FencingPass.Anchor(((signal>>>40&127)-64)*.25F,((signal>>>54&255)-32)*.25F,
            ((signal>>>47&127)-64)*.25F);
    }

    private static float ease(float time){
        float v=Math.clamp(time,0,1);
        return v*v*(3-2*v);
    }

    private static FencingPass.Beat beat(int tick,GuardPose guard,FencingPass.Anchor mark){
        return new FencingPass.Beat(tick,new FencingPass.Side(guard,0,0),
            new FencingPass.Side(GuardPose.READY,0,48),FencingPass.Cue.LOCK,mark);
    }

    RoadGuard(RoadForm.Figure who,long signal){
        this.who=who;
        this.signal=signal;
        guard=who.guard();
        var planted=FighterRig.pose(RoadForm.rest(guard,guard,0),true,who.scale(),who.weapon(),true);
        left=RoadRecovery.footprint(planted,-1);
        right=RoadRecovery.footprint(planted,1);
        hard=parry(signal);
        catchAt=seat(0);
        carry=seat(hard?3.45F:1.32F);
    }

    /** Seat the hand to the outside of the blow. On a low guard the
     * knee and the wrist descend together to keep the point clear of
     * the ground. Resolve the curve once. A moving wrist must not drag
     * the far tip through a half-turn on the way to its mark. */
    private GuardPose seat(float turn){
        var p=point(signal);
        float side=p.x()<0?-1:1;
        float h=who.scale();
        float high=Math.clamp((p.y()-17)/6,-1,1);
        float low=Math.clamp((15-p.y())/7,0,1);
        float drop=hard?.55F:1.28F;
        float lift=Math.min(guard.lift()-drop,-1.7F-low*4.45F);
        float twist=side*turn*3-9*low;
        var body=guard.body(-5-15*low+high*4+turn,twist,-6*low+side*turn*2,
            lift,guard.step(),0);
        var chest=new Quaternionf().rotationYXZ(body.turn()*FighterRig.RAD,
            body.lean()*FighterRig.RAD,body.bank()*FighterRig.RAD);
        var shoulder=chest.transform(new Vector3f(6.25F,9.85F,.12F)).add(0,11.4F+lift,0);
        var palm=new Vector3f(9.65F+side*turn*.43F,
            Math.clamp(p.y()/h-.5F,8.15F,16.5F)+turn*.66F,-2.5F-turn*.42F).sub(shoulder);
        var stop=body.lead(palm.x,palm.y,palm.z,side*49,high*33+11,19*side).free(2,-3,-5);
        if(p.z()>=-.5F || p.y()<=1.5F)return stop;
        var mark=new FencingPass.Anchor(p.x()+side*turn,p.y()+turn*.76F,p.z()-turn*.4F);
        var at=new FencingPass.Motion(beat(0,stop,null),beat(1,stop,mark),1,1);
        var grip=FighterRig.pose(at,true,h,who.weapon(),false).weapon();
        var angles=grip.getNormalizedRotation(new Quaternionf()).getEulerAnglesYXZ(new Vector3f())
            .div(FighterRig.RAD);
        return stop.lead(palm.x,palm.y,palm.z,-angles.y,angles.x,angles.z);
    }

    public FighterRig.Pose frame(float age){
        var m=age<=0?RoadForm.rest(guard,catchAt,Math.clamp(age+1,0,1)):
            age<2.8F?RoadForm.rest(catchAt,carry,ease((age-.68F)/2.12F)):
            RoadForm.rest(carry,guard,ease((age-2.8F)/3.2F));
        var pose=FighterRig.pose(m,true,who.scale(),who.weapon(),true);
        // Knee compression must not widen an already planted stance.
        left.plant(pose);
        right.plant(pose);
        return pose;
    }
}
