package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** A pair of workbenches, with one courier attending them in turn.
 * The path stays between the workshop and the middle three tiles,
 * even as the runner brakes at the far end and turns to go back. */
public record BenchHand(int id,String name,GuildLane lane,int seat,Craft job,PlannedSpawn post) implements Procession {
    public enum Craft {
        DRESS("Mantua Maker",CLOTHIER_TAILOR), GEMS("Chain Setter",JEWELER_BANKER),
        BOOTS("Last Maker",CARPENTER_MASON), HATS("Court Milliner",CLOTHIER_TAILOR),
        SMITH("Hot Cutter",BLACKSMITH), EDGE("Sword Fitter",BLACKSMITH),
        SUIT("Armourer",BLACKSMITH), SHIELD("Shield Painter",ARENA_PROMOTER),
        PAGES("Illuminator",SCHOLAR_SCRIBE), BOTTLES("Glass Chemist",ALCHEMIST_HERBALIST),
        ORBIT("Star Mechanic",JEWELER_BANKER), SCROLLS("Charter Writer",SCHOLAR_SCRIBE),
        BOAT("Hull Carver",CARPENTER_MASON), NETS("Net Dresser",FISHMONGER_SAILOR),
        MAP("Chart Reader",SCHOLAR_SCRIBE), HELM("Helmsmith",BLACKSMITH),
        PINS("Wardrobe Runner",TOWNSFOLK), RIVETS("Forge Runner",TOWNSFOLK),
        QUILL("Abbey Runner",TOWNSFOLK), TIDE("Quay Runner",TOWNSFOLK);
        public final String title;
        final Archetype trade;
        Craft(String title,Archetype trade){this.title=title;this.trade=trade;}
    }
    public static final List<BenchHand> ALL=roster();
    private static final Map<Long,BenchHand> DOORS=index();
    private static List<BenchHand> roster(){
        var people=new ArrayList<BenchHand>();
        var crafts=Craft.values();
        for(var l:GuildLane.ALL)for(int i=0;i<6;i++){
            int s=GuildLane.side(i);
            boolean runner=i>=4;
            int a=runner?26:GuildLane.bench(i);
            var job=crafts[runner?16+l.road():4*l.road()+l.trade(i)];
            float yaw=runner?along(l):across(l,s);
            var p=new PlannedSpawn(l.x(a,s*2),1,l.z(a,s*2),job.trade,runner?11:4,yaw);
            people.add(new BenchHand(1+people.size(),LittleGuilds.get(l).name(i),l,i,job,p));
        }
        return List.copyOf(people);
    }
    private static long key(int x,int z){return ((long)x<<32)^(z&0xffffffffL);}
    private static Map<Long,BenchHand> index(){
        var sites=new HashMap<Long,BenchHand>();
        for(var f:ALL){
            if(sites.put(key(f.post.lx(),f.post.lz()),f)!=null)throw new IllegalStateException(f.name);
        }
        return Map.copyOf(sites);
    }
    public static BenchHand get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static BenchHand read(int id,Archetype a){
        var f=get(id);return f!=null && f.job.trade==a?f:null;
    }
    static BenchHand at(int x,int y,int z,Archetype a){
        if(y!=1 || min(abs(x),abs(z))>35 || max(abs(x),abs(z))<333)return null;
        var f=DOORS.get(key(x,z));
        return f!=null && f.job.trade==a?f:null;
    }
    private static float along(GuildLane l){return (float)toDegrees(atan2(-l.ax(),l.az()));}
    private static float across(GuildLane l,int s){return (float)toDegrees(atan2(l.az()*s,l.ax()*s));}
    public BenchHand neighbour(int number){
        if(number<0 || number>5)throw new IndexOutOfBoundsException(number);
        return get(id-seat+number);
    }
    public boolean runner(){return seat>=4;}
    public double phase(double t){return GuildLane.work(seat,lane.clock(t));}
    @Override public double local(double t){return phase(t)/384;}
    @Override public Trade gesture(){return Trade.HOST;}
    public int stop(double t){
        double q=phase(t);
        return runner()?seat-4+(q<192?2:0):seat;
    }
    public double visit(double t){
        double q=phase(t);
        return runner() && q<192?q+192:q;
    }
    public BenchHand colleague(double t){return neighbour(runner()?stop(t):4+seat%2);}
    public double receive(double t){return span(visit(t),264,275,293,304);}
    public boolean holding(double t,boolean both){
        if(!both)return runner();
        return runner()!=(visit(t)>=276 && visit(t)<292);
    }
    public double check(double t){return span(visit(t),277,282,286,291);}
    public double call(double t){return runner()?span(visit(t),259,264,274,279):span(visit(t),284,289,302,307);}
    public boolean together(OathholdCitizen f,double t){
        double q=visit(t);
        if(q<257 || q>311 || !f.lighting() || !f.isAlive() || f.isInvisible())return false;
        var partner=colleague(t);
        return !f.level().getEntitiesOfClass(OathholdCitizen.class,f.getBoundingBox().inflate(1.894),
            e->e.atBench()==partner && e.isAlive() && e.lighting() && !e.isInvisible() &&
                abs(f.getY()-e.getY())<.119 && abs(f.distanceTo(e)-1.346)<.151 && f.hasLineOfSight(e)).isEmpty();
    }

    /** Sixteen ticks accelerating, a steady stride, sixteen easing
     * to a stop. The same curve runs backwards for the return. */
    private static double road(double v){
        if(v<16)return v*v/(32*128);
        if(v>128)return 1-(144-v)*(144-v)/(32*128);
        return (v-8)/128;
    }
    private static double ease(double v){v=clamp(v,0.,1.);return v*v*(3-2*v);}
    @Override public Step step(double t){
        double q=phase(t);
        if(runner()){
            double trip=q<69?road(75+q):q<117?1:q<261?1-road(q-117):q<=309?0:road(q-309);
            double a=7.476*(2*trip-1);
            double turn=ease((q-109)/18)-ease((q-301)/18);
            return new Step(lane.ax()*a,lane.az()*a,(float)(along(lane)+180*turn),1);
        }
        double meet=span(q,227,259,311,344);
        double wave=sin(q*PI/96+seat);
        double idle=job==Craft.SMITH?0:wave*.312;
        int s=GuildLane.side(seat),to=seat<2?1:-1;
        double a=idle*(1-meet)+to*.178*meet,b=-.076*s*(1-meet);
        return new Step(lane.ax()*a-lane.az()*b,lane.az()*a+lane.ax()*b,
            (float)(across(lane,s)-90*s*to*meet+idle*14*(1-meet)),1);
    }
}
