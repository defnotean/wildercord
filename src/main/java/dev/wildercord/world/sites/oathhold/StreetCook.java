package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Four permanent pitches per public workshop, facing the lowered
 * street. Keep the original four inner kiosks open to the square.
 * Index by the square and the corner, even if the menu changes. */
public record StreetCook(int id,GuildSquare square,int corner,int kind,
                         SchoolDish dish,PlannedSpawn post) implements Procession {
    private static final List<StreetCook> ALL=roll();
    public static List<StreetCook> people(){return ALL;}
    private static List<StreetCook> roll(){
        var out=new ArrayList<StreetCook>();
        for(var g:GuildSquare.ALL)for(int i=0;i<4;i++){
            int x=i%2==0?-1:1,s=i<2?-1:1;
            int kind=(g.trim()+i)%4;
            var dish=SchoolDish.ALL.get(4*g.quarter()+kind);
            var apron=switch(dish){
                case TIDE,RIME -> FISHMONGER_SAILOR;
                case VENOM,VERDANT -> ALCHEMIST_HERBALIST;
                case ECHO,STONE -> TOWNSFOLK;
                default -> BAKER_COOK;
            };
            int z=kind==1?19:18; // Back of the garden is one block deeper.
            var p=new PlannedSpawn(g.x()+x*14,2,g.z()+s*z,apron,7,s<0?180:0);
            out.add(new StreetCook(out.size()+1,g,i,kind,dish,p));
        }
        return List.copyOf(out);
    }
    public int side(){return corner<2?-1:1;}
    public int counterZ(){return post.lz()+side();}
    public int counterX(){return post.lx();}
    public static StreetCook get(int id){return id>0 && id<=ALL.size()?ALL.get(id-1):null;}
    public static StreetCook at(GuildSquare g,int corner){return ALL.get((g.number()-1)*4+corner);}
    public static StreetCook serving(GuildSquare g,SchoolDish meal){
        if(g.quarter()!=meal.ordinal()/4)throw new IllegalArgumentException("out of quarter");
        return at(g,floorMod(meal.ordinal()-g.trim(),4));
    }
    static StreetCook at(int x,int y,int z,Archetype job){
        if(y!=2 || abs(x-Lane.center(x))!=14)return null;
        var g=GuildSquare.at(Lane.center(x),Lane.center(z));
        if(g==null)return null;
        var f=at(g,(x>g.x()?1:0)+(z>g.z()?2:0));
        return f.post.lz()==z && f.post.archetype()==job?f:null;
    }
    static StreetCook read(int id,Archetype job){
        var f=get(id);
        return f!=null && f.post.archetype()==job?f:null;
    }
    @Override public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName();
    }
    @Override public Trade gesture(){return Trade.HOST;}
    public int period(){return 364+28*((square.number()*3+corner)%5);}
    @Override public double local(double time){
        double u=(time+id*137+corner*63)/(double)period();
        return u-floor(u);
    }
    private static double ramp(double t,double a,double b){
        double u=clamp((t-a)/(b-a),0.,1.);
        return u*u*(3-2*u);
    }
    private static double span(double t,double a,double b,double c,double d){
        return ramp(t,a,b)-ramp(t,c,d);
    }
    public double prepare(double time){return span(local(time),.048,.083,.283,.331);}
    public double finish(double time){return span(local(time),.417,.452,.563,.603);}
    public double offer(double time){return span(local(time),.681,.722,.883,.919);}
    public boolean calls(double time){return offer(time)>.81;}
    @Override public Step step(double time){
        double t=local(time),prepare=prepare(time),finish=finish(time),offer=offer(time);
        // Start at the cutting board, work at the stove, collect the
        // wrapping at the right, and come out to the middle to call.
        double mix=span(t,.288,.427,.574,.677);
        double left=1-ramp(t,.278,.413)+ramp(t,.909,1);
        double dx=side()*(2.114*mix-2.187*left);
        double dz=side()*(.059*prepare+.052*finish+.101*offer);
        double turn=8*sin(t*PI*6)+35*span(t,.75,.844,.868,.989)-24*span(t,.62,.704,.742,.793);
        return new Step(dx,dz,(float)(post.yaw()+turn),max(offer,max(prepare,finish)));
    }
}
