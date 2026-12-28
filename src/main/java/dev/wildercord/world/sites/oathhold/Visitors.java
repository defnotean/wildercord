package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Two visitors and their hosts. The room key, the carpet and the
 * brass fish have travelled further than the people who carry them. */
public record Visitors(int id,String name,Job job,PlannedSpawn post) implements Procession {
    public enum Job{
        DESK("Lodge Keeper",TOWNSFOLK),
        TRUNK("Porter",TOWNSFOLK),
        WEAVER("Travelling Weaver",CLOTHIER_TAILOR),
        BRASS("Carver",CARPENTER_MASON),
        SAIL("Sailmaker",FISHMONGER_SAILOR),
        BOOK("Paper Engineer",SCHOLAR_SCRIBE),
        QUILL("Letter Writer",SCHOLAR_SCRIBE);
        public final String title;
        final Archetype trade;
        Job(String title,Archetype trade){this.title=title;this.trade=trade;}
    }
    public static final int LODGE=0,BOAT=1,BOOK=2;
    private Visitors(Job j,String name,int x,int z,float yaw){
        this(1+j.ordinal(),name,j,new PlannedSpawn(x,j.ordinal()<3?1:2,z,j.trade,6,yaw));
    }
    public static final List<Visitors> ALL=List.of(
        new Visitors(Job.DESK,"Novey Reed",-277,272,90),
        new Visitors(Job.TRUNK,"Hugh Fold",-281,270,0),
        new Visitors(Job.WEAVER,"Alba Dyer",-285,272,-90),
        new Visitors(Job.BRASS,"Nel Wake",349,-29,90),
        new Visitors(Job.SAIL,"Beatrice Flax",351,-27,90),
        new Visitors(Job.BOOK,"Jules River",-32,-451,-90),
        new Visitors(Job.QUILL,"Kitty Blot",-29,-450,90));
    public static Visitors get(int n){return n<1 || n>ALL.size()?null:ALL.get(n-1);}
    static Visitors read(int n,Archetype a){
        var f=get(n);
        return f!=null && f.job.trade==a?f:null;
    }
    static Visitors at(int x,int y,int z,Archetype a){
        if(!(y==1 && x>=-285 && x<=-277 || y==2 && (x>=349 && x<=351 || x>=-32 && x<=-29)))return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.ly()==y && f.post.lz()==z && f.job.trade==a)return f;
        return null;
    }

    public int address(){return id<=3?LODGE:id<=5?BOAT:BOOK;}
    public int mate(){return id==2?3:id==1?3:id%2==0?id+1:id-1;}
    @Override public Trade gesture(){return Trade.HOST;}
    @Override public double local(double t){
        int length=address()==LODGE?328:address()==BOAT?222:389;
        return (t-length*floor(t/length))/length;
    }
    public double call(double t){
        double q=local(t);
        if(job==Job.DESK)return span(q,.051,.078,.171,.204);
        return id%2==0?span(q,.322,.353,.474,.494):span(q,.527,.55,.667,.713);
    }
    public double work(double t){
        double q=local(t);
        if(job==Job.TRUNK)return span(q,.079,.19,.49,.583);
        if(job==Job.BOOK)return 1-span(q,.607,.731,.822,.978);
        int count=switch(job){
            case BRASS->7;
            case SAIL,DESK->4;
            case WEAVER->3;
            default->6;
        };
        double p=q*count;
        return span(p-floor(p),.056,.362,.531,.932);
    }
    private static double ramp(double q,double a,double b){
        double u=clamp((q-a)/(b-a),0,1);
        return (3-2*u)*u*u;
    }
    public double roll(double t){
        double q=local(t);
        return -4.644+9.288*(ramp(q,.063,.41)-ramp(q,.565,.912));
    }
    @Override public Step step(double t){
        double q=local(t),walk=sin(2*PI*q),reach=span(q,.099,.304,.643,.828);
        double call=call(t),work=work(t);
        return switch(job){
            case DESK->new Step(0,-.273+.397*walk,(float)(99+13*walk-14*work),1);
            case TRUNK->{
                double turn=span(q,.411,.539,.919,.999);
                yield new Step(-.381-.445*sin(PI*turn),roll(t),(float)(180*turn),1);
            }
            case WEAVER->new Step(.822*walk+1.474*reach,.387-1.943*walk-.448*reach,
                (float)(-76+66*cos(2*PI*q)+call*16),1);
            case BRASS->new Step(.049+.107*walk+.365*reach,.324-1.674*walk,
                (float)(87-172*reach+13*walk),1);
            case SAIL->new Step(.133*walk,-.116-1.576*reach-.384*walk,
                (float)(124-12*work+17*walk),1);
            case BOOK->new Step(.455-.823*walk,-.009+.102*walk,
                (float)(-88-22*work-13*walk),1);
            case QUILL->new Step(.683*walk,-.061-.485*reach+.401*walk,
                (float)(96+11*work+27*walk),1);
        };
    }
}
