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

/** Four yards per crossing. The makers under the eaves finish the
 * pieces. Their two apprentices meet halfway down the back lane,
 * exchange trays and deliver the new samples to their own benches. */
public record YardHand(int id,ShopWindow yard,boolean maker,PlannedSpawn post) implements Procession {
    public static final int PERIOD=640;
    private static final Archetype[] JACKETS={STREET_SWEEPER,BAKER_COOK,CLOTHIER_TAILOR,ALCHEMIST_HERBALIST,
        CARPENTER_MASON,TOWNSFOLK,FISHMONGER_SAILOR,SCHOLAR_SCRIBE};
    public static final List<YardHand> ALL=plan();
    private static List<YardHand> plan(){
        var a=new ArrayList<YardHand>();
        for(int i=0;i<Frontage.LOTS.size();i++){
            var lot=Frontage.LOTS.get(i);
            var f=ShopWindow.ALL.get(i);
            var trade=lot.shop().office;
            var coat=JACKETS[(i*3+i/2*2+f.shop()/4)&7];
            if(coat==trade)coat=NOBLE_PATRON;
            a.add(new YardHand(a.size()+1,f,true,lot.station(5,1,-14,trade,3,180)));
            // The lane loads separately from the shop. Start within
            // sight of the other apprentice, clear of the gate.
            int d=((i&1)==0?1:-1)*f.side();
            a.add(new YardHand(a.size()+1,f,false,lot.station(8*d,1,-19,coat,15,-90*d)));
        }
        return List.copyOf(a);
    }
    private static final Map<Integer,YardHand> POSTS=addresses();
    private static int address(int x,int z){return (x+1024)*2048+z+1024;}
    private static Map<Integer,YardHand> addresses(){
        var m=new HashMap<Integer,YardHand>();
        for(var a:ALL){
            if(m.put(address(a.post.lx(),a.post.lz()),a)!=null)throw new IllegalStateException("Two yard jobs on "+a.post);
        }
        return Map.copyOf(m);
    }
    public static YardHand get(int n){return n<1 || n>ALL.size()?null:ALL.get(n-1);}
    static YardHand read(int id,Archetype a){
        var f=get(id);
        return f!=null && a==f.post.archetype()?f:null;
    }
    static YardHand at(int x,int y,int z,Archetype a){
        if(y!=2 || (min(abs(x),abs(z))!=40 && min(abs(x),abs(z))!=45))return null;
        var f=POSTS.get(address(x,z));
        return f!=null && f.post.archetype()==a?f:null;
    }
    public int lot(){return (id-1)/2;}
    public int block(){return lot()/4;}
    public int shop(){return yard.shop();}
    public int ward(){return shop()/4;}
    public BarrowFolk cart(){return BarrowFolk.get(block()*3+1);}
    public YardHand master(){return ALL.get(lot()*2);}
    public YardHand runner(){return ALL.get(lot()*2+1);}
    public YardHand partner(){return ALL.get(((id-1)^2));}
    public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName();
    }
    String first(){return name().split(" ",2)[0];}
    String title(){return (maker?"Master ":"Apprentice ")+YardTales.trade(shop());}
    public boolean low(){return (lot()&1)==0;}
    int sign(){return (low()?1:-1)*yard.side();}
    private int phase(){return 173*(lot()/2)+89*block()+ward()*117;}
    @Override public Trade gesture(){return maker?Trade.PATCH:Trade.BEARER;}
    public double tick(double t){double u=t+phase();return u-PERIOD*floor(u/PERIOD);}
    @Override public double local(double t){return tick(t)/PERIOD;}
    public double atBench(double t){
        double q=tick(t);
        return 1-span(q,28,52,562,588);
    }
    public double pass(double t){
        if(maker)return atBench(t);
        return span(tick(t),312,332,355,372)+atBench(t);
    }
    public double call(double t){
        double q=tick(t);
        if(maker)return span(q,578,584,624,635);
        return low()?span(q,242,251,293,302):span(q,354,363,406,415);
    }
    private static double go(double q,double a,double b,double c,double d){
        return leg((q-a)/(b-a))-leg((q-c)/(d-c));
    }
    private static double leg(double x){
        if(x<=0 || x>=1)return clamp(x,0.,1.);
        if(x<.1)return x*x/.18;
        if(x>.9)return 1-(1-x)*(1-x)/.18;
        return (x-.05)/.9;
    }
    private double u(double x,double z){return x*(yard.x(1,0)-yard.x(0,0))+z*(yard.z(1,0)-yard.z(0,0));}
    private double v(double x,double z){return x*(yard.x(0,1)-yard.x(0,0))+z*(yard.z(0,1)-yard.z(0,0));}
    private Step here(double u,double v,float yaw,double work){
        if(!maker){u-=8*sign();v+=5;}
        return new Step(u*(yard.x(1,0)-yard.x(0,0))+v*(yard.x(0,1)-yard.x(0,0)),
            u*(yard.z(1,0)-yard.z(0,0))+v*(yard.z(0,1)-yard.z(0,0)),yaw,work);
    }
    @Override public Step step(double t){
        double q=tick(t),meet=atBench(t);
        if(maker){
            double move=.353*sin(q*PI/61)*(1-meet);
            return here(move,-.165+.165*meet,yard.yaw()+(float)(180-90*meet+13*move),1);
        }
        double lane=go(q,94,144,505,550);
        double x=3.57*(1-go(q,53,88,554,590))+sign()*9.249*go(q,149,234,416,501);
        float yaw=yard.yaw()+(q<53 || q>=588?-90:q<92?90:q<146?180:q<416?-90*sign():q<502?90*sign():q<553?0:-90);
        return here(x,-4.67*lane,yaw,1);
    }
    /** Stay on the actual path around the fence, even after the lane
     * loaded before the shop, or someone stopped to talk at a corner. */
    Step catchUp(Step next,double x,double z){
        if(maker)return next;
        double a=8*sign()+u(x,z),b=v(x,z)-5,ta=8*sign()+u(next.dx(),next.dz()),tb=v(next.dx(),next.dz())-5;
        if(b>-.44 && tb>-.44 || b< -4.23 && tb< -4.23)return next;
        if(abs(a)>.117 && (b>-.51 || b< -4.16))return here(0,b>-.51?0:-4.67,next.yaw(),0);
        if(abs(b-tb)>.138 || abs(ta)<.09)return here(0,tb,next.yaw(),0);
        return next;
    }
}
