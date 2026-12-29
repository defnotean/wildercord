package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SchoolCadence;
import dev.wildercord.aura.world.MasterCrossing;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import dev.wildercord.aura.world.SwordGrip;
import dev.wildercord.aura.world.SwordGrip.Grip;
import dev.wildercord.aura.world.SwordGrip.Ready;
import dev.wildercord.aura.world.SwordGrip.Stance;
import dev.wildercord.aura.world.SwordGrip.Palm;


/** The fighting stance continues between beats, at rest and on the move.
 * Model coordinates are in pixels. +Y is up, forward is -Z. The right palm
 * is measured from the shoulder line in the chest's frame. The bearing
 * of the point is measured from the line of attack, independently of the
 * turn of the shoulders. */
final class SchoolGuard {
    private SchoolGuard() {}

    static @Nullable Stance school(String method) { return SwordGrip.school(method); }

    static Ready stance(MasterRig rig, MasterRig.Pose base, String name, Stance s,
                        float age,float travel,float moving,float block) {
        return stance(rig,base,name,s,age,travel,moving,block,0,0);
    }

    static Ready stance(MasterRig rig, MasterRig.Pose base, String name, Stance s,
                        float age,float travel,float moving,float block,float dash,float stagger) {
        return stance(rig,base,name,s,age,travel,moving,block,dash,stagger,MasterCrossing.Reaction.NONE);
    }

