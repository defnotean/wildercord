package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;
import static java.lang.Math.*;

/** The saddle follows a cubic between two moorings. Leave to the east
 * and dock facing south. Only lateral displacement is player driven,
 * so even a first flight in fog makes it to the garden. */
public final class RainCourse {
    private RainCourse(){}
    public static final int LENGTH=436, LINES=42, GATES=5;
    public static final double PERCH=1.144;
    public static final double APERTURE=4.133;
    private static final double[] SIDE={-6,8.5,-10,9,-6.8};
    private static final int[] TIME={86,154,221,293,360};
    public static int gate(int n){return TIME[n];}
    public static double offset(int n){return SIDE[n];}
    public static boolean hit(int n,double cross){return abs(SIDE[n]-cross)<=APERTURE;}
    private static double ease(double t){t=clamp(t,0.,1.);return t*t*(3-2*t);}
    static double room(int frame){
        return 14.8*ease((frame-19)/41.)*ease((LENGTH-frame-21)/41.);
    }
    static Vec3 centre(double i){
        // Lift between the two forward posts before clearing the bow.
        // On the return the same vertical segment lowers the saddle.
        double a=clamp((i-10)/(LENGTH-10),0.,1.),b=1-a;
        double x=FairDay.KOI.x+13,z=FairDay.KOI.z-3;
        double lift=1-b*b*b*b*b;
        return new Vec3(x+.5+(MOOR_X-x)*ease(a)+300*b*b*a,
            20.421+(DECK+1.287-20.421)*lift+14*sin(PI*a)+4.05*ease(i/10)*b*b,
            z+.5+(MOOR_Z-z)*ease(a)-294*b*a*a);
    }
    public static float bearing(int frame){
        if(frame<10)return -90F;
        var v=centre(frame+1).subtract(centre(frame-1));
        return (float)toDegrees(atan2(-v.x,v.z));
    }
    public static Vec3 local(int frame,double slide){
        Vec3 v=centre(frame);
        if(slide==0)return v;
        double a=toRadians(bearing(frame));
        return v.add(slide*cos(a),0,slide*sin(a));
    }
    public static Vec3 course(BlockPos home,int frame,double slide){
        return local(frame,slide).add(home.getX(),home.getY(),home.getZ());
    }
    public static Vec3 gate(BlockPos home,int n){
        return course(home,TIME[n],SIDE[n]).add(0,PERCH,0);
    }
    static double drift(int frame,double slide,float yaw,boolean left,boolean right){
        // Positive displacement is east for a southbound fish. Keys
        // take over from the look direction during a deliberate bank.
        double change=left!=right?(left?.577:-.577):
            clamp(.785*sin(toRadians(bearing(frame)-yaw)),-.573,.573);
        return clamp(slide+change,-room(frame),room(frame));
    }
    static AABB space(Vec3 feet){
        return AABB.ofSize(feet.add(0,1.58,0),1.724,3.113,1.724);
    }

    // A personal rainfish outside the course is a short glider. A
    // steep climb uses up the speed stored during the dive. The slow
    // descent at the bottom of the range keeps banking responsive.
    static int range(boolean storm){return storm?860:620;}
    static double pace(double speed,float pitch,boolean brake,boolean storm){
        double aim=sin(toRadians(clamp(pitch,-71F,71F)));
        if(brake)return max(.114,speed*.86);
        return clamp(speed+.021*aim+.014*(.637-speed),.213,storm?1.31:1.136);
    }
    static Vec3 glide(float yaw,float pitch,double speed,boolean brake){
        if(brake)return new Vec3(0,-.081,0);
        var v=Vec3.directionFromRotation(clamp(pitch,-64F,69F),yaw).scale(speed);
        double climb=(speed-.232)*.912;
        return new Vec3(v.x,min(climb,v.y)-.018,v.z);
    }
}
