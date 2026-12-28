package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.GuildSquare.Trade;
import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.KingfisherGate.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** The twelve children who ate in the fog are grown. Four tell their
 * stories from the loft, four from the shops, four on rounds outside. */
public record GateCrew(int id,Trade craft,String title,PlannedSpawn post) implements BenchWork {
    public static final List<GateCrew> ALL=posts();
    private static List<GateCrew> posts(){
        var p=new ArrayList<GateCrew>();
        add(p,-7,1,-5,Trade.QUILL,"Chart copyist",SCHOLAR_SCRIBE,-90);
        add(p,7,1,-5,Trade.CARPET,"Sailmaker",CLOTHIER_TAILOR,90);
        add(p,-7,1,2,Trade.DROP,"Hinge smith",BLACKSMITH,-90);
        add(p,7,1,2,Trade.NOODLES,"Soup cook",BAKER_COOK,90);
        add(p,-3,10,3,Trade.DIRIGIBLE,"Flight steward",CARPENTER_MASON,-90);
        add(p,3,10,3,Trade.LENS,"Glass cutter",JEWELER_BANKER,90);
        add(p,-5,10,-5,Trade.FAN,"Pattern cutter",CLOTHIER_TAILOR,-90);
        add(p,5,10,-5,Trade.HARP,"Wire maker",CARPENTER_MASON,90);
        add(p,-2,1,16,Trade.TONIC,"Harbour nurse",ALCHEMIST_HERBALIST,-90);
        add(p,2,1,16,Trade.CITRON,"Shore grocer",TOWNSFOLK,90);
        add(p,-8,1,-14,Trade.NET,"Line mender",FISHMONGER_SAILOR,-90);
        add(p,8,1,-14,Trade.LIGHT,"Signal watch",CITY_WATCHMAN,90);
        return List.copyOf(p);
    }
    private static void add(List<GateCrew> out,int u,int y,int v,Trade craft,String title,Archetype a,int yaw){
        out.add(new GateCrew(out.size()+1,craft,title,new PlannedSpawn(X+u,y,Z+v,a,13,yaw)));
    }
    public static GateCrew get(int id){return id<=0 || id>ALL.size()?null:ALL.get(id-1);}
    static GateCrew read(int id,Archetype a){
        var f=get(id);
        return f!=null && f.post.archetype()==a?f:null;
    }
    static GateCrew at(int x,int y,int z,Archetype a){
        if(abs(x-X)>9 || abs(z-Z)>17)return null;
        for(var f:ALL){
            var p=f.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==a)return f;
        }
        return null;
    }
    @Override public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName();
    }
    @Override public LoftFolk.Trade gesture(){
        return switch(craft.quarter()){
            case 0 -> LoftFolk.Trade.CUTTER;
            case 1 -> LoftFolk.Trade.READER;
            case 2 -> LoftFolk.Trade.SPOOL;
            default -> LoftFolk.Trade.LACER;
        };
    }
    @Override public int trim(){return (id*5+1)%7;}
    @Override public int rhythm(){return id*2+3;}
    public GateCrew mate(){return get((id&1)==0?id-1:id+1);}
    int period(){return 419+27*((id-1)/2);}
    @Override public double local(double time){
        double t=(time+139*((id-1)/2))/period();
        return t-floor(t);
    }
    private static double ease(double t,double a,double b){
        double s=clamp((t-a)/(b-a),0.,1.);
        return s*s*(3-2*s);
    }
    @Override public boolean speaking(double time){
        double t=local(time);
        return id%2==0?t>.554 && t<.625:t>.481 && t<.554;
    }
    @Override public Step step(double time){
        double t=local(time);
        int s=id%2==1?1:-1;
        double turn=ease(t,.357,.439)-ease(t,.674,.723);
        double out=ease(t,.136,.396)-ease(t,.713,.963);
        double extra=ease(t,.041,.119)-ease(t,.229,.338);
        double x,z,face=post.yaw();
        double work=1-turn;
        if(id<=4){
            // The counter is a block wide. Turn between the drawers
            // and street. Never walk through the end of the worktop.
            x=0;
            z=2.014*out-1.119*extra;
            face+=s*(24*extra-142*(ease(t,.219,.302)-ease(t,.358,.457)));
        }else if(id<=6){
            x=s*1.889*out;
            z=.719*extra;
            face+=s*89*extra;
        }else if(id<=8){
            x=3.721*s*out;
            z=-1.26*extra;
            face-=s*61*extra;
        }else if(id<=10){
            x=s*.817*turn;
            z=-8.325*out;
            face+=s*84*(ease(t,.698,.774)-ease(t,.915,.988));
            work=1-(ease(t,.125,.177)-ease(t,.918,.966));
        }else{
            x=6.841*s*out;
            z=.993*turn;
            face+=s*51*extra;
            work=1-(ease(t,.137,.201)-ease(t,.864,.955));
        }
        return new Step(x,z,(float)face,work);
    }
}
