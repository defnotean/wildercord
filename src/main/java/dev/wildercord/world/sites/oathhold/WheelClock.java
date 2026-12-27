package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** An open carriage passes the gate every three seconds. The crank
 * slows through the transfer, then picks up speed on the quarter turn. */
public final class WheelClock {
    private WheelClock(){}
    public static final int HOURS=12,BEAT=60,ROUND=BEAT*HOURS;
    public static final double R=18.0,H=23.5,DROP=3.26;
    public static double phase(double now,int car){
        double t=(now%ROUND)/BEAT;
        return (t+car-.296*sin(2*PI*t)/(2*PI))*2*PI/HOURS;
    }
    public static int next(long time){return floorMod(-Math.floorDiv(time+BEAT/2,BEAT),HOURS);}
    public static double x(double a){return R*sin(a);}
    public static double height(double a){return H-R*cos(a);}
    public static double floorY(double a){return height(a)-DROP;}
}
