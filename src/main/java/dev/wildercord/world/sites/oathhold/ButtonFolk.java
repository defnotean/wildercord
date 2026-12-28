package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Work the two ends of a table, then meet a partner in the middle.
 * The ribbon dancers weave in and out in pairs on an eight count. */
public record ButtonFolk(int id,PlannedSpawn post,Job job,int reach,int dancer) implements Procession {
    public enum Job {
        SCALE(SCHOLAR_SCRIBE,Trade.LEDGER,"fruit clerk",0xb32838),
        CUP(BAKER_COOK,Trade.HOST,"cup bearer",0xff9a31),
        HARVEST(TOWNSFOLK,Trade.BEARER,"picker",0xdd3531),
        SEED(ALCHEMIST_HERBALIST,Trade.NECTAR,"grafter",0x8cb940),
        RIM(CARPENTER_MASON,Trade.CUTTER,"cooper",0xa4531e),
        FLOUR(BAKER_COOK,Trade.FOLDER,"pastry cook",0xd78242),
        BLOOM(ALCHEMIST_HERBALIST,Trade.PATCH,"flower seller",0xec4474),
        BELL(JEWELER_BANKER,Trade.TAPER,"auctioneer",0x159291),
        COAT(CLOTHIER_TAILOR,Trade.LACER,"stitcher",0xcf263c),
        SASH(CLOTHIER_TAILOR,Trade.SPOOL,"ribbon maker",0x943ba4),
        HAT(CARPENTER_MASON,Trade.FOLDER,"roof tiler",0x276df8),
        FEATHER(CLOTHIER_TAILOR,Trade.HOST,"hatter",0x1466c6),
        KETTLE(BAKER_COOK,Trade.NECTAR,"tea seller",0x20786e),
        CUSTOMER(NOBLE_PATRON,Trade.HOST,"neighbour",0xad5063),
        FIDDLE(FISHMONGER_SAILOR,Trade.SPOOL,"fiddler",0xe9bf3e),
        DRUM(TOWNSFOLK,Trade.CUTTER,"drummer",0x299198),
        DANCE(TOWNSFOLK,Trade.CHOIR,"ribbon dancer",0xf1446b);
        final Archetype role;
        final Trade hand;
        public final String title;
        public final int thread;
        Job(Archetype role,Trade hand,String title,int thread){
            this.role=role;this.hand=hand;this.title=title;this.thread=thread;
        }
    }
    public static final int PRESS=1,COAT=19,HAT=21,HOST=35;
    public static final int TREE_X=86,TREE_Z=134;
    private static final int[] DYED={0xfbca1d,0xe33042,0xf457a2,0x9341f1,0x61cef4,0x169a98,0x91c22c,0xe97424};
    public static final List<ButtonFolk> ALL=company();
    private static List<ButtonFolk> company(){
        var a=new ArrayList<ButtonFolk>();
        pair(a,-180,11,4,0,Job.SCALE,Job.CUP);
        pair(a,-179,5,5,180,Job.HARVEST,Job.SEED);
        pair(a,-191,8,3,0,Job.RIM,Job.HARVEST);
        pair(a,-166,5,4,180,Job.BLOOM,Job.SEED);
        pair(a,-153,11,4,0,Job.CUP,Job.FLOUR);
        pair(a,-152,5,4,180,Job.SEED,Job.HARVEST);
        pair(a,-139,5,5,180,Job.BELL,Job.CUSTOMER);
        pair(a,-134,11,4,0,Job.RIM,Job.FLOUR);
        pair(a,-163,8,11,0,Job.HARVEST,Job.HARVEST);
        pair(a,-31,144,4,180,Job.COAT,Job.SASH);
        pair(a,31,144,4,180,Job.HAT,Job.FEATHER);
        pair(a,-36,153,5,0,Job.KETTLE,Job.CUSTOMER);
        pair(a,36,153,5,0,Job.CUSTOMER,Job.KETTLE);
        pair(a,-52,153,6,0,Job.SASH,Job.COAT);
        pair(a,-84,153,8,0,Job.FEATHER,Job.SASH);
        pair(a,-113,153,5,0,Job.COAT,Job.BELL);
        pair(a,67,153,7,0,Job.KETTLE,Job.FLOUR);
        pair(a,86,145,4,180,Job.FIDDLE,Job.DRUM);
        pair(a,88,153,6,0,Job.SASH,Job.FEATHER);
        pair(a,-18,151,8,180,Job.SASH,Job.BLOOM);
        pair(a,18,151,8,180,Job.RIM,Job.HAT);
        pair(a,-68,148,9,180,Job.SASH,Job.HARVEST);
        pair(a,52,151,8,180,Job.CUP,Job.FLOUR);
        pair(a,77,146,3,180,Job.BLOOM,Job.CUSTOMER);
        for(int k=0;k<8;k++){
            double theta=k*PI/4;
            int x=TREE_X+(int)round(4*sin(theta)),z=TREE_Z+(int)round(4*cos(theta));
            var job=k%3==2?CLOTHIER_TAILOR:k%3==1?SCHOLAR_SCRIBE:TOWNSFOLK;
            a.add(new ButtonFolk(a.size()+1,new PlannedSpawn(x,1,z,job,12,180-k*45),Job.DANCE,4,k));
        }
        return List.copyOf(a);
    }
    private static void pair(ArrayList<ButtonFolk> cast,int x,int z,int length,float yaw,Job a,Job b){
        for(int s:new int[]{-1,1}){
            var job=s<0?a:b;
            var post=new PlannedSpawn(x+s,1,z,job.role,length+3,yaw);
            cast.add(new ButtonFolk(cast.size()+1,post,job,s*length,-1));
        }
    }
    public static ButtonFolk get(int i){return i<1 || i>ALL.size()?null:ALL.get(i-1);}
    static ButtonFolk read(int i,Archetype job){
        var a=get(i);
        return a!=null && a.post.archetype()==job?a:null;
    }
    static ButtonFolk at(int x,int y,int z,Archetype job){
        if(y!=1 || x< -196 || x>98 || z<5 || z>153)return null;
        for(var f:ALL)if(f.post.lx()==x && f.post.lz()==z && f.post.archetype()==job)return f;
        return null;
    }

