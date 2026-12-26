package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Leave the stalls, the running rail and the front of every wheel clear. */
final class PaddockHands {
    private PaddockHands(){}
    static final List<PlannedSpawn> ALL=plan();
    private static List<PlannedSpawn> plan(){
        var list=new ArrayList<PlannedSpawn>();
        Archetype[] groom={TOWNSFOLK,CITY_WATCHMAN,CLOTHIER_TAILOR,BAKER_COOK,
            NOBLE_PATRON,STREET_SWEEPER,ALCHEMIST_HERBALIST,CARPENTER_MASON};
        for(int i=0;i<8;i++){
            int x=-711+7*i;
            list.add(new PlannedSpawn(x+1,1,-80,groom[i],3,180));
            list.add(new PlannedSpawn(x,8,-86,groom[(i+3)%8],3,0));
        }
        for(int i=0;i<5;i++){
            list.add(new PlannedSpawn(-713+10*i,1,i==4?-78:-75,groom[i],4,24));
            list.add(new PlannedSpawn(-713+10*i,1,79,groom[7-i],3,-13));
        }
        for(int i=0;i<3;i++){
            int x=-712+14*i;
            list.add(new PlannedSpawn(x,1,86,new Archetype[]{BLACKSMITH,BAKER_COOK,JEWELER_BANKER}[i],2,180));
            list.add(new PlannedSpawn(x+3,1,82,groom[i*2],3,0));
            list.add(new PlannedSpawn(x-3,1,82,groom[i*2+1],2,0));
        }
        list.add(new PlannedSpawn(-648,1,-86,GUILD_RECEPTIONIST,3,0));
        list.add(new PlannedSpawn(-652,1,-77,STREET_SWEEPER,4,66));
        list.add(new PlannedSpawn(-686,1,-73,TOWNSFOLK,3,90));
        for(int d:new int[]{-4,4}){
            list.add(new PlannedSpawn(-707,1,-60+d,BLACKSMITH,2,-90));
            list.add(new PlannedSpawn(-711,1,-60+d,CARPENTER_MASON,3,-43));
            list.add(new PlannedSpawn(-701,1,-60+d,TOWNSFOLK,2,-90));
            list.add(new PlannedSpawn(-690,1,-60+13*Integer.signum(d),ARENA_PROMOTER,3,d<0?0:180));
            list.add(new PlannedSpawn(-712,1,63+d,CARPENTER_MASON,3,-87));
            list.add(new PlannedSpawn(-707,1,63+d,BLACKSMITH,3,62));
            list.add(new PlannedSpawn(-690,1,65+d,NOBLE_PATRON,2,79));
            list.add(new PlannedSpawn(-686,1,65+d,TOWNSFOLK,3,112));
            list.add(new PlannedSpawn(-662+d,1,78,CITY_WATCHMAN,2,180));
        }
        return List.copyOf(list);
    }
}
