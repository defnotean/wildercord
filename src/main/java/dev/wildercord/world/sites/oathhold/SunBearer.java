package dev.wildercord.world.sites.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** One side carries the question, the other the answer. The causeways
 * leave a clear lane between the two. At the top of the north stair
 * the partners face one another and meet under the rising sun instead.
 * Their shared clock survives a conversation or a chunk being put away. */
public record SunBearer(int id,SchoolDish dish,PlannedSpawn post,boolean across,
                        int reach,boolean gallery) implements Procession {
    public static final List<SunBearer> ALL=roll();
    private static List<SunBearer> roll(){
        var q=new ArrayList<SunBearer>();
        pair(q,SchoolDish.EMBER,false,204,10);
        pair(q,SchoolDish.DAWN,true,-207,9);
        pair(q,SchoolDish.IRON,true,-864,12);
        pair(q,SchoolDish.THUNDER,true,-816,12);
        pair(q,SchoolDish.CRIMSON,true,-432,12);
        pair(q,SchoolDish.STARLIT,false,-864,12);
        pair(q,SchoolDish.HOURGLASS,false,-816,12);
        pair(q,SchoolDish.ECHO,false,-480,12);
        pair(q,SchoolDish.VENOM,false,-336,12);
        pair(q,SchoolDish.VERDANT,true,-336,12);
        pair(q,SchoolDish.DUNE,false,288,10);
        pair(q,SchoolDish.GALE,false,432,12);
        pair(q,SchoolDish.TIDE,true,288,10);
        pair(q,SchoolDish.RIME,true,432,12);
        pair(q,SchoolDish.HOLLOW,false,816,12);
        pair(q,SchoolDish.STONE,false,864,12);
        return List.copyOf(q);
    }
    private static void pair(List<SunBearer> q,SchoolDish dish,boolean across,int centre,int reach){
        boolean gallery=dish==SchoolDish.DAWN;
        for(int s=-1;s<=1;s+=2){
            var job=switch((dish.school+(s>0?3:0))%5){
                case 0 -> CLOTHIER_TAILOR;
                case 1 -> NOBLE_PATRON;
                case 2 -> SCHOLAR_SCRIBE;
                case 3 -> TOWNSFOLK;
                default -> BAKER_COOK;
            };
            int x=gallery?11*s:across?centre:5*s;
            int z=gallery?centre:across?5*s:centre;
            var p=new PlannedSpawn(x,gallery?17:1,z,job,reach+3,gallery?90*s:across?-90:0);
            q.add(new SunBearer(q.size()+1,dish,p,across,reach,gallery));
        }
    }
    public boolean lantern(){return id%2==1;}
    public SunBearer partner(){return get(lantern()?id+1:id-1);}
    public static SunBearer get(int n){return n>0 && n<=ALL.size()?ALL.get(n-1):null;}
    static SunBearer at(int x,int y,int z,Archetype job){
        if(y==1?abs(x)!=5 && abs(z)!=5:y!=17 || z!=-207)return null;
        for(var f:ALL){
            var p=f.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==job)return f;
        }
        return null;
    }
    static SunBearer read(int n,Archetype job){
        var f=get(n);
        return f!=null && f.post.archetype()==job?f:null;
    }
    @Override public String name(){
        return OathholdCitizenRules.identityFor(post.lx(),post.ly(),post.lz(),post.archetype()).givenName();
    }
    @Override public Trade gesture(){return Trade.BEARER;}
    // Ease the first and last 14 ticks. Cover 18 or 24 blocks without
    // outrunning a citizen's step or moving them by teleportation.
    public int walk(){return reach*15+14+8*(dish.school%3);}
    public int period(){return (walk()+142)*2;}
    public int offset(){return (dish.school*137+walk()/2)%period();}
    @Override public double local(double time){
        double n=(time+offset())/period();
        return n-floor(n);
    }
    public double stop(double time){
        return (time+offset())-floor((time+offset())*2/period())*(period()/2)-walk();
    }
    public boolean first(double time){
        return (local(time)<.5)==lantern();
    }
    private static double ramp(double t,double a,double b){
        double u=clamp((t-a)/(b-a),0.,1.);
        return u*u*(3-2*u);
    }
    static double span(double t,double a,double b,double c,double d){
        return ramp(t,a,b)-ramp(t,c,d);
    }
    public double call(double time){
        double v=stop(time)-(first(time)?0:45);
        return span(v,16,21,54,60);
    }
    public double toss(double time){
        return span(stop(time),85,98,114,130);
    }
    public double dip(double time){
        return span(stop(time),first(time)?33:68,first(time)?48:83,first(time)?54:92,first(time)?68:99);
    }
    private double road(double t){
        int n=walk();
        if(t<=0)return 0;
        if(t>=n)return 1;
        if(t<14)return t*t/(28*(n-14));
        if(t>=n-14)return 1-(n-t)*(n-t)/(28*(n-14));
        return (t-7)/(n-14);
    }
    @Override public Step step(double time){
        double t=stop(time);
        int s=lantern()?-1:1;
        double v=local(time)<.5?1:-1;
        double d=reach*(2*road(t+walk())-1)*v;
        double near=span(t,-3,23,117,142);
        double lean=-s*1.685*near;
        double work=span(t,3,15,125,141);
        if(gallery){
            // Inside: bow to the person at the opposite wing. Outside:
            // salute the road and greet visitors on the stairs.
            double yaw;
            if(v>0)yaw=s*(90+180*ramp(t,116,142));
            else yaw=s*(270-90*ramp(t,-4,17)-90*ramp(t,116,142));
            return new Step(-s*d,0,(float)yaw,work);
        }
        double yaw=(v>0?0:180)*s;
        double turn=90*s;
        yaw+=(turn-yaw)*ramp(t,-6,12)+v*s*90*ramp(t,118,142);
        return new Step(across?d:lean,across?lean:d,(float)(across?-90-yaw:yaw),work);
    }
}
