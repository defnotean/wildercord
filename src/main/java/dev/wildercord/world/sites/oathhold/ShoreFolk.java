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

/** Seven bays per bank. Every ten paces a keeper, a visitor or
 * somebody's relative. The pairs meet beneath the shared lantern. */
public record ShoreFolk(int id,String name,Office office,PlannedSpawn post) implements Procession {
    public enum Office{
        RELATIVE("Homecoming Guest",TOWNSFOLK),CLEAN("Glass Polisher",STREET_SWEEPER),
        CLERK("Roll Keeper",SCHOLAR_SCRIBE),FLORIST("Flower Seller",ALCHEMIST_HERBALIST),
        PILOT("Retired Pilot",FISHMONGER_SAILOR),LIGHT("Candle Dipper",BAKER_COOK),ARTIST("Gilder",CARPENTER_MASON);
        public final String title;
        final Archetype trade;
        Office(String title,Archetype trade){this.title=title;this.trade=trade;}
    }
    public static final List<ShoreFolk> ALL=plan();
    private static List<ShoreFolk> plan(){
        String[] names={"Tobias Wick","Yara Gale","Edda Grey","Cyril Finch","Kira Shale","Hale Beam","Ida Smock",
            "Enna Bream","Adric Needle","Lin Leap","Pell Glass","Ophelia Snow","Orin Kettleblack","Bea Oakum"};
        var jobs=Office.values();
        var a=new ArrayList<ShoreFolk>();
        for(int s:new int[]{-1,1})for(int i=0;i<7;i++){
            var job=jobs[s<0?(i+3)%7:i];
            var p=new PlannedSpawn((i&1)==0?951:950,1,s*TideGlass.centre(i),job.trade,7,-90);
            a.add(new ShoreFolk(a.size()+1,names[a.size()],job,p));
        }
        return List.copyOf(a);
    }
    public static ShoreFolk get(int id){return id>=1 && id<=ALL.size()?ALL.get(id-1):null;}
    static ShoreFolk read(int id,Archetype a){
        var f=get(id);
        return f!=null && f.office.trade==a?f:null;
    }
    static ShoreFolk at(int x,int y,int z,Archetype a){
        if(y!=1 || x<950 || x>951 || abs(z)<155 || abs(z)>215)return null;
        int i=(abs(z)-155)/10;
        var f=get(i+(z<0?1:8));
        return f.post.lx()==x && f.post.lz()==z && f.office.trade==a?f:null;
    }
    public int side(){return id<=7?-1:1;}
    public int bay(){return (id-1)%7;}
    public int centre(){return post.lz();}
    @Override public Trade gesture(){return Trade.HOST;}
    private double tick(double t){
        double v=t+119*(bay()/2)+(side()>0?183:0);
        return v-480*floor(v/480);
    }
    @Override public double local(double t){return tick(t)/480;}
    private double toPier(double t){return span(tick(t),77,159,283,355);}
    public double call(double t){
        return (bay()&1)==0?span(tick(t),164,171,209,218):span(tick(t),226,233,267,278);
    }
    public double offer(double t){return span(tick(t),179,214,231,268);}
    @Override public Step step(double t){
        double q=tick(t),u=toPier(t),d=(bay()&1)==0?1:-1;
        double z=4.327*u-.638*(1-u)*sin(q*PI/60);
        double x=951.023-1.51*u+.095*sin(q*PI/40);
        if(bay()==6){
            z=2.226*cos(q*PI/120);
            x=950.87-.237*sin(q*PI/80);
        }
        int sign=(int)d*side();
        double yaw=bay()==6?-90+31*cos(q*PI/60):q<77 || q>=355?-90+18*sin(q*PI/80):
            (q<283?sign>0?0:180:sign>0?180:0);
        return new Step(x-post.lx(),z*sign,(float)yaw,bay()==6?1:1-u);
    }
}
