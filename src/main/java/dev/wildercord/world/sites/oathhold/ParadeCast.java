package dev.wildercord.world.sites.oathhold;

import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** Six shopkeepers, greenhouse staff, the players, and the audience. */
final class ParadeCast {
    private ParadeCast(){}
    private static PlannedSpawn seller(int x,Archetype who){
        return new PlannedSpawn(x+2,1,-25,who,5,90);
    }
    private static PlannedSpawn along(int x,int z,Archetype who,float yaw){
        return new PlannedSpawn(x,1,z,who,7,yaw);
    }

    static final List<PlannedSpawn> ALL=List.of(
        seller(-172,BLACKSMITH),seller(-60,BAKER_COOK),seller(-40,CLOTHIER_TAILOR),
        seller(40,SCHOLAR_SCRIBE),seller(60,JEWELER_BANKER),seller(172,ALCHEMIST_HERBALIST),
        along(-188,-11,STREET_SWEEPER,90),along(-151,-13,CITY_WATCHMAN,-90),
        along(-132,-20,TOWNSFOLK,180),along(-115,-11,BAKER_COOK,-90),
        along(-94,-28,ALCHEMIST_HERBALIST,-60),along(-82,-21,TOWNSFOLK,165),
        along(-106,-21,SCHOLAR_SCRIBE,180),along(-90,-15,NOBLE_PATRON,150),
        along(-70,-5,STREET_SWEEPER,-110),along(-56,-12,TOWNSFOLK,30),
        along(-36,-10,CITY_WATCHMAN,50),along(29,-8,CITY_WATCHMAN,-45),
        along(52,-12,NOBLE_PATRON,125),along(78,-18,SCHOLAR_SCRIBE,30),
        along(85,-9,STREET_SWEEPER,0),along(97,-11,TOWNSFOLK,225),
        new PlannedSpawn(106,3,-24,CLOTHIER_TAILOR,3,20),
        new PlannedSpawn(111,3,-26,TOWNSFOLK,3,0),
        new PlannedSpawn(115,3,-24,SCHOLAR_SCRIBE,3,0),
        new PlannedSpawn(120,3,-27,CARPENTER_MASON,3,35),
        along(103,-15,NOBLE_PATRON,-150),along(108,-14,TOWNSFOLK,200),
        along(118,-12,FISHMONGER_SAILOR,162),along(121,-15,TOWNSFOLK,146),
        along(131,-11,BAKER_COOK,100),along(148,-21,PRIEST_CLERIC,-20),
        along(157,-8,CITY_WATCHMAN,45),along(171,-15,TOWNSFOLK,175),
        along(181,-11,TOWNSFOLK,-10),along(189,-10,STREET_SWEEPER,-30)
    );
}
