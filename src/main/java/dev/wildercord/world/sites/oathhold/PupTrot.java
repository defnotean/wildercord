package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** All five feet of the run (four paws and the runner's leading
 * foot) read the same public clock. x,z are measured from block
 * centres, yaw from south to east. An entire journey can be sampled
 * between ticks, including the shoulder, drop and turn at each end. */
public enum PupTrot {
    SLOOP(320,25,-27,4.69),
    TEACAKE(269,577,-274,5.12),
    PECAN(397,18,-32,0);

    public final int period,x,z;
    final double reach;
    PupTrot(int period,int x,int z,double reach){
        this.period=period;this.x=x;this.z=z;this.reach=reach;
    }
    public record Pose(double x,double z,double yaw,double speed,double gait,
                       double sit,double sniff,double carry,double cock,double shake){}
    public double age(double time){return time-period*floor(time/period);}
    public Pose at(double time){
        double t=age(time);
        if(this==PECAN){
            double up=span(t,14,36,109,137);
            return new Pose(x-.487,z+.035,PI*.5-.53*up,0,0,1-up,1-up,0,
                span(t,35,46,80,96),span(t,79,84,98,110));
        }
        boolean post=this==SLOOP;
        double scale=post?1:269./320;
        double a=t/scale;
        boolean out=a<160;
        double h=a-(out?0:160);
        // Dip on pickup, lift under load, wait for the open palm.
        double grip=span(a,24,33,151,165);
        double sit=span(h,3,12,25,35);
        double sniff=span(h,8,21,27,39)+span(h,141,154,157,160);
        double cock=span(h,0,6,14,21);
        double shake=out?0:span(h,16,21,30,36);
        double u=clamp((h-48)/93,0,1);
        double s=u*u*(3-2*u);
        double turn=span(a,27,49,187,209);
        double swing=post?1.98:1.486;
        double sign=out?-1:1;
        double dx=sign*swing*sin(s*PI);
        double dz=sign*reach*(1-2*s);
        double speed=4*u*(1-u);
        double tilt=-speed*atan2(PI*swing*cos(s*PI),reach*2);
        double yaw=PI*(1-turn)+tilt;
        double dist=s*(post?6:7);
        return new Pose(x+dx,z+dz,yaw,speed,dist*PI*2,sit,sniff,grip,cock,shake);
    }
}
