package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Three people working each end of the bread run. The handlers call
 * when the runner has room to turn, then stoop as her muzzle rises. */
public record RescueCrew(int id,String name,Job job,PlannedSpawn post) implements Procession {
    public enum Job{
        MARA("Keeper of the First Bell",FISHMONGER_SAILOR),
        PAY("Line Trainer",TOWNSFOLK),
        DRAW("Bow Swimmer",FISHMONGER_SAILOR),
        JO("Knot Baker",BAKER_COOK),
        LOAD("Basket Runner",CLOTHIER_TAILOR),
        COUNT("Bread Warden",SCHOLAR_SCRIBE);
        public final String title;
        final Archetype trade;
        Job(String title,Archetype trade){this.title=title;this.trade=trade;}
    }
    private RescueCrew(Job j,String name,int x,int z,float yaw){
        this(1+j.ordinal(),name,j,new PlannedSpawn(x,1,z,j.trade,4,yaw));
    }
    public static final List<RescueCrew> ALL=List.of(
        new RescueCrew(Job.MARA,"Mara Fen",18,-27,-90),
        new RescueCrew(Job.PAY,"Cass Tiller",25,-33,0),
        new RescueCrew(Job.DRAW,"Joel Yarn",25,-21,180),
        new RescueCrew(Job.JO,"Jo Butter",581,-279,90),
        new RescueCrew(Job.LOAD,"Ruby Tin",577,-281,0),
        new RescueCrew(Job.COUNT,"Griff Crumb",577,-267,180));
    public static RescueCrew get(int n){return n<1 || n>ALL.size()?null:ALL.get(n-1);}
    static RescueCrew read(int i,Archetype a){
        var f=get(i);
        return f!=null && f.job.trade==a?f:null;
    }
    static RescueCrew at(int x,int y,int z,Archetype a){
        if(y!=1 || x!=18 && x!=25 && x!=577 && x!=581)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.job.trade==a)return f;
        return null;
    }
    public boolean bakery(){return id>=4;}
    public boolean counter(){return job==Job.JO || job==Job.MARA;}
    public int end(){return counter()?0:id==2 || id==5?-1:1;}
    @Override public Trade gesture(){return Trade.HOST;}
    @Override public double local(double t){
        var dog=bakery()?PupTrot.TEACAKE:PupTrot.SLOOP;
        return dog.age(t)/dog.period;
    }
    public double call(double t){
        double q=local(t);
        return end()<0?span(q,.107,.119,.213,.236):end()>0?span(q,.593,.612,.689,.713):
            span(q,.331,.353,.449,.466);
    }
    public double work(double t){
        double q=local(t);
        if(counter()){
            double u=q*(bakery()?6:4);
            return span(u-floor(u),.059,.483,.587,.959);
        }
        return end()>0?span(q,.401,.473,.536,.601):
            1-span(q,.093,.157,.893,.966);
    }
    @Override public Step step(double t){
        double q=local(t),a=sin(q*2*PI);
        if(counter()){
            double yaw=post.yaw()+(bakery()?17:31)*a;
            return new Step(bakery()?0:-.192+.226*cos(q*4*PI),a*(bakery()?1.133:1.589),(float)yaw,1);
        }
        int s=end();
        double reach=work(t);
        double idle=1-reach;
        double x=(bakery()?1.789:-1.652)*idle*(.724+.273*s*a);
        double z=s*(.115-.425*reach+.587*s*a*idle-(bakery()?.407:0));
        double yaw=post.yaw()+idle*(s*(bakery()?-56:47)+sin(q*4*PI)*28);
        return new Step(x,z,(float)yaw,1);
    }
}
