package dev.wildercord.aura.world;

import java.util.HashMap;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Fit a rendered fist to the solved weapon. The hand's local Y axis
 * follows the shaft. Keep the blade, soles and sight line fixed as the
 * shoulders help. A cached contact may be seen by many cameras. */
public final class RoadGrip {
    private RoadGrip(){}

    public static Map<String,Quaternionf> fit(FighterRig.Pose pose,RoadForm form,float age,RoadRecovery stop){
        var out=new HashMap<>(pose.joints());
        float weight=0;
        if(form!=null && (form.cut==RoadForm.Cut.HEAD && form.actor.kind()!=RoadForm.Kind.HUNTER ||
                form.cut==RoadForm.Cut.HEW && form.actor.kind()==RoadForm.Kind.CROWN)){
            float t=(stop==null?age:Math.min(age,stop.time()))-form.launch;
            weight=ease((t+5)/2)*ease((2-t)/1.5F);
            if(stop!=null)weight*=ease((stop.time()+2-age)/1.5F);
            if(weight>0)weight=brace(out,pose,weight);
        }

        var hilt=pose.weapon().getNormalizedRotation(new Quaternionf()).rotateX(-90*FighterRig.RAD);
        var torso=out.get("body");
        var right=new Quaternionf(torso).mul(out.get("arm_right")).mul(out.get("fore_right"));
        turn(out,"right",right,hilt,1);
        if(weight>0){
            var left=new Quaternionf(torso).mul(out.get("arm_left")).mul(out.get("fore_left"));
            turn(out,"left",left,hilt,weight);
        }
        if(form!=null && form.actor.practice()){
            out.putIfAbsent("hand_left",new Quaternionf());
            // Close the school figure's fingers around the rear wrap.
            for(int i=0;i<4;i++)
                out.put("digit_"+i,new Quaternionf().rotationX((7+3*i+weight*(38+4*i))*FighterRig.RAD));
        }
        return out;
    }

    private static float ease(float fraction){
        float t=Math.clamp(fraction,0,1);
        return t*t*(3-2*t);
    }

    /** The high chamber ordinarily places the wrap beyond either arm's
     * useful span. Move the free shoulder forward and drop into the grip
     * while looking over the descending edge. Keep the original sword,
     * stance and eye line. Let go as the cut accelerates. */
    private static float brace(Map<String,Quaternionf> out,FighterRig.Pose pose,float weight){
        var torso=out.get("body");
        var load=torso.getEulerAnglesYXZ(new Vector3f());
        var lean=new Quaternionf().rotationYXZ(load.y-2*FighterRig.RAD,
            load.x-6*FighterRig.RAD,load.z-5*FighterRig.RAD);
        var lead=pose.weapon().getTranslation(new Vector3f());
        // An incoming blow can put the sword in a different place. Never
        // force the wrist past full extension to finish an interrupted hold.
        var socket=lean.transform(new Vector3f(6.25F,9.85F,.12F)).add(0,11.4F+pose.lift(),0);
        weight*=ease((8.75F-socket.distance(lead))/.14F);
        if(weight<=0)return 0;
        var body=new Quaternionf(torso).slerp(lean,weight);
        var upper=new Quaternionf(torso).mul(out.get("arm_left"));
        var lower=new Quaternionf(upper).mul(out.get("fore_left"));
        var palm=new Vector3f(-6.25F,9.85F,.12F).rotate(torso).add(0,11.4F+pose.lift(),0)
            .add(new Vector3f(0,-4.73F,-.12F).rotate(upper))
            .add(new Vector3f(0,-4.05F,-.24F).rotate(lower));
        var leather=pose.weapon().transformPosition(new Vector3f(0,0,LowBrace.WRAP));
        out.put("head",new Quaternionf(body).conjugate().mul(torso).mul(out.get("head")));
        out.put("body",body);
        FighterRig.reach(out,body,pose.lift(),1,lead);
        FighterRig.reach(out,body,pose.lift(),-1,palm.lerp(leather,weight));
        return weight;
    }

    private static void turn(Map<String,Quaternionf> out,String side,Quaternionf lower,
                             Quaternionf hilt,float amount){
        var wrist=lower.conjugate().mul(hilt).normalize();
        if(amount<1)wrist=new Quaternionf().slerp(wrist,amount);
        // Share the twist with the forearm, around the actual elbow to
        // wrist axis. The sine crosses a half turn without a sign jump.
        var axis=new Vector3f(0,-4.05F,-.24F).normalize();
        float sine=2*wrist.w*(axis.y*wrist.y+axis.z*wrist.z);
        var roll=new Quaternionf().rotationAxis(1.08F*sine,axis);
        var name="fore_"+side;
        out.put(name,new Quaternionf(out.get(name)).mul(roll));
        out.put("hand_"+side,roll.conjugate().mul(wrist));
    }
}
