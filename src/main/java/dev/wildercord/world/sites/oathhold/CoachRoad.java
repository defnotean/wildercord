package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Eight runs on the inner face of the outer wall. Increasing yard
 * numbers travel on the wall side. Each coach turns through a half
 * circle at the terminus. The draw horse continues on the same path
 * a few blocks ahead, including around the bend. */
public record CoachRoad(int id,List<RingRunner> stations,int dx,int dz) {
    public static final int STOP=40, BEAT=120;
    public static final double TEAM=3.49;
    private static final double BEND=2*PI;
    public static final List<CoachRoad> ALL=survey();

    private static List<CoachRoad> survey(){
        var roads=new ArrayList<CoachRoad>();
        for(var side:GateRoad.values())for(int hand:new int[]{-1,1}){
            var row=RingRunner.ALL.stream().filter(f->f.yard().side()==side && Integer.signum(f.yard().along())==hand)
                .sorted(Comparator.comparingInt(a->a.yard().along())).toList();
            roads.add(new CoachRoad(roads.size(),row,side.face.getStepZ(),-side.face.getStepX()));
        }
        return List.copyOf(roads);
    }
    public int count(){return stations.size();}
    public int cars(){return count()==18?8:6;}
    private int cycle(){return 2*count()*BEAT;}
    public int gap(){return cycle()/cars();}
    private int offset(){return 109*id+71;}
    public int phase(long now,int car){return floorMod(now+offset()+car*gap(),cycle());}
    public int beyond(int stage){return stage<count()?stage:count()*2-1-stage;}
    public int stage(int index,int way){return way>0?index:count()*2-1-index;}
    public int index(int phase){return beyond(phase/BEAT);}
    public int way(int phase){return phase<count()*BEAT?1:-1;}
    public boolean serves(int i,int way){return i>=0 && i<count() && (way==1?i<count()-1:way==-1 && i>0);}
    public BlockPos platform(int i,int way){
        return stations.get(i).arch().offset(-5*dx-3*way*dz,0,-5*dz+3*way*dx);
    }
    public int waitTicks(long now,int i,int way){
        int elapsed=floorMod(now+offset()-stage(i,way)*BEAT,gap());
        return elapsed<STOP-3?0:gap()-elapsed;
    }
    public int present(long now,int i,int way){
        if(waitTicks(now,i,way)!=0)return -1;
        for(int k=0;k<cars();k++)if(phase(now,k)/BEAT==stage(i,way))return k;
        return -1;
    }

    public record Spot(double x,double z,double fx,double fz){
        public double yaw(){return atan2(fx,fz);}
        public Vec3 place(BlockPos home){
            return new Vec3(home.getX()+.5+x,home.getY()+1,home.getZ()+.5+z);
        }
    }
    private double straight(){return (count()-1)*48;}
    public double circuit(){return (straight()+BEND)*2;}
    private Spot point(double a,double side,double forward,double turn){
        var origin=stations.getFirst().arch();
        return new Spot(origin.getX()+(a-5)*dx-side*dz,origin.getZ()+(a-5)*dz+side*dx,
            dx*forward-dz*turn,dz*forward+dx*turn);
    }
    public Spot sample(double length){
        double s=straight(),total=circuit();
        double v=length-floor(length/total)*total;
        if(v<s)return point(v,2,1,0);
        v-=s;
        if(v<BEND)return point(s+2*sin(.5*v),2*cos(.5*v),cos(.5*v),-sin(.5*v));
        v-=BEND;
        if(v<s)return point(s-v,-2,-1,0);
        v-=s;
        return point(-2*sin(.5*v),-2*cos(.5*v),-cos(.5*v),sin(.5*v));
    }
    private static double ease(double x){
        if(x<.16)return x*x/.2688;
        if(x>.84)return 1-(1-x)*(1-x)/.2688;
        return (x-.08)/.84;
    }
    public double length(int phase,double partial){
        int stage=phase/BEAT;
        int stop=stage%count();
        double q=max(0,min(1,(phase%BEAT+partial-STOP)/(BEAT-STOP)));
        return (stage<count()?0:straight()+BEND)+stop*48+ease(q)*(stop==count()-1?BEND:48);
    }
}
