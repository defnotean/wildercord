package dev.wildercord.aura.world;

import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A checked weapon cannot finish the cancelled cut. Draw the wrist
 * back along the existing steel, limited by reach, ground and the
 * other hand. The simulation has already released both participants. */
public final class PracticeBreak {
    private PracticeBreak(){}
    public static final int END=10;

    /** Rendering may visit the endpoint first, especially on a frozen
     * tick. A fractional sample never retires the exchange for others. */
    public static boolean retains(long age){return age>=0 && age<END;}

    private static float ease(float u){
        u=Math.clamp(u,0,1);
        return u*u*(3-2*u);
    }
    public static float settle(float elapsed){return ease((elapsed-4)/(END-4));}
    public static float sheathe(float elapsed){return ease((elapsed-2)/2);}
    public static float plant(float elapsed){return ease(elapsed/3);}

    private static Vector3f shoulder(Quaternionf body,float lift,int sign){
        return new Vector3f(6.25F*sign,9.85F,.12F).rotate(body).add(0,11.4F+lift,0);
    }

    private static Quaternionf fore(Map<String,Quaternionf> joints,String side){
        return new Quaternionf(joints.get("body")).mul(joints.get("arm_"+side)).mul(joints.get("fore_"+side));
    }

    private static float room(Vector3f arm,Vector3f direction){
        float reach=arm.lengthSquared(),along=arm.dot(direction);
        float near=1.455F*1.455F,far=8.755F*8.755F;
        if(reach<near || reach>8.76F*8.76F+.001F)return 0;
        if(along<0 && reach-along*along<near)
            return -along-(float)Math.sqrt(near-reach+along*along);
        return -along+(float)Math.sqrt(Math.max(0,far-reach+along*along));
    }

    private static void withdraw(Map<String,Quaternionf> joints,float lift,int sign,String side,Vector3f hand){
        var orientation=fore(joints,side).mul(joints.get("hand_"+side));
        FighterRig.reach(joints,joints.get("body"),lift,sign,hand);
        joints.put("hand_"+side,fore(joints,side).conjugate().mul(orientation));
    }

    public static FighterRig.Pose check(FighterRig.Pose stop,SwordMesh steel,float elapsed){
        if(elapsed<=0)return stop;
        var pose=stop.joints();
        var body=pose.get("body");
        var grip=stop.weapon().getTranslation(new Vector3f());
        var back=stop.weapon().transformDirection(new Vector3f(0,0,1)).normalize();
        var shoulder=shoulder(body,stop.lift(),1);
        var wrist=new Vector3f(grip).sub(shoulder);
        float travel=Math.min(5.5F,room(wrist,back));
        if(back.y<-.001F)travel=Math.min(travel,steel.lowest(stop.weapon())/-back.y);
        var left=shoulder(body,stop.lift(),-1);
        var upper=new Quaternionf(body).mul(pose.get("arm_left"));
        var free=new Vector3f(0,-4.73F,-.12F).rotate(upper)
            .add(new Vector3f(0,-4.05F,-.24F).rotate(fore(pose,"left")));
        var hand=new Vector3f(free).add(left);
        boolean two=hand.distanceSquared(stop.weapon().transformPosition(new Vector3f(0,0,3.53F)))<1.25F;
        if(two)travel=Math.min(travel,room(free,back));
        travel*=ease(elapsed/4);
        if(travel<=.001F)return stop;
        var joints=new HashMap<>(pose);
        withdraw(joints,stop.lift(),1,"right",grip.fma(travel,back));
        if(two)withdraw(joints,stop.lift(),-1,"left",hand.fma(travel,back));
        return new FighterRig.Pose(stop.lift(),joints,new Matrix4f(stop.weapon()).setTranslation(grip));
    }
}
