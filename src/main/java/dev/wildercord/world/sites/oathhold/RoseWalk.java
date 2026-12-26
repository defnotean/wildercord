package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Deck level of the high court. Keep the geography side-effect free
 * for saved identities and for the unbootstrapped census. */
final class RoseWalk {
    private RoseWalk(){}
    static final int X=77,Z=-184,Y=OathholdOrigin.ACROPOLIS_Y;
    static final int WEST=-110,NORTH=-201;
    static final int[] U={0,8,11,8,0,-8,-11,-8},V={-11,-8,0,8,11,8,0,-8};
    static final List<PlannedSpawn> ALL=posts();

    private static PlannedSpawn stand(int x,int z,Archetype role,int radius,int yaw){
        return new PlannedSpawn(x,Y+1,z,role,radius,yaw);
    }
    private static List<PlannedSpawn> posts(){
        var all=new ArrayList<PlannedSpawn>();
        all.add(stand(X+2,Z+20,SCHOLAR_SCRIBE,3,148));
        all.add(stand(X-20,Z+2,TOWNSFOLK,3,-81));
        all.add(stand(X+19,Z-1,ALCHEMIST_HERBALIST,3,90));
        all.add(stand(X-2,Z-21,SCHOLAR_SCRIBE,2,-16));
        all.add(stand(X-25,Z-17,PRIEST_CLERIC,3,-47));
        all.add(stand(X+26,Z-17,NOBLE_PATRON,3,58));
        all.add(stand(X+26,Z+12,CLOTHIER_TAILOR,4,87));
        all.add(stand(X-27,Z+12,ALCHEMIST_HERBALIST,4,-105));
        for(int s:new int[]{-1,1}){
            all.add(stand(WEST+s*54,NORTH,s>0?CARPENTER_MASON:CITY_WATCHMAN,3,s*90));
            all.add(stand(WEST+s*32,NORTH,s>0?TOWNSFOLK:BAKER_COOK,3,-24));
            all.add(stand(WEST+s*13,NORTH+1,s>0?CITY_WATCHMAN:PRIEST_CLERIC,4,70));
        }
        return List.copyOf(all);
    }
}
