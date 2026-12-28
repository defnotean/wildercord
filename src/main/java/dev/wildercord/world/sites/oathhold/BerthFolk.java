package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Home, workshop, tally table and retail stations in the fishing quarter. */
final class BerthFolk {
    private BerthFolk(){}
    static final List<PlannedSpawn> ALL=jobs();
    static final List<PlannedSpawn> SHORE=ALL.stream().filter(f->!buyer(f)).toList();
    static final List<PlannedSpawn> BIDDERS=ALL.stream().filter(BerthFolk::buyer).toList();
    static boolean inHall(PlannedSpawn p){return p.lx()>=645 && p.lx()<=779 && p.lz()<-222;}
    private static boolean buyer(PlannedSpawn p){return inHall(p) && Math.abs(p.lz()+254)<=4;}

    private static void add(List<PlannedSpawn> a,int x,int y,int z,Archetype job,float yaw){
        boolean hall=x>=645 && x<=779 && z<0;
        a.add(new PlannedSpawn(x,1+y,z,job,hall?18:2,yaw));
    }

    private static List<PlannedSpawn> jobs(){
        var a=new ArrayList<PlannedSpawn>();
        for(var h:Berth.LOTS){
            int f=h.turn();
            add(a,h.X(-h.side()*5),0,h.z(),h.job(),-90*h.side()*f);
            add(a,h.X(-1),0,h.Z(5),TOWNSFOLK,f>0?155:-25);
            for(int j=1;j<=h.rise();j++)
                add(a,h.x(),j*8,h.z(),j==2?CLOTHIER_TAILOR:TOWNSFOLK,f>0?10:180);
            if(h.rise()==1)add(a,h.x(),8,h.Z(10),FISHMONGER_SAILOR,f>0?0:180);
        }
        for(int s:new int[]{1,-1}){
            for(int v:new int[]{-55,-29,-14,14,29,55}){
                int x=712+v;
                add(a,x,0,-254-13*s,switch(v){
                    case -55,55,-14 -> FISHMONGER_SAILOR;
                    case 14 -> BAKER_COOK;
                    case 29 -> CARPENTER_MASON;
                    default -> JEWELER_BANKER;
                },s>0?0:180);
                add(a,x,0,-254-6*s,v%2==0?TOWNSFOLK:STREET_SWEEPER,s>0?180:0);
                add(a,x,11,-254-16*s,v>0?SCHOLAR_SCRIBE:CITY_WATCHMAN,s>0?0:180);
                // The two bidders walk in from opposite ends of the
                // street. Keep the middle three lanes free to pass.
                add(a,x-3,0,-254-4*s,switch(v){
                    case -55 -> BAKER_COOK;
                    case -29 -> CLOTHIER_TAILOR;
                    case -14 -> ALCHEMIST_HERBALIST;
                    case 14 -> TOWNSFOLK;
                    case 29 -> FISHMONGER_SAILOR;
                    default -> SCHOLAR_SCRIBE;
                },-90);
                add(a,x+3,0,-254-2*s,switch(v){
                    case -55 -> NOBLE_PATRON;
                    case -29 -> CARPENTER_MASON;
                    case -14 -> FISHMONGER_SAILOR;
                    case 14 -> JEWELER_BANKER;
                    case 29 -> STREET_SWEEPER;
                    default -> TOWNSFOLK;
                },90);
            }
            for(int x:new int[]{670,712,754}){
                add(a,x+3,0,-254-19*s,x==712?JEWELER_BANKER:CITY_WATCHMAN,90);
            }
            add(a,862+s*7,0,-248,FISHMONGER_SAILOR,90*s);
            add(a,540+s*2,0,245,CARPENTER_MASON,90*s);
        }
        return List.copyOf(a);
    }
}
