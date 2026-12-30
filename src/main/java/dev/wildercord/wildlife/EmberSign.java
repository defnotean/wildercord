package dev.wildercord.wildlife;

/** One clock for the ears, head and tail. Sign picks a favourite side.
 * A waiting fox glances first and settles second. */
public record EmberSign(float bow, float watch, float bank, float flick, float rest) {
    static final int GROOM = 1, CALL = 2, SCENT = 3, WAIT = 4, TOGETHER = 5;
    static final EmberSign NONE = new EmberSign(0, 0, 0, 0, 0);

    static long begin(long now, int action, int side) {
        return now << 8 | action | (side < 0 ? 64L : 0L);
    }
    static int action(long cue) { return (int)(cue & 63); }

    private static float rise(float t, float start, float end) {
        float x = Math.clamp((t - start) / (end - start), 0, 1);
        return x * x * (3 - 2 * x);
    }
    private static float pulse(float t, int in, int peak, int fall, int finish) {
        return rise(t, in, peak) * (1 - rise(t, fall, finish));
    }
    EmberSign step(EmberSign target) {
        if (equals(target)) return target;
        return new EmberSign(WildlifeRules.approach(bow, target.bow, .22F),
                WildlifeRules.approach(watch, target.watch, .20F),
                WildlifeRules.approach(bank, target.bank, .18F),
                WildlifeRules.approach(flick, target.flick, .24F),
                WildlifeRules.approach(rest, target.rest, .14F));
    }
    EmberSign between(EmberSign next, float t) {
        if (this == next) return this;
        return new EmberSign(bow + (next.bow - bow) * t, watch + (next.watch - watch) * t,
                bank + (next.bank - bank) * t, flick + (next.flick - flick) * t,
                rest + (next.rest - rest) * t);
    }
    public static EmberSign read(long cue, long now, float partial) {
        if (cue == 0) return NONE;
        float age = (now - (cue >>> 8)) + partial;
        if (age < 0 || age >= 168) return NONE;
        float side = (cue & 64) == 0 ? 1 : -1;
        return switch (action(cue)) {
            case GROOM -> new EmberSign(pulse(age, 0, 7, 15, 22),
                    pulse(age, 14, 24, 27, 36), side * pulse(age, 5, 12, 22, 34),
                    side * (pulse(age, 0, 6, 9, 17) - .6F * pulse(age, 16, 20, 23, 32)), 0);
            case CALL, SCENT -> new EmberSign(0, pulse(age, 0, 7, 32, 48),
                    side * pulse(age, 0, 6, 10, 17), side * pulse(age, 0, 5, 12, 23), 0);
            case WAIT -> new EmberSign(0, .70F * pulse(age, 6, 15, 60, 89),
                    side * pulse(age, 5, 12, 26, 40), side * pulse(age, 0, 12, 26, 39),
                    pulse(age, 0, 11, 117, 132));
            case TOGETHER -> new EmberSign(.75F * pulse(age, 5, 21, 45, 75), 0,
                    side * .7F * pulse(age, 7, 16, 30, 42), side * .5F * pulse(age, 0, 9, 22, 37),
                    1 - rise(age, 68, 85));
            default -> NONE;
        };
    }
}
