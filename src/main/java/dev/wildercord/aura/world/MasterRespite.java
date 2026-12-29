package dev.wildercord.aura.world;

/** Regaining health takes an actual break in the engagement. An enrolled
 * opponent can keep the master busy without trading damage on every beat.
 * This only delays passive healing. It does not change Crimson's earned
 * healing, any guard, stance, stamina or ordinary recovery clock. */
final class MasterRespite {
    // Close enough for the master's standing guard return, on this floor.
    static final double CLOSE = 4.9;
    private long lastPressure = -1;

    static boolean close(double squaredDistance, double rise) {
        return squaredDistance >= 0 && squaredDistance <= CLOSE * CLOSE && Math.abs(rise) <= 1.8;
    }

    float recover(long now, long lastCut, float maximum, boolean pressured) {
        if (now < 0 || lastCut < 0 || now < lastCut || !Float.isFinite(maximum)) return 0;
        if (pressured || now < lastPressure) lastPressure = now;
        return MastersRules.regen(maximum, now - Math.max(lastCut, lastPressure));
    }
}
