package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.ELVA;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.KAVI;
import static java.lang.Math.*;

/** Two dancers step out to pass a scale. Each keeps the high hand on
 * her pole. Heights and fingers meet in the moving actors' frame.
 * Only these two seats borrow the upper bits of the pole clock. */
public final class CuffStep {
    private CuffStep(){}
    static final int TOUCH=22, CLOSE=45, SPIN=52;
    private static final int IN_HAND=4, REACH=8, PERIOD=1<<20;
    public static boolean dancers(Mummer part){return part==KAVI || part==ELVA;}
    public static boolean finder(Mummer part){return part==KAVI;}
    public static boolean holding(int signal){return (signal&IN_HAND)!=0;}
    static int mark(boolean carrying,long begin){
        return (carrying?IN_HAND:0) | (begin<0?0:REACH|(((int)begin&(PERIOD-1))<<4));
    }
    public static double reach(int signal,double time){
        if((signal&REACH)==0)return 0;
        double t=time-(signal>>>4);
        t-=PERIOD*floor(t/PERIOD+.5);
        return DancersBow.ease(t/18.)*DancersBow.ease((CLOSE-t)/18.);
    }
    static Vec3 stop(Vec3 foot,Mummer part){
        return foot.add((part==KAVI?1:-1)*(2-.606),0,0);
    }
    static boolean placed(Vec3 here,Vec3 foot,Mummer part,float yaw){
        return here.distanceToSqr(stop(foot,part))<.0016
            && abs(net.minecraft.util.Mth.wrapDegrees(yaw-(part==KAVI?-90:90)))<4;
    }
    public static Vec3 hand(Mummer part){
        return new Vec3(.039,part==KAVI?1.248:1.18,-.527);
    }
    public static Vec3 scale(Mummer part){
        return new Vec3(0,1.215,-.606);
    }
    static boolean close(Vec3 p,float yaw,Vec3 q,float turn){
        var a=p.add(scale(KAVI).yRot((float)toRadians(180-yaw)));
        var b=q.add(scale(ELVA).yRot((float)toRadians(180-turn)));
        return a.distanceToSqr(b)<.0036;
    }
    static float sweep(long t){
        return (float)(360*(DancersBow.ease((t+1.)/SPIN)-DancersBow.ease(t/(double)SPIN)));
    }
}
