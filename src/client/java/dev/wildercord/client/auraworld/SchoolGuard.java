package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SchoolCadence;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/** The fighting stance continues between beats, at rest and on the move.
 * Model coordinates are in pixels. +Y is up, forward is -Z. The right palm
 * is measured from the shoulder line in the chest's frame. The bearing
 * of the point is measured from the line of attack, independently of the
 * turn of the shoulders. */
final class SchoolGuard {
    private SchoolGuard() {}

    record Grip(float x,float y,float z,float bearing,float elevation,float twist) {
        Grip vary(float x,float y,float z,float bearing,float elevation,float twist) {
            return new Grip(this.x+x,this.y+y,this.z+z,this.bearing+bearing,this.elevation+elevation,this.twist+twist);
        }

        Grip mix(Grip to,float t) {
            if(t<=0) return this;
            if(t>=1) return to;
            return new Grip(Mth.lerp(t,x,to.x),Mth.lerp(t,y,to.y),Mth.lerp(t,z,to.z),
                bearing+Mth.wrapDegrees(to.bearing-bearing)*t,
                Mth.lerp(t,elevation,to.elevation),twist+Mth.wrapDegrees(to.twist-twist)*t);
        }

        Grip reverse() {
            return new Grip(-3-x,y,z,-bearing,elevation,-twist);
        }
    }

    // A hand without a free-arm target closes on the rear of the grip.
    record Palm(float x,float y,float z) {}
    record Stance(float height,float width,float lead,float weight,float pitch,float turn,float roll,
                  Grip guard,@Nullable Palm free,float cycle,float stride,float lift,float stepRate) {
        boolean joined() { return free==null; }
    }

    private static final Map<String,Stance> TABLE=Map.ofEntries(
        // Ember keeps a hot edge cocked out to the right, both hands low.
        Map.entry("ember",new Stance(10.4F,4,2,-.7F,11,-13,5,
            new Grip(-2,-4,-5,-78,28,11),null,43,3.3F,1.8F,1.1F)),
        // Gale runs with the trailing edge streaming behind an extended lead arm.
        Map.entry("gale",new Stance(10,3,-3.7F,.8F,27,30,-13,
            new Grip(-8,-4,4,-107,22,-18),new Palm(5,-1,-7),31,5.2F,3.5F,1.24F)),
        // Stone carries the slab over one shoulder, elbows tucked, feet apart.
        Map.entry("stone",new Stance(9.3F,5.6F,-1.7F,.15F,2,19,3,
            new Grip(-3,1,-5,-104,44,15),null,93,2.7F,2.34F,.71F)),
        // Rime fences in profile, arm already extended in the line of the thrust.
        Map.entry("rime",new Stance(10.65F,2.5F,3.96F,-1,-5,-40,-3,
            new Grip(-4,-1,-7.6F,39,6,-19),new Palm(5,-3,6),114,3,.65F,.98F)),
        // Thunder is compressed above the front knee in a cross-body draw.
        Map.entry("thunder",new Stance(8.15F,3.4F,-5.5F,1.16F,29,34,8,
            new Grip(-1,-5,-5,65,8,-28),new Palm(4,-5,-4),35,4.15F,1.27F,1.33F)),
        // Verdant keeps the seed hand open to the sky; the tip sways like a branch.
        Map.entry("verdant",new Stance(11.3F,3.51F,-1.5F,.42F,2,12,-6,
            new Grip(-7,-5,-3,-66,57,-12),new Palm(8,1,-5),71,3,2,.88F)),
        // Hollow offers an empty palm, dragging the broken edge away behind it.
        Map.entry("hollow",new Stance(9.41F,4.1F,-3,.8F,16,51,-22,
            new Grip(-8,-5,1,-111,-13,31),new Palm(2,2,-6),81,4,.48F,.86F)),
        // Starlit traces a high orbit over the brow.
        Map.entry("starlit",new Stance(11.5F,2.82F,1,.04F,-8,-15,5,
            new Grip(-7,4,-4,-83,18,-27),new Palm(2,-2,-4),97,2.51F,2.29F,.8F)),
        // Hourglass holds the cage at eye height and measures the passing beat.
        Map.entry("hourglass",new Stance(11.91F,2.6F,1.24F,-.04F,0,-22,0,
            new Grip(-7,1,-5,-78,66,4),new Palm(4,-4,-4),60,2,1.62F,1)),
        // Crimson advances with a high elbow and a forward, grasping free hand.
        Map.entry("crimson",new Stance(8.68F,4.87F,4,-1.08F,31,-19,16,
            new Grip(-9,2,2,-113,44,0),new Palm(4,-4,-6),38,4.8F,2.6F,1.18F)),
        // Tide rolls the whole weight across a low, broad two-handed guard.
        Map.entry("tide",new Stance(9.92F,4.61F,-2,.84F,8,14,-12,
            new Grip(-2,-3,-6,-68,-11,4),null,78,3.91F,1.38F,.94F)),
        // Iron braces the flat across the breast like a shield.
        Map.entry("iron",new Stance(9.82F,4.25F,2.61F,-.26F,10,-13,0,
            new Grip(0,-3,-5,55,41,-31),null,107,2.46F,1.2F,.79F)),
        // Dune balances on the rear leg with the curved blade sweeping out to the side.
        Map.entry("dune",new Stance(9.17F,3.62F,4.64F,.92F,-13,-44,19,
            new Grip(-8,-4,1,-116,14,19),new Palm(8,4,-1),54,4.33F,.91F,1.11F)),
        // Echo listens with the fork out to the left. The free hand damps the resonance.
        Map.entry("echo",new Stance(10.73F,3.58F,-2.72F,.31F,5,31,-10,
            new Grip(-1,-2,-6,61,22,-42),new Palm(3,3,-3),53,3.42F,1.84F,.96F)),
        // Dawn holds a formal, upright salute with the sun just above the heart.
        Map.entry("dawn",new Stance(11.74F,2.43F,-1.64F,0,-5,2,0,
            new Grip(-3,-2,-6,-57,82,-42),null,76,2.75F,2.79F,.9F)),
        // Venom coils just off the ground with the point already hunting a gap.
        Map.entry("venom",new Stance(7.64F,4.58F,4.85F,-1.1F,36,-32,-16,
            new Grip(-7,-4,-4,-67,-3,18),new Palm(8,-5,2),48,4.31F,.69F,1.23F))
    );

