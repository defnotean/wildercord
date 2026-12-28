package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** The same feet, inlays, clock and gravity on both sides of the wire.
 * A pass starts at a shoe, goes over the net to the other shoe, kicks
 * down to one of the spring boards and sails back up the court. */
public final class FeatherPass {
    private FeatherPass(){}
    public static final int TURN=74, LENGTH=TURN*8, DEEP=268;
    private static final int[] RETURN={0,2,-2,0,-2,2,0,2};
    private static final int[] PAUSE={27,20,29,23,26,19,30,23};
    public static int row(int turn){return RETURN[turn&7];}
    public static int reply(int turn){return PAUSE[turn&7];}
    public static int touch(int turn){return 49+(PAUSE[turn&7]-24)/2;}
    public static int receiver(int turn){return turn&1;}
    public static int sign(int side){return side==0?1:-1;}
    public static int foot(int side,int turn){return ((turn/2+side)&1)==0?1:-1;}
    public static int strike(int side,int turn){return side==receiver(turn)?reply(turn):0;}
    public static int round(double t){return (int)(floor(t/TURN)%8+8)%8;}
    public static double phase(double t){return t-floor(t/TURN)*TURN;}
    public static double offset(int side,double t){
        int turn=round(t);
        double a=phase(t)-strike(side,turn);
        if(a>TURN*.5)a=phase(t)-TURN-strike(side,(turn+1)&7);
        return a;
    }
    public static int step(int side,double t){
        return phase(t)-strike(side,round(t))>TURN*.5?(round(t)+1)&7:round(t);
    }
    public static double kick(int side,double t){
        double at=offset(side,t);
        double h=clamp(1-abs(at)/(at<0?6.7:10.2),0.,1.);
        return h*h*(3-2*h);
    }
    public static double lateral(int side,double t){
        double a=t*2*PI/LENGTH;
        return -.416+sign(side)*(.986*sin(a*4+.461)+.313*sin(a*8+.738*side));
    }
    public static double reach(int side,double t){
        return sign(side)*(-3.216+.321*sin(t*2*PI/(2*TURN)+side*1.712)+.216*kick(side,t));
    }
    public static double footHeight(int turn,int side){
        return switch((turn+side)%4){case 0->10.361;case 1->6.273;case 2->9.892;default->7.531;};
    }
    public static double pitch(int side,int turn){return foot(side,turn)*((turn+side)%2==0?4.735:1.234);}
    public static double extension(int side,int turn){return (turn+side)%3==0?6.331:8.582;}
    public static Vec3 shoe(int side,int turn){
        double t=turn*TURN+strike(side,turn);
        return new Vec3(40.5+lateral(side,t)-sign(side)*pitch(side,turn)/16,
            2+(footHeight(turn,side)+1.743)/16,DEEP+.5+reach(side,t)+sign(side)*(extension(side,turn)+1.051)/16);
    }
    public static Vec3 mark(int turn){return new Vec3(44.5,2.132,DEEP+row(turn)+.5);}
    public record Arc(Vec3 from,Vec3 to,int length,int hit,double tick,int next){
        public double fraction(){return tick/length;}
        public double rise(){return .0297*tick*(length-tick)*.5;}
        public Vec3 position(){return from.lerp(to,fraction()).add(0,rise(),0);}
        public Vec3 velocity(){return to.subtract(from).scale(1./length).add(0,.0297*(length*.5-tick),0);}
    }
    public static Arc at(double t){
        int n=round(t),s=receiver(n),r=reply(n),h=touch(n);
        double k=phase(t);
        if(k<r)return new Arc(shoe(1-s,n),shoe(s,n),r,n,k,s);
        if(k<h)return new Arc(shoe(s,n),mark(n),h-r,n,k-r,2);
        return new Arc(mark(n),shoe(s,(n+1)&7),TURN-h,n,k-h,s);
    }
}