    static Ready stance(MasterRig rig, MasterRig.Pose base, String name, Stance s,
                        float age,float travel,float moving,float block,float dash,float stagger,
                        MasterCrossing.Reaction answer) {
        var style=SchoolCadence.of(name);
        var defence=SchoolSteps.defence(style);
        float phase=age*2*Mth.PI/s.cycle();
        float breath=Mth.sin(phase), sweep=Mth.cos(phase), punch=breath*breath;
        float gait=travel*s.stepRate()*.6662F;
        var stepShape=SchoolSteps.walk(style,gait);
        float pass=stepShape.pass()*moving, step=stepShape.step()*moving;
        float sway=0, squat=0, yaw=0, pitch=0, tie=0, open=0;
        Grip g=s.guard();
        switch(name) {
            case "ember" -> {
                squat=-.47F*punch;
                yaw=3*breath+6*pass;
                g=g.vary(-.4F*punch,.64F*sweep,.25F*step,3*breath,7*punch-2+5*step,3*pass);
            }
            case "gale" -> {
                sway=breath*.69F-pass;
                pitch=4*breath+8*moving;
                tie=6*sweep;
                open=sweep;
                g=g.vary(.7F*pass,sweep,1.7F*step,8*breath-12*moving,6*sweep-9*step,8*pass);
            }
            case "stone" -> {
                squat=-.33F*breath-1.26F*Math.abs(step);
                pitch=1.8F*breath+5*moving;
                sway=-.8F*pass;
                g=g.vary(.12F*step,-.36F*punch-.5F*Math.abs(step),0,2*pass,2*sweep,0);
            }
            case "rime" -> {
                yaw=1.75F*sweep;
                pitch=2.1F*pass;
                g=g.vary(-.34F*sweep,.3F*breath,1.2F*pass,2*sweep-8*pass,.75F*breath,4*sweep);
            }
            case "thunder" -> {
                float twitch=(float)Math.pow(Math.max(0,breath),10);
                squat=-.87F*twitch;
                pitch=5*twitch-6*pass;
                yaw=11*step;
                g=g.vary(-1.17F*twitch,.65F*twitch,.36F*pass,6*twitch-6*step,-6*twitch,7*pass);
            }
            case "verdant" -> {
                sway=.7F*breath;
                tie=4*sweep;
                open=1.79F*breath;
                g=g.vary(sweep,.7F*breath,1.25F*pass,8*sweep,7*breath,12*sweep);
            }
            case "hollow" -> {
                squat=1.16F*sweep;
                pitch=6*breath;
                yaw=9*sweep-6*pass;
                open=-1.7F*sweep;
                g=g.vary(-.51F*breath,-sweep,-.72F*step,-11*sweep,4*breath+3*pass,-11*breath);
            }
            case "starlit" -> {
                yaw=6*sweep;
                tie=3*breath;
                g=g.vary(1.54F*breath,sweep,1.64F*sweep,17*breath,7*sweep+4*pass,24*breath);
            }
            case "hourglass" -> {
                float swing=(age+.01F)%60;
                float hand=Mth.clamp(Math.min(swing-14,46-swing),-1,1);
                yaw=4*hand;
                g=g.vary(.26F*hand,.34F*hand,0,2*hand,7*hand,4*step);
            }
            case "crimson" -> {
                squat=-.84F*punch;
                pitch=7*punch;
                yaw=-7*breath+14*pass;
                open=.92F*step;
                g=g.vary(sweep,sweep,-.87F*step,-12*step-7*punch,11*breath-9*pass,-9*breath);
            }
            case "tide" -> {
                sway=1.08F*breath;
                yaw=10*sweep;
                tie=-6*breath;
                squat=-.55F*punch;
                g=g.vary(sweep,1.21F*breath,sweep,14*breath,8*sweep+4*step,12*breath);
            }
            case "iron" -> {
                squat=-.48F*Math.abs(pass);
                pitch=1.4F*sweep+4*moving;
                g=g.vary(0,.24F*breath,-.4F*pass,1.4F*step,1.6F*sweep,1.4F*breath);
            }
            case "dune" -> {
                sway=-1.02F*sweep+1.12F*step;
                tie=5*breath;
                yaw=12*breath+10*pass;
                open=1.4F*sweep;
                g=g.vary(.76F*breath,1.13F*sweep,2*pass,-11*sweep,7*breath-5*step,23*breath);
            }
            case "echo" -> {
                float repeat=Mth.sin(phase-.68F);
                yaw=4*breath+4*repeat;
                tie=-3*repeat;
                open=repeat;
                g=g.vary(.44F*repeat,.62F*breath,-.72F*sweep,6*breath,4*repeat,12*sweep);
            }
            case "dawn" -> {
                pitch=2.6F*breath;
                squat=-.33F*punch;
                g=g.vary(0,.76F*breath,.31F*pass,2*step,2*breath,7*sweep);
            }
            case "venom" -> {
                sway=1.11F*breath;
                squat=-.75F*punch;
                yaw=10*sweep+12*pass;
                tie=9*breath;
                open=1.37F*step;
                g=g.vary(.72F*breath,1.12F*sweep,1.23F*pass,12*breath,7*sweep,19*sweep);
            }
        }

        // Open the body for a block or an evasion before the next load.
        // An admitted parry arrests the wrist before the planted knee
        // takes the weight. A late check yields instead of winding up.
        float stop=answer.stop(),press=answer.press(),liftBack=answer.rise(),arc=answer.arc();
        int hand=answer.side();
        // The wrist moves on impact. Swinging the whole guard into a
        // catch in one frame would whip a trailing point through 170°.
        float braced=Math.min(block,1-stagger);
        if(hand!=0){
            float turn=hand*(press*9.2F-liftBack*13.4F);
            sway+=hand*(-.76F*press+.46F*liftBack);
            squat+=-1.21F*press+.56F*liftBack;
            pitch+=9.3F*press-5.8F*liftBack;
            tie+=hand*(5.3F*press-4.7F*liftBack);
            yaw+=turn;
        }
        float skid=defence.slip()*dash;
        yaw+=stepShape.open()*moving+(defence.hip()-s.turn())*braced+skid;
        tie+=defence.roll()*stagger-.32F*skid;
        pitch+=defence.fold()*stagger+dash*Math.abs(defence.slip())*.32F;
        squat+=stepShape.rise()*moving-defence.duck()*braced-1.32F*dash;
        int hip=rig.index("hips");
        float offset=s.weight()+sway;
        float lead=s.lead()*(1-.75F*moving);
        float apart=s.width()-.44F*moving+stepShape.lateral()*moving+.53F*braced;
        float drop=s.height()+squat-.67F*moving;
        drop=Math.max(6.58F,drop);
        float stride=lead+s.stride()*pass;
        float far=Math.abs(apart-2)+Math.abs(offset);
        // Lower the pelvis if a wide step would otherwise drag the sole.
        drop=Math.min(drop,2.25F+Mth.sqrt(Math.max(15,99.9F-stride*stride-far*far)));
        base.p[3*hip]=offset;
        base.p[3*hip+1]=drop;
        base.p[3*hip+2]=0;
        set(base,hip,new Quaternionf());
        var torso=new Quaternionf().rotationYXZ((s.turn()+yaw)*Mth.DEG_TO_RAD,
            -(s.pitch()+pitch+3*block)*Mth.DEG_TO_RAD,(s.roll()+tie)*Mth.DEG_TO_RAD);
        set(base,rig.torso,torso);
        set(base,rig.index("chest"),new Quaternionf());
        set(base,rig.head,new Quaternionf(torso).conjugate().rotateX(-.053F-.08F*moving)
            .rotateY((s.turn()+yaw)*Mth.DEG_TO_RAD*.21F).rotateZ((s.roll()+tie)*Mth.DEG_TO_RAD*.3F));
        for(int side : new int[]{-1,1}) {
            String suffix=side<0?"_r":"_l";
            float lift=Math.max(0,-step*side)*s.lift();
            var target=new Vector3f((apart-2)*side-offset,-drop+2.25F+lift,side*stride);
            var leg=joint(rig,base,"leg"+suffix,"shin"+suffix,target,new Vector3f(side*.36F,0,-1),6,4);
            set(base,rig.index("foot"+suffix),leg.conjugate().rotateY(-side*.24F).rotateX(.14F*lift));
            set(base,rig.index("coat"+suffix),new Quaternionf()
                .rotateX(-.16F-.086F*Math.abs(stride)-.097F*lift).rotateZ(side*(.1F+apart*.033F)));
        }
        // Guarding changes the weapon line without erasing the school's profile.
        g=present(s.guard(),g,defence.bind(),braced);
        if(stagger>0 || dash>0) g=g.vary(-2*stagger,-2.7F*stagger,3*dash,
            defence.roll()*stagger-skid*.75F,-.67F*defence.fold()*stagger-11*dash,skid);
        if(hand!=0){
            // Draw the flat in on impact, return it across the body
            // on the rise. Re-solve both elbows against the new chest.
            g=g.vary(hand*(.76F*stop-1.56F*arc),-.69F*press+1.62F*liftBack,
                1.04F*stop-.75F*liftBack,hand*(7.1F*stop-16.2F*arc),-6*press+12*liftBack,
                hand*(-12*stop+19*arc));
        }
        if(braced>0) open+=braced*(defence.hip()*.08F-open);
        open+=.82F*stop-.66F*press+1.27F*liftBack;
        Palm free=s.free()==null?null:new Palm(s.free().x()+.67F*pass,s.free().y()+open+.77F*step,s.free().z()+1.15F*pass);
        return new Ready(g,free);
    }