    static @Nullable Stance school(String method) { return TABLE.get(method); }

    record Ready(Grip sword,@Nullable Palm free) {}

    /** Each gait has an independent centre of mass, hand action and lead.
     * Stride comes from distance covered; the idle action runs on time. */
    static Ready stance(MasterRig rig, MasterRig.Pose base, String name, Stance s,
                        float age,float travel,float moving,float block) {
        return stance(rig,base,name,s,age,travel,moving,block,0,0);
    }

    static Ready stance(MasterRig rig, MasterRig.Pose base, String name, Stance s,
                        float age,float travel,float moving,float block,float dash,float stagger) {
        var style=SchoolCadence.of(name);
        var defence=SchoolSteps.defence(style);
        float phase=age*2*Mth.PI/s.cycle;
        float breath=Mth.sin(phase), sweep=Mth.cos(phase), punch=breath*breath;
        float gait=travel*s.stepRate*.6662F;
        var stepShape=SchoolSteps.walk(style,gait);
        float pass=stepShape.pass()*moving, step=stepShape.step()*moving;
        float sway=0, squat=0, yaw=0, pitch=0, tie=0, open=0;
        Grip g=s.guard;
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
        float braced=block*(1-stagger);
        float skid=defence.slip()*dash;
        yaw+=stepShape.open()*moving+(defence.hip()-s.turn)*braced+skid;
        tie+=defence.roll()*stagger-.32F*skid;
        pitch+=defence.fold()*stagger+dash*Math.abs(defence.slip())*.32F;
        squat+=stepShape.rise()*moving-defence.duck()*braced-1.32F*dash;
        int hip=rig.index("hips");
        float offset=s.weight+sway;
        float lead=s.lead*(1-.75F*moving);
        float apart=s.width-.44F*moving+stepShape.lateral()*moving+.53F*braced;
        float drop=s.height+squat-.67F*moving;
        drop=Math.max(6.58F,drop);
        float stride=lead+s.stride*pass;
        float far=Math.abs(apart-2)+Math.abs(offset);
        // Lower the pelvis if a wide step would otherwise drag the sole.
        drop=Math.min(drop,2.25F+Mth.sqrt(Math.max(15,99.9F-stride*stride-far*far)));
        base.p[3*hip]=offset;
        base.p[3*hip+1]=drop;
        base.p[3*hip+2]=0;
        set(base,hip,new Quaternionf());
        var torso=new Quaternionf().rotationYXZ((s.turn+yaw)*Mth.DEG_TO_RAD,
            -(s.pitch+pitch+3*block)*Mth.DEG_TO_RAD,(s.roll+tie)*Mth.DEG_TO_RAD);
        set(base,rig.torso,torso);
        set(base,rig.index("chest"),new Quaternionf());
        set(base,rig.head,new Quaternionf(torso).conjugate().rotateX(-.053F-.08F*moving)
            .rotateY((s.turn+yaw)*Mth.DEG_TO_RAD*.21F).rotateZ((s.roll+tie)*Mth.DEG_TO_RAD*.3F));
        for(int side : new int[]{-1,1}) {
            String suffix=side<0?"_r":"_l";
            float lift=Math.max(0,-step*side)*s.lift;
            var target=new Vector3f((apart-2)*side-offset,-drop+2.25F+lift,side*stride);
            var leg=joint(rig,base,"leg"+suffix,"shin"+suffix,target,new Vector3f(side*.36F,0,-1),6,4);
            set(base,rig.index("foot"+suffix),leg.conjugate().rotateY(-side*.24F).rotateX(.14F*lift));
            set(base,rig.index("coat"+suffix),new Quaternionf()
                .rotateX(-.16F-.086F*Math.abs(stride)-.097F*lift).rotateZ(side*(.1F+apart*.033F)));
        }
        // Guarding changes the weapon line without erasing the school's profile.
        g=g.mix(defence.bind(),braced);
        if(stagger>0 || dash>0) g=g.vary(-2*stagger,-2.7F*stagger,3*dash,
            defence.roll()*stagger-skid*.75F,-.67F*defence.fold()*stagger-11*dash,skid);
        if(braced>0) open+=braced*(defence.hip()*.08F-open);
        Palm free=s.free==null?null:new Palm(s.free.x+.67F*pass,s.free.y+open+.77F*step,s.free.z+1.15F*pass);
        return new Ready(g,free);
    }

