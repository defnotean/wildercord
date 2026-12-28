package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** One clock, in ticks. A server judges the same arc the player
 * can see. Local +z faces the listener and +x their right. */
public final class MoonScale {
    private MoonScale(){}
    public static final int X=268,Z=41;
    public static int size(int s){return s<0?3:5;}
    public static BlockPos cup(int s){return new BlockPos(X,1,s*(Z+3));}
    public static Vec3 point(int s,Vec3 fish){
        return new Vec3(X+.5+s*fish.x,fish.y,s*Z+.5+s*fish.z);
    }
    public static double phase(int s,int i,double t){
        double v=t/(s<0?180.0:156.0)+i*(s<0?1.0/3:.2)+(s<0?0:.42);
        return v-floor(v);
    }
    public static double lift(int s,int i,double t){
        double u=phase(s,i,t);
        double v=u<.5?u:u-1;
        double width=i==0?.113:.072;
        return max(0,1-v*v/(width*width))*(i==0?(s<0?1.74:1.33):.63);
    }
    public static Vec3 fish(int s,int i,double t){
        double a=2*PI*phase(s,i,t);
        double x=(3.32-.14*(i%3))*sin(a);
        double z=s<0?1.243*cos(a):1.286*sin(2*a+.37*i);
        double y=1.793+.057*cos(3*a+i)+lift(s,i,t);
        return new Vec3(x,y,z);
    }
    public static boolean aim(int s,Vec3 eye,Vec3 look,double t){
        // The far bank has a faster school of fish. Take the three
        // preceding poses too, so a returning packet can still count.
        for(int i=0;i<=3;i++){
            Vec3 ray=point(s,fish(s,0,t-i)).subtract(eye);
            double dist=ray.lengthSqr(),dot=look.dot(ray);
            if(dot>0 && dist<98 && dist-dot*dot<.255+dist*.009)return true;
        }
        return false;
    }
}
