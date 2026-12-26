package dev.wildercord.world.sites.oathhold;

import java.util.List;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** The public way, both ship gangways and the three keys stay clear. */
final class PierWatch {
    private PierWatch(){}
    static final List<PlannedSpawn> ALL=List.of(
        new PlannedSpawn(758,2,3,CITY_WATCHMAN,3,181),
        new PlannedSpawn(763,2,-9,FISHMONGER_SAILOR,3,44),
        new PlannedSpawn(765,2,8,CARPENTER_MASON,3,121),
        new PlannedSpawn(769,2,9,FISHMONGER_SAILOR,3,151),
        new PlannedSpawn(771,2,-9,STREET_SWEEPER,4,56),
        new PlannedSpawn(772,2,3,TOWNSFOLK,4,151),
        new PlannedSpawn(766,11,4,SCHOLAR_SCRIBE,4,20),
        new PlannedSpawn(767,11,-4,FISHMONGER_SAILOR,4,83),
        new PlannedSpawn(767,11,-8,CITY_WATCHMAN,3,31),
        new PlannedSpawn(915,2,3,FISHMONGER_SAILOR,3,181),
        new PlannedSpawn(911,2,-9,PRIEST_CLERIC,3,280),
        new PlannedSpawn(923,2,-9,SCHOLAR_SCRIBE,3,96),
        new PlannedSpawn(913,2,-3,TOWNSFOLK,3,182),
        new PlannedSpawn(925,2,-3,CARPENTER_MASON,3,175),
        new PlannedSpawn(931,2,-8,FISHMONGER_SAILOR,3,51));
}
