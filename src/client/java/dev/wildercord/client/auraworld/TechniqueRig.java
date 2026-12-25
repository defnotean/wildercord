package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MasterAnimationRules;
import dev.wildercord.aura.world.MasterTechniques;
import dev.wildercord.aura.world.SchoolForms;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/** Carry the combat pose through the jointed rig. The source angles are
 * absolute in the classic model. Its arms and head are siblings of the
 * torso. Here the chest, forearms, hands and blade form a chain. */
final class TechniqueRig {
    private TechniqueRig() {}

    static MasterRig.Pose sample(MasterRig rig, MasterRig.Pose base, int code, int id, float age,
                                 int tell, int active, int recovery) {
        boolean combo=code==MasterAnimationRules.TECHNIQUE;
        var pose=combo?MasterTechniques.sample(id,age):MasterAnimationRules.sample(code,age,tell,active,recovery);
        return sample(rig,base,code,id,age,pose);
    }

    static MasterRig.Pose sample(MasterRig rig, MasterRig.Pose base, int code, int id, float age,
                                 MasterAnimationRules.Pose pose) {
        boolean combo=code==MasterAnimationRules.TECHNIQUE;
        if (pose.weight()<=0) return base;
        var out=base.copy();
        var technique=combo?MasterTechniques.byId(id):null;
        var form=combo?SchoolForms.byId(id):null;
        float jump=0,lean=0,fold=0,pivot=0,hand=0;
        if (technique!=null) {
            int n=0;
            while (n+1<technique.strikes().size() && age>technique.impact(n)+1) n++;
            var cut=technique.strikes().get(n);
            float start=technique.impact(n)-cut.tell();
            float f=Mth.clamp((age-start)/cut.tell(),0,1);
            float gather=Mth.sin(Mth.PI*f);
            float extend=f*f*(3-2*f)*(1-Mth.clamp((age-technique.impact(n))/4,0,1));
            fold=(cut.heavy()?.34F:.18F)*gather;
            lean=(float)cut.step()*.58F*extend;
            if (form!=null) {
                var beat=form.beats().get(n);
                float sign=beat.backhand()?-1:1;
                float arc=Math.max(0,Mth.sin((f-.12F)*Mth.PI/.88F));
                switch (beat.motion()) {
                    case KITE -> { jump=6.4F*arc; fold+=.8F*arc; pivot=sign*.46F*gather; }
                    case PINWHEEL, SANDSKATE -> { lean+=extend*1.5F; pivot=sign*.31F*gather; }
                    case WRAITH, QUICKDRAW, STING -> { lean+=extend*1.67F; fold+=.53F*gather; }
                    case ZENITH, BLOOM, SALUTE -> { jump=2.16F*arc; fold+=.28F*gather; hand=.3F*gather; }
                    case COMET -> { jump=4.1F*arc; lean+=1.76F*extend; }
                    case COIL, MIRAGE, WIND, UNWIND -> { pivot=sign*.62F*gather; hand=-.37F*gather; }
                    case HAMMER, PILE_DRIVER, FIREBRAND, RAM -> { fold+=.52F*gather; lean+=1.12F*extend; }
                    case REEL, CHIME -> { hand=.51F*extend; pivot=sign*.35F*extend; }
                    default -> { lean+=(float)beat.advance()*.24F*extend; hand=.23F*arc; }
                }
            }
        }

        float split=Math.abs(pose.stance());
        float hips=11.7F-split*4.4F;
        var body=pose.body();
        Quaternionf trunk=angles(body);
        float open=split*6.9F;
        int h=rig.index("hips");
        out.p[h*3]=pivot;
        out.p[h*3+1]=hips+jump;
        out.p[h*3+2]=-lean;
        set(out,h,new Quaternionf().rotateY(pose.rootYaw()));
        set(out,rig.torso,trunk);
        set(out,rig.index("chest"),new Quaternionf());
        set(out,rig.head,new Quaternionf(trunk).conjugate().mul(angles(pose.head())));
        arm(rig,out,trunk,pose.sword(),true,fold+.22F);
        arm(rig,out,trunk,pose.offhand(),false,fold*.7F+.53F);
        set(out,rig.sword,new Quaternionf().rotateX(-Mth.HALF_PI-Mth.DEG_TO_RAD*pose.bladeTilt()).rotateZ(hand));

        // Keep each sole level through a wide or narrow stance. The six
        // pixel thigh meets a four pixel shin above a 2.25 pixel boot.
        leg(rig,out,true,hips-2.25F-jump*.41F,open+lean,pivot);
        leg(rig,out,false,hips-2.25F-jump*.16F,-open+lean,pivot);
        set(out,rig.index("coat_l"),new Quaternionf().rotateX(-.17F-open*.074F).rotateZ(.16F));
        set(out,rig.index("coat_r"),new Quaternionf().rotateX(-.18F-open*.099F).rotateZ(-.16F));
        MasterRig.blend(base,out,pose.weight(),out);
        return out;
    }

    private static Quaternionf angles(MasterAnimationRules.Joint pose) {
        return new Quaternionf().rotationZYX(pose.z(),pose.y(),-pose.x());
    }

    private static void set(MasterRig.Pose out,int i,Quaternionf q) {
        out.q[i*4]=q.x;
        out.q[i*4+1]=q.y;
        out.q[i*4+2]=q.z;
        out.q[i*4+3]=q.w;
    }

    private static void arm(MasterRig rig, MasterRig.Pose out, Quaternionf trunk, MasterAnimationRules.Joint arm,
                            boolean sword, float bend) {
        var local=new Quaternionf(trunk).conjugate().mul(angles(arm));
        set(out,rig.index(sword?"arm_r":"arm_l"),local.rotateX(-bend*.49F));
        set(out,rig.index(sword?"forearm_r":"forearm_l"),new Quaternionf().rotateX(bend));
        set(out,rig.index(sword?"hand_r":"hand_l"),new Quaternionf().rotateX(-bend*.51F));
    }

    private static void leg(MasterRig rig,MasterRig.Pose out,boolean right,float drop,float depth,float shift) {
        float spread=(right?-1:1)*.98F-shift;
        float roll=(float)Math.atan2(spread,drop);
        float along=(float)Math.hypot(drop,spread);
        float reach=Math.clamp((float)Math.hypot(along,depth),2.01F,9.99F);
        float bend=(float)Math.acos(Math.clamp((reach*reach-52)/48,-1F,1F));
        float thigh=(float)(Math.atan2(-depth,along)+Math.atan2(4*Mth.sin(bend),6+4*Mth.cos(bend)));
        var leg=new Quaternionf().rotateZ(roll).rotateX(thigh);
        set(out,rig.index(right?"leg_r":"leg_l"),leg);
        set(out,rig.index(right?"shin_r":"shin_l"),new Quaternionf().rotateX(-bend));
        set(out,rig.index(right?"foot_r":"foot_l"),leg.rotateX(-bend).conjugate().rotateY(right?.19F:-.11F));
    }
}
