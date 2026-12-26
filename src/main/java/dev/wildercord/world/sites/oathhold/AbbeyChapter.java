package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The dormitories overlook the orchard and the six garden bells.
 * All addresses use the floor under a resident's feet. */
final class AbbeyChapter {
    private AbbeyChapter(){}
    static final List<PlannedSpawn> ALL=occupants();

    private static List<PlannedSpawn> occupants(){
        var a=new ArrayList<PlannedSpawn>();
        for(int s:new int[]{-1,1}){
            post(a,s*28,36,-23,PRIEST_CLERIC,0);
            post(a,s*31,36,-21,SCHOLAR_SCRIBE,90*s);
            post(a,s*26,0,-18,TOWNSFOLK,-90*s);
            post(a,s*40,0,-60,CITY_WATCHMAN,0);
            post(a,s*32,0,-43,PRIEST_CLERIC,90*s);
            post(a,s*16,0,-42,SCHOLAR_SCRIBE,90*s);
            post(a,s*8,0,-34,TOWNSFOLK,180);
            post(a,s*2,0,-19,PRIEST_CLERIC,0);
            post(a,s*6,0,4,ALCHEMIST_HERBALIST,-90*s);
            post(a,s*18,0,14,TOWNSFOLK,180);
            post(a,s*29,0,21,STREET_SWEEPER,90*s);
            post(a,s*18,0,31,NOBLE_PATRON,0);
            post(a,s*9,0,46,TOWNSFOLK,180);
            post(a,s*23,0,52,CLOTHIER_TAILOR,90*s);
            post(a,s*5,0,62,CARPENTER_MASON,-90*s);
            post(a,s*51,0,60,BAKER_COOK,180);
            for(int z:new int[]{3,21,39})post(a,s*42,0,z,PRIEST_CLERIC,s*90);
            for(int z:new int[]{3,17,28,39,48})
                post(a,s*53,0,z,s<0?SCHOLAR_SCRIBE:ALCHEMIST_HERBALIST,-90*s);
            for(int z:new int[]{7,20,32,42})
                post(a,s*55,10,z,z==42?PRIEST_CLERIC:TOWNSFOLK,0);
            for(int z:new int[]{-45,-38,-31,-25})
                post(a,s*55,0,z,s>0?BAKER_COOK:ALCHEMIST_HERBALIST,90*s);
            post(a,s*54,0,-14,CITY_WATCHMAN,0);
            post(a,s*56,0,-17,CARPENTER_MASON,-90*s);
        }
        return List.copyOf(a);
    }
    private static void post(List<PlannedSpawn> a,int x,int y,int z,Archetype who,float yaw){
        a.add(new PlannedSpawn(x,y+1,z-604,who,y>0?3:5,yaw));
    }
}
