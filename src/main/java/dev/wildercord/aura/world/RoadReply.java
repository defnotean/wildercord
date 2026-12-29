package dev.wildercord.aura.world;

/** A single exchange, never saved. Entity IDs are valid only for the
 * life of the current opponent. A projectile cannot grant a free return
 * cut against the person standing next to its shooter. */
record RoadReply(int attacker,long earned,long guard) {
    static final int WINDOW=48;

    boolean belongsTo(int target,long tick,long signal){
        return target==attacker && tick>=earned && tick-earned<WINDOW && signal==guard;
    }

    // Let the contact, weight shift and planted recovery finish first.
    // A veteran can start loading as the forward foot settles. The least
    // experienced knight takes four extra ticks to judge the opening.
    static int settle(int rank){
        return 7+2*(3-AuraWorldRules.clampRank(rank));
    }

    boolean initiative(int target,long tick,long signal,int rank){
        if(!belongsTo(target,tick,signal) || !measured())return false;
        long beat=tick-earned-settle(rank);
        return beat>=0 && beat<7;
    }

    boolean measured(){
        return guard<0 && RoadGuard.parry(guard) && RoadGuard.time(guard)==earned;
    }
}
