package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** The white cat from the fish sellers' story. She washes on the warm
 * stone by Bram and Tilda, trots through the gap between the server
 * and his customer, and waits in the one opening between the scales. */
public record BootCat(double x,double z,double yaw,double gait,double speed,
                      double sit,double wash,double sniff) {
    public static final int PERIOD=736;
    public static double age(double t){return t-PERIOD*floor(t/PERIOD);}
    private static double rise(double t,double a,double b){
        double u=clamp((t-a)/(b-a),0,1);
        return u*u*(3-2*u);
    }
    private static double cross(double t,double a,double b,double c,double d){
        return rise(t,a,b)-rise(t,c,d);
    }
    private static double depth(double x){
        return -29.683-.701*rise(x,507.653,508.29)+.481*cross(x,520.893,523.921,524.263,526.599)
            -1.488*rise(x,524.863,527.837);
    }
    public static BootCat at(double tick){
        double t=age(tick);
        boolean out=t<428;
        double u=clamp((t-(out?157:471))/238,0,1);
        // A short acceleration, then a steady trot. Paws and head
        // follow distance even when the return leg reverses the bend.
        double edge=min(u,1-u);
        double ramp=clamp(edge*7,0,1);
        double walk=edge<1./7?49*edge*edge/12:(7*edge-.5)/6;
        double x=507.634+19.987*((u>.5)==out?1-walk:walk);
        double z=depth(x);
        // Average over a body length so the head enters a turn
        // before the hind paws and leaves it after the shoulders.
        double tangent=atan2(.484,depth(x+.242)-depth(x-.242));
        double home=2*PI-1.957;
        double aim=tangent+(out?0:PI);
        double wait=home+(PI-home)*cross(t,327,389,459,526);
        double yaw=wait+(aim-wait)*(cross(t,129,162,389,407)+cross(t,448,471,708,733));
        return new BootCat(x,z,yaw,(out?x:-x)*7.093,ramp,
            1-cross(t,113,154,711,733),cross(t,23,43,86,107),cross(t,404,417,441,457));
    }
}
