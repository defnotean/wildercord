package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** One corner belongs to each side. Count and furnish it only once. */
record BeaconPost(GateRoad road,int u,boolean outer) {
    int radius(){return outer?GateRoad.OUTER:GateRoad.INNER;}
    int walk(){return outer?20:17;}
    int light(){return outer?34:29;}
    boolean corner(){return u==radius();}
    boolean high(){return !outer && !corner() && road==GateRoad.NORTH;}
    int x(int i,int j){return road.x(u+i,radius()+j);}
    int z(int i,int j){return road.z(u+i,radius()+j);}

    static final List<BeaconPost> TOWERS=perimeter();
    static final List<PlannedSpawn> ALL=posts();

    private static List<BeaconPost> perimeter(){
        var towers=new ArrayList<BeaconPost>();
        for(var r:GateRoad.values()){
            for(int i=-3;i<=4;i++)if(i!=0)towers.add(new BeaconPost(r,240*i,true));
            for(int i:new int[]{-112,112,224})towers.add(new BeaconPost(r,i,false));
        }
        return List.copyOf(towers);
    }
    private static List<PlannedSpawn> posts(){
        var jobs=new ArrayList<PlannedSpawn>();
        for(var t:TOWERS){
            jobs.add(new PlannedSpawn(t.x(3,1),1+t.light(),t.z(3,1),CITY_WATCHMAN,3,t.road.yaw()));
            jobs.add(new PlannedSpawn(t.x(-3,1),t.walk()+1,t.z(-3,1),CITY_WATCHMAN,3,t.road.yaw()-90));
            if(t.corner())jobs.add(new PlannedSpawn(t.x(0,-1),t.outer?14:13,t.z(0,-1),
                SCHOLAR_SCRIBE,2,t.road.yaw()+180));
        }
        return List.copyOf(jobs);
    }
}
