package dev.wildercord.world.sites.oathhold;

import static java.lang.Math.*;

/** The observer receives one start time, cat and emphasis. No waypoint,
 * trust, inventory, dialogue or private activity travels with the pose. */
public record CatGesture(double weight,double lift,double yaw,double nod,double roll,double ears,
                         double left,double right,double tail,double blink) {
    public static final CatGesture STILL=new CatGesture(0,0,0,0,0,0,0,0,0,0);
    public static final int TICKS=64;
    static long start(CatInTheBasket a,long now,boolean full){
        return ((now+1)<<4)|(full?8:0)|a.ordinal();
    }
    public static CatGesture at(CatInTheBasket a,long stamp,double now){
        if(stamp<=0 || (stamp&7)!=a.ordinal())return STILL;
        double t=now-((stamp>>>4)-1);
        if(t<0 || t>=TICKS)return STILL;
        double w=ease(t,0,9)*(1-ease(t,48,TICKS))*((stamp&8)==0?.61:1);
        double r=sin(PI*(t-9)/18),x=bump(t,15,8),y=bump(t,31,8),z=bump(t,47,8),tug=x+y+z;
        return switch(a){
            // Three sharp tugs with the good ear up. Hold the third.
            case BOBBIN->pose(w,.039*tug,.28-.36*tug,.32*(1-tug),.22*tug,.23*tug,
                0,.89*tug,.17*sin(.38*t),0);
            // Follow a jar rim with the nose, then inspect underneath.
            case PITH->pose(w,-.055+.031*z,.56*r,.41+.16*r,-.43*sin(.139*t),.27*x,
                .56*y,.21*z,-.17*r,.45*z);
            // Settle chin first, blink slowly and breathe.
            case SPARK->pose(w,-.077,-.18,.39,.29,.24,0,0,-.082+.052*sin(.14*t),.97*ease(t,7,23));
            // Listen with one ear almost flat, turn sharply at a creak.
            case PLUM->pose(w,-.046,.61-1.3*ease(t,20,28),.28,-.46+.68*ease(t,17,29),
                .54-.99*ease(t,21,25),.25*y,0,.18*z,0);
            // Hold a page as the gaze follows a line and returns.
            case MARGIN->pose(w,-.019,-.43+.85*ease(t,9,32)-.79*ease(t,33,38),.44,-.16,
                -.15*y,.51+.15*x,0,.12*sin(.162*t),.43*bump(t,36,3));
            // Look down, coil, then land with both paws over a shadow.
            case KNOT->pose(w,-.046*x+.082*y-.037*z,-.56+.81*ease(t,14,33),
                .56-.43*y,.16*r,-.24*x,.83*y,.89*y,.19*r,.6*bump(t,39,3));
            // Look over one shoulder, balance as the boat rolls.
            case SKIP->pose(w,.054+.016*r,.94*cos(.072*t),-.18+.16*r,.26*r,
                .24*sin(.26*t),.19*x,.19*y,-.18*r,.25*z);
            // Knead with alternate paws, then tuck in.
            case SORREL->pose(w,-.054*z,.22*r,.29+.14*z,.16*r,.21*y,
                .58*(x+y),.58*(bump(t,23,8)+bump(t,39,8)),-.17*z,.86*z);
        };
    }
    private static CatGesture pose(double w,double lift,double yaw,double nod,double roll,
                                   double ears,double left,double right,double tail,double blink){
        return new CatGesture(w,w*lift,w*yaw,w*nod,w*roll,w*ears,w*left,w*right,w*tail,w*blink);
    }
    private static double bump(double t,double center,double half){return 1-ease(abs(t-center),0,half);}
    private static double ease(double t,double lo,double hi){
        double x=clamp((t-lo)/(hi-lo),0,1);
        return x*x*(3-2*x);
    }
}
