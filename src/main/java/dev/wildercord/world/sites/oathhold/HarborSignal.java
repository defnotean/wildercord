package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.ArrayList;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The two signals are read as a pair from the deck of a ship. */
enum HarborSignal {
    WEST(840,-25,1,8,"Sundrop"),
    EAST(928,-158,-1,4,"Hare Light");

    final int x,z,turn,flights;
    final String title;

    HarborSignal(int x,int z,int turn,int flights,String title){
        this.x=x;
        this.z=z;
        this.turn=turn;
        this.flights=flights;
        this.title=title;
    }
    int top(){return 1+9*flights;}
    int x(int a){return x+turn*a;}
    int z(int w){return z+turn*w;}

    static final List<PlannedSpawn> ALL=posts();

    private static List<PlannedSpawn> posts(){
        List<PlannedSpawn> list=new ArrayList<>();
        for(var d:values()){
            d.watch(list,-2,1,3,JEWELER_BANKER);
            d.watch(list,2,1,-2,CARPENTER_MASON);
            d.watch(list,9,1,11,CITY_WATCHMAN);
            d.watch(list,-9,1,11,FISHMONGER_SAILOR);
            d.watch(list,0,d.top(),-9,CITY_WATCHMAN);
            d.watch(list,-9,d.top(),0,ALCHEMIST_HERBALIST);
            d.watch(list,9,d.top(),0,SCHOLAR_SCRIBE);
            d.watch(list,2,d.top(),7,NOBLE_PATRON);
            if(d==WEST){
                d.watch(list,1,37,1,STREET_SWEEPER);
                d.watch(list,-9,37,0,FISHMONGER_SAILOR);
            }else{
                d.watch(list,0,1,24,CARPENTER_MASON);
                d.watch(list,1,1,42,BAKER_COOK);
            }
        }
        return List.copyOf(list);
    }
    private void watch(List<PlannedSpawn> list,int u,int y,int v,Archetype job){
        float yaw=(float)Math.toDegrees(Math.atan2(-turn*u,turn*v));
        list.add(new PlannedSpawn(x(u),1+y,z(v),job,3,yaw));
    }
}
