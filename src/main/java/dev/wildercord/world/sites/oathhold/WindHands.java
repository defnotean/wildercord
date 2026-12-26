package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Each post belongs to a particular room. These are also the
 * citizens' home positions, even when they are away at lunch. */
final class WindHands {
    private WindHands(){}
    static final List<PlannedSpawn> ALL=jobs();
    private static void post(List<PlannedSpawn> a,int z,int u,int deck,int v,Archetype work,int look){
        a.add(new PlannedSpawn(WindStreet.X-v,1+deck,z+u,work,2,look));
    }

    private static List<PlannedSpawn> jobs(){
        var a=new ArrayList<PlannedSpawn>();
        int n=WindStreet.N,s=WindStreet.S;
        post(a,n,-11,0,6,CARPENTER_MASON,78);
        post(a,n,-19,0,2,FISHMONGER_SAILOR,22);
        post(a,n,-16,0,-4,TOWNSFOLK,-76);
        post(a,n,-22,0,-2,BLACKSMITH,-45);
        post(a,n,-6,0,8,ALCHEMIST_HERBALIST,142);
        post(a,n,9,0,1,BAKER_COOK,82);
        post(a,n,19,0,4,TOWNSFOLK,-112);
        post(a,n,22,0,8,FISHMONGER_SAILOR,109);
        post(a,n,-6,8,2,TOWNSFOLK,-171);
        post(a,n,0,8,4,SCHOLAR_SCRIBE,53);
        post(a,n,12,8,1,ALCHEMIST_HERBALIST,-27);
        post(a,n,21,8,-1,TOWNSFOLK,78);
        post(a,s,-15,0,2,CLOTHIER_TAILOR,82);
        post(a,s,-19,0,-1,CLOTHIER_TAILOR,177);
        post(a,s,-10,0,5,TOWNSFOLK,130);
        post(a,s,-8,0,8,CARPENTER_MASON,98);
        post(a,s,9,0,4,CLOTHIER_TAILOR,-95);
        post(a,s,18,0,1,TOWNSFOLK,37);
        post(a,s,14,0,8,STREET_SWEEPER,72);
        post(a,s,-11,8,7,TOWNSFOLK,54);
        post(a,s,-15,8,0,CLOTHIER_TAILOR,7);
        post(a,s,0,8,2,TOWNSFOLK,95);
        post(a,s,10,8,1,TOWNSFOLK,128);
        post(a,s,20,8,-1,CARPENTER_MASON,44);
        post(a,s,-13,16,7,CLOTHIER_TAILOR,84);
        post(a,s,-18,16,7,TOWNSFOLK,59);
        post(a,s,-21,16,3,CLOTHIER_TAILOR,-159);
        post(a,s,-9,16,-1,FISHMONGER_SAILOR,101);
        return List.copyOf(a);
    }
}
