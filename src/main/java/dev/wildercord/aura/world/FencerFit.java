package dev.wildercord.aura.world;

import java.util.HashMap;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Re-fit a paired exchange (or a teacher's lesson) to the school figure.
 * The simulation owns the actual wrist and sole trajectories. Reconstruct
 * each old endpoint once, then solve back from that endpoint using the new
 * limb lengths. A fully extended cut draws the clavicle forward. This
 * changes neither the opponent's guard nor the contact point on the steel.
 */
public final class FencerFit {
    private FencerFit(){}
    public record Pose(Map<String,Quaternionf> angles, Map<String,Vector3f> shifts) {}
    private static final String[] SIDES={"left","right"};

    public static Pose school(Map<String,Quaternionf> source){
        return refit(source,4.03F,1.79F,true);
    }

    /** Keep shared trades' working targets and heel paths on each individual cut. */
    public static Pose civic(Map<String,Quaternionf> source,float shoulders,float hip){
        var fitted=refit(source,shoulders,hip,false);
        if(source.containsKey("swing_apron"))apron(fitted,hip);
        return fitted;
    }

    /** Hang the leather apron over the nearer thigh. Use the final
     * fitted leg, including any shift at the hip, after foot planting.
     * Both knees lift one sheet. The tool pocket is a child of it. */
    private static void apron(Pose fitted,float hip){
        var pose=fitted.angles();
        if(!pose.containsKey("body") || !pose.containsKey("hem"))return;
        var torso=new Quaternionf(pose.get("body")).conjugate();
        var waist=new Quaternionf(pose.get("hem")).conjugate();
        double angle=0;
        var mark=new Vector3f();
        for(String side:SIDES){
            String key="leg_"+side;
            if(!pose.containsKey(key))continue;
            var slide=fitted.shifts().get(key);
            for(int n=0;n<3;n++){
                mark.set(0,-2.48F-1.76F*n,0).rotate(pose.get(key))
                    .add(side.equals("right")?hip:-hip,14.54F,0);
                if(slide!=null)mark.add(slide);
                // Relative to the hinge on the hem, whose parent is the chest.
                mark.sub(0,14.18F,0).rotate(torso).sub(0,1.777F,0).rotate(waist)
                    .sub(0,.16F,-2.551F);
                double length=Math.hypot(mark.y,mark.z);
                if(mark.y>-.1 || length<.01)continue;
                // Existing apron slope is 1.23 in 6.74. Keep the cloth
                // in front of the trouser surface even during the step.
                double contact=Math.asin(Math.min(1,2.339/length))-Math.atan2(mark.z,-mark.y);
                angle=Math.max(angle,contact-.18);
            }
        }
        pose.put("swing_apron",new Quaternionf().rotationX((float)Math.min(angle,.847)));
    }

    private static Pose refit(Map<String,Quaternionf> source,float shoulders,float hip,boolean robes){
        var angles=new HashMap<>(source);
        var shifts=new HashMap<String,Vector3f>(4);
        var spine=source.get("body");
        if(spine==null)return new Pose(angles,shifts);
        for(var side:SIDES){
            int s=side.equals("right")?1:-1;
            if(source.containsKey("fore_"+side) && source.containsKey("arm_"+side)){
                var upper=new Quaternionf(spine).mul(source.get("arm_"+side));
                var lower=new Quaternionf(upper).mul(source.get("fore_"+side));
                var old=new Vector3f(s*6.25F,9.85F,.12F).rotate(spine).add(0,11.4F,0);
                var elbow=new Vector3f(0,-4.73F,-.12F).rotate(upper).add(old);
                var palm=new Vector3f(0,-4.05F,-.24F).rotate(lower).add(elbow);
                var shoulder=new Vector3f(s*shoulders,9.26F,.12F).rotate(spine).add(0,14.18F,0);
                fit(angles,shifts,spine,shoulder,elbow,palm,lower,"arm_"+side,"fore_"+side,
                    "grip_"+side,new Vector3f(0,-5.03F,-.12F),new Vector3f(0,-4.85F,-.24F));
                // A loose outer panel hangs below a raised elbow. The
                // narrow inner cuff has a second hinge below the wrist.
                if(robes){
                    if(source.containsKey("digit_0") && source.containsKey("hand_"+side)
                            && !source.containsKey("grip_"+side)){
                        // In a paired pass the clenched hand is a sibling
                        // of the socket. Give it exactly the socket's old
                        // forearm basis before applying the wrist angle.
                        var wrist=new Quaternionf(angles.get("grip_"+side));
                        angles.put("hand_"+side,wrist.mul(source.get("hand_"+side)));
                    }
                    var sleeve=new Quaternionf(spine).mul(angles.get("arm_"+side));
                    angles.put(s>0?"hanging_1":"hanging_-1",
                        new Quaternionf(sleeve).conjugate().rotateX(-.17F).rotateZ(.035F*s));
                    var cuff=sleeve.mul(angles.get("fore_"+side)).conjugate().rotateX(-.104F).rotateZ(.15F*s);
                    angles.put(s>0?"linen_cuff_r":"linen_cuff_l",cuff);
                    if(s<0)angles.put("linen_cuff",cuff);
                }
            }
            if(source.containsKey("leg_"+side) && source.containsKey("shin_"+side)){
                var leg=source.get("leg_"+side);
                var shin=new Quaternionf(leg).mul(source.get("shin_"+side));
                var knee=new Vector3f(0,-5.79F,0).rotate(leg).add(2.07F*s,11.7F,0);
                var ankle=new Vector3f(0,-4.29F,0).rotate(shin).add(knee);
                fit(angles,shifts,new Quaternionf(),new Vector3f(hip*s,14.54F,0),knee,
                    ankle.add(0,-.16F,0),shin,"leg_"+side,"shin_"+side,"foot_"+side,
                    new Vector3f(0,-7.35F,0),new Vector3f(0,-5.73F,0));
            }
        }
        return new Pose(angles,shifts);
    }

    /** Reach for a cuff, face or hand during a conversation. */
    public static void reach(Map<String,Quaternionf> angles,Quaternionf spine,int s,Vector3f point){
        reach(angles,spine,0,s,point,4.03F);
    }

    public static Vector3f shoulder(Quaternionf spine,float lift,int s,float halfSpan){
        return new Vector3f(halfSpan*s,9.26F,.12F).rotate(spine).add(0,14.18F+lift,0);
    }

    public static void reach(Map<String,Quaternionf> angles,Quaternionf spine,float lift,int s,
            Vector3f point,float halfSpan){
        reachAndOrient(angles,spine,lift,s,point,halfSpan);
    }

    /** Return the solved forearm so a rigid tool can preserve its bearing. */
    public static Quaternionf reachAndOrient(Map<String,Quaternionf> angles,Quaternionf spine,float lift,int s,
            Vector3f point,float halfSpan){
        var socket=shoulder(spine,lift,s,halfSpan);
        var target=new Vector3f(point).sub(socket);
        float length=target.length();
        if(length<.001F)target.set(0,-1,0);
        target.normalize(Math.clamp(length,1.01F,9.877F));
        var elbow=FighterRig.solve(target,new Vector3f(.72F*s,-1,.67F),
            new Vector3f(0,-5.03F,-.12F),new Vector3f(0,-4.85F,-.24F));
        String k=s==1?"right":"left";
        angles.put("arm_"+k,new Quaternionf(spine).conjugate().mul(elbow.upper()));
        angles.put("fore_"+k,new Quaternionf(elbow.upper()).conjugate().mul(elbow.lower()));
        return elbow.lower();
    }

    /** A free walking step. Keep the floor height when shortening a
     * stride underneath a long hem or a shoulder load. */
    public static void plant(Map<String,Quaternionf> angles,float lift,int s,float hip,
            float x,float rise,float z,float roll){
        float y=1.46F+rise-14.54F-lift;
        float limit=13.077F;
        float dy=Math.clamp(y,-limit,-1.63F);
        var end=new Vector3f(x-hip*s,dy,z);
        float step=(float)Math.hypot(end.x,end.z);
        float available=(float)Math.sqrt(Math.max(0,limit*limit-dy*dy));
        if(step>available){
            end.x*=available/step;
            end.z*=available/step;
        }
        var knee=FighterRig.solve(end,new Vector3f(.35F*s,.14F,-1),
            new Vector3f(0,-7.35F,0),new Vector3f(0,-5.73F,0));
        String side=s==1?"right":"left";
        angles.put("leg_"+side,knee.upper());
        angles.put("shin_"+side,new Quaternionf(knee.upper()).conjugate().mul(knee.lower()));
        float rad=(float)(Math.PI/180);
        angles.put("foot_"+side,new Quaternionf(knee.lower()).conjugate().rotateYXZ(-11*s*rad,-roll*rad,0));
    }

    private static void fit(Map<String,Quaternionf> angles,Map<String,Vector3f> shifts,
            Quaternionf parent,Vector3f origin,Vector3f bend,Vector3f end,Quaternionf oldLower,
            String first,String second,String tip,Vector3f a,Vector3f b) {
        var target=new Vector3f(end).sub(origin);
        float distance=target.length();
        var back=new Quaternionf(parent).conjugate();
        float valid=Math.clamp(distance,Math.abs(a.length()-b.length())+.003F,a.length()+b.length()-.003F);
        if(distance!=valid){
            if(distance<.00001F)target.set(0,-1,0);
            target.normalize(valid);
            var move=new Vector3f(end).sub(target).sub(origin);
            origin.add(move);
            shifts.put(first,move.rotate(back));
        }
        var solve=FighterRig.solve(target,bend.sub(origin),a,b);
        angles.put(first,back.mul(solve.upper()));
        angles.put(second,new Quaternionf(solve.upper()).conjugate().mul(solve.lower()));
        var bearing=new Quaternionf(solve.lower()).conjugate().mul(oldLower);
        if(angles.containsKey(tip))bearing.mul(angles.get(tip));
        angles.put(tip,bearing);
    }
}
