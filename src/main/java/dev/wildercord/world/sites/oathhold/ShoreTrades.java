package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Bathhouse staff and readers, sail cutters, yarn sellers and pupils. */
final class ShoreTrades {
    private ShoreTrades(){}
    static final List<PlannedSpawn> ALL=jobs();

    private static void post(List<PlannedSpawn> a,int x,int y,int z,Archetype job,float yaw){
        a.add(new PlannedSpawn(x,y+1,z,job,2,yaw));
    }
    private static List<PlannedSpawn> jobs(){
        var a=new ArrayList<PlannedSpawn>();
        for(int s:new int[]{-1,1}){
            int wing=533+s*26;
            for(int z:new int[]{-9,0,19,31}){
                post(a,wing,0,z-266,z<0?TOWNSFOLK:s<0?CLOTHIER_TAILOR:BLACKSMITH,-90*s);
            }
            post(a,533+s*10,0,-266,s>0?ALCHEMIST_HERBALIST:PRIEST_CLERIC,s*90);
            post(a,533+s*6,0,-278,SCHOLAR_SCRIBE,0);
            post(a,533+s*6,0,-253,s<0?CITY_WATCHMAN:FISHMONGER_SAILOR,180);
            post(a,533+s*10,0,-235,TOWNSFOLK,s*90);
            post(a,533+s*5,0,-227,s<0?ALCHEMIST_HERBALIST:TOWNSFOLK,s*90);

            int shop=852+s*42;
            for(int y:new int[]{0,11}){
                for(int u:new int[]{-10,9})for(int v:new int[]{-12,4,13}){
                    post(a,shop+u*s,y,255+v,v==4?TOWNSFOLK:CLOTHIER_TAILOR,u<0?90*s:-90*s);
                }
                post(a,shop,y,256,s<0?SCHOLAR_SCRIBE:FISHMONGER_SAILOR,180);
            }
            post(a,shop,0,225,STREET_SWEEPER,90*s);
            post(a,852+8*s,0,235,CLOTHIER_TAILOR,0);
            post(a,852+3*s,0,256,TOWNSFOLK,-90*s);
            post(a,852+14*s,0,265,CARPENTER_MASON,-90*s);
            post(a,852+10*s,11,274,GUILD_RECEPTIONIST,180);
        }
        return List.copyOf(a);
    }
}
