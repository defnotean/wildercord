package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static dev.wildercord.aura.world.GuardPose.*;

/** A short, two-handed defence. Recover the open hand from the ground,
 * bring the grip across the ribs and push from underneath the crossing.
 * Neither arm may be lengthened to catch a distant pommel. */
final class LowBrace {
    private LowBrace(){}
    static final int TOGETHER=1<<31;
    static final float WRAP=3.53F;

    // The ordinary catch takes the pressure deep into the bent knee.
    // A familiar pair turns sooner and has the hips back under the hands
    // by the end of the slide. Both must still earn the final lever.
    static final GuardPose PURSUIT=DROP.body(-37,31,-19,-5.1F,5,0);
    static final GuardPose RECOVER=SWING.body(-14,39,-9,-2.67F,5,0);
    static final GuardPose CATCH=KNEEL.body(-15,23,15,-6.6F,5,0)
        .lead(-7.38F,.9F,-4.46F,-48,43,-1).free(3,1,-6);
    static final GuardPose SINK=KNEEL.body(-17,18,20,-7.34F,5,0)
        .lead(-7.29F,.48F,-4.69F,-50,40,-6).free(3,1,-6);
    static final GuardPose PIVOT=KNEEL.body(-21,20,17,-6.48F,5,0)
        .lead(-7.39F,.72F,-4.51F,-54,42,-14).free(3,1,-6);
    static final GuardPose GUIDE=KNEEL.body(-17,22,16,-6.92F,5,0)
        .lead(-7.44F,.73F,-4.43F,-48,43,-9).free(3,1,-6);
    static final GuardPose DRIVE=KNEEL.body(-24,20,15,-5.37F,5,0)
        .lead(-7.43F,.89F,-4.41F,-57,46,-19).free(3,1,-6);
    static final GuardPose LEVER=COVER.body(-27,20,13,-3.8F,4,0)
        .lead(-7.45F,1.06F,-4.36F,-58,43,-25).free(3,-2,-6);
    static final GuardPose RETURN=RISE.free(-5,-2,1);
    static final GuardPose SPRING=COVER.body(-24,21,13,-3.46F,4,0)
        .lead(-7.49F,1.16F,-4.27F,-56,41,-28).free(3,-2,-6);

    /** Knee flexion alone cannot widen an already planted stance. */
    static float stance(GuardPose g){
        if(g==PURSUIT)return DROP.lift();
        if(g==RECOVER)return SWING.lift();
        if(g==SINK || g==GUIDE)return CATCH.lift();
        return g==SPRING?LEVER.lift():g.lift();
    }

    static boolean joined(GuardPose pose){
        return pose==CATCH || pose==SINK || pose==PIVOT || pose==GUIDE ||
            pose==DRIVE || pose==LEVER || pose==SPRING;
    }

    /** Confirm the physical supporting hand before scoring the leverage.
     * These are the same endpoints that FencerFit retains on the model. */
    static boolean secure(FighterRig.Pose pose){
        var joints=pose.joints();
        var torso=joints.get("body");
        var upper=new Quaternionf(torso).mul(joints.get("arm_left"));
        var lower=new Quaternionf(upper).mul(joints.get("fore_left"));
        var hand=new Vector3f(-6.25F,9.85F,.12F).rotate(torso).add(0,11.4F+pose.lift(),0)
            .add(new Vector3f(0,-4.73F,-.12F).rotate(upper))
            .add(new Vector3f(0,-4.05F,-.24F).rotate(lower));
        var shaft=pose.weapon().transformPosition(new Vector3f(0,0,WRAP));
        var palm=new Vector3f(0,-1,0).rotate(lower.mul(joints.get("hand_left")));
        return hand.distanceSquared(shaft)<.024F*.024F &&
            palm.dot(pose.weapon().transformDirection(new Vector3f(0,0,1)))>.998F;
    }

    static boolean ready(ExchangeRead.Student self,LifeHistory.Tie tie,DiscipleLife.Mood mood,int meetings){
        if(!ExchangeRead.accepts(self) || self.hurt()>10 || self.rest()<43 || self.power()<27 ||
                self.practice()==0 || tie.familiarity()==0 || tie.fear()>6)return false;
        int rhythm=Math.min(4,self.practice())+Math.min(6,tie.familiarity())+
            Math.min(3,meetings)+Math.min(4,self.trust()/13);
        int strain=Math.max(0,60-self.rest())/4+self.hurt()/3+tie.resentment()*2+tie.fear();
        if(mood==DiscipleLife.Mood.GLAD)rhythm+=2;
        if(mood==DiscipleLife.Mood.PROUD && self.pride()>65)strain+=3;
        return rhythm-strain>=7;
    }
    static boolean ready(SectMember self,SectMember other,ExchangeRead.Student state){
        var tie=Life.toward(self,Life.identity(other));
        return ready(state,tie,self.life().mood(self.level().getGameTime()),self.friends().meetings(other.person()));
    }

    /** The left palm leaves the stone ahead of the twist. Once both
     * hands close, keep their separation constant along the real haft. */
    static void carry(Vector3f free,Vector3f haft,float hold,GuardPose a,GuardPose b){
        if(a==FencingPass.PROP){
            // Reach for the position the haft will occupy as it comes
            // across. Chasing the high outside edge would lock the elbow.
            float u=4*hold*(1-hold);
            free.set(a.offX(),a.offY(),a.offZ()).lerp(haft,hold).add(-2.2F*u,0,-1.5F*u);
        }else if(!joined(b)){
            // Release around the outside of the sleeve. A straight
            // interpolation cuts back through the shoulder.
            float u=4*hold*(1-hold);
            free.set(b.offX(),b.offY(),b.offZ()).lerp(haft,hold);
            if(b==RETURN)free.add(-3.6F*u,-1.1F*u,-2.95F*u);
            else free.add(-1.2F*u,-1.3F*u,-.45F*u);
        }else free.set(haft);
    }
    static float hold(FencingPass.Motion m,boolean lead,GuardPose a,GuardPose b){
        if(lead || !m.paired())return 0;
        boolean held=joined(a),next=joined(b);
        if(held==next)return held?1:0;
        float u=m.stride(lead);
        if(!held)u+=u*(1-u)*(.24F*m.control(lead)-.07F);
        float grip=u*u*(3-2*u);
        return held?1-grip:grip;
    }
}
