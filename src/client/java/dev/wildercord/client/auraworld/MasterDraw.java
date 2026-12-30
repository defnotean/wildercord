package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MasterApproach;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The ceremonial swords are longer than an arm. The carrier at the
 * belt opens at the side. The near hand unclips the blade and swings it
 * outboard. The sword hand takes the weight before the other lets go.
 * All points are in the same space as the fitted, right-handed figure. */
record MasterDraw(MasterBlade blade,float phase,Matrix4f guard,boolean both){
    static float phase(long unhook,double now,String id){
        if(unhook<0)return 1;
        if(unhook==Long.MAX_VALUE)return 0;
        return (float)Math.clamp((now-unhook)/MasterApproach.drawTicks(id),0,1);
    }
    static float ease(float t,float a,float b){
        float w=Math.clamp((t-a)/(b-a),0,1);
        return w*w*(3-2*w);
    }

    /** Preserve the normal wield solve for the end, even for the four
     * high guards. Where the hand actually finishes determines release. */
    static MasterDraw begin(MasterRig rig,MasterBlade blade,MasterRig.Pose visible,
                            MasterWalk.Step step,float age,float time){
        if(time<=0)return new MasterDraw(blade,0,new Matrix4f(),false);
        var at=rig.matrices(visible);
        var guard=blade.contact(at[rig.sword]);
        var off=at[rig.index("hand_l")].transformPosition(0,-1,0,new Vector3f());
        boolean shared=off.distanceSquared(guard.transformPosition(0,0,4.47f,new Vector3f()))<.59f;
        var pause=rig.sample(rig.clip("idle"),age/20,rig.newPose());
        MasterWalk.perform(rig,pause,step,age);
        float lift=ease(time,.08f,.52f)*(1-ease(time,.55f,.87f));
        pause.preRotate(rig.torso,new Quaternionf().rotationYXZ(-.21f*lift,-.075f*lift,.063f*lift));
        pause.preRotate(rig.head,new Quaternionf().rotationYXZ(.12f*lift,-.085f*lift,0));
        MasterRig.blend(pause,visible,ease(time,.22f,.96f),visible);
        visible.scale(rig.sword,1);
        visible.scale(rig.sheathHilt,0);
        return new MasterDraw(blade,time,guard,shared);
    }

    float hand(int side){
        if(side<0)return ease(phase,.36f,.63f);
        return ease(phase,.008f,.209f)*(both?1:1-ease(phase,.72f,.95f));
    }

    /** The left hand slides down the wrap to make room for the right. */
    float wrap(){return 1.13f+3.34f*ease(phase,.28f,.54f);}

    private static Quaternionf bearing(float yaw,float elevation,float twist){
        return new Quaternionf().rotationYXZ(yaw,elevation,twist);
    }

    /** Keep a point on the real edge above the paving. The guard stays
     * outboard until the long tip passes the boots. */
    Matrix4f present(Matrix4f carrier,Vector3f right,Vector3f left,float arm){
        float t=phase;
        var cradle=carrier.transformPosition(1.88f,.16f,-10.06f,new Vector3f());
        var rear=carrier.transformDirection(0,0,1,new Vector3f()).normalize();
        float yaw=(float)Math.atan2(rear.x,rear.z);
        float pitch=(float)Math.asin(Math.clamp(rear.y,-.252f,.07f));
        var orient=bearing(-(float)Math.PI+yaw+.094f,pitch,.12f);
        // Lift away from the belt before rolling the point toward
        // the horizon. Keep the forward palm in front of the ribs.
        var mid=new Vector3f(right).add(left).mul(.5f);
        var lift=new Vector3f(mid).add(5.84f,-3.6f,-4.84f);
        var turn=new Vector3f(mid).add(.77f,-2.72f,-6.28f);
        var offer=new Vector3f(mid).add(-1.74f,-2.14f,-6.12f);
        var palm=cradle.lerp(lift,ease(t,.21f,.409f));
        palm.lerp(turn,ease(t,.372f,.64f));
        palm.lerp(offer,ease(t,.625f,.794f));
        orient.slerp(bearing(-1.93f,-.119f,.39f),ease(t,.234f,.436f));
        orient.slerp(bearing(-.623f,.081f,.37f),ease(t,.414f,.643f));
        orient.slerp(bearing(.022f,.268f,.27f),ease(t,.622f,.795f));
        float settle=ease(t,.758f,.999f);
        palm.lerp(guard.getTranslation(new Vector3f()),settle);
        orient.slerp(guard.getNormalizedRotation(new Quaternionf()),settle);
        var back=orient.transform(0,0,wrap(),new Vector3f());
        for(int k=0;k<3;k++){
            limit(palm,left,back,arm,hand(1)*(1-settle));
            limit(palm,right,null,arm,hand(-1)*(1-settle));
        }
        return blade.contact(new Matrix4f().translationRotate(palm,orient));
    }

    private static void limit(Vector3f palm,Vector3f cap,Vector3f wrap,float reach,float weight){
        if(weight==0)return;
        var direction=new Vector3f(palm).sub(cap);
        if(wrap!=null)direction.add(wrap);
        float span=direction.length();
        if(span>reach)palm.fma(weight*(reach/span-1),direction);
    }

    void place(MasterWalk.Step step,Matrix4f ankle,int side,float open,float lead){
        float weight=side>0?ease(phase,.335f,.63f):ease(phase,.648f,.946f);
        if(weight>=1)return;
        var next=ankle.getTranslation(new Vector3f());
        var rot=ankle.getNormalizedRotation(new Quaternionf());
        step.place(ankle,side,open,lead);
        if(weight==0)return;
        var pos=ankle.getTranslation(new Vector3f()).lerp(next,weight);
        pos.y+=step.way().lift()*.59f*(float)Math.sin(weight*Math.PI);
        ankle.translationRotate(pos,ankle.getNormalizedRotation(new Quaternionf()).slerp(rot,weight));
    }
}
