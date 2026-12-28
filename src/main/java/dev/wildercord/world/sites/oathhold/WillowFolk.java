package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** An instrument on each bank of the paper river. Conversations and
 * work follow the same clock, so the response survives a late arrival. */
public record WillowFolk(int id,String name,Part part,PlannedSpawn post) implements Procession {
    public enum Part {
        CUTTER("Shadow Cutter",CLOTHIER_TAILOR),
        FERRY("Retired Ferryman",FISHMONGER_SAILOR),
        MOON("Lantern Bearer",TOWNSFOLK),
        SINGER("Ballad Singer",SCHOLAR_SCRIBE),
        TIDE("Wave Maker",CARPENTER_MASON),
        DRUM("Rain Drummer",BLACKSMITH),
        POLE("Silk Fisher",ALCHEMIST_HERBALIST),
        COVER("Sign Painter",JEWELER_BANKER);
        public final String title;
        final Archetype trade;
        Part(String title,Archetype role){this.title=title;trade=role;}
    }
    private WillowFolk(Part part,String name,int x,int z,float yaw){
        this(1+part.ordinal(),name,part,new PlannedSpawn(x,1,z,part.trade,5,yaw));
    }
    public static final List<WillowFolk> ALL=List.of(
        new WillowFolk(Part.CUTTER,"Ida Bell",-63,-38,-90),
        new WillowFolk(Part.FERRY,"Noll Bell",-67,-35,-142),
        new WillowFolk(Part.MOON,"June Wick",-51,-38,38),
        new WillowFolk(Part.SINGER,"Leva Wick",-55,-35,-147),
        new WillowFolk(Part.TIDE,"Marlo Six",-39,-38,62),
        new WillowFolk(Part.DRUM,"Ily Reed",-43,-35,-143),
        new WillowFolk(Part.POLE,"Chiyo Glass",-33,-38,-37),
        new WillowFolk(Part.COVER,"Theo Pen",-31,-35,159)
    );
    public static WillowFolk get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static WillowFolk read(int id,Archetype role){
        var a=get(id);
        return a!=null && a.part.trade==role?a:null;
    }
    static WillowFolk at(int x,int y,int z,Archetype role){
        if(y!=1 || x< -67 || x> -31 || z!= -38 && z!= -35)return null;
        for(var a:ALL)if(a.post.lx()==x && a.post.lz()==z && a.part.trade==role)return a;
        return null;
    }
    public int scene(){return (id-1)/2;}
    public int mate(){return 1+((id-1)^1);}
    @Override public Trade gesture(){return Trade.HOST;}
    public double beats(double t){return t+scene()*67;}
    @Override public double local(double t){
        double u=beats(t)/240.;
        return u-floor(u);
    }
    public double call(double t){
        double q=local(t);
        return id%2==1?span(q,.127,.147,.311,.334):span(q,.398,.429,.587,.603);
    }
    public double hear(double t){return get(mate()).call(t);}
    public double turn(double t){
        return beats(t)*(PI/30)+part.ordinal()*.41;
    }
    public double lift(double t){
        double a=turn(t);
        return switch(part){
            case CUTTER->.5+.5*cos(a);
            case FERRY->span(local(t),.273,.393,.674,.829);
            case MOON->.5-.5*cos(a*.25);
            case SINGER->.5+.5*sin(2*a);
            case TIDE->.5+.5*sin(a*.5);
            case DRUM->.5+.5*cos(4*a);
            case POLE->span(local(t),.154,.516,.582,.752);
            case COVER->.5+.5*sin(1.5*a);
        };
    }
    @Override public Step step(double t){
        double u=local(t),walk=sin(u*2*PI),toPart=span(u,.061,.263,.466,.851);
        double ask=call(t),hear=hear(t),wave=lift(t);
        return switch(part){
            case CUTTER->new Step(-.227,.279+.019*walk,(float)(-91+34*ask+16*hear),1);
            case FERRY->new Step(-.929+2.952*toPart,-.184+.078*walk,
                (float)(-170+32*walk+48*wave+17*ask),1);
            case MOON->new Step(-.573+.716*walk,.319+.076*wave,(float)(18+41*toPart+11*ask),1);
            case SINGER->new Step(-.574*(1-toPart),-.164-.071*wave,(float)(-151+28*ask-12*walk),1);
            case TIDE->new Step(-.682*walk-.561,.322+.052*walk,(float)(25+26*wave+17*ask),1);
            case DRUM->new Step(.321*walk,-.136+.053*walk,(float)(-137-15*walk+11*hear),1);
            case POLE->new Step(-.258+.71*walk,.326+.048*walk,(float)(-40-16*wave+31*hear),1);
            case COVER->new Step(-1.426+.974*walk,-.239-.143*toPart,(float)(179+25*walk-22*ask),1);
        };
    }
}
