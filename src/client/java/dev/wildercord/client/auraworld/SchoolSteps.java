package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SchoolCadence;
import net.minecraft.util.Mth;
import static dev.wildercord.client.auraworld.SchoolGuard.Grip;

/** Steps between attacks. The support foot always stays down. Travel comes
 * from actual walking distance, so a blocked approach settles into guard. */
final class SchoolSteps {
    private SchoolSteps() {}

    record Stride(float pass,float step,float lateral,float rise,float open) {}

    private static float press(float v) {
        return v*(1.5F-.5F*v*v);
    }

    private static float sign(float v,float exponent) {
        return Math.copySign((float)Math.pow(Math.abs(v),exponent),v);
    }

    /** Advance of the lead foot, which foot is unweighted, lateral
     * crossing, vertical movement of the belt, and hip opening. */
    static Stride walk(SchoolCadence school,float angle) {
        float f=Mth.sin(angle), h=Mth.cos(angle), a=Math.abs(h);
        float twice=2*f*h;
        return switch(school) {
            // A heavy right stamp and a shorter gathering step.
            case EMBER -> new Stride(f*(.89F+.11F*h),h*(.8F+.2F*h),.29F*h,-.8F*f*f,6*f);
            // A crossing skip with an exaggerated trailing knee.
            case GALE -> new Stride(press(f),h,.97F*twice,.91F*a,-16*twice);
            // Weight is on both feet longer than it is on one.
            case STONE -> new Stride(press(press(f)),h*h*h,.42F*h,-.47F*a,4*twice);
            // Fence forward, close the rear foot, keep the point level.
            case RIME -> new Stride(.57F*f+.26F*twice,Math.max(0,h)-.58F*Math.max(0,-h),-.18F*twice,.12F*a,-3*f);
            // Compressed pair of short running steps on the balls of the feet.
            case THUNDER -> new Stride(sign(f,.65F),h*a,-.41F*h,-.74F*(1-a),-11*f);
            // Sway into a high toe-first step.
            case VERDANT -> new Stride(f,.69F*h+.27F*twice,.69F*h,.73F*a,9*h);
            // Glide from the turned hip, trailing leg hardly lifts.
            case HOLLOW -> new Stride(.64F*f,h*.4F,1.24F*twice,.71F*f,-13*h);
            // Circular lead and a toe sweep under the high guard.
            case STARLIT -> new Stride(f*(1-.32F*h),press(h),1.15F*h,.5F*a,14*f);
            // Each tick of the pendulum has a still interval.
            case HOURGLASS -> new Stride(Math.clamp(2*f,-1,1),sign(h,5),-.25F*f,-.34F*h*h,-6*h);
            // Bound into the lead knee. Drag the other leg back under.
            case CRIMSON -> new Stride(f+.28F*twice,h*(.82F-.18F*h),.7F*twice,-1.06F*f*f,19*f);
            // Weight rises and falls out of phase with the feet.
            case TIDE -> new Stride(f-.17F*twice,press(h),1.06F*f,.95F*twice,-12*h);
            // A square heel strike with a braced, flat shoulder.
            case IRON -> new Stride(press(f),h*a,.17F*h,-.91F*a*a,2*f);
            // Sideways skate, feet crossing, little lift.
            case DUNE -> new Stride(.56F*f+.11F*twice,.55F*h,-1.88F*f,.48F*h,18*twice);
            // A shorter second accent in the same step.
            case ECHO -> new Stride(.76F*f+.22F*Mth.sin(angle*3),h*(.68F+.32F*a),.43F*f,.59F*twice,8*f+5*twice);
            // High formal march with the blade kept vertical.
            case DAWN -> new Stride(.78F*f,press(h),-.31F*h,.83F*h*h,5*h);
            // Thread one ankle right through as the shoulders uncoil.
            case VENOM -> new Stride(f*(.8F-.2F*h),h*.76F,1.48F*twice,-.85F*a,-21*f);
        };
    }

    record Defence(Grip bind,float hip,float duck,float fold,float roll,float slip,float veil) {}

    /** A block presents the strong part of the blade to the opponent.
     * The direction it gives way on a break and the angle of the
     * evasive step belong to the same stance. */
    static Defence defence(SchoolCadence school) {
        return switch(school) {
            case EMBER -> new Defence(new Grip(-4,1,-7,51,31,-39),-12,1.32F,24,-14,19,.63F);
            case GALE -> new Defence(new Grip(-6,4,-4,63,9,72),29,.43F,-13,27,-41,.24F);
            case STONE -> new Defence(new Grip(-1,-2,-6,-49,62,66),6,1.67F,41,7,4,.91F);
            case RIME -> new Defence(new Grip(-7,-2,-7,28,36,-18),-35,.14F,-24,-9,-27,.44F);
            case THUNDER -> new Defence(new Grip(-2,-4,-6,-76,16,-72),36,1.41F,33,16,48,.18F);
            case VERDANT -> new Defence(new Grip(-8,0,-3,43,58,28),17,.68F,-28,-25,26,.72F);
            case HOLLOW -> new Defence(new Grip(-6,4,-5,91,-17,119),47,.86F,16,36,55,.12F);
            case STARLIT -> new Defence(new Grip(-8,5,-3,77,4,-32),-32,.41F,-33,19,-23,.38F);
            case HOURGLASS -> new Defence(new Grip(-5,-3,-7,-42,79,-53),-6,.18F,7,-21,32,.55F);
            case CRIMSON -> new Defence(new Grip(-7,-3,-5,62,23,59),-18,1.76F,44,22,-44,.32F);
            case TIDE -> new Defence(new Grip(0,1,-6,-78,6,80),22,1.05F,21,32,37,.68F);
            case IRON -> new Defence(new Grip(-4,-1,-7,47,53,99),-4,1.58F,37,-5,7,.93F);
            case DUNE -> new Defence(new Grip(-5,3,-4,86,12,7),-41,.91F,-32,-31,-58,.33F);
            case ECHO -> new Defence(new Grip(-6,-3,-7,-24,51,31),25,.54F,-19,20,31,.51F);
            case DAWN -> new Defence(new Grip(-1,3,-6,-64,19,-68),-8,.78F,43,2,12,.75F);
            case VENOM -> new Defence(new Grip(-6,-4,-5,81,27,107),-38,1,9,-45,-49,.29F);
        };
    }
}
