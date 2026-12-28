package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** Two kitchens share a tasting cup. Customers sit back onto the slabs,
 * leaving a clear route to and from the steps of the hall. */
public record Teahouse(int id,String name,Part part,PlannedSpawn post) implements Procession {
    public enum Part {
        ROLL("Keeper of Eight Ladles",BAKER_COOK),
        FOLD("Apprentice Cook",CARPENTER_MASON),
        SKIPPER("Retired Skipper",FISHMONGER_SAILOR),
        GUEST("Bridge Guide",GUILD_RECEPTIONIST),
        TEA("Tea Merchant",NOBLE_PATRON),
        SPICE("Pepper Roaster",ALCHEMIST_HERBALIST),
        LUTE("Lane Player",ARENA_PROMOTER),
        BEAT("Sailmaker",CLOTHIER_TAILOR),
        COD("Icehouse Porter",FISHMONGER_SAILOR),
        SELL("Keeper of the Scales",JEWELER_BANKER),
        TASTE("Soup Runner",TOWNSFOLK),
        LIGHT("Lantern Mender",BLACKSMITH);
        public final String title;
        final Archetype trade;
        Part(String title,Archetype trade){this.title=title;this.trade=trade;}
    }
    private Teahouse(Part p,String name,int x,int z,float yaw){
        this(1+p.ordinal(),name,p,new PlannedSpawn(x,2,z,p.trade,5,yaw));
    }
    public static final List<Teahouse> ALL=List.of(
        new Teahouse(Part.ROLL,"June Quill",509,-34,0),
        new Teahouse(Part.FOLD,"Ori Dace",511,-34,0),
        new Teahouse(Part.SKIPPER,"Bram Salt",508,-30,-148),
        new Teahouse(Part.GUEST,"Tilda Oak",510,-30,157),
        new Teahouse(Part.TEA,"Sela Kin",520,-34,0),
        new Teahouse(Part.SPICE,"Yun Fennel",521,-34,0),
        new Teahouse(Part.LUTE,"Ari Lune",517,-30,-166),
        new Teahouse(Part.BEAT,"Nell West",519,-30,164),
        new Teahouse(Part.COD,"Hal Bream",526,-33,174),
        new Teahouse(Part.SELL,"Greta Glass",528,-33,-172),
        new Teahouse(Part.TASTE,"Poe Quill",517,-32,90),
        new Teahouse(Part.LIGHT,"Fen Ray",514,-30,179)
    );
    public static Teahouse get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static Teahouse read(int id,Archetype role){
        var a=get(id);return a!=null && a.part.trade==role?a:null;
    }
    static Teahouse at(int x,int y,int z,Archetype role){
        if(y!=2 || x<508 || x>528 || z< -34 || z> -30)return null;
        for(var f:ALL)if(x==f.post.lx() && z==f.post.lz() && role==f.part.trade)return f;
        return null;
    }
    public int mate(){return 1+((id-1)^1);}
    public boolean seated(){return id==3 || id==4 || id==7 || id==8;}
    public double beats(double t){return t+((id-1)/2)*61;}
    @Override public double local(double t){
        double u=beats(t)/368;
        return u-floor(u);
    }
    @Override public Trade gesture(){return Trade.HOST;}
    public double call(double t){
        double q=local(t);
        return (id&1)==1?span(q,.362,.381,.474,.494):span(q,.535,.554,.641,.666);
    }
    public double hear(double t){return get(mate()).call(t);}
    public boolean bowl(double t,boolean together){
        if(!together)return part==Part.TASTE;
        double u=local(t);
        boolean sip=u>=.472 && u<.637;
        return part==Part.TASTE?!sip:part==Part.LIGHT && sip;
    }
    /** Both clients see the same hand-off. A visitor can stop either
     * person to talk. Check the other actor and the physical gap so the
     * cup stays on Poe's tray while the other station is vacant. */
    public boolean together(OathholdCitizen a,double t){
        if(id<11 || !a.lighting() || local(t)<.373 || local(t)>.729)return false;
        var other=get(mate());
        return !a.level().getEntitiesOfClass(OathholdCitizen.class,a.getBoundingBox().inflate(2.1),
            b->b.atSteamer()==other && b.isAlive() && b.lighting() && !b.isInvisible() &&
                abs(a.getX()-b.getX())<.19 && abs(a.getY()-b.getY())<.111 &&
                abs((a.getZ()-b.getZ())*(id==12?1:-1)-1.406)<.149 && b.hasLineOfSight(a)).isEmpty();
    }
    public double pass(double t){
        double u=local(t);
        return span(u,.393,.452,.481,.526)+span(u,.573,.622,.649,.709);
    }
    public double action(double t){
        double u=local(t);
        return switch(part){
            case ROLL->(.5+.5*cos(PI*24*u))*span(u,.01,.076,.772,.842);
            case FOLD->.5+.5*sin(PI*18*u);
            case SKIPPER->span(u,.068,.182,.268,.365);
            case GUEST->span(u,.657,.732,.789,.877);
            case TEA->span(u,.193,.343,.611,.757);
            case SPICE->span(u,.073,.153,.329,.391)+span(u,.672,.725,.858,.968);
            case LUTE->.5+.5*sin(PI*40*u);
            case BEAT->max(0,sin(PI*40*u+.29));
            case COD->span(u,.261,.354,.586,.724);
            case SELL->span(u,.112,.341,.465,.738);
            case TASTE->span(u,.094,.359,.748,.973);
            case LIGHT->span(u,.48,.53,.557,.619);
        };
    }
    private static double smooth(double u){return u*u*(3-2*u);}
    @Override public Step step(double t){
        double u=local(t),v=action(t),w=sin(2*PI*u),c=call(t)+hear(t);
        return switch(part){
            case ROLL->new Step(-.385+.097*w,.082+.043*v,(float)(-9*c+4*w),1);
            case FOLD->new Step(-.325+.27*w,.068,(float)(21*c+8*w),1);
            case SKIPPER->new Step(.067,-.021,(float)(-161+16*v+19*c),1);
            case GUEST->new Step(-.127,-.023,(float)(161-18*v-19*c),1);
            case TEA->new Step(-.262+.177*w,.127,(float)(-39*c+4*w),1);
            case SPICE->new Step(.274-.116*w,.109,(float)(42*c+14*w),1);
            case LUTE->new Step(.037,-.017,(float)(-168+21*c+6*w),1);
            case BEAT->new Step(-.037,-.029,(float)(158-22*c+13*w),1);
            case COD->new Step(-.511+.549*v,-.068+.042*w,(float)(177+38*v+28*c),1);
            case SELL->new Step(.679-.336*v,-.073,(float)(-172-52*v+31*c),1);
            case TASTE->{
                double ready=span(u,.273,.403,.721,.812);
                double face=180-90*(smooth(Math.clamp((u-.035)/.081,0,1))
                    +smooth(Math.clamp((u-.321)/.087,0,1))
                    +smooth(Math.clamp((u-.707)/.085,0,1))
                    +smooth(Math.clamp((u-.915)/.082,0,1)));
                yield new Step(2.948-5.948*v,-.118+.491*ready,
                    (float)face,1);
            }
            case LIGHT->new Step(.086*(1-pass(t))*w,-.221+.058*(1-pass(t)),
                (float)(180+33*(1-span(u,.297,.394,.691,.766))*w),1);
        };
    }
}
