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

/** Each court has a pair of teachers and a pair tending the winding
 * gear. The second pair face the slip. At the shop Pina takes a stitch
 * and the ferryman tries it against the weight of his rope. */
public record CurioHands(int id,String name,Job job,PlannedSpawn post) implements Procession {
    public enum Job{
        STITCH("Glovemaker",CLOTHIER_TAILOR),
        FERRY("Ferryman",FISHMONGER_SAILOR),
        BOOM("First Oar",FISHMONGER_SAILOR),
        WHISTLE("Boat Coach",TOWNSFOLK),
        PEG("Shipwright",CARPENTER_MASON),
        WAX("Ropemaker",ALCHEMIST_HERBALIST),
        CRANE("Crane Captain",CARPENTER_MASON),
        KNOT("Rigging Coach",SCHOLAR_SCRIBE),
        GAUGE("Plumb Keeper",JEWELER_BANKER),
        FIT("Chain Smith",BLACKSMITH);
        public final String title;
        final Archetype trade;
        Job(String title,Archetype trade){this.title=title;this.trade=trade;}
    }
    public static final List<CurioHands> ALL=plan();
    private static List<CurioHands> plan(){
        var all=new ArrayList<CurioHands>();
        String[] names={"Pina Braid","Ollie Sedge","Winnie Quill","Ada Gill","Sen Twig","Nell Wax",
            "Bram Weir","Zee Gray","Flynn Beck","Bruno Ash"};
        for(var j:Job.values()){
            int i=j.ordinal(),side=i<2?0:i<6?-1:1,hand=i%2==0?-1:1;
            int x=i<2?32:RailLesson.X+side*hand*2;
            int z=i<2?i==0?79:84:side*(RailLesson.Z+((i-2)%4<2?-4:10));
            float yaw=side==0?90:side<0?180:0;
            all.add(new CurioHands(i+1,names[i],j,new PlannedSpawn(x,1,z,j.trade,4,yaw)));
        }
        return List.copyOf(all);
    }
    public static CurioHands get(int n){return n<1 || n>ALL.size()?null:ALL.get(n-1);}
    public int side(){return id<3?0:id<7?-1:1;}
    public boolean rear(){return side()!=0 && abs(post.lz())>RailLesson.Z;}
    public int mate(){return id%2==0?id-1:id+1;}
    public int hand(){return id%2==0?1:-1;}
    static CurioHands read(int i,Archetype a){
        var f=get(i);
        return f!=null && f.job.trade==a?f:null;
    }
    static CurioHands at(int x,int y,int z,Archetype a){
        if(y!=1 || x!=32 && abs(x-RailLesson.X)!=2)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.job.trade==a)return f;
        return null;
    }
    @Override public Trade gesture(){return Trade.HOST;}
    @Override public double local(double t){
        double phase=(t+(id-1)/2*53)/(side()==0?268:256);
        return phase-floor(phase);
    }
    public double call(double t){
        double q=local(t);
        return hand()<0?span(q,.276,.312,.443,.493):span(q,.502,.536,.676,.728);
    }
    public double pull(double t){
        double q=(t+id*13)/(switch(job){
            case PEG,FIT->27.0;
            case FERRY,GAUGE->73.0;
            case STITCH,WAX->42.0;
            default->64.0;
        });
        return span(q-floor(q),.026,.437,.492,.861);
    }
    public double cue(double t){
        if(side()==0)return 0;
        var frame=RailLesson.frame(side(),(long)floor(t));
        double a=-frame.until()+t-floor(t);
        return span(a,-16,-8,-3,2);
    }
    @Override public Step step(double t){
        double q=local(t);
        double visit=span(q,.094,.293,.687,.889);
        double walk=sin(2*PI*q),s=hand();
        if(side()==0){
            return new Step(-.272-.36*walk*s+s*.288*visit,
                s*(.467*walk-1.269*visit),(float)(74+52*walk+79*s*visit),1);
        }
        double dx=s*((rear()?.61:.46)+.418*walk-(rear()?1.39:1.26)*visit);
        double dz=rear()?.412+.31*walk+.253*s:-.219+.58*walk+.351*s+cue(t)*.49;
        double yaw=(side()<0?180:0)+s*(26+53*visit)+18*walk;
        return new Step(side()*dx,side()*dz,(float)yaw,1);
    }
}