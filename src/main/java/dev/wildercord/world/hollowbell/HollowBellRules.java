package dev.wildercord.world.hollowbell;

/** Challenge bounds, phase order and base power. Every attack's
 * geometry and timing live together in {@link Peal}. */
public final class HollowBellRules {
    private HollowBellRules() {}
    public static final int IDLE=0, TOLL=1, CLAPPER=2, CHORD=3, CANON=4, VESPERS=5, SILENCE=6;
    public static final int START=60, QUIET_RESET=200, RETIRE=36, MAX_CHALLENGERS=64;
    public static final double ARENA=14, SAFE_HALF_WIDTH=1.75, RING_INNER=3, RING_OUTER=6.5, CLAPPER_RADIUS=2.25;
    public static final float HEALTH=720;
    private static final int[] SECOND_ORDER={CHORD,TOLL,CLAPPER,SILENCE,CANON,VESPERS};

    public static int nextMove(int completed,boolean second) {
        int i=Math.floorMod(completed,SECOND_ORDER.length);
        return second ? SECOND_ORDER[i] : i+1;
    }
    public static float damage(int move) {
        return switch(move) {
            case TOLL -> 6.5F;
            case CLAPPER -> 6;
            case CHORD -> 7;
            case CANON -> 5.5F;
            case VESPERS -> 6.5F;
            case SILENCE -> 7;
            default -> 0;
        };
    }

    public static String key(int move) {
        return switch(move) {
            case TOLL -> "toll";
            case CLAPPER -> "clapper";
            case CHORD -> "chord";
            case CANON -> "canon";
            case VESPERS -> "vespers";
            case SILENCE -> "silence";
            default -> "idle";
        };
    }

    public static boolean second(float health,float maximum) { return maximum>0 && health<=maximum*.5F; }
    public static boolean within(double x,double y,double z) {
        return Math.abs(x)<=ARENA && Math.abs(z)<=ARENA && y>=-1 && y<=4;
    }
}
