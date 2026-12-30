package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** One invitation, one measured bend. The stage and the dog's nose
 * use the same hand point. The other hand stays on the pole. */
public final class DancersBow {
    private DancersBow(){}
    public static final Mummer REMI=Mummer.of(-1,4);
    static final int DURATION=108;
    // Keep the whole gesture in the existing 24 bit pole message. A
    // signed 18 bit clock leaves three bits for the keeper's hand level.
    private static final int PERIOD=1<<18;
    private static final double[] HEIGHT={10.84,7.26,8.41,9.58,12.3,13.9,15.7,17.3};
    static int pack(long at,boolean open){return pack(at,open,HEIGHT[0]);}
    static int pack(long at,boolean open,double high){
        int level=0;
        if(open)for(int i=1;i<HEIGHT.length;i++){
            if(abs(HEIGHT[i]-high)<abs(HEIGHT[level]-high))level=i;
        }
        return (((int)at&(PERIOD-1))<<6)|(level<<3)|4|(open?1:0);
    }
    private static double age(int mark,double tick){
        if((mark&4)==0)return Double.POSITIVE_INFINITY;
        double d=tick-(mark>>>6);
        return d-PERIOD*floor(d/PERIOD+.5);
    }
    static double ease(double f){
        f=clamp(f,0.,1.);return f*f*(3-2*f);
    }
    public static double bow(int mark,double tick){
        double t=age(mark,tick);
        return ease((t-1)/19)*ease((DURATION-t)/18);
    }
    public static double reach(int mark,double tick){
        double t=age(mark,tick);
        return ease((t-3)/17)*ease((DURATION-1-t)/16);
    }
    static double stepBack(double distance,double width,boolean open,long age){
        if(age<1 || age>17 || distance<.01)return 0;
        double room=clamp(1.27+.85*width,1.59,2.05)+(open?0:.169);
        return clamp(room-distance,0.,.104*sin(PI*age/18.));
    }
    public static double x(){return -3.46;}
    public static double y(int mark){return HEIGHT[(mark>>>3)&7];}
    public static double z(int mark){return (mark&1)==0?-7.1:-9.81;}
    public static final double WRIST_TURN=.143, WRIST_TIP=-.127;
    /** The two middle fingertips at full reach. Their centre sits
     * ahead of the wrist, where the curled fingers turn under. */
    public static Vec3 fingers(Vec3 feet,float yaw,float scale,int mark){
        var tips=new Vec3(-.614,0,-1.034).xRot((float)-WRIST_TIP).yRot((float)WRIST_TURN);
        return hand(feet,yaw,scale,mark).add(tips.scale(scale/16.).yRot((float)toRadians(180-yaw)));
    }
    public static Vec3 hand(Vec3 feet,float yaw,float scale,int mark){
        return feet.add(new Vec3(x(),y(mark),z(mark)).scale(scale/16.).yRot((float)toRadians(180-yaw)));
    }
}
