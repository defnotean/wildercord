package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Shipwrights stay near their tools, high or low. */
final class SlipCrew {
    private SlipCrew(){}
    static final List<PlannedSpawn> ALL=jobs();
    private static void job(List<PlannedSpawn> a,int x,int y,int z,Archetype trade,float yaw){
        a.add(new PlannedSpawn(x,y+1,z,trade,2,yaw));
    }
    private static List<PlannedSpawn> jobs(){
        var a=new ArrayList<PlannedSpawn>();
        for(int x:new int[]{624,752}){
            int dir=x==624?1:-1;
            job(a,x+2,0,230,CARPENTER_MASON,32);
            job(a,x-2,0,234,TOWNSFOLK,150);
            job(a,x+dir*10,0,245,BLACKSMITH,90*dir);
            job(a,x,0,241,CLOTHIER_TAILOR,175);
            job(a,x,0,254,FISHMONGER_SAILOR,-85);
            job(a,x,1,216,CITY_WATCHMAN,0);
        }
        for(int x:new int[]{602,772}){
            job(a,x-3,0,242,x==602?CARPENTER_MASON:BLACKSMITH,90);
            job(a,x+1,0,245,TOWNSFOLK,-120);
            job(a,x-1,0,233,FISHMONGER_SAILOR,20);
            job(a,x+3,0,250,SCHOLAR_SCRIBE,60);
        }
        for(int x:new int[]{667,678,709}){
            job(a,x,17,228,CARPENTER_MASON,-30);
            job(a,x,7,239,x==667?BLACKSMITH:TOWNSFOLK,90);
        }
        for(int x:new int[]{672,678,694,710}){
            job(a,x,17,240,FISHMONGER_SAILOR,-60);
            job(a,x,0,253,CARPENTER_MASON,140);
        }
        job(a,688,0,224,BAKER_COOK,30);
        job(a,648,0,225,TOWNSFOLK,120);
        job(a,728,0,225,TOWNSFOLK,120);
        return List.copyOf(a);
    }
}
