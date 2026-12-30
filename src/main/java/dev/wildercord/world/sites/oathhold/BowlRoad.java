package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** Hot bowls travel to the Hall. The person on the next stretch comes
 * back to meet them. The bridge and the two stair flights have level
 * landings where two people can safely stop and face each other. */
public record BowlRoad(int number,String name,Mark from,Mark to,PlannedSpawn post){
    public record Mark(int x,int z,int deck){}
    public static final int HALF=208,REST=54,MEET=16,END=40;
    public static final List<BowlRoad> ROW;
    static {
        var m=List.of(
            new Mark(83,93,0),new Mark(65,93,0),new Mark(48,93,0),new Mark(32,93,0),
            new Mark(32,74,0),new Mark(32,54,0),new Mark(16,54,0),new Mark(0,54,4),
            new Mark(-14,54,0),new Mark(-26,54,0),new Mark(-26,37,0),new Mark(-26,19,0),
            new Mark(-26,3,0),new Mark(-26,-11,0),new Mark(-43,-11,0),new Mark(-61,-11,0),
            new Mark(-79,-11,0),new Mark(-97,-11,0),new Mark(-113,-11,0),new Mark(-130,-11,0),
            new Mark(-130,-28,0),new Mark(-130,-40,8),new Mark(-130,-55,16),new Mark(-130,-73,16),
            new Mark(-146,-73,16),new Mark(-162,-73,16)
        );
        String[] names={
            "Rue Button","Nim Fenn","Beryl Flint","Finch Flax","Moss Vale",
            "Heba Snow","Chestnut May","Last Light","Opal Key","Rin Little",
            "Nai Halfday","Kes August","Farth Reeve","Rose Ingram","Bay Reed",
            "Tove Ash","West Wind","Vesta Hale","Lute Aster","Beck Tanner",
            "Pear Finch","Sorrel Mint","Fox Argent","Mina Dogwood","Lady Gorse"
        };
        Archetype[] office={
            CLOTHIER_TAILOR,FISHMONGER_SAILOR,BLACKSMITH,SCHOLAR_SCRIBE,ALCHEMIST_HERBALIST,
            BAKER_COOK,STREET_SWEEPER,PRIEST_CLERIC,JEWELER_BANKER,CARPENTER_MASON,
            BAKER_COOK,TOWNSFOLK,GUILD_RECEPTIONIST,CLOTHIER_TAILOR,FISHMONGER_SAILOR,
            BLACKSMITH,ALCHEMIST_HERBALIST,BAKER_COOK,SCHOLAR_SCRIBE,CARPENTER_MASON,
            STREET_SWEEPER,ALCHEMIST_HERBALIST,NOBLE_PATRON,TOWNSFOLK,NOBLE_PATRON
        };
        var out=new ArrayList<BowlRoad>();
        for(int j=0;j<names.length;j++){
            var a=m.get(j);
            var b=m.get(j+1);
            int i=Integer.signum(b.x-a.x),k=Integer.signum(b.z-a.z);
            int length=abs(a.x-b.x)+abs(a.z-b.z);
            var p=new PlannedSpawn(a.x+i,a.deck+1,a.z+k,office[j],length+6,(float)toDegrees(atan2(-i,k)));
            out.add(new BowlRoad(j+1,names[j],a,b,p));
        }
        ROW=List.copyOf(out);
    }
    public static BowlRoad link(int n){return n<1 || n>ROW.size()?null:ROW.get(n-1);}
    public static BowlRoad at(int x,int y,int z,Archetype job){
        if(x< -147 || x>82 || z< -73 || z>93)return null;
        for(var r:ROW){
            var p=r.post;
            if(p.lx()==x && p.ly()==y && p.lz()==z && p.archetype()==job)return r;
        }
        return null;
    }
    static BowlRoad read(int n,Archetype job){
        var r=link(n);
        return r!=null && r.post.archetype()==job?r:null;
    }
    public int dx(){return Integer.signum(to.x-from.x);}
    public int dz(){return Integer.signum(to.z-from.z);}
    public int length(){return abs(to.x-from.x)+abs(to.z-from.z);}
    public String district(){
        if(number<=3)return "Owl steps";
        if(number<=5)return "Canal east";
        if(number<=8)return "Covered bridge";
        if(number<=13)return "Canal west";
        if(number<=19)return "Grand Parade";
        if(number<=22)return "West stair";
        return "Oathbound terrace";
    }
    public record Beat(double x,double z,double angle,double distance,boolean up,double local,int pot){
        public boolean pause(){return local<REST;}
        public boolean hot(){return up==(local>=29);}
    }
    private static double travel(double f){
        // Linear cruise with short eased starts and stops.
        double r=.106;
        double u=clamp(f,0,1);
        if(u<r)return u*u/(2*r*(1-r));
        if(u>1-r)return 1-(1-u)*(1-u)/(2*r*(1-r));
        return (u-.5*r)/(1-r);
    }
    public Beat beat(double tick){
        long cycle=(long)floor(tick/HALF);
        double local=tick-HALF*cycle;
        boolean up=((cycle+number-1)&1)==0;
        int pot=floorMod(floorDiv(cycle-(number-1),2L),6);
        var neighbor=link(up?number-1:number+1);
        int i=dx(),k=dz(),sign=up?1:-1;
        boolean corner=neighbor!=null && (neighbor.dx()!=i || neighbor.dz()!=k);
        double at=.728;
        double t=travel((local-REST)/(HALF-REST));
        // Lute's street crosses the baker's post two blocks beyond
        // Vesta. Turn towards the open half of the road first. Account
        // for the arc in the stride clock on BOTH legs of the journey.
        boolean bakery=number==19;
        double r=.985,extra=bakery?r*(PI/2-1):0;
        double d=at+(length()-2*at+extra)*(up?t:1-t);
        double along=d,side=0;
        // Straight exchanges look down the road. On a corner each
        // actor looks diagonally across at their actual neighbour.
        double facing=atan2(-sign*i,sign*k);
        double angle=corner?atan2(sign*(neighbor.dx()+i),-sign*(neighbor.dz()+k)):facing+PI;
        if(bakery){
            if(d-at<r*PI/2){
                double bend=(d-at)/r;
                along=at+r*(1-cos(bend));
                side=r*sin(bend);
                facing+=bend-PI/2;
            }else{
                along=d-extra;
                // Clear both shoulders before easing back to the line.
                double join=clamp((along-2.91)/3.21,0,1);
                side=r*(1-join*join*(3-2*join));
                facing+=atan(6*r*join*(1-join)/3.21);
            }
        }
        double j=clamp(local/11.,0,1)-clamp((local-41)/13.,0,1);
        double spin=atan2(sin(angle-facing),cos(angle-facing));
        if(abs(spin)>PI-.001)spin=number%2==0?PI:-PI;
        // On arrival the actor is still facing their old direction.
        double start=atan2(sin(angle-facing-PI),cos(angle-facing-PI));
        double look=local<11?facing+PI+start*j:facing+spin*j;
        return new Beat(from.x+i*along+k*side,from.z+k*along-i*side,toDegrees(look),d,up,local,pot);
    }
}
