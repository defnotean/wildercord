package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;

/** Coordinates looking out from the four main avenues. Independent of
 * block bootstrap so the roster and the road plan can be inspected alone. */
enum GateRoad {
    SOUTH(Direction.SOUTH,"Sovereign Sun","Clock Road"),
    WEST(Direction.WEST,"Lion","Lists Road"),
    NORTH(Direction.NORTH,"High Bell","Abbey Road"),
    EAST(Direction.EAST,"Flying Fish","Harbor Road");

    final Direction face;
    final String badge,road;
    static final List<PlannedSpawn> ALL=posts();

    GateRoad(Direction face,String badge,String road){
        this.face=face;
        this.badge=badge;
        this.road=road;
    }

    int x(int u,int v){return face.getStepX()*v+face.getStepZ()*u;}
    int z(int u,int v){return face.getStepZ()*v-face.getStepX()*u;}
    float yaw(){return face.toYRot();}

    static final int INNER=OathholdOrigin.INNER_WALL_R,OUTER=OathholdOrigin.OUTER_WALL_R;

    private static List<PlannedSpawn> posts(){
        var jobs=new ArrayList<PlannedSpawn>();
        for(var r:values())for(int base:new int[]{INNER,OUTER}){
            for(int s:new int[]{-1,1}){
                jobs.add(new PlannedSpawn(r.x(s*19,base+2),2,r.z(s*19,base+2),
                    s>0?CITY_WATCHMAN:SCHOLAR_SCRIBE,2,r.yaw()+180));
                jobs.add(new PlannedSpawn(r.x(s*19,base+1),18,r.z(s*19,base+1),CITY_WATCHMAN,2,r.yaw()));
            }
            jobs.add(new PlannedSpawn(r.x(4,base-2),26,r.z(4,base-2),CITY_WATCHMAN,3,r.yaw()));
        }
        return List.copyOf(jobs);
    }
}
