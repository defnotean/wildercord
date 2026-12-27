package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** One street vendor and two regulars per block. Measure positions
 * outwards along the road, in blocks relative to the middle crossing.
 * Everyone works from the same clock. The two regulars have different
 * walks on the other side, then come over when their turn draws near. */
public record BarrowFolk(int id,int block,int part,int ward,int centre,int hand,int cargo,
                         String name,PlannedSpawn post) {
    public static final int STOP=74,TURN=42,SALE=27;
    public static final double REACH=1.321,END=15.81;
    public static final List<BarrowFolk> ALL=roster();
    private static List<BarrowFolk> roster(){
        var row=new ArrayList<BarrowFolk>();
        Archetype[] regular={TOWNSFOLK,NOBLE_PATRON,STREET_SWEEPER,TOWNSFOLK,TOWNSFOLK,STREET_SWEEPER,
            NOBLE_PATRON,TOWNSFOLK,STREET_SWEEPER,NOBLE_PATRON};
        // Save numbers follow the order of the four roads. Keep them
        // independent of the order in which the shops are built.
        int n=0;
        for(var road:GateRoad.values())for(int stripe:new int[]{6,7,8,9,10,15,16,17,18}){
            if(road==GateRoad.EAST && stripe>9)break;
            var cast=LastPiece.story(n);
            var stall=cast.shop();
            int side=((n+road.ordinal()/2)&1)==0?1:-1;
            int middle=stripe*48+24;
            for(int k=0;k<3;k++){
                int u=k==0?3*side:-3*side;
                int v=middle+(k==0?0:k==1?12:-12);
                int i=row.size()+1;
                Archetype job=k==0?stall.office:regular[(n*3+k*4)%regular.length];
                var post=new PlannedSpawn(road.x(u,v),1,road.z(u,v),job,k==0?23:18,
                    (float)(road.yaw()+(k==0?0:-90*side)));
                row.add(new BarrowFolk(i,n,k,road.ordinal(),middle,side,stall.ordinal(),cast.name(k),post));
            }
            n++;
        }
        return List.copyOf(row);
    }
    public static BarrowFolk get(int i){return i<1 || i>ALL.size()?null:ALL.get(i-1);}
    static BarrowFolk at(int x,int y,int z,Archetype job){
        if(y!=1 || min(abs(x),abs(z))!=3)return null;
        for(var r:ALL){
            var p=r.post;
            if(p.lx()==x && p.lz()==z && p.archetype()==job)return r;
        }
        return null;
    }
    static BarrowFolk read(int i,Archetype job){
        var r=get(i);
        return r!=null && r.post.archetype()==job?r:null;
    }
    public boolean seller(){return part==0;}
    public boolean offers(net.minecraft.world.item.ItemStack stack){
        return seller() && stack.is(CounterSample.item(tale().shop()));
    }
    public BarrowFolk person(int k){return get(block*3+k+1);}
    private static final GateRoad[] ROADS=GateRoad.values();
    GateRoad road(){return ROADS[ward];}
    public String street(){return road().road;}
    LastPiece tale(){return LastPiece.story(block);}
    public int half(){return 351+(block*17%53);}
    public int offset(){return (block*271+137*ward+89)% (2*half());}
    private double lane(){
        // Leave room at the posts of the four knight patrols.
        return hand*(centre==360 || centre==744?2.625:3.356);
    }
    public record Step(double dx,double dz,double yaw,double miles,double local,int guest){}
    private static double curve(double x){
        x=clamp(x,0,1);
        return x*x*(3-2*x);
    }
    private static double cruise(double t){
        // Short ease at both ends. The wheels cannot accelerate while
        // the keeper is pivoting the handles around the parked axle.
        if(t<0)return 0;
        if(t>1)return 1;
        if(t>.5)return 1-cruise(1-t);
        double edge=.11;
        return (t<edge?t*t/(edge*2):t-.5*edge)/(1-edge);
    }
    private Step pose(double u,double v,double angle,double miles,double local,int guest){
        var r=road();
        int dx=r.face.getStepX(),dz=r.face.getStepZ();
        return new Step(dz*u+dx*(v+centre)-post.lx(),dx*-u+dz*(v+centre)-post.lz(),
            r.yaw()+toDegrees(angle),miles,local,guest);
    }
    public Step step(double t){
        double now=t+offset();
        int length=half();
        long cycle=(long)floor(now/length);
        double local=now-length*cycle;
        int sign=(cycle&1)==0?1:-1;
        int guest=sign==1?1:2;
        double spin=curve((local-STOP)/TURN);
        double roll=cruise((local-STOP-TURN)/(length-STOP-TURN));
        if(seller()){
            // Rotate about the axle. The keeper walks around the outside,
            // leaving the crown of the street clear even on the turn.
            double a=hand*PI*(sign>0?spin:1-spin);
            return pose(lane()+REACH*sin(a),sign*END*(1-2*roll)-REACH*cos(a),
                a,(cycle+roll)*2*END,local,guest);
        }
        // Travel across in the final fifty ticks of the previous leg.
        double q=local+(guest==part?0:length);
        double meet=curve((q-(2*length-61))/50)+1-curve((q-56)/74);
        int dir=part==1?1:-1;
        double cycleTime=2*length-134;
        double p=2*PI*clamp((q-104)/cycleTime,0,1);
        double walk=.5-.5*cos(p);
        double home=-hand*(2.697+.471*cos(p*2+block));
        double u=home+(lane()-hand*1.664-home)*meet;
        double v=dir*(END-.313-(10.22+block%4)*walk);
        double a;
        if(q<66 || q>2*length-59)a=-hand*PI/2;
        else if(q<125)a=hand*PI/2;
        else if(q>2*length-95)a=hand*PI*(.5-curve((q-(2*length-95))/27));
        else {
            double bend=curve((p-PI+.184)/.368);
            a=hand*PI*(dir>0?1-bend:bend);
        }
        return pose(u,v,a,0,local,guest);
    }
}
