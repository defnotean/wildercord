package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The boats that bring in today's catch. All ten moorings run
 * perpendicular to the main wharf. The bows point into the basin. */
final class FisherRegister {
    record Dory(int x,int z,int spar,int cut,String name) {
        int sign(){return Integer.signum(z);}
        int X(int u){return x+sign()*u;}
        int Z(int v){return z+sign()*v;}
    }
    static final List<Dory> DOCKS=List.of(
        new Dory(587,-181,20,0,"Pennyweight"),
        new Dory(635,-167,26,1,"Three Jars"),
        new Dory(683,-186,17,2,"Minnow"),
        new Dory(731,-174,23,3,"Tiller"),
        new Dory(779,-182,19,4,"Painted Ear"),
        new Dory(577,170,22,4,"Smoky Hut"),
        new Dory(637,181,18,2,"Spare Boot"),
        new Dory(685,164,24,3,"The Richer Sister"),
        new Dory(721,188,21,0,"One Eye"),
        new Dory(781,174,25,1,"Ruby's Breakfast")
    );
    static final List<PlannedSpawn> ALL=jobs();
    private FisherRegister(){}

    private static List<PlannedSpawn> jobs(){
        var a=new ArrayList<PlannedSpawn>();
        for(var d:DOCKS){
            add(a,d,1,-5,FISHMONGER_SAILOR);
            add(a,d,6,11,d.cut()%2==1?BAKER_COOK:FISHMONGER_SAILOR);
        }
        return List.copyOf(a);
    }

    private static void add(List<PlannedSpawn> a,Dory d,int u,int v,Archetype job){
        a.add(new PlannedSpawn(d.X(u),2,d.Z(v),job,2,d.sign()*80));
    }
}
