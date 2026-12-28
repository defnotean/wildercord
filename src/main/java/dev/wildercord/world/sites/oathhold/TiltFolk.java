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

/** The smith is on the west end of either list. The names
 * belong to drovers, couriers and tack workers, not the knights. */
public record TiltFolk(int id,String name,Office office,int side,PlannedSpawn post) implements Procession {
    public enum Office{
        SMITH("Shield Smith",BLACKSMITH,-13,0),
        MASTER("Master of the Lists",ARENA_PROMOTER,13,0),
        GROOM("Horse Tender",FISHMONGER_SAILOR,-13,3),
        CLERK("Tally Clerk",SCHOLAR_SCRIBE,13,3),
        HAMMER("Rivet Setter",CARPENTER_MASON,-10,4),
        CRIER("Crier",TOWNSFOLK,10,4),
        REINS("Saddler",CLOTHIER_TAILOR,-8,4),
        DRUM("Snare Drum",NOBLE_PATRON,8,4);
        public final String title;
        final Archetype trade;
        final int x,z;
        Office(String title,Archetype trade,int x,int z){this.title=title;this.trade=trade;this.x=x;this.z=z;}
    }
    public static final List<TiltFolk> ALL=plan();
    private static List<TiltFolk> plan(){
        String[] names={"Corin Pike","Iola Truss","Dolly Mere","Hari Sumpter","Ren Birch","Elin Glass","Iris Dale","Tam Click",
            "Asha Pike","Cal Vale","Sunny Pears","Rosa High","Min Gold","Sule Reed","Cecil Sprig","Kit Pike"};
        var a=new ArrayList<TiltFolk>();
        for(int s:new int[]{-1,1})for(var j:Office.values()){
            float yaw=j.z==0?s<0?180:0:j.z==3?s<0?0:180:j.x<0?-90:90;
            var p=new PlannedSpawn(LanceClock.X+j.x,2,s*(LanceClock.Z+j.z),j.trade,5,yaw);
            a.add(new TiltFolk(a.size()+1,names[a.size()],j,s,p));
        }
        return List.copyOf(a);
    }
    public static TiltFolk get(int i){return i>0 && i<=ALL.size()?ALL.get(i-1):null;}
    static TiltFolk read(int i,Archetype a){
        var f=get(i);
        return f!=null && f.office.trade==a?f:null;
    }
    static TiltFolk at(int x,int y,int z,Archetype a){
        if(y!=2 || abs(x-LanceClock.X)>13 || abs(abs(z)-LanceClock.Z)>4)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.office.trade==a)return f;
        return null;
    }
    @Override public Trade gesture(){return Trade.HOST;}
    private double tick(double t){
        int p=LanceClock.period(side);
        double a=t+(.255+(side*office.x>0?.13:0))*p;
        return a-p*floor(a/p);
    }
    @Override public double local(double t){return tick(t)/LanceClock.period(side);}
    public double call(double t){
        double q=local(t);
        return switch(office){
            case SMITH,MASTER->span(q,.527,.562,.671,.71);
            case GROOM,CLERK->span(q,.745,.78,.886,.92);
            case HAMMER,CRIER->span(q,.043,.091,.208,.24);
            case REINS,DRUM->span(q,.286,.307,.397,.446);
        };
    }
    public double strike(double t){
        double p=local(t)*(office==Office.DRUM?8:5);
        return span(p-floor(p),.013,.141,.233,.934);
    }
    @Override public Step step(double t){
        double q=local(t),near=span(q,.22,.619,.835,1.207)+span(q+1,.22,.619,.835,1.207);
        int d=Integer.signum(office.x);
        double wave=sin(q*PI*2);
        float front=side>0?0:180,back=side>0?180:0;
        if(office.z==0)return new Step(d*(-.117+.666*wave),side*(-.46+.51*near),
            (float)(front+24*cos(q*2*PI)*d*side),1);
        if(office.z==3)return new Step(d*(-1.627+2.518*near),side*(.156+.822*(1-near)),
            near>.816?back:near<.18?-90*d:q<.619?-90*d:90*d,1);
        if(abs(office.x)==10)return new Step(d*(.041+.461*wave),side*(.119-.207*near),
            (float)(d*90+(q<.234?-1:1)*54*side*d),1);
        return new Step(d*(-.227+.492*wave),side*(.065-.111*wave),
            (float)(q<.446?-90*d:back-28*sin(q*PI)),1);
    }
}
