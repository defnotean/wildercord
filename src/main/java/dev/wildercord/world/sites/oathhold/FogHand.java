package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** One crew on either side of the harbour. The two haulers recoil
 * together on the chant. The three strand runners work between named
 * neighbours. Distances along the footway increase out to sea. */
public record FogHand(int id,int side,Job job,String name,PlannedSpawn post) implements Procession {
    public enum Job {
        PULL("Bow Hauler",FISHMONGER_SAILOR,948,224,0),
        BRAKE("Brake Hand",CARPENTER_MASON,948,228,0),
        CALL("Chantey Lead",TOWNSFOLK,946,229,2),
        OIL("Lamplighter",ALCHEMIST_HERBALIST,949,234,4),
        WICK("Wick Carrier",STREET_SWEEPER,945,242,11),
        REEF("First Knot",CLOTHIER_TAILOR,949,252,0),
        HEMP("Hemp Dresser",FISHMONGER_SAILOR,947,260,7),
        SHEET("Middle Knot",SCHOLAR_SCRIBE,949,268,0),
        NET("Net Mender",CLOTHIER_TAILOR,947,272,5),
        EYE("Last Knot",CARPENTER_MASON,949,276,0),
        SAIL("Sail Painter",NOBLE_PATRON,946,282,4),
        SINK("Lead Keeper",FISHMONGER_SAILOR,949,286,1);
        public final String title;
        final Archetype trade;
        final int x,a,r;
        Job(String title,Archetype trade,int x,int a,int r){
            this.title=title;this.trade=trade;this.x=x;this.a=a;this.r=r;
        }
    }
    public static final int PERIOD=960;
    private static final Job[] JOBS=Job.values();
    public static final List<FogHand> ALL=plan();
    private static List<FogHand> plan(){
        String[] names={"Iona Latch","Sam Skiff","Moira Laugh","Julian Wake","Una Brine","Garrick Latch",
            "Plum Sedge","Clara Seabird","Finn Kelp","Willow Left","Orin Cove","Bram Whitecap",
            "Ronan Keel","Hope Glass","Gideon Shy","Sera Bloom","Alaric Hook","Ivy Fold",
            "Jon Gull","Percival Eddy","Briar Flint","Maius Roe","Sylvie Finch","Veda Keel"};
        var a=new ArrayList<FogHand>();
        for(int s:new int[]{-1,1})for(var j:JOBS){
            var p=new PlannedSpawn(j.x,1,s*j.a,j.trade,3+j.r,90);
            a.add(new FogHand(a.size()+1,s,j,names[a.size()],p));
        }
        return List.copyOf(a);
    }
    public static FogHand get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static FogHand read(int id,Archetype trade){
        var f=get(id);
        return f!=null && f.job.trade==trade?f:null;
    }
    static FogHand at(int x,int y,int z,Archetype a){
        if(y!=1 || x<945 || x>950 || abs(z)<224 || abs(z)>286)return null;
        for(var j:JOBS)if(j.x==x && j.a==abs(z) && j.trade==a)return get((z>0?JOBS.length:0)+j.ordinal()+1);
        return null;
    }
    public boolean heaves(){return job==Job.PULL || job==Job.BRAKE;}
    public int desk(){return switch(job){case REEF->0;case SHEET->1;case EYE->2;default->-1;};}
    @Override public Trade gesture(){return desk()>=0?Trade.PATCH:Trade.BEARER;}
    public static double clock(int side,double t){
        double u=t+(side>0?376:0);
        return u-PERIOD*floor(u/PERIOD);
    }
    /** Measured from the centre of the drum. The fish pauses to
     * swallow the line, then turns on its sling. */
    public static double run(int side,double t){
        double u=clock(side,t);
        return 60*span(u,22,458,502,938);
    }
    public static double drop(double run){
        double v=run/30-1;
        return 9.76-2.38*(1-v*v);
    }
    public double beat(double t){return clock(side,t)*PI/24;}
    public double pull(double t){
        double b=beat(t)+(job==Job.BRAKE?.26:0);
        double u=b-2*PI*floor(b/(2*PI));
        return span(u,.38,1.91,2.69,5.74);
    }
    public double call(double t){
        double u=clock(side,t)%192;
        return switch(job){
            case CALL->span(u,4,12,71,80);
            case PULL->span(u,82,87,120,125);
            case BRAKE->span(u,129,135,175,184);
            case SINK->span(clock(side,t),418,432,492,511);
            case REEF,SHEET,EYE->span(u,145,153,173,185);
            default->0;
        };
    }
    @Override public double local(double t){return clock(side,t)/PERIOD;}
    private double progress(double t){
        double u=clock(side,t+79*job.ordinal());
        return span(u%480,9,231,249,471);
    }
    @Override public Step step(double t){
        double b=beat(t);
        if(heaves()){
            int d=side*(job==Job.BRAKE?-1:1);
            return new Step(.06-.114*pull(t),d*(.115-.318*pull(t)),(d==1?0:180)-d*30,1);
        }
        if(desk()>=0){
            int d=(job==Job.SHEET?-1:1)*side;
            return new Step(.023+.121*sin(b),d*(.22+.421*progress(t)),-90+d*52,1);
        }
        if(job==Job.CALL)return new Step(.218*sin(b*.25),side*(.28-.731*progress(t)),
            (float)(-90-side*(29+15*call(t)+19*cos(.2*b))),1);
        if(job==Job.SINK)return new Step(-.116+.246*call(t),.793*sin(.10*b),-90,1);
        double v=progress(t),dv=progress(t+2)-progress(t-2);
        int d=side*(dv>0?1:-1);
        boolean wait=abs(dv)<.0007;
        return new Step(.132*sin(b*.25),side*(2*v-1)*(job.r-.5),wait?-90:d>0?0:180,1);
    }
}
