package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.CutStep;
import dev.wildercord.aura.world.SchoolStroke;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Placement through the whole strike. The stance provides the opening
 * and closing frames. Between them each motion defines its lead foot,
 * the direction of the weight transfer and the unweighted leg. */
final class SchoolFootwork {
    private SchoolFootwork() {}

    static MasterRig.Pose sample(MasterRig rig,MasterRig.Pose rest,int code,int id,float age,SchoolStroke.Action cut) {
        float weight=cut.body().weight();
        if(weight<=0) return rest.copy();
        var pose=TechniqueRig.sample(rig,rest,code,id,age,cut.body());
        // Idle breathing translates the chest. The loaded blade has a
        // deterministic shoulder pivot even on the far side of a network.
        int chest=3*rig.index("chest");
        pose.p[chest]=Mth.lerp(weight,rest.p[chest],0);
        pose.p[chest+1]=Mth.lerp(weight,rest.p[chest+1],6);
        pose.p[chest+2]=Mth.lerp(weight,rest.p[chest+2],0);
        var stance=CutStep.of(cut);
        float yaw=stance.yaw();
        float y=stance.height();
        int hip=rig.index("hips");
        pose.p[hip*3]=Mth.lerp(weight,rest.p[hip*3],stance.across());
        pose.p[hip*3+1]=Mth.lerp(weight,rest.p[hip*3+1],y+stance.vault());
        pose.p[hip*3+2]=Mth.lerp(weight,rest.p[hip*3+2],-stance.push());
        pose.preRotate(hip,new Quaternionf().rotateY(yaw*weight));
        pose.preRotate(rig.torso,new Quaternionf().rotateY(-yaw*weight*.76F));
        pose.preRotate(rig.head,new Quaternionf().rotateY(-yaw*weight*.24F));
        leg(rig,pose,rest,stance.right(),-1,y,stance.rightKnee(),yaw,weight);
        leg(rig,pose,rest,stance.left(), 1,y,stance.leftKnee(),yaw,weight);
        return pose;
    }

    private static void leg(MasterRig rig, MasterRig.Pose pose,MasterRig.Pose rest,Vector3f target,
                            int side,float height,float knee,float yaw,float weight) {
        String suffix=side<0?"_r":"_l";
        target.y=2.25F-height+knee;
        var leg=SchoolGuard.joint(rig,pose,"leg"+suffix,"shin"+suffix,target,new Vector3f(side*.39F,0,-1),6,4);
        SchoolGuard.set(pose,rig.index("foot"+suffix),leg.conjugate().rotateY(-yaw-side*.3F).rotateX(knee*.19F));
        if(weight<1) for(String part : new String[]{"leg","shin","foot"}) {
            int bone=rig.index(part+suffix);
            int i=4*bone;
            var q=new Quaternionf(rest.q[i],rest.q[i+1],rest.q[i+2],rest.q[i+3]);
            q.slerp(new Quaternionf(pose.q[i],pose.q[i+1],pose.q[i+2],pose.q[i+3]),weight);
            SchoolGuard.set(pose,bone,q);
        }
    }
}
