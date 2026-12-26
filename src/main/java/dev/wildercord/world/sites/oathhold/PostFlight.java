package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** Follow the air shaft between two roofs. There is a narrow passage
 * at the level of the perch, then space to bank as the bird clears the
 * eaves. Distances relative to the front of the coffer, in blocks. */
public record PostFlight(double out,double height,double along){
    public static final int END=99;
    private static double ease(double t,double a,double b){
        double u=Math.clamp((t-a)/(b-a),0,1);
        return u*u*(3-2*u);
    }

    public static PostFlight at(double t){
        double jump=ease(t,2,7)-ease(t,89,96);
        double leave=ease(t,3,16)-ease(t,76,94);
        double climb=ease(t,14,29)-ease(t,64,78);
        double phase=ease(t,14,78);
        double bank=sin(phase*PI);
        double u=6.12*leave+3.11*bank*bank;
        double y=1.14*jump+6.38*climb+12.12*bank*bank;
        return new PostFlight(u,y,8.78*sin(phase*2*PI));
    }

    private PostFlight slope(double t){
        var a=at(t-1.5);
        var b=at(t+1.5);
        return new PostFlight(b.out-a.out,b.height-a.height,b.along-a.along);
    }
    public double heading(double t){
        if(t<12)return -PI/2;
        if(t>80)return PI/2;
        var d=slope(t);
        return atan2(-d.out,d.along);
    }
    public double climb(double t){
        var d=slope(t);
        return Math.clamp(atan2(d.height,.31+hypot(d.out,d.along)),-.81,.81);
    }
}
