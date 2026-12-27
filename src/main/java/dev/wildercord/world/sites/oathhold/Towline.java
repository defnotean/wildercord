package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;
import static java.lang.Math.*;

/** The fish curves through the elbow at the corner of the water.
 * In each quarter the bend opens on a different compass bearing. */
public final class Towline {
    private Towline(){}
    // Signed station numbers. The negative arm runs west at Lead.
    private static final int[][] WATCH={
        {-1,-2,-3},
        {1,2,1,-1},
        {-1,1,2,3},
        {1,-1,-2,-1,1,2}
    };
    public static int length(int k){return WATCH[k].length;}
    public static int post(int k,int i){return i>=0 && i<length(k)?WATCH[k][i]:0;}
    static int along(int post){return 42-abs(post)*18;}
    public static BlockPos place(BlockPos h,int k,int lamp){
        int u=along(lamp);
        if(lamp==0)return offset(h,k,39,1,39);
        return offset(h,k,lamp<0?u:38,2,lamp<0?38:u);
    }
    public static int station(BlockPos h,int k,BlockPos at){
        for(int j=-3;j<=3;j++)if(at.equals(place(h,k,j)))return j;
        return 9;
    }
    public static int bend(int x,int z){return x>0?z>0?0:3:z>0?1:2;}
    // Distance along a 12-block radius quarter circle rotates the body
    // smoothly between the two straight runs. Tangents use +z forward.
    public record Point(double x,double z,double yaw){}
    private static final double TURN=3*PI;
    public static Point point(double s,double lane){
        double r=12+lane;
        if(s< -TURN)return new Point(18+s+TURN,30+lane,PI/2);
        if(s>TURN)return new Point(30+lane,18-s+TURN,PI);
        double theta=s/12+PI/4;
        return new Point(18+r*sin(theta),18+r*cos(theta),PI/2+theta);
    }
    public static double lengthwise(int post){
        if(post==0)return 0;
        double len=along(post)>=18?12*asin((along(post)-18)/12.):along(post)-18;
        return signum(post)*(TURN-len);
    }
}
