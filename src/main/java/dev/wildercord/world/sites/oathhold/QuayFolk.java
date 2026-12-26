package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Work counters, watch points and callers on the raised quay.
 * y is the floor at each job, matching the deck and gallery heights. */
final class QuayFolk {
    private QuayFolk(){}
    static final List<PlannedSpawn> ALL=jobs();

    private static void post(List<PlannedSpawn> a,int x,int y,int z,Archetype job,float yaw){
        a.add(new PlannedSpawn(x,1+y,z,job,3,yaw));
    }

    private static List<PlannedSpawn> jobs(){
        var a=new ArrayList<PlannedSpawn>();
        for(var h:FishRow.values()){
            post(a,518,1,h.z+h.side*5,h.job,-90);
            post(a,524,1,h.z-2,TOWNSFOLK,85);
            post(a,518,10,h.z,TOWNSFOLK,-90);
            if(h.levels>2)post(a,517,19,h.z+1,h==FishRow.CUSTOMS?GUILD_RECEPTIONIST:SCHOLAR_SCRIBE,80);
            post(a,533,1,h.z-3,h==FishRow.PILOTS?GUILD_MASTER:h.job,-65);
        }

        for(int s:new int[]{-1,1}){
            post(a,525,1,3*s,CITY_WATCHMAN,-90);
            post(a,516,1,8*s,s>0?FISHMONGER_SAILOR:SCHOLAR_SCRIBE,90);
            post(a,508,1,3*s,CARPENTER_MASON,s>0?180:0);
            post(a,524,13,3*s,s<0?SCHOLAR_SCRIBE:CITY_WATCHMAN,90);
            post(a,512,13,6*s,FISHMONGER_SAILOR,-90);
            post(a,518,13,6*s,JEWELER_BANKER,s<0?0:180);
            post(a,515,24,2*s,NOBLE_PATRON,s<0?180:0);
            post(a,523,24,7*s,s<0?GUILD_MASTER:CITY_WATCHMAN,90);
            post(a,511,24,1*s,FISHMONGER_SAILOR,-90);
            for(int z:new int[]{148,180})post(a,545,1,s*z,z==148?CARPENTER_MASON:CLOTHIER_TAILOR,90);
            for(int z:new int[]{30,90,151,181}){
                post(a,541,1,z*s, z==90?CLOTHIER_TAILOR:FISHMONGER_SAILOR,-90);
            }
            for(int z:new int[]{40,57,80,117,165,190,208}){
                post(a,549,1,s*z,switch(z){
                    case 40->NOBLE_PATRON;
                    case 57,190->FISHMONGER_SAILOR;
                    case 117->CITY_WATCHMAN;
                    case 165->STREET_SWEEPER;
                    default->TOWNSFOLK;
                },z%2==0?0:180);
            }
        }

        post(a,512,1,45,BAKER_COOK,-90);
        post(a,513,1,42,BAKER_COOK,-80);
        post(a,520,1,43,FISHMONGER_SAILOR,165);
        post(a,521,1,54,STREET_SWEEPER,-100);
        post(a,522,1,59,ARENA_PROMOTER,120);
        post(a,525,1,66,TOWNSFOLK,180);
        post(a,516,10,55,BAKER_COOK,90);
        post(a,521,10,51,FISHMONGER_SAILOR,130);
        post(a,513,10,42,TOWNSFOLK,90);
        post(a,526,10,62,SCHOLAR_SCRIBE,90);
        post(a,523,1,81,BAKER_COOK,-90);
        post(a,524,1,85,BAKER_COOK,-105);
        post(a,516,1,77,TOWNSFOLK,150);
        post(a,519,9,78,BAKER_COOK,0);
        post(a,521,9,86,FISHMONGER_SAILOR,90);
        post(a,528,9,84,CITY_WATCHMAN,-90);
        return List.copyOf(a);
    }
}
