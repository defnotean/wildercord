package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The high court's two public water stairs. Local depth is measured
 * outward from the high wall. The stair heads are at -58 and -198. */
enum WaterStair {
    BASALT(-1,Direction.WEST),LIMESTONE(1,Direction.EAST);
    final int side;
    final Direction face;
    WaterStair(int side,Direction face){this.side=side;this.face=face;}
    int x(int v){return side*(184+v);}
    int z(int u){return -128-side*u;}
    static final List<PlannedSpawn> ALL=posts();
    private static List<PlannedSpawn> posts(){
        var ls=new ArrayList<PlannedSpawn>();
        for(var q:values()){
            boolean east=q==LIMESTONE;
            float yaw=q.face.toYRot();
            ls.add(new PlannedSpawn(q.x(6),1,q.z(3),east?SCHOLAR_SCRIBE:PRIEST_CLERIC,2,yaw));
            ls.add(new PlannedSpawn(q.x(23),1,q.z(-8),TOWNSFOLK,4,yaw+162));
            ls.add(new PlannedSpawn(q.x(23),1,q.z(9),east?NOBLE_PATRON:CARPENTER_MASON,4,yaw+196));
            for(int s:new int[]{-1,1}){
                ls.add(new PlannedSpawn(q.x(12),1,q.z(s*24),STREET_SWEEPER,4,yaw+40));
                ls.add(new PlannedSpawn(q.x(12),1,q.z(s*37),s<0?BAKER_COOK:ALCHEMIST_HERBALIST,4,yaw+12));
                ls.add(new PlannedSpawn(q.x(17),1,q.z(s*38),TOWNSFOLK,3,yaw+174));
                ls.add(new PlannedSpawn(q.x(9),1,q.z(s*49),east?CLOTHIER_TAILOR:BLACKSMITH,3,yaw));
                ls.add(new PlannedSpawn(q.x(18),1,q.z(s*58),TOWNSFOLK,3,yaw+34));
                ls.add(new PlannedSpawn(q.x(1),17,q.z(s*68),CITY_WATCHMAN,4,yaw));
            }
        }
        return List.copyOf(ls);
    }
}
