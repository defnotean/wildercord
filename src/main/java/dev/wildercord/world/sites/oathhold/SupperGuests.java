package dev.wildercord.world.sites.oathhold;

import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

final class SupperGuests {
    private SupperGuests(){}
    static final List<PlannedSpawn> ALL=List.of(
        new PlannedSpawn(0,8,670,TOWNSFOLK,2,0),
        new PlannedSpawn(-7,7,668,JEWELER_BANKER,2,-18),
        new PlannedSpawn(7,7,668,PRIEST_CLERIC,3,26),
        new PlannedSpawn(-14,7,669,SCHOLAR_SCRIBE,3,-90),
        new PlannedSpawn(14,7,669,CITY_WATCHMAN,3,90),
        new PlannedSpawn(34,1,667,BAKER_COOK,3,14),
        new PlannedSpawn(30,1,672,TOWNSFOLK,4,180),
        new PlannedSpawn(38,1,668,BAKER_COOK,3,185),
        new PlannedSpawn(-34,1,667,CLOTHIER_TAILOR,3,-55),
        new PlannedSpawn(-29,1,672,TOWNSFOLK,4,177),
        new PlannedSpawn(-38,1,668,JEWELER_BANKER,3,-16),
        new PlannedSpawn(-5,1,674,CITY_WATCHMAN,4,70),
        new PlannedSpawn(5,1,674,CITY_WATCHMAN,4,-70),
        new PlannedSpawn(-2,1,685,TOWNSFOLK,5,-90),
        new PlannedSpawn(2,1,685,TOWNSFOLK,5,90),
        new PlannedSpawn(8,2,682,FISHMONGER_SAILOR,3,-90),
        new PlannedSpawn(8,2,686,SCHOLAR_SCRIBE,3,-90),
        new PlannedSpawn(8,2,690,TOWNSFOLK,3,-90),
        new PlannedSpawn(8,2,694,CARPENTER_MASON,3,-90),
        new PlannedSpawn(-8,2,682,ALCHEMIST_HERBALIST,3,90),
        new PlannedSpawn(-8,2,686,JEWELER_BANKER,3,90),
        new PlannedSpawn(-8,2,690,BAKER_COOK,3,90),
        new PlannedSpawn(-8,2,694,CLOTHIER_TAILOR,3,90),
        new PlannedSpawn(-12,2,690,BAKER_COOK,4,92),
        new PlannedSpawn(-12,2,686,PRIEST_CLERIC,4,33),
        new PlannedSpawn(12,2,690,FISHMONGER_SAILOR,4,103),
        new PlannedSpawn(12,2,686,CLOTHIER_TAILOR,4,86),
        new PlannedSpawn(26,2,687,TOWNSFOLK,4,-91),
        new PlannedSpawn(28,2,683,SCHOLAR_SCRIBE,3,38),
        new PlannedSpawn(-28,2,691,TOWNSFOLK,3,200),
        new PlannedSpawn(-30,2,687,NOBLE_PATRON,4,273));
}
