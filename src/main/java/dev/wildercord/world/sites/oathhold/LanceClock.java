package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;

/** A leather head, a brass hoop and a little railway under the sand.
 * Use the same moving joints for the test of arms and the pageant.
 * Distances are measured along the rail, not round an ellipse. */
public final class LanceClock {
    private LanceClock(){}
    public static final int X=-268,Z=41;
    private static final double HALF=8.2,RADIUS=1.17,LOOP=4*HALF+2*PI*RADIUS;
    public static final int LOCK=19;
    public static final int ALL=6;
    public static int side(int n){return n<3?-1:1;}
    public static int station(int n){return (n%3-1)*4;}
    public static int period(int s){return s<0?184:147;}
    public static BlockPos start(int n){
        if(n<0 || n>=ALL)throw new IllegalArgumentException("No shield "+n);
        int s=side(n);
        return new BlockPos(X+s*station(n),1,s*(Z+4));
    }
    public static int at(BlockPos mark){
        if(mark.getY()!=1 || abs(mark.getZ())!=Z+4 || abs(mark.getX()-X)>4 || (mark.getX()-X)%4!=0)return -1;
        int s=mark.getZ()<0?-1:1;
        return (s<0?1:4)+(mark.getX()-X)*s/4;
    }
    public static Vec3 centre(int s){
        return new Vec3(X+.5,0,s*Z+.5);
    }
    public static Vec3 place(int s,Vec3 p){return centre(s).add(s*p.x,p.y,s*p.z);}
    public record Rider(double x,double z,double yaw,double steps,double pace,double height,double pitch){
        public Vec3 local(double right,double dy,double forward){
            return new Vec3(x+cos(yaw)*right+sin(yaw)*forward,height+dy,z+cos(yaw)*forward-sin(yaw)*right);
        }
    }
    private static double travel(int s,double t){
        double f=t/period(s);
        f-=floor(f);
        return LOOP*(f+.294*sin(2*PI*f)/(2*PI));
    }
    public static Rider ride(int s,double t){
        double d=travel(s,t);
        double x,z,yaw;
        if(d<HALF || d>=LOOP-HALF){
            x=d<HALF?d:d-LOOP;z=RADIUS;yaw=PI*.5;
        }else if(d<HALF+PI*RADIUS){
            double a=(d-HALF)/RADIUS;
            x=HALF+RADIUS*sin(a);z=RADIUS*cos(a);yaw=PI*.5+a;
        }else if(d<3*HALF+PI*RADIUS){
            x=2*HALF+PI*RADIUS-d;z=-RADIUS;yaw=PI*1.5;
        }else{
            double a=(d-3*HALF-PI*RADIUS)/RADIUS;
            x=-HALF-RADIUS*sin(a);z=-RADIUS*cos(a);yaw=PI*1.5+a;
        }
        double stride=d*12/LOOP;
        double pace=.721+.241*cos(2*PI*(t%period(s))/period(s));
        double beat=stride*2*PI;
        double height=2+1.129*(1.247+.092*pace*sin(beat-.63)+.014*cos(.144*t));
        return new Rider(x,z,yaw,stride,pace,height,.081*pace*sin(beat+1.06));
    }
    public static double stride(){return LOOP/(12*1.129);}
    private static int[] times(){
        int[] out=new int[ALL];
        for(int i=0;i<ALL;i++){
            int s=side(i);
            double best=Double.MAX_VALUE;
            for(int t=-period(s)/5;t<=period(s)/5;t++){
                var a=ride(s,t);
                if(a.z<RADIUS-.01)continue;
                double error=abs(a.x+2.74-station(i));
                if(error<best){best=error;out[i]=t;}
            }
        }
        return out;
    }
    private static final int[] CROSS=times();
    public static long next(int n,long now){
        int p=period(side(n));
        long first=now+55;
        return first+floorMod(CROSS[n]-first,p);
    }
    public static int direction(int n){return n==4?-1:n==5?1:0;}
    public static boolean switchback(int n){return n==2 || n==5;}
    public static double drop(int n,double dt){
        double move=span(dt,-31,-8,1,17);
        return switchback(n)?min(1,span(dt,-46,-38,-33,-21)*.68+span(dt,-21,-6,1,19)):move;
    }
    public record Lance(Vec3 wrist,Vec3 tip,double drop){}
    public static Lance thrust(int n,double tick,double dt){
        int s=side(n);
        var h=ride(s,tick);
        double dip=drop(n,dt),strike=span(dt,-8,0,1,10);
        var wrist=h.local(-.589-.126*dip,1.071-.132*dip,.134+.356*strike-.074*dip);
        // The lance is rigid. A rider lining up on the move has to
        // keep turning the wrist into the mark, then lift the point
        // clear before it sweeps across the escape step.
        var impact=ride(s,tick-dt);
        double advance=station(n)-impact.x-.416;
        double reach=4.07-RADIUS-.715;
        double run=sin(h.yaw),across=cos(h.yaw);
        double lower=3.163-impact.height-.939;
        var low=new Vec3(run*advance-across*reach,lower,across*advance+run*reach);
        var high=new Vec3(.513*run-.089*across,1,.513*across+.089*run);
        double out=1-span(dt,-6,-.06,0,3.29);
        var target=new Vec3(station(n),3.163+(dt>0?3.271:1.967)*out,4.07-(dt>0?.553:1.375)*out);
        double track=span(dt,-18,-8,5,14);
        var aim=low.normalize().lerp(target.subtract(wrist).normalize(),track).normalize();
        var vec=high.lerp(aim,dip).normalize().scale(sqrt(advance*advance+reach*reach+lower*lower));
        return new Lance(wrist,wrist.add(vec),dip);
    }
    /** First and last positions of the leather tip and the last palm
     * of the shaft. The empty area swept by the horse never hits. */
    static boolean contact(int n,long t,long hit,AABB player){
        int s=side(n);
        var b=thrust(n,t,t-hit);
        var a=thrust(n,t-1,t-1-hit);
        var end=place(s,b.tip);
        var before=place(s,a.tip);
        var haft=place(s,b.tip.lerp(b.wrist,.132));
        var pad=player.inflate(.146);
        return pad.contains(end) || pad.clip(before,end).isPresent() || pad.clip(haft,end).isPresent();
    }
}
