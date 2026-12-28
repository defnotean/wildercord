package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Six people share a workshop. The two outside benches have new
 * hands. The two shopkeepers, watch and sweep keep their workplaces,
 * appearance and services. Saved older streets keep their old rounds. */
public record GuildHand(int id,GuildSquare square,int duty,PlannedSpawn post) implements BenchWork {
    public static final int PAIR=2,CREW=6;
    public static final List<GuildHand> ALL=roll();
    private static List<GuildHand> roll(){
        var out=new ArrayList<GuildHand>();
        for(var a:GuildSquare.ALL){
            int x=a.x(),z=a.z();
            var lot=WardPlan.at(x-20,z-20);
            var trader=OathholdPopulation.quadrantMerchant(x>0,z<0,lot.roll());
            var lead=switch(a.trade()){
                case DIRIGIBLE,ENGINE,TIGER,HARP,KEEL,MILL,HELM_WHEEL -> CARPENTER_MASON;
                case WYRM,DROP,WATCH,HELM,KEYS -> BLACKSMITH;
                case LANTERN,SUMS,WAVE -> JEWELER_BANKER;
                case ORBIT,OWL,QUILL,MOON,LENS -> SCHOLAR_SCRIBE;
                case TONIC,BLOOM -> ALCHEMIST_HERBALIST;
                case SILK,FAN,CARPET,NET -> CLOTHIER_TAILOR;
                case WHALE,LIGHT,LOBSTER -> FISHMONGER_SAILOR;
                case CITRON,NOODLES,SWEETS -> BAKER_COOK;
            };
            add(out,a,0,5,15,lead,12,0);
            add(out,a,1,-5,-15,TOWNSFOLK,12,180);
            add(out,a,2,-4,6,GUILD_RECEPTIONIST,8,0);
            add(out,a,3,4,6,trader,8,0);
            add(out,a,4,-4,-6,STREET_SWEEPER,10,180);
            add(out,a,5,4,-6,CITY_WATCHMAN,10,180);
        }
        return List.copyOf(out);
    }
    private static void add(List<GuildHand> list,GuildSquare a,int seat,int x,int z,
                            Archetype job,int reach,float yaw){
        var post=new PlannedSpawn(a.x()+x,2,a.z()+z,job,reach,yaw);
        list.add(new GuildHand(list.size()+1,a,seat,post));
    }
    public static GuildHand get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static GuildHand read(int id,Archetype role){
        var f=get(id);
        return f!=null&&f.post.archetype()==role?f:null;
    }
    public static GuildHand assigned(GuildSquare a,int seat){return get((a.number()-1)*CREW+seat+1);}
    static GuildHand at(int x,int y,int z,Archetype role){
        if(y!=2)return null;
        int u=x-Lane.center(x),v=z-Lane.center(z);
        if(abs(u)!=4&&abs(u)!=5)return null;
        var a=GuildSquare.at(x-u,z-v);
        if(a==null)return null;
        for(int k=0;k<CREW;k++){
            var f=assigned(a,k);
            if(f.post.lx()==x && f.post.lz()==z && f.post.archetype()==role)return f;
        }
        return null;
    }
    @Override public GuildSquare.Trade craft(){return square.trade();}
    @Override public int trim(){return square.trim();}
    @Override public int rhythm(){return square.number();}
    public boolean clerk(){return duty==2||duty==3;}
    public int side(){return duty==0||clerk()?1:-1;}
    public GuildHand peer(int k){return assigned(square,k);}
    @Override public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName();
    }
    public String job(){
        return switch(duty){
            case 0 -> square.trade().craft;
            case 1 -> "Apprentice";
            case 2 -> "Guild desk";
            case 3 -> "Market trader";
            case 4 -> "Street sweep";
            default -> "Watch";
        };
    }
    @Override public Trade gesture(){
        return switch(duty){
            case 1 -> Trade.FOLDER;
            case 2 -> Trade.LEDGER;
            case 3 -> Trade.HOST;
            case 4 -> Trade.PATCH;
            case 5 -> Trade.BEARER;
            default -> switch(square.quarter()){
                case 0 -> Trade.CUTTER;
                case 1 -> Trade.READER;
                case 2 -> Trade.SPOOL;
                default -> Trade.LACER;
            };
        };
    }

    public int period(){return 480+24*((square.number()*5+(side()<0?6:0))%11);}
    @Override public double local(double time){
        double phase=(time+square.number()*97+(side()<0?143:0))/period();
        return phase-floor(phase);
    }
    private static double ramp(double t,double a,double b){
        double z=max(0,min(1,(t-a)/(b-a)));
        return z*z*(3-2*z);
    }
    private static double span(double t,double a,double b,double c,double d){
        return ramp(t,a,b)-ramp(t,c,d);
    }
    public boolean speaking(double time){
        double t=local(time);
        if(bench())return t>.361 && t<.426 || t>.723 && t<.767;
        return duty%2==0?t>.305 && t<.361:t>.426 && t<.484;
    }
    // A reader can keep the clerk past the end of the exchange.
    // Round the end of the bookstall before cutting back to the desk.
    Step catchUp(Step target,double x,double z){
        if(bench())return target;
        double from=z*side(),to=target.dz()*side();
        if(from<4.64 && to>4.64 && abs(target.dx())>.13)
            return new Step(0,4.72*side(),target.yaw(),0);
        if(to<4.64 && abs(x)>.13 && from>3.81)
            return new Step(0,4.72*side(),target.yaw(),0);
        return target;
    }
    @Override public Step step(double time){
        double t=local(time);
        int s=side();
        if(bench()){
            // Work the right-hand plate, come over to look at the
            // apprentice's drawing, move to the copper plate and back.
            double left=span(t,.157,.289,.488,.609);
            double copper=span(t,.498,.625,.792,.974);
            double home=span(t,.0,.087,.13,.26);
            double x=2*home+4.937*left+7.75*copper;
            double listen=span(t,.281,.307,.485,.536);
            double turn=span(t,.756,.789,.828,.883);
            double yaw=post.yaw()+178*listen+14*home+37*turn;
            double work=span(t,.0,.031,.136,.157)+span(t,.625,.651,.781,.792);
            return new Step(-s*x,s*(.686*work-.346*listen),(float)yaw,work);
        }
        double sign=duty%2==0?-1:1;
        double away=duty%2==0?span(t,.092,.254,.399,.556):span(t,.15,.307,.514,.675);
        double share=span(t,.234,.302,.469,.526);
        double tidy=span(t,.635,.765,.879,.984);
        double u=-sign*ramp(away,.766,1)*(.807+1.571*share);
        double dz=6.235*away+tidy*(duty==4?4.915:2.361);
        double angle=post.yaw()+s*sign*(44*share-41*tidy);
        double work=(1-away)*(1-.19*tidy);
        return new Step(u,s*dz,(float)angle,work);
    }
}
