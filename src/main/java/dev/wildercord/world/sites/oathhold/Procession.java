package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;

/** A processional walk and a gesture at either end. Persist the
 * assignment. The current step is a function of the town clock. */
public interface Procession {
    int id();
    String name();
    PlannedSpawn post();
    double local(double time);
    LoftFolk.Step step(double time);
    // The hands, distinct from the person's trade or formal title.
    LoftFolk.Trade gesture();
    default boolean slow(){return false;}
}
