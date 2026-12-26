package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Paired houses face the moat. Keep the towpath and rear road straight
 * even where the shoreline and the front steps weave in and out. */
record WillowBank(GateRoad side,int along,int pattern) {
    static final int BACK=268;
    static final List<WillowBank> LOTS=lots();
    static final List<PlannedSpawn> ALL=posts();

    int x(int u,int v){return side.x(along-u,BACK-v);}
    int z(int u,int v){return side.z(along-u,BACK-v);}
    boolean corner(){return along==264;}
    int hand(){return (pattern&1)==0?1:-1;}
    boolean boat(){return !corner() && Math.abs(along)%96==72;}
    boolean loft(int s){return s==hand() || pattern>=4;}
    int center(int s){return s==hand()?-4:-2;}
    int paint(int s){return (pattern+(s<0?2:0))%6;}

    private PlannedSpawn home(int u,int y,int v,Archetype role,int tether,int angle){
        return new PlannedSpawn(x(u,v),y+1,z(u,v),role,tether,side.yaw()+180+angle);
    }

    private static List<WillowBank> lots(){
        var a=new ArrayList<WillowBank>();
        for(var side:GateRoad.values()){
            for(int s:new int[]{-1,1})for(int j=1;j<=4;j++){
                int pattern=(j-1+side.ordinal()*3+(s>0?2:5))%6;
                a.add(new WillowBank(side,s*(24+j*48),pattern));
            }
            a.add(new WillowBank(side,264,side.ordinal()));
        }
        return List.copyOf(a);
    }

    Archetype trade(){
        return switch(side){
            case SOUTH -> BAKER_COOK;
            case WEST -> CARPENTER_MASON;
            case NORTH -> SCHOLAR_SCRIBE;
            case EAST -> CLOTHIER_TAILOR;
        };
    }

    PlannedSpawn angler(){return home(2,0,23,FISHMONGER_SAILOR,1,0);}

    private static List<PlannedSpawn> posts(){
        var a=new ArrayList<PlannedSpawn>();
        for(var q:LOTS){
            if(q.corner()){
                a.add(q.home(-6,0,1,q.trade(),3,0));
                a.add(q.home(-5,6,0,TOWNSFOLK,3,90));
                a.add(q.home(5,0,7,CARPENTER_MASON,2,-90));
                a.add(q.home(-12,0,13,STREET_SWEEPER,4,-90));
            }else{
                int h=q.hand();
                for(int s:new int[]{-1,1})a.add(q.home(11*s+1,0,q.center(s)-1,
                    s==h?q.trade():TOWNSFOLK,3,0));
                a.add(q.home(-h*11,0,15,q.boat()?FISHMONGER_SAILOR:ALCHEMIST_HERBALIST,2,180));
                a.add(q.angler());
            }
        }
        return List.copyOf(a);
    }
}
