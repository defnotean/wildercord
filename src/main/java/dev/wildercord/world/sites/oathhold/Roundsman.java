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
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.hash;
import static java.lang.Math.*;

/** Work along one kerb between two inhabited blocks. The middle lane
 * and the junctions belong to passers-by. Don't run deliveries through
 * an arena, across a canal, or in front of a coach or a parade. */
public record Roundsman(int id,int x,int z,boolean vertical,int side,Load load,
                        int dye,int pace,int phase,PlannedSpawn post) implements Procession {
    public enum Load {
        KETTLE(BAKER_COOK,"Tea carrier"),
        GEARS(CARPENTER_MASON,"Millwright"),
        FORK(BLACKSMITH,"Bell tuner"),
        COALS(TOWNSFOLK,"Brazier tender"),
        HERBS(ALCHEMIST_HERBALIST,"Flower seller"),
        PAPERS(SCHOLAR_SCRIBE,"Book runner"),
        BIRDS(TOWNSFOLK,"Pigeon keeper"),
        LAMPS(JEWELER_BANKER,"Night porter"),
        ROLLS(BAKER_COOK,"Bread runner"),
        KITES(CLOTHIER_TAILOR,"Kite seller"),
        FRUIT(TOWNSFOLK,"Orange seller"),
        REELS(CLOTHIER_TAILOR,"Festival tailor"),
        FISH(FISHMONGER_SAILOR,"Fish seller"),
        FLOATS(TOWNSFOLK,"Net runner"),
        RAIN(FISHMONGER_SAILOR,"Pilot"),
        SHELLS(JEWELER_BANKER,"Shell cutter");
        public final Archetype role;
        public final String title;
        Load(Archetype role,String title){this.role=role;this.title=title;}
        public int quarter(){return ordinal()/4;}
    }
    private static final Load[] LOADS=Load.values();
    public static final List<Roundsman> ALL=plan();
    private static final Map<Integer,Roundsman> STREETS=addresses();
    private static Map<Integer,Roundsman> addresses(){
        var result=new HashMap<Integer,Roundsman>();
        for(var a:ALL)if(result.put(index(a.x,a.z),a)!=null)throw new IllegalStateException("Two rounds on "+a);
        return Map.copyOf(result);
    }
    private static int index(int x,int z){return (x+1024)*2048+z+1024;}
    public static Roundsman street(int x,int z){
        return abs(x)>888 || abs(z)>888?null:STREETS.get(index(x,z));
    }
    private static boolean regular(int x,int z){
        return !OathholdOrigin.overlapsMajorFeature(x-20,z-20,x+20,z+20);
    }
    private static List<Roundsman> plan(){
        var out=new ArrayList<Roundsman>();
        for(int axis=0;axis<2;axis++)for(int u=-888;u<=888;u+=48)for(int v=-888;v<=888;v+=48){
            boolean vertical=axis==1;
            int dx=vertical?24:0,dz=vertical?0:24;
            if(!regular(u,v) || !regular(u+2*dx,v+2*dz))continue;
            int x=u+dx,z=v+dz;
            int a=hash(x,511,z),b=hash(x,678,z),c=hash(x,762,z);
            int home=a%19-9,s=(b&1)==0?-1:1;
            int local=(x<0?0:1)+(z<0?0:2);
            // A few people cross town for their shift.
            int area=c<21?(c%3+local+1)%4:local;
            // The four kerbs around a block never have two identical
            // calls, even across a junction shared by two streets.
            int colour=2*axis+floorMod(floorDiv(x,48)+floorDiv(z,48),2);
            var load=LOADS[area*4+colour];
            int pace=168+b%31+switch(load){
                case KETTLE,COALS,FRUIT,FISH -> 28;
                case PAPERS,KITES,BIRDS,ROLLS -> 0;
                default -> 13;
            };
            var post=new PlannedSpawn(x+(vertical?s:home),1,z+(vertical?home:s),load.role,32,vertical?0:-90);
            out.add(new Roundsman(out.size()+1,x,z,vertical,s,load,a%8,pace,c*13+7*b,post));
        }
        return List.copyOf(out);
    }
    public static Roundsman get(int id){return id<=0 || id>ALL.size()?null:ALL.get(id-1);}
    static Roundsman read(int id,Archetype a){
        var f=get(id);
        return f!=null && f.post.archetype()==a?f:null;
    }
    static Roundsman at(int x,int y,int z,Archetype a){
        if(y!=1 || abs(x)>912 || abs(z)>912)return null;
        boolean v=floorMod(x+1,48)<=2;
        var f=v?street(floorDiv(x+1,48)*48,Lane.center(z)):street(Lane.center(x),floorDiv(z+1,48)*48);
        return f!=null && f.post.lx()==x && f.post.lz()==z && f.post.archetype()==a?f:null;
    }
    @Override public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),1,post.lz(),post.archetype()).givenName();
    }
    public GuildSquare nearest(){
        GuildSquare best=null;
        int found=Integer.MAX_VALUE;
        for(var q:GuildSquare.ALL){
            // Keep both ends of the trip on one side of the ring.
            if((max(abs(x),abs(z))>644)!=(max(abs(q.x()),abs(q.z()))>644))continue;
            if((q.x()<0)!=(x<0) || (q.z()<0)!=(z<0))continue;
            int d=abs(q.x()-5-x)+abs(q.z()-15-z);
            // A porter on either kerb of the glassworks leaves the
            // lamps for re-lensing. The opposite kerb costs ten steps.
            if(load==Load.LAMPS && q.trade()==GuildSquare.Trade.LENS &&
                abs(q.x()-x)+abs(q.z()-z)==24)d-=10;
            if(d<found){found=d;best=q;}
        }
        return best;
    }
    @Override public Trade gesture(){return Trade.BEARER;}
    public int stop(){return 68+7*(phase%7);}
    public int period(){return 4*pace+2*stop()+124;}
    private double clock(double time){
        double t=time+phase;
        return t-period()*floor(t/period());
    }
    @Override public double local(double time){return clock(time)/period();}
    public boolean returning(double time){return clock(time)>=period()*.5;}
    private static double ease(double t,double a,double b){
        double v=clamp((t-a)/(b-a),0.,1.);
        return (3-2*v)*v*v;
    }
    // Use a steady walking speed between the two short turns.
    private double stride(double t){
        double k=15;
        double v=t<=0?0:t<k?t*t/(2*k):t<=pace-k?t-k*.5:
            t<pace?pace-k-(pace-t)*(pace-t)/(2*k):pace-k;
        return v/(pace-k);
    }
    public Step offDuty(){
        return new Step(x-post.lx()+(vertical?side*.99:post.lx()-x),z-post.lz()+(vertical?post.lz()-z:side*.99),
            vertical?-90*side:side<0?180:0,0);
    }
    public boolean call(double time){
        double t=clock(time)%(period()/2);
        return t>pace+9 && t<pace+stop()-8;
    }
    @Override public Step step(double time){
        double t=clock(time),half=period()*.5;
        int sign=t>=half?-1:1;
        if(sign<0)t-=half;
        double a=stride(t),b=stride(t-pace-stop());
        double w=ease(t,pace-1,pace+11)-ease(t,pace+stop()-12,pace+stop()+1);
        double turn=ease(t,half-54,half-9);
        double work=w+sin(PI*turn);
        double u=sign*18.32*(a+b-1);
        double v=side*(.815+.143*w+.084*sin(.171*u+phase));
        double forward=(vertical?0:-90)+(sign>0?0:180);
        double outward=(vertical?-1:1)*side*sign;
        double angle=forward+outward*(72*w+180*turn);
        return new Step(x-post.lx()+(vertical?v:u),z-post.lz()+(vertical?u:v),(float)angle,work);
    }
}
