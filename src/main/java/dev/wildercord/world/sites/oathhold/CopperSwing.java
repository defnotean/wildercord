package dev.wildercord.world.sites.oathhold;

/** One shot clock on the existing pole state. Bits 0..5 identify the
 * performer. No repeated motion packet and no knock saved across rest. */
public final class CopperSwing {
    private CopperSwing(){}
    public static boolean player(Mummer part){return part==Mummer.of(-1,7);}
    static final int CLOCK=(1<<21)-1;
    static int pack(int tie,long at){
        int pair=(tie&3);
        return at<0?pair:pair|4|(((int)at&CLOCK)<<3);
    }
    public static int knot(int state){return state&3;}
    public static int gap(int state){return switch(knot(state)){
        case TwoCoppers.SHOES->4;
        case TwoCoppers.LATCH->13;
        default->7;
    };}
    /** Signed wrap works across a clock rollover. No active stroke on a
     * late join after the second piece has come to rest. */
    public static double age(int state,double tick){
        if((state&4)==0)return Double.POSITIVE_INFINITY;
        double d=tick-(state>>>3);
        return d-(CLOCK+1)*Math.floor((d+(CLOCK+1)*.5)/(CLOCK+1));
    }
    public static int contact(int state,long tick){
        double age=age(state,tick);
        return age==0?1:age==gap(state)?2:0;
    }
    public static double arc(int state,int side,double tick){
        double relative=age(state,tick)-(side==1?gap(state):0);
        if(relative< -5 || relative>13)return 0;
        // Wind away from the stop, touch it, and fall back with a small recoil.
        if(relative< -2.6)return -.39*Math.sin(Math.PI*(relative+5)/4.8);
        if(relative<0){
            double q=relative/2.6+1;
            return -.39+1.39*q*q;
        }
        return Math.exp(-relative*.39)*Math.cos(relative*.943)*(1-relative/13.);
    }
}
