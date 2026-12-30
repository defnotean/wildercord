package dev.wildercord.pet;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Feet to shoulder to neck to nose. Offsets before scaling are the
 * same ones used in the standing greeting. Angles here are radians. */
public final class RuskGreeting {
    private RuskGreeting(){}
    public static final double SCALE=.801, FLOOR=.012, CHEST=.577, NECK=.461;
    public static final double ROOT_Y=.045, ROOT_Z=.342, HEAD_Y=.307, HEAD_Z=.083;
    public static final double Y=.079, Z=.487;
    private static final double LIFT=.227, TILT=.79;
    public static double pitchForHeight(double target){
        double centre=FLOOR+SCALE*(CHEST+ROOT_Y+HEAD_Y*cos(NECK)-HEAD_Z*sin(NECK));
        double reach=SCALE*hypot(Y,Z);
        double offset=atan2(Y,Z);
        return clamp((offset-asin(clamp((target-centre)/reach,-1.,1.))-LIFT)/TILT,-.65,.66);
    }
    public static double tip(double pitch){
        return LIFT+TILT*clamp(pitch,-.781,.71)-NECK;
    }
    public static double turn(float body,float head){
        return -toRadians(clamp(Mth.wrapDegrees(head-body),-52F,52F));
    }
    public static Vec3 nose(float body,float head,float pitch){
        double tilt=tip(toRadians(pitch)),wave=turn(body,head);
        double up=HEAD_Y+Y*cos(tilt)-Z*sin(tilt);
        double out=Y*sin(tilt)+Z*cos(tilt);
        double fore=HEAD_Z+out*cos(wave);
        var local=new Vec3(out*sin(wave),
            CHEST+ROOT_Y+up*cos(NECK)-fore*sin(NECK),
            ROOT_Z+up*sin(NECK)+fore*cos(NECK));
        return local.scale(SCALE).add(0,FLOOR,0).yRot((float)-toRadians(body));
    }
    public static Vec3 nose(RuskHound dog){
        return dog.position().add(nose(dog.yBodyRot,dog.getYHeadRot(),dog.getXRot()));
    }
}