    /** Choose the route out of the school's rest once. A passing
     * breath must not flip a half-turn to its opposite mid-guard. */
    private static Grip present(Grip rest,Grip from,Grip to,float amount){
        if(amount<=0)return from;
        if(amount>=1)return to;
        float arc=rest.bearing()+Mth.wrapDegrees(to.bearing()-rest.bearing());
        return new Grip(Mth.lerp(amount,from.x(),to.x()),Mth.lerp(amount,from.y(),to.y()),
            Mth.lerp(amount,from.z(),to.z()),Mth.lerp(amount,from.bearing(),arc),
            Mth.lerp(amount,from.elevation(),to.elevation()),
            from.twist()+Mth.wrapDegrees(to.twist()-from.twist())*amount);
    }

    /** Close the kinematic chain after the spine, hips and cloth have moved.
     * The projected grip lies inside both arm spheres. The wrist stays
     * attached even during a planted ground impact. */
    static void wield(MasterRig rig, MasterRig.Pose pose, MasterBlade blade, Ready hands, float turn) {
        var chest=rig.matrices(pose)[rig.index("chest")];
        var hold=SwordGrip.solve(chest,blade.mesh(),hands,turn);
        Quaternionf forward=joint(rig,pose,"arm_r","forearm_r",hold.palm().add(5,-4,0),
            new Vector3f(-.74F,-1,.84F),4,5);
        set(pose,rig.index("hand_r"),new Quaternionf());
        pose.p[3*rig.sword]=pose.p[3*rig.sword+2]=0;
        pose.p[3*rig.sword+1]=-1;
        set(pose,rig.sword,forward.conjugate().mul(hold.relative()).normalize());
        joint(rig,pose,"arm_l","forearm_l",hold.off().sub(5,4,0),new Vector3f(.74F,-1,.84F),4,5);
        set(pose,rig.index("hand_l"),new Quaternionf());
    }

    /** Law of cosines with an explicit pole for elbows and knees. */
    static Quaternionf joint(MasterRig rig,MasterRig.Pose pose,String upper,String lower,
                                     Vector3f target,Vector3f pole,float a,float b) {
        float length=target.length();
        if(length<1E-5F) target.set(0,-1,0);
        else target.div(length);
        length=Mth.clamp(length,Math.abs(a-b)+.001F,a+b-.001F);
        float along=(a*a+length*length-b*b)/(2*length);
        pole.fma(-pole.dot(target),target);
        if(pole.lengthSquared()<1E-6F) pole.set(0,1,0).cross(target);
        pole.normalize(Mth.sqrt(Math.max(0,a*a-along*along))).fma(along,target);
        Quaternionf first=new Quaternionf().rotationTo(0,-1,0,pole.x,pole.y,pole.z);
        target.mul(length).sub(pole);
        Quaternionf second=new Quaternionf().rotationTo(0,-1,0,target.x,target.y,target.z);
        set(pose,rig.index(upper),first);
        set(pose,rig.index(lower),first.conjugate().mul(second));
        return second;
    }

    static void set(MasterRig.Pose out,int i,Quaternionf q) {
        out.q[i*4]=q.x;
        out.q[i*4+1]=q.y;
        out.q[i*4+2]=q.z;
        out.q[i*4+3]=q.w;
    }
}
