package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import static java.lang.Math.*;

/** Six counters to either side of the marlin. Two neighbours come
 * down the aisle in opposite directions. The weigher comes out from
 * under the awning and the two raise their paddles in turn. */
public record MarketHand(int id,int lot,Role role,PlannedSpawn post) implements Procession {
    public enum Role { SELLER, SCALES, CLERK, WEST, EAST, USHER }
    public static final int STALLS=12,ROW=-254;
    private static final int[] X={657,683,698,726,741,767};
    public static final List<MarketHand> ALL=plan();
    private static List<MarketHand> plan(){
        var group=new ArrayList<MarketHand>();
        for(var p:BerthFolk.ALL){
            if(!BerthFolk.inHall(p))continue;
            var role=switch(abs(p.lz()-ROW)){
                case 13 -> Role.SELLER;
                case 6 -> Role.SCALES;
                case 16 -> Role.CLERK;
                case 4 -> Role.WEST;
                case 2 -> Role.EAST;
                case 19 -> Role.USHER;
                default -> throw new IllegalStateException("market address "+p);
            };
            int index=0;
            for(int i=1;i<6;i++)if(abs(p.lx()-X[i])<abs(p.lx()-X[index]))index=i;
            group.add(new MarketHand(group.size()+1,(p.lz()<ROW?0:6)+index,role,p));
        }
        return List.copyOf(group);
    }
    public static MarketHand get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    static MarketHand read(int id,Archetype office){
        var f=get(id);
        return f!=null && f.post.archetype()==office?f:null;
    }
    static MarketHand at(int x,int y,int z,Archetype office){
        if(x<645 || x>779 || abs(z-ROW)>19 || y!=1 && y!=12)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.ly()==y && f.post.lz()==z && f.post.archetype()==office)return f;
        return null;
    }
    public int centre(){return X[lot%6];}
    public int side(){return lot<6?-1:1;}
    public static MarketHand by(int lot,Role role){
        for(var f:ALL)if(f.role==role && f.lot==lot)return f;
        throw new IllegalArgumentException("no "+role+" at "+lot);
    }
    public MarketHand peer(Role who){return by(lot,who);}
    public boolean buyer(){return role==Role.WEST || role==Role.EAST;}
    public int bid(){return role==Role.WEST?1:role==Role.EAST?2:0;}
    @Override public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName();
    }
    @Override public Trade gesture(){return Trade.HOST;}
    public int period(){return 458+lot%3*34;}
    private double clock(double time){
        double t=time+lot*159+(lot/6)*35;
        return t-period()*floor(t/period());
    }
    @Override public double local(double time){return clock(time)/period();}
    private static double ease(double x,double from,double to){
        double u=clamp((x-from)/(to-from),0.,1.);
        return u*u*(3-2*u);
    }
    private static double rise(double t,double a,double b,double c,double d){
        return ease(t,a,b)-ease(t,c,d);
    }
    public double call(double time){
        double t=clock(time);
        return switch(role){
            case SELLER -> rise(t,119,127,164,177);
            case WEST -> rise(t,171,180,224,236);
            case EAST -> rise(t,230,241,282,296);
            case SCALES -> rise(t,292,302,341,351);
            case CLERK -> rise(t,49,59,114,126);
            case USHER -> rise(t,366,375,420,433);
        };
    }
    @Override public Step step(double time){
        double t=clock(time),s=side();
        double work=call(time);
        double x,z,face;
        switch(role){
            case WEST,EAST -> {
                int h=role==Role.WEST?-1:1;
                int length=h<0?lot%6==0?10:7:lot%6==5?10:7;
                double a=rise(t,4,130,325,450);
                double near=rise(t,50,148,317,428);
                double turn=ease(t,103,151)-ease(t,311,378);
                double spread=role==Role.WEST?3.89:2.216;
                x=h*(length-(length-(h<0?1.25:1.38))*a);
                z=spread+(5.15-spread)*near;
                double angle=h>0?90:-90;
                double target=s<0?(h<0?-158:158):(h<0?-22:22);
                face=angle+(target-angle)*turn-180*h*ease(t,332,376)+180*h*ease(t,424,457);
            }
            case SCALES -> {
                double forward=rise(t,84,151,349,417);
                x=1.96*cos(2*PI*t/period())*(1-.821*forward)+.427*sin(6*PI*t/period());
                z=7.76-1.03*forward;
                face=(s<0?180:0)+180*rise(t,77,131,356,405)+24*sin(6*PI*t/period());
            }
            case SELLER -> {
                double hand=rise(t,72,129,316,397);
                x=2.64*cos(2*PI*t/period())*(1-.88*hand);
                z=13.151-hand*.78;
                face=(s<0?0:180)+47*sin(2*PI*t/period())*(1-.79*hand);
                work=max(work,rise(t,7,21,64,83)*(.51+.43*cos(t*.264)));
            }
            case CLERK -> {
                x=2.186*sin(2*PI*t/period());
                z=16+.286*cos(4*PI*t/period());
                face=(s<0?0:180)+62*cos(2*PI*t/period());
                work=max(work,rise(t,258,286,354,388));
            }
            case USHER -> {
                x=post.lx()-centre()+1.726*sin(2*PI*t/period());
                z=19;
                face=90+96*sin(2*PI*t/period());
            }
            default -> throw new IllegalStateException();
        }
        return new Step(centre()+x-post.lx(),ROW+s*z-post.lz(),(float)face,work);
    }
}