    @Override public String name(){return PressStories.get(id).name();}
    public ButtonFolk partner(){return get(1+((id-1)^1));}
    public int colour(){return dancer<0?job.thread:DYED[dancer];}
    @Override public Trade gesture(){return job.hand;}
    public boolean west(){return post.lz()<30;}
    public boolean musician(){return job==Job.FIDDLE || job==Job.DRUM;}
    // Leave the fish basket in the market when Edda takes up the bow.
    // Keep her work address and her saved trade.
    public Archetype coat(){return job==Job.FIDDLE?NOBLE_PATRON:post.archetype();}
    public boolean tree(){return post.lx()>72;}
    public boolean speaking(double t){
        if(dancer>=0)return false;
        double k=local(t);
        return id%2==1?k<.097:k>=.097 && k<.194;
    }
    @Override public double local(double t){
        double period=dancer>=0?432:abs(reach)>8?488:abs(reach)>5?367:289;
        double u=(t+(dancer>=0?0:41*((id-1)/2)))/period;
        return u-floor(u);
    }
    private static double ease(double f){
        double a=clamp(f,0,1);
        return a*a*(3-2*a);
    }
    private double cx(){return TREE_X-post.lx();}
    private double cz(){return TREE_Z-post.lz();}
    private Step around(double r,double a,float yaw,double job){
        return new Step(cx()+r*sin(a),cz()+r*cos(a),yaw,job);
    }
    /** Alternating inside and outside hands. The ring changes
     * direction at every other post, so each turn brings a new face. */
    public int way(){return dancer%2==0?1:-1;}
    public double bearing(double t){return dancer*PI/4+way()*2*PI*local(t);}
    public double pass(double t){return sin(8*PI*local(t));}
    public double radius(double t){return 4.317-.731*pass(t)*way();}
    public double turn(double t){
        // Each partner has one solo double step between passes.
        double u=(t+54*(dancer/2)+21600)%216;
        return way()*(ease((u-42)/24)*360);
    }
    @Override public Step step(double t){
        double u=local(t);
        if(dancer>=0){
            double a=bearing(t);
            double push=way()*pass(t);
            double meet=push*push;
            double yaw=-90*way()-toDegrees(a)-46*meet*pass(t)+turn(t);
            return around(radius(t),a,(float)IEEEremainder(yaw,360),.184+.804*meet);
        }
        double away=ease((u-.217)/.264)-ease((u-.642)/.284);
        float face=away<.021?(reach<0?-90:90):post.yaw();
        if(musician()){
            double answer=ease((u-.068)/.052)-ease((u-.131)/.064);
            face=(float)(180-signum(reach)*(11+37*answer)*(1-away));
        }
        double work=1-ease((u-.184)/.053)+ease((u-.865)/.098)
            +ease((u-.424)/.056)-ease((u-.635)/.067);
        return new Step(away*reach,0,face,work);
    }

    // Rejoin a circle on its circumference after talking to a visitor.
    // A straight chord could run through the mast.
    Step catchUp(Step target,double dx,double dz){
        if(dancer<0)return target;
        double x=dx-cx(),z=dz-cz(),r=hypot(x,z);
        double a=atan2(x,z),want=atan2(target.dx()-cx(),target.dz()-cz());
        double diff=IEEEremainder(want-a,2*PI);
        if(abs(diff)<.162)return target;
        return around(clamp(r,3.86,4.58),a+copySign(.153,diff),target.yaw(),0);
    }
}
