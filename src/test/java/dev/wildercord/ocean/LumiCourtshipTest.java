package dev.wildercord.ocean;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LumiCourtshipTest {
    @Test void counterRotatingPairsSettleBeforeTheBirthCheck() {
        for (double span : new double[]{1.4, 2.8, 4.1, 6.8, 8.0}) {
            for (double push : new double[]{-.32, -.14, 0, .14, .32}) {
                Vec3 a=Vec3.ZERO, b=new Vec3(span, .42, .14);
                Vec3 va=new Vec3(.12,0,push), vb=va.reverse();
                for (int tick=0;tick<61;tick++) {
                    Vec3 gap=b.subtract(a);
                    Vec3 drive=gap.normalize().scale(.098).add(0,0,push*.1);
                    va=LumiCourtship.approach(va,va.add(drive),gap);
                    vb=LumiCourtship.approach(vb,vb.subtract(drive),gap.reverse());
                    a=a.add(va); b=b.add(vb);
                    va=va.scale(.9); vb=vb.scale(.9);
                    if(tick>=43) {
                        assertTrue(a.distanceTo(b)<1.7 && a.distanceTo(b)>.83, ()->"starting at "+span+" with "+push);
                        assertTrue(va.length()<.01);
                    }
                }
            }
        }
    }

    @Test void preservesNavigationAndStopsWithoutOscillatingAtZeroSeparation() {
        var current=new Vec3(0,-.1,.02);
        assertEquals(current,LumiCourtship.approach(Vec3.ZERO,current,new Vec3(6,0,0)));
        assertEquals(Vec3.ZERO,LumiCourtship.approach(Vec3.ZERO,current,Vec3.ZERO));
        var slow=LumiCourtship.approach(current,new Vec3(.8,0,0),new Vec3(1,0,0));
        assertEquals(current.scale(.57),slow);
    }
}