    /** Close the kinematic chain after the spine, hips and cloth have moved.
     * The projected grip lies inside both arm spheres. The wrist stays
     * attached even during a planted ground impact. */
    static void wield(MasterRig rig, MasterRig.Pose pose, MasterBlade blade, Ready hands, float turn) {
        var h=hands.sword;
        var placed=rig.matrices(pose);
        Matrix4f chest=placed[rig.index("chest")];
        Quaternionf inverse=chest.getNormalizedRotation(new Quaternionf()).conjugate();
        Quaternionf aim=new Quaternionf().rotationYXZ(turn-h.bearing*Mth.DEG_TO_RAD,
            h.elevation*Mth.DEG_TO_RAD,h.twist*Mth.DEG_TO_RAD);
        var palm=new Vector3f(h.x,h.y+4,h.z);
        var point=new Vector3f();
        var world=new Vector3f();
        var a=new Vector3f(-5,4,0);
        var b=new Vector3f(5,4,0);
        var up=inverse.transform(0,1,0,new Vector3f());
        for(int pass=0;pass<4;pass++) {
            aim.transform(0,0,-1,point);
            inverse.transform(point);
            b.set(5,4,0).fma(4.47F,point);
            // Keep the quillons and counterweight clear when a deep
            // crouch and a rolled shoulder lower the hand together.
            float minimum=10.72F-chest.m31();
            for(int i=0;i<18;i++) {
                if(hands.free==null) limit(palm,b);
                limit(palm,a);
                float low=minimum-up.dot(palm);
                if(low>0) palm.fma(low,up);
                else if(hands.free!=null || palm.distanceSquared(b)<80.52F) break;
            }
            chest.transformPosition(palm,world);
            var wanted=new Matrix4f().translationRotate(world,aim);
            var contact=blade.contact(wanted);
            if(contact==wanted) break;
            contact.getNormalizedRotation(aim);
        }
        Quaternionf forward=joint(rig,pose,"arm_r","forearm_r",new Vector3f(palm).sub(a),
            new Vector3f(-.74F,-1,.84F),4,5);
        set(pose,rig.index("hand_r"),new Quaternionf());
        pose.p[3*rig.sword]=pose.p[3*rig.sword+2]=0;
        pose.p[3*rig.sword+1]=-1;
        set(pose,rig.sword,forward.conjugate().mul(inverse).mul(aim).normalize());
        var off=hands.free==null ? new Vector3f(palm).fma(-4.47F,point)
            : new Vector3f(hands.free.x,hands.free.y+4,hands.free.z);
        joint(rig,pose,"arm_l","forearm_l",off.sub(5,4,0),new Vector3f(.74F,-1,.84F),4,5);
        set(pose,rig.index("hand_l"),new Quaternionf());
    }

    private static void limit(Vector3f p,Vector3f shoulder) {
        float distance=p.distance(shoulder);
        if(distance>8.97F) p.lerp(shoulder,1-8.97F/distance);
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
