package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** A bookshop on wheels, a crossing, three counters and three benches.
 * Each conversation has two parts. The porter has a clear road between
 * the bookshop and the far edge of the arcade. */
public record FeatherFolk(int id,String name,Part part,PlannedSpawn post) implements Procession {
    public enum Part {
        DEALER("Travelling Bookseller",NOBLE_PATRON),
        LISTENER("Founder of the Fair",CLOTHIER_TAILOR),
        PORTER("Book Porter",TOWNSFOLK),
        RULES("Keeper of the Room",GUILD_RECEPTIONIST),
        INK("Romance Printer",SCHOLAR_SCRIBE),
        VEIL("Dressmaker",CLOTHIER_TAILOR),
        ROAD("Seller of Maps",FISHMONGER_SAILOR),
        HILL("Stair Builder",CARPENTER_MASON),
        SONG("Ballad Seller",ARENA_PROMOTER),
        CHIME("Bell Hanger",BLACKSMITH),
        PALM("Anxious Reader",BAKER_COOK),
        TEA("Tea Carrier",ALCHEMIST_HERBALIST),
        HORIZON("Retired Pilot",FISHMONGER_SAILOR),
        LIGHT("Light Keeper",PRIEST_CLERIC),
        CHOIR("Night Reader",CITY_WATCHMAN),
        TUNE("Organ Maker",JEWELER_BANKER);
        public final String title;
        final Archetype trade;
        Part(String title,Archetype role){this.title=title;trade=role;}
    }
    private FeatherFolk(Part part,String name,int x,int z,float yaw){
        this(1+part.ordinal(),name,part,new PlannedSpawn(x,1,z,part.trade,7,yaw));
    }
    public static final List<FeatherFolk> ALL=List.of(
        new FeatherFolk(Part.DEALER,"Ives Page",483,-256,-37),
        new FeatherFolk(Part.LISTENER,"Merrin Page",483,-253,-142),
        new FeatherFolk(Part.PORTER,"Jasper Mile",487,-258,-90),
        new FeatherFolk(Part.RULES,"Pip Indigo",491,-259,53),
        new FeatherFolk(Part.INK,"Cora Wick",493,-276,90),
        new FeatherFolk(Part.VEIL,"Tansy Silk",491,-276,-90),
        new FeatherFolk(Part.ROAD,"Sol Brim",493,-265,90),
        new FeatherFolk(Part.HILL,"Zara Flint",491,-265,-90),
        new FeatherFolk(Part.SONG,"Leif Drum",493,-246,90),
        new FeatherFolk(Part.CHIME,"Mika Tern",491,-246,-90),
        new FeatherFolk(Part.PALM,"Avis Rye",482,-276,-90),
        new FeatherFolk(Part.TEA,"Hana Reed",483,-274,139),
        new FeatherFolk(Part.HORIZON,"Emil Dory",482,-265,-90),
        new FeatherFolk(Part.LIGHT,"Runa Cape",483,-263,139),
        new FeatherFolk(Part.CHOIR,"Dena Lark",482,-246,-90),
        new FeatherFolk(Part.TUNE,"Finn Key",483,-244,139)
    );
    public static FeatherFolk get(int id){return id<1 || id>ALL.size()?null:ALL.get(id-1);}
    static FeatherFolk read(int id,Archetype role){
        var a=get(id);return a!=null && a.part.trade==role?a:null;
    }
    static FeatherFolk at(int x,int y,int z,Archetype role){
        if(y!=1 || x<482 || x>493 || z< -276 || z> -244)return null;
        for(var f:ALL)if(x==f.post.lx() && z==f.post.lz() && role==f.part.trade)return f;
        return null;
    }
    public int mate(){return 1+((id-1)^1);}
    public boolean seated(){return id>=11 && (id&1)==1;}
    public int row(){return id<5?-1:id<11?(id-5)/2:(id-11)/2;}
    public double beats(double t){return t+((id-1)/2)*82;}
    @Override public double local(double t){
        double u=beats(t)/332;
        return u-floor(u);
    }
    @Override public Trade gesture(){return Trade.HOST;}
    public double call(double t){
        double a=local(t);
        return (id&1)==1?span(a,.372,.389,.504,.523):span(a,.534,.549,.668,.688);
    }
    public double hear(double t){return get(mate()).call(t);}
    public double action(double t){
        double u=local(t);
        return switch(part){
            case DEALER->span(u,.231,.298,.607,.699);
            case LISTENER->span(u,.398,.474,.714,.901);
            case PORTER->span(u,.073,.362,.685,.969);
            case RULES->span(u,.265,.416,.56,.764);
            case INK->pow(.5+.5*cos(u*26*PI),2);
            case ROAD->.5+.5*cos(u*8*PI);
            case SONG->.5+.5*cos(u*42*PI);
            case VEIL,HILL,CHIME->span(u,.172,.315,.672,.882);
            case PALM->span(u,.031,.283,.68,.75);
            case HORIZON->span(u,.204,.381,.506,.719);
            case CHOIR->span(u,.407,.505,.735,.884);
            case TEA,LIGHT,TUNE->span(u,.112,.345,.72,.937);
        };
    }
    @Override public Step step(double t){
        double u=local(t),ask=call(t),reply=hear(t),v=action(t);
        double pace=sin(2*PI*u),close=span(u,.119,.342,.718,.912);
        return switch(part){
            case DEALER->new Step(.263+.134*pace,-.617+.809*v,(float)(62-88*v-8*reply),1);
            case LISTENER->new Step(.631-.449*close,.141-.731*close,(float)(-88-85*close+13*ask),1);
            case PORTER->new Step(-4.037+6.989*v,.078*pace,
                (float)(-90+180*span(u,.328,.436,.919,.999)+53*reply),1);
            case RULES->new Step(.727-1.167*v,.243*pace,(float)(-91+151*v+12*ask),1);
            case INK,ROAD,SONG->new Step(.063*sin(u*4*PI),.787*pace*(1-close),
                (float)(91+17*pace+14*ask),1);
            case VEIL,HILL,CHIME->new Step(-.469+.412*v,(1-v)*(id==8?-2.441:2.437),
                (float)(-94+22*pace-13*ask),1);
            case PALM,HORIZON,CHOIR->new Step(-.116,.019*pace,
                (float)(-88+31*close+6*ask+4*pace),1);
            case TEA,LIGHT,TUNE->new Step(.855-.538*v,.467-.839*v,
                (float)(106+36*v+13*reply),1);
        };
    }
}
