package dev.wildercord.aura.world;

import java.util.Map;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** The two arm spheres, hand contacts and shoulder pivot are shared by the
 * damage simulation, the rig and its preview. All lengths in model pixels. */
public final class SwordGrip {
    private SwordGrip() {}

    public record Grip(float x,float y,float z,float bearing,float elevation,float twist) {
        public Grip vary(float x,float y,float z,float bearing,float elevation,float twist) {
            return new Grip(this.x+x,this.y+y,this.z+z,this.bearing+bearing,this.elevation+elevation,this.twist+twist);
        }

        public Grip mix(Grip to,float t) {
            if(t<=0) return this;
            if(t>=1) return to;
            return new Grip(Mth.lerp(t,x,to.x),Mth.lerp(t,y,to.y),Mth.lerp(t,z,to.z),
                bearing+Mth.wrapDegrees(to.bearing-bearing)*t,
                Mth.lerp(t,elevation,to.elevation),twist+Mth.wrapDegrees(to.twist-twist)*t);
        }

        public Grip reverse() {
            return new Grip(-3-x,y,z,-bearing,elevation,-twist);
        }
    }

    // A hand without a free-arm target closes on the rear of the grip.
    public record Palm(float x,float y,float z) {}
    public record Stance(float height,float width,float lead,float weight,float pitch,float turn,float roll,
                  Grip guard,@Nullable Palm free,float cycle,float stride,float lift,float stepRate) {
        public boolean joined() { return free==null; }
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

    public static @Nullable Stance school(String method) { return TABLE.get(method); }

    public record Ready(Grip sword,@Nullable Palm free,dev.wildercord.combat.StrikeField.Height plane,float planeWeight,float centre) {
        public Ready(Grip sword,@Nullable Palm free) { this(sword,free,dev.wildercord.combat.StrikeField.Height.FULL,0,0); }
    }

    public record Hold(Vector3f palm,Vector3f off,Quaternionf relative,Matrix4f joint) {}

    public static Hold solve(Matrix4f chest,SwordMesh blade,Ready hands,float turn) {
        var h=hands.sword;
        Quaternionf inverse=chest.getNormalizedRotation(new Quaternionf()).conjugate();
        Quaternionf aim=new Quaternionf().rotationYXZ(turn-h.bearing*Mth.DEG_TO_RAD,
            h.elevation*Mth.DEG_TO_RAD,h.twist*Mth.DEG_TO_RAD);
        var palm=new Vector3f(h.x,h.y+4,h.z);
        var point=new Vector3f();
        var world=new Vector3f();
        var a=new Vector3f(-5,4,0);
        var b=new Vector3f(5,4,0);
        var up=inverse.transform(0,1,0,new Vector3f());
        boolean high=hands.plane==dev.wildercord.combat.StrikeField.Height.HIGH;
        boolean low=hands.plane==dev.wildercord.combat.StrikeField.Height.FLOOR;
        float align=hands.planeWeight;
        if(align>0 && (high || low)) {
            // Raise the wrist itself on a high cut. Merely lifting the
            // point would still put the strong of the blade into a duck.
            var wanted=new Vector3f(high?-3:-2,high?25.9F:11.9F,-5.2F)
                .sub(chest.m30(),chest.m31(),chest.m32());
            inverse.transform(wanted);
            palm.lerp(wanted,align);
        }
        for(int pass=0;pass<5;pass++) {
            aim.transform(0,0,-1,point);
            inverse.transform(point);
            b.set(5,4,0).fma(4.47F,point);
            // Keep the quillons and counterweight clear when a deep
            // crouch and a rolled shoulder lower the hand together.
            float minimum=10.72F-chest.m31();
            for(int i=0;i<18;i++) {
                if(hands.free==null) limit(palm,b);
                limit(palm,a);
                float lift=minimum-up.dot(palm);
                if(lift>0) palm.fma(lift,up);
                else if(hands.free!=null || palm.distanceSquared(b)<80.52F) break;
            }
            chest.transformPosition(palm,world);
            if(align>0 && pass<3) {
                // The finishing angle is referenced to the committed
                // forward axis, never a target's current position. It
                // accounts for both arm length and the rolled shoulder.
                float forward=Math.max(10,32.8F+world.z);
                float across=(float)Math.atan2(-world.x,forward)*Mth.RAD_TO_DEG;
                float bearing=h.bearing+Mth.wrapDegrees(across-h.bearing)*hands.centre;
                float run=(float)Math.hypot(forward,world.x);
                float floor=low?3:high?26.7F:7;
                float ceiling=low?5:high?26.7F:22;
                float bottom=(float)Math.atan2(floor-world.y,run)*Mth.RAD_TO_DEG;
                float top=(float)Math.atan2(ceiling-world.y,run)*Mth.RAD_TO_DEG;
                float elevation=Mth.lerp(high || low ? align:hands.centre,h.elevation,
                    Mth.clamp(h.elevation,bottom,top));
                float twist=high || low?Mth.lerp(align,h.twist,Math.copySign(90,h.twist)):h.twist;
                aim.rotationYXZ(turn-bearing*Mth.DEG_TO_RAD,elevation*Mth.DEG_TO_RAD,twist*Mth.DEG_TO_RAD);
                continue;
            }
            var wanted=new Matrix4f().translationRotate(world,aim);
            var contact=blade.contact(wanted);
            if(contact==wanted) break;
            contact.getNormalizedRotation(aim);
        }
        var off=hands.free==null ? new Vector3f(palm).fma(-4.47F,point)
            : new Vector3f(hands.free.x,hands.free.y+4,hands.free.z);
        return new Hold(palm,off,inverse.mul(aim).normalize(),new Matrix4f().translationRotate(world,aim));
    }

    private static void limit(Vector3f p,Vector3f shoulder) {
        float distance=p.distance(shoulder);
        if(distance>8.97F) p.lerp(shoulder,1-8.97F/distance);
    }

}
