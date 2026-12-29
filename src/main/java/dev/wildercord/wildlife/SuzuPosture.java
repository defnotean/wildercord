package dev.wildercord.wildlife;

import static java.lang.Math.*;
import static dev.wildercord.wildlife.ShrineCatRules.Variant;

/** One shared clock, no per-frame pose packets. Magnitudes are radians
 * except for breath and reach, measured in the existing model's pixels. */
public record SuzuPosture(float strength,float reach,float breath,float roll,float nod,
        float ears,float left,float right,float tail,float bell){
    public static final SuzuPosture IDLE=new SuzuPosture(0,0,0,0,0,0,0,0,0,0);
    static long stamp(Variant v,long now,boolean answer){return (now+1)<<3|(answer?4:0)|v.id;}
    public static SuzuPosture sample(Variant v,long stamp,long now,float partial){
        if(stamp<=0 || (stamp&3)!=v.id)return IDLE;
        double t=now-((stamp>>>3)-1)+partial;
        if(t<=0 || t>=66)return IDLE;
        double w=min(1,min(t/10,(66-t)/17));
        w=w*w*(3-2*w);
        boolean echo=(stamp&4)!=0;
        double s=sin(t*.225),beat=sin(t*.38),sweep=sin(PI*t/66);
        return switch(v){
            case YUKI->pose(w,echo?1.32*sweep:.53+.18*s,.19*s,
                echo?.29*s:-.14,.15*s-.12,-.11*s,.03,.11*sweep,.41*sweep,.09*s);
            case ODIE->pose(w,.57,.46*sweep,.08*s,.14+.17*sweep,.10*s,
                echo?.45*max(0,beat):.09,echo?.45*max(0,-beat):0,.16*s,.14*s);
            case FREYA->pose(w,.31,-.22*sweep,(echo?.24:.16)*s,-.18,
                -.14*beat,.12*sweep,0,.22*s,(echo?.57:.31)*beat);
            case KURO->pose(w,.7*sweep,.29*s,.12*beat,.16*s,-.24*s,
                0,echo?.43*sweep:.14,.65*cos(t*.131),-.11*s);
        };
    }
    private static SuzuPosture pose(double w,double reach,double breath,double roll,double nod,double ears,
                                    double left,double right,double tail,double bell){
        return new SuzuPosture((float)w,(float)(w*reach),(float)(w*breath),(float)(w*roll),(float)(w*nod),
            (float)(w*ears),(float)(w*left),(float)(w*right),(float)(w*tail),(float)(w*bell));
    }
}
