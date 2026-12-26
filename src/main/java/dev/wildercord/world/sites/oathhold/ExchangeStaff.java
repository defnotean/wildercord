package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Clock tenders, counting house clerks, traders and their customers. */
final class ExchangeStaff {
    private ExchangeStaff(){}
    static final List<PlannedSpawn> ALL=occupants();

    private static List<PlannedSpawn> occupants(){
        var a=new ArrayList<PlannedSpawn>();
        for(int s:new int[]{-1,1}){
            post(a,5*s,0,540,CITY_WATCHMAN,180);
            post(a,4*s,0,578,GUILD_RECEPTIONIST,0);
            post(a,57*s,0,565,STREET_SWEEPER,s*90);
            post(a,35*s,0,561,NOBLE_PATRON,90*s);
            post(a,45*s,0,565,s<0?FISHMONGER_SAILOR:CLOTHIER_TAILOR,90*s);
            post(a,51*s,12,565,CARPENTER_MASON,180);
            post(a,2*s,40,546,JEWELER_BANKER,0);
            post(a,4*s,40,579,s>0?CARPENTER_MASON:SCHOLAR_SCRIBE,90*s);
            post(a,6*s,69,568,CITY_WATCHMAN,90*s);
            post(a,2*s,69,548,SCHOLAR_SCRIBE,180);
            for(int j:new int[]{-1,1}){
                for(int x:new int[]{24,41}){
                    post(a,s*x,0,563+13*j,x==24?JEWELER_BANKER:SCHOLAR_SCRIBE,j>0?180:0);
                    post(a,s*(x+1),0,563+6*j,NOBLE_PATRON,j>0?0:180);
                }
                post(a,30*s,12,563+12*j,SCHOLAR_SCRIBE,90*s);
                post(a,49*s,12,563+17*j,JEWELER_BANKER,90*s);
                post(a,15*s,0,628+13*j,TOWNSFOLK,90*s);
                post(a,35*s,0,628+3*j,STREET_SWEEPER,s*90);
                post(a,51*s,0,628+12*j,NOBLE_PATRON,j>0?0:180);
            }
            for(int n=0;n<3;n++){
                int u=(26+17*n)*s;
                var north=s<0?new Archetype[]{BAKER_COOK,SCHOLAR_SCRIBE,JEWELER_BANKER}:
                    new Archetype[]{ALCHEMIST_HERBALIST,FISHMONGER_SAILOR,JEWELER_BANKER};
                var south=s<0?new Archetype[]{CARPENTER_MASON,BAKER_COOK,CARPENTER_MASON}:
                    new Archetype[]{TOWNSFOLK,CLOTHIER_TAILOR,BLACKSMITH};
                post(a,u,0,609,north[n],0);
                post(a,u,0,647,south[n],180);
                post(a,u+2,0,615,TOWNSFOLK,180);
                post(a,u-2,0,641,TOWNSFOLK,0);
            }
            for(int w:new int[]{-1,1}){
                post(a,25*s,0,628+w*29,TOWNSFOLK,90*s);
                post(a,36*s,0,628+w*30,PRIEST_CLERIC,90*s);
                post(a,62*s,0,628+w*30,CITY_WATCHMAN,90*s);
            }
        }
        return List.copyOf(a);
    }
    private static void post(List<PlannedSpawn> a,int x,int y,int z,Archetype who,float yaw){
        a.add(new PlannedSpawn(x,y+1,z,who,y>0?3:5,yaw));
    }
}
