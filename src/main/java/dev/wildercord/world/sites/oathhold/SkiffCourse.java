package dev.wildercord.world.sites.oathhold;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Gravity always pays for airspeed. Flaring spends the speed
 * already built up. A hard turn costs height, as do folded sails. */
record SkiffCourse(float heading,float pitch,float roll,float spread,double speed) {
    static final int REST=1100,BEACH=40;
    static int span(int trades){return 360+60*clamp(trades/4,0,4);}
    // At half a block per tick, a rider leaving at build height can
    // still have most of the world below them. Include acceleration.
    static int canopy(double y,int floor){
        return clamp((int)ceil(2.1*(y-floor)+64),490,1000);
    }
    static int duration(long launched,long now){return (int)clamp(now-launched,0,REST);}
    static long remaining(long until,long now){return clamp(until-now,0,REST);}
    static SkiffCourse begin(float heading,double running){
        return new SkiffCourse(heading,-6,0,0,clamp(running,.13,.62));
    }
    private static float approach(float n,float goal,float limit){
        return n+clamp(goal-n,-limit,limit);
    }
    SkiffCourse step(float look,float aim,boolean brake,boolean open,boolean dock){
        float angle=Mth.wrapDegrees(look-heading);
        float cap=dock?2.5F:(float)(9-4*speed);
        float yaw=clamp(angle*.261F,-cap,cap);
        double down=clamp(aim/63.,0,1);
        double lift=clamp(-aim/36.,0,1);
        double desired=dock?0:brake?.052:(.53+.401*down-.342*lift)*(open?1:.59);
        double next=dock?max(0,speed*.833-.008):speed+clamp(desired-speed,brake?-.055:-.024,.016);
        float dive=dock?-3:brake?-12:(float)(down*21-lift*12);
        float bank=dock?0:(float)(yaw*(1.54+speed*3.11));
        return new SkiffCourse(heading+yaw,approach(pitch,dive,2.37F),
            approach(roll,bank,2.93F),clamp(spread+(dock?-.04F:open?.065F:-.181F),0,1),next);
    }
    Vec3 drift(boolean dock){
        double dive=max(0,pitch)/21.;
        double flare=max(0,-pitch)/12.;
        double sink=.078+.246*dive*dive+.0015*abs(roll)+.107*(1-spread)
            +.11*clamp((.235-speed)/.185,0,1)-.064*flare*clamp(speed/.49,0,1);
        return forward(heading).scale(speed).add(0,dock?0:-max(.018,sink),0);
    }
    SkiffCourse stop(float face){
        return new SkiffCourse(face,pitch,roll,spread,0);
    }
    static Vec3 forward(float yaw){return Vec3.directionFromRotation(0,yaw);}
    static Vec3 seat(Vec3 at,float yaw,float pitch,boolean pilot){
        double z=pilot?.555:-.583,tilt=toRadians(pitch);
        return at.add(forward(yaw).scale(z*cos(tilt))).add(0,.557-z*sin(tilt),0);
    }
    static AABB room(Vec3 at){
        return AABB.ofSize(at.add(0,1.41,0),2.154,2.82,2.154);
    }
}
