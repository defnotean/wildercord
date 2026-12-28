package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;
import static java.lang.Math.*;

/** One family has the two pitches outside Sovereign Sun. The pair
 * at the front and back of the costume share the same turning centre.
 * Neither the lion nor the moving shuttle is an additional citizen. */
public record SunTroupe(int id,Role role,PlannedSpawn post,String name) implements Procession {
    public enum Role {
        HEEL("Shuttle player",TOWNSFOLK,"Tavi Fen",40,-3),
        TOE("Shuttle player",FISHMONGER_SAILOR,"Suri Fen",40,3),
        UMP("Caller",SCHOLAR_SCRIBE,"Vilas Short",36,0),
        QUILL("Quill dresser",CLOTHIER_TAILOR,"Cora Bluet",42,-6),
        TALLY("Bookkeeper",JEWELER_BANKER,"Bea Parcel",42,6),
        PEEL("Orange seller",BAKER_COOK,"Honour Knott",36,4),

        EYES("Lion head",CARPENTER_MASON,"Ivy Fen",-40,1),
        TRAIN("Lion tail",TOWNSFOLK,"Ash Pepper",-40,-1),
        DRUM("Barrel drummer",BLACKSMITH,"Orren Fen",-43,0),
        GONG("Cymbal player",JEWELER_BANKER,"Clara Quill",-36,-3),
        MEND("Mask painter",CLOTHIER_TAILOR,"Viola Pepper",-42,-6),
        BOWL("Noodle cook",BAKER_COOK,"Fleur Roe",-42,6);
        public final String office;
        final Archetype job;
        final String who;
        final int x,z;
        Role(String office,Archetype a,String name,int x,int z){
            this.office=office;job=a;who=name;this.x=x;this.z=z;
        }
    }
    public static final List<SunTroupe> ALL=make();
    private static List<SunTroupe> make(){
        var cast=new ArrayList<SunTroupe>();
        for(var r:Role.values()){
            int n=r.ordinal();
            float yaw=switch(r){case HEEL,TALLY,BOWL,EYES,TRAIN->0;case TOE,QUILL,MEND->180;default->-90;};
            cast.add(new SunTroupe(n+1,r,new PlannedSpawn(r.x,2,268+r.z,r.job,9,yaw),r.who));
        }
        return List.copyOf(cast);
    }
    public static SunTroupe get(int i){return i>0 && i<=ALL.size()?ALL.get(i-1):null;}
    static SunTroupe read(int i,Archetype a){
        var f=get(i);
        return f!=null && f.role.job==a?f:null;
    }
    static SunTroupe at(int x,int y,int z,Archetype a){
        if(y!=2 || z<262 || z>274 || abs(x)<36 || abs(x)>44)return null;
        for(var f:ALL)if(f.role.x==x && f.role.z+268==z && f.role.job==a)return f;
        return null;
    }
    public boolean west(){return role.x<0;}
    public int side(){return id-1;}
    public boolean kicker(){return id<=2;}
    public boolean inside(){return role==Role.EYES || role==Role.TRAIN;}
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    public static final int LOOP=384;
    public static double beat(double t){return t-floor(t/LOOP)*LOOP;}
    @Override public double local(double t){return beat(t)/LOOP;}
    public static double jump(double t){
        double n=beat(t);
        return arc(n,74,93)*.457+arc(n,95,117)*.611+arc(n,205,235)*1.037+arc(n,333,353)*.429;
    }
    private static double arc(double t,double a,double b){
        double u=clamp((t-a)/(b-a),0.,1.);
        return 4*u*(1-u);
    }
    public static double sit(double t){
        double b=beat(t);
        return span(b,36,57,71,77)+span(b,160,185,200,209)+span(b,236,241,267,305)+
            span(b,315,325,330,336);
    }
    public static double stride(double t){
        double b=beat(t);
        return .56*sin(b*PI/24)+.16*sin(b*PI/8);
    }
    public static double roar(double t){
        double b=beat(t);
        return span(b,111,123,142,163)+span(b,197,214,226,242)+span(b,264,285,312,331);
    }
    public static double bearing(double t){
        double b=beat(t);
        return .544*sin(b*PI/96)+.192*sin(b*PI/48)+PI*2*span(b,69,181,199,325);
    }
    public static double centreX(double t){return -40+.826*sin(beat(t)*PI/96);}
    public static double centreZ(double t){return 268-1.894*cos(beat(t)*PI/96);}
    public double call(double t){
        int at=role.ordinal()%6*60+9;
        double u=beat(t+(west()?41:0));
        return span(u,at,at+5,at+44,at+51);
    }
    public double show(double t){
        if(kicker())return FeatherPass.kick(side(),t);
        if(inside())return roar(t);
        if(role==Role.UMP)return span(FeatherPass.phase(t),12,19,44,51);
        double b=beat(t+id*59);
        return span(b,76,94,168,191)+span(b,289,310,355,377);
    }
    @Override public LoftFolk.Step step(double t){
        double u=local(t)*2*PI;
        double x=role.x,z=role.z+268,yaw=0,w=1;
        switch(role){
            case HEEL,TOE -> {
                x=40+FeatherPass.lateral(side(),t);
                z=268+FeatherPass.reach(side(),t);
                yaw=kickerYaw(t);
            }
            case EYES,TRAIN -> {
                double a=bearing(t),i=role==Role.EYES?.852:-.852;
                x=centreX(t)-i*sin(a);
                z=centreZ(t)+i*cos(a);
                yaw=toDegrees(a);
            }
            case UMP -> {
                x=35.836+.278*sin(2*u);
                z+=2.812*sin(u);
                yaw=-90+32*cos(t*PI/FeatherPass.TURN);
            }
            case GONG -> {
                x=-36.408+.396*sin(3*u);
                z=267.728+3.921*cos(u+.9);
                yaw=90+24*sin(u);
            }
            case PEEL -> {
                x=36.199+2.173*(1+sin(u));
                z=273.021+.272*sin(2*u);
                yaw=180+44*cos(u);
            }
            case DRUM -> {x=-42.688;z=268+.876*cos(u);yaw=90+32*sin(u);}
            case MEND,TALLY,QUILL,BOWL -> {
                boolean north=role.z<0;
                double q=sin(2*u+id*.631);
                x=signum(x)*(42.785+(role==Role.TALLY?1.002:1.824)*q);
                z+=(north?1:-1)*(.276+.185*sin(4*u));
                yaw=(north?180:0)+39*q+(north?-1:1)*139*call(t);
            }
        }
        return new LoftFolk.Step(x-post.lx(),z-post.lz(),(float)yaw,w);
    }
    private double kickerYaw(double t){
        // Face the other shoe at contact. Watch the return board
        // over the shoulder as the shuttle changes direction.
        double h=span(FeatherPass.phase(t),34,44,54,68);
        return (side()==0?0:180)-FeatherPass.sign(side())*41*h;
    }
}
