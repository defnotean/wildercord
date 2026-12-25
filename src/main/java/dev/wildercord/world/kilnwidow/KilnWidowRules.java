package dev.wildercord.world.kilnwidow;

/** Challenge bounds, phase order and base power. Every attack's
 * geometry and timing live together in {@link Firing}. */
public final class KilnWidowRules {
    private KilnWidowRules() {}
    public static final int IDLE=0, DRAFT=1, SLAG=2, SWEEP=3, PINCERS=4, SPALL=5, BOIL=6;
    public static final int START=60, QUIET_RESET=200, RETIRE=36, MAX_CHALLENGERS=64;
    public static final double ARENA=14, SAFE_HALF_WIDTH=1.75, SLAG_RADIUS=2.25;
    public static final float HEALTH=720;
    private static final int[] SECOND_ORDER={SWEEP,BOIL,DRAFT,SPALL,SLAG,PINCERS};

    public static int nextMove(int completed,boolean second) {
        int i=Math.floorMod(completed,SECOND_ORDER.length);
        return second ? SECOND_ORDER[i] : i+1;
    }
    public static float damage(int move) {
        return switch(move) {
            case DRAFT -> 7;
            case SLAG -> 6;
            case SWEEP -> 6;
            case PINCERS -> 6.5F;
            case SPALL -> 5.5F;
            case BOIL -> 7;
            default -> 0;
        };
    }

    public static String key(int move) {
        return switch(move) {
            case DRAFT -> "draft";
            case SLAG -> "slag";
            case SWEEP -> "sweep";
            case PINCERS -> "pincers";
            case SPALL -> "spall";
            case BOIL -> "boil";
            default -> "idle";
        };
    }

    public static boolean second(float health,float maximum) { return maximum>0 && health<=maximum*.5F; }
    public static boolean within(double x,double y,double z) {
        return Math.abs(x)<=ARENA && Math.abs(z)<=ARENA && y>=-1 && y<=4;
    }
}
