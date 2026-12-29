package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Two neighbouring traders and the local who knows both of them.
 * The customer takes the outside lane then steps in to the counter.
 * Displacement is always relative to a fixed, saved home position. */
public record SillFolk(int id,String name,OpenHouses shop,int seat,Job job,PlannedSpawn post) implements Procession {
    public enum Job {
        BREAD("Oven Tender",BAKER_COOK), CLOTH("Dressmaker",CLOTHIER_TAILOR),
        TEA("Root Grinder",ALCHEMIST_HERBALIST), IRON("Locksmith",BLACKSMITH),
        HORSE("Toy Carver",CARPENTER_MASON), INK("Map Painter",SCHOLAR_SCRIBE),
        FISH("Net Fisher",FISHMONGER_SAILOR), CASH("Money Changer",JEWELER_BANKER),
        MUSIC("Music Box Maker",SCHOLAR_SCRIBE),
        READER("Copyist",TOWNSFOLK), LUNCH("Kitchen Hand",TOWNSFOLK),
        DANCER("Dancer",TOWNSFOLK), ROWER("Boat Hand",TOWNSFOLK),
        BLOOMS("Florist",TOWNSFOLK), PORTER("Parcel Porter",TOWNSFOLK);
        public final String title;
        final Archetype role;
        Job(String title,Archetype role){this.title=title;this.role=role;}
    }
    public static final List<SillFolk> ALL=roster();
    private static final Map<Long,SillFolk> POSTS=positions();
    private static List<SillFolk> roster(){
        var out=new ArrayList<SillFolk>();
        var jobs=Job.values();
        for(int pair=0;pair<OpenHouses.ALL.size()/2;pair++){
            var life=Household.ALL.get(pair);
            for(int seat=0;seat<3;seat++){
                var h=OpenHouses.ALL.get(pair*2+(seat==1?1:0));
                boolean buyer=seat==2;
                Job job=buyer?life.job():jobs[h.job()];
                var p=new PlannedSpawn(h.x(-3)+(buyer?8:0),1,h.z(buyer?2:-1),job.role,
                    buyer?11:3,buyer?-90:h.north()?180:0);
                out.add(new SillFolk(out.size()+1,life.name(seat),h,seat,job,p));
            }
        }
        return List.copyOf(out);
    }
    private static long key(int x,int z){return ((long)x<<32)^(z&0xffffffffL);}
    private static Map<Long,SillFolk> positions(){
        var out=new HashMap<Long,SillFolk>();
        for(var p:ALL)if(out.put(key(p.post.lx(),p.post.lz()),p)!=null)throw new IllegalStateException(p.name);
        return Map.copyOf(out);
    }
    public static SillFolk get(int id){return id<=0 || id>ALL.size()?null:ALL.get(id-1);}
    static SillFolk read(int id,Archetype a){var f=get(id);return f!=null && a==f.job.role?f:null;}
    static SillFolk at(int x,int y,int z,Archetype a){
        if(y!=1 || x< -192 || x>192 || z<0 || z>192)return null;
        var f=POSTS.get(key(x,z));return f!=null && a==f.job.role?f:null;
    }
    public String rig(int style){return "sill_"+(2*job.ordinal()+(style&1));}
    /** A local maker wears the colours of the sign. Neighbours dye
     * their own clothes. Neither changes the complexion in an old save. */
    public int palette(int tone,int style){
        return switch(id){
            case 5,11,37,25,13,14,89,4,10,33,6,12,9,24,114 -> tone&3;
            default -> CityDress.palette(tone,style);
        };
    }
    public float breadth(){
        // Each cut carries its own dimensions. Only the slight variation
        // between neighbours belongs to the wearer.
        return 1+(id*31%7-3)*.014F;
    }
    public String first(){return name.split(" ",2)[0];}
    public int pair(){return shop.id()/2;}
    public SillFolk friend(int seat){
        if(seat<0 || seat>2)throw new IllegalArgumentException();
        return get(id-this.seat+seat);
    }
    public boolean buyer(){return seat==2;}
    public int trip(){return 234+((pair()*13+5)%9)*6;}
    public double phase(double t){
        double v=t+pair()*137+pair()*pair()*19;
        int period=2*trip();
        return v-period*floor(v/period);
    }
    public int visiting(double t){return phase(t)<trip()?0:1;}
    public double visit(double t){return phase(t)%trip();}
    public SillFolk other(double t){return friend(buyer()?visiting(t):2);}
    public double call(double t){
        if(!buyer() && visiting(t)!=seat)return 0;
        double q=visit(t);
        return buyer()?span(q,8,13,31,36):span(q,36,41,62,67);
    }
    public boolean together(OathholdCitizen actor,double t){
        double q=visit(t);
        if(q>72 || !buyer() && visiting(t)!=seat || !actor.lighting() || !actor.isAlive() || actor.isInvisible())return false;
        var partner=other(t);
        return !actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(2.69),
            e->e.atSill()==partner && e.isAlive() && e.lighting() && !e.isInvisible() &&
                abs(e.getY()-actor.getY())<.15 && abs(e.distanceTo(actor)-2.181)<.184 && actor.hasLineOfSight(e)).isEmpty();
    }
    @Override public Trade gesture(){return Trade.HOST;}
    @Override public double local(double t){return phase(t)/(trip()*2);}
    private static double ease(double q){q=clamp(q,0.,1.);return q*q*(3-2*q);}
    // Sixteen ticks at each end to accelerate and brake. Turn while
    // drawing back from the next counter, never through the displayed work.
    private static double road(double q,double len){
        if(q<=0)return 0;
        if(q>=len)return 1;
        if(q<16)return q*q/(32*(len-16));
        if(q>len-16)return 1-(len-q)*(len-q)/(32*(len-16));
        return (q-8)/(len-16);
    }
    public int workPeriod(){return 52+id%6*4;}
    public double workTime(double t){
        return (t+id*21)*2*PI/workPeriod();
    }
    public double attention(double t){
        double q=phase(t),full=trip()*2;
        if(buyer())q%=trip();
        else if(seat==1)q=(q+trip())%full;
        if(q>(buyer()?trip():full)-31)q-=buyer()?trip():full;
        return span(q,-30,-3,66,94);
    }
    @Override public Step step(double t){
        double q=visit(t),len=trip();
        int face=shop.face();
        if(buyer()){
            int direction=visiting(t)==0?1:-1;
            double start=road(q-75,len-79);
            double away=span(q,66,92,len-22,len-1);
            double turn=ease((q-65)/25)-ease((q-len+23)/21);
            double yaw=(face>0?180:0)+face*direction*90*turn;
            return new Step(direction*8*(2*start-1),-face*.864*(1-away),(float)yaw,1);
        }
        // The woodcarver works seated. A customer turns his shoulders,
        // never the stool or the soles resting on the floor.
        if(job==Job.HORSE)return new Step(0,-face*.045,post.yaw(),1);
        double a=attention(t),theta=(t+id*19)*2*PI/(169+id%7*12);
        double x=(.297*sin(theta)+.052*sin(theta*2))*(1-a);
        double yaw=post.yaw()-x*36+(1-a)*9*sin(workTime(t))+.811*a*cos(t*.185);
        return new Step(x*face,face*(-.045+(1-a)*(.146+.048*cos(theta*2))),(float)yaw,1);
    }
}
