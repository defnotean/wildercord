package dev.wildercord.aura.world;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Server and renderer share the same count. Sweep, point, cast and
 * recovery are measured in ticks. The remaining columns describe the
 * loaded portion, accelerating cut and the pause after contact. */
public enum SchoolCadence {
    EMBER    (11,10,12, 9, .52F,3.1F,1.10F,.83F),
    GALE     ( 9, 8,10, 7, .57F,2.6F,.34F,1.23F),
    STONE    (15,13,14,13, .48F,4.0F,1.75F,.62F),
    RIME     (12, 9,11, 8, .37F,2.5F,1.01F,1.14F),
    THUNDER  (10, 8, 9, 6, .42F,1.9F,.57F,1.31F),
    VERDANT  (13,10,14,10, .56F,3.7F,.91F,.97F),
    HOLLOW   (12,11,13, 8, .65F,2.4F,.71F,.78F),
    STARLIT  (12,10,15,10, .6F,3.65F,.81F,1.08F),
    HOURGLASS(14,11,13,12, .34F,2.08F,1.51F,1.19F),
    CRIMSON  ( 9, 9,11, 6, .53F,2.42F,.37F,.92F),
    TIDE     (13,11,14,11, .58F,4.1F,1.21F,.76F),
    IRON     (14,12,12,12, .41F,3.36F,1.59F,.68F),
    DUNE     (10, 9,12, 7, .64F,2.94F,.46F,1.12F),
    ECHO     (12,10,13, 9, .44F,2.73F,1.35F,1.04F),
    DAWN     (14,11,15,11, .55F,3.28F,1.43F,.89F),
    VENOM    (10, 8,11, 7, .47F,1.96F,.41F,1.27F);

    public final int sweep,point,cast,rest;
    public final float chamber,cut,stop,pitch;
    private static final Map<String,SchoolCadence> NAMES=new HashMap<>();
    static {
        for(var value : values()) NAMES.put(value.name().toLowerCase(Locale.ROOT),value);
    }

    SchoolCadence(int sweep,int point,int cast,int rest,float chamber,float cut,float stop,float pitch) {
        this.sweep=sweep;
        this.point=point;
        this.cast=cast;
        this.rest=rest;
        this.chamber=chamber;
        this.cut=cut;
        this.stop=stop;
        this.pitch=pitch;
    }

    public static SchoolCadence of(String method) { return NAMES.getOrDefault(method,EMBER); }

    public int tell(MastersRules.Move move) {
        return switch(move) {
            case SWEEP -> sweep;
            case THRUST -> point;
            case BREAK_CAST -> Math.max(8,point-1);
            case CRESCENT -> cast;
            default -> move.tell;
        };
    }

    /**
     * Short cuts keep pressure between full techniques. Their strength
     * follows the school’s visible preparation, even when an extra feint
     * or hesitation preceded it. Eight ticks load two fifths of a full
     * stroke, fifteen half. Longer delays cannot bank more damage.
     */
    double committed(MastersRules.Move move) {
        return switch(move) {
            case SWEEP, THRUST, CRESCENT, BREAK_CAST ->
                move.damage*(.4+Math.clamp(tell(move)-8,0,7)/70.);
            default -> move.damage;
        };
    }

    public int recovery(MastersRules.Move move) {
        return switch(move) {
            case SWEEP,THRUST,BREAK_CAST -> rest;
            case CRESCENT -> rest+1;
            default -> move.recovery;
        };
    }

    /** How a school changes range and when it spends an exchange on a
     * field. Only consulted after specialist and guard admissions. */
    boolean usesField(int sequence,double distance,int phase) {
        return switch(this) {
            case EMBER -> sequence%3!=2 || distance>=7;
            case GALE -> sequence%2==1 || distance>5.25;
            case STONE -> distance>3.3 || sequence%3==0;
            case RIME -> distance>4.8 || (sequence+phase)%4==1;
            case THUNDER -> sequence%3==1 || distance>5.7;
            case VERDANT -> distance<3.7 || sequence%3!=1;
            case HOLLOW -> (sequence&1)==0 || distance>6.5;
            case STARLIT -> distance>=5.7 || sequence%4!=2;
            case HOURGLASS -> (sequence+phase)%4<2;
            case CRIMSON -> sequence%4==2 || distance>4;
            case TIDE -> distance<3 || distance>5.4 || sequence%3==0;
            case IRON -> distance>=4.6 || sequence%3==1;
            case DUNE -> (sequence+phase)%3!=0;
            case ECHO -> sequence%4==1 || sequence%4==2;
            case DAWN -> distance>4.8 || sequence%4==3;
            case VENOM -> distance>=3.9 || sequence%3==2;
        };
    }

    /** Pick a starting point for the non-repeating selection. Read the
     * fighter's behaviour once. Never change a field after commitment. */
    int reply(double range,boolean advancing,boolean circling,boolean airborne,
              int sequence,int phase,int roll) {
        int favorite=switch(this) {
            case EMBER -> range<3.9?3:circling?2:advancing?1:0;
            case GALE -> advancing?3:airborne?1:circling?2:0;
            case STONE -> range>6?0:advancing?1:airborne?3:2;
            case RIME -> circling?2:range<3?1:airborne?3:0;
            case THUNDER -> advancing?3:range>5?0:circling?1:2;
            case VERDANT -> advancing?3:circling?2:range>5?1:0;
            case HOLLOW -> circling?3:advancing?0:range<4?2:1;
            case STARLIT -> airborne?0:advancing?2:circling?1:3;
            case HOURGLASS -> advancing?1:circling?2:sequence%2==0?3:0;
            case CRIMSON -> range>4?1:circling?0:advancing?2:3;
            case TIDE -> range>=5?1:advancing?0:circling?3:2;
            case IRON -> advancing?2:range>5?0:circling?3:1;
            case DUNE -> range<=3?0:advancing?2:circling?3:1;
            case ECHO -> range>=6?0:circling?3:advancing?1:2;
            case DAWN -> airborne?3:range>5?0:circling?2:1;
            case VENOM -> advancing?1:circling?0:range<=3.8?3:2;
        };
        // Occasionally take the neighbouring answer, without defeating
        // the recent-history, range and resource checks in SchoolForms.
        return favorite-phase+(roll==3?1:0);
    }

    /** Approach speed, flank angle and counter. A positive angle favours
     * the outside shoulder. A negative one gives ground before replying. */
    double closingSpeed() {
        return switch(this) {
            case STONE,IRON -> 1.07;
            case CRIMSON,THUNDER -> 2.08;
            case GALE,VENOM,DUNE -> 1.88;
            case RIME,HOURGLASS,STARLIT -> 1.31;
            case EMBER,HOLLOW -> 1.71;
            case TIDE,VERDANT -> 1.45;
            case DAWN,ECHO -> 1.56;
        };
    }

    double sidestepAngle(int sequence) {
        double turn=(sequence&1)==0?1:-1;
        return switch(this) {
            case EMBER -> 76*turn;
            case GALE -> 108;
            case STONE -> 19*turn;
            case RIME -> -28;
            case THUNDER -> -86*turn;
            case VERDANT -> 35;
            case HOLLOW -> 106*turn;
            case STARLIT -> -47;
            case HOURGLASS -> 42*turn;
            case CRIMSON -> -108;
            case TIDE -> -64*turn;
            case IRON -> 12;
            case DUNE -> 96;
            case ECHO -> 53*turn;
            case DAWN -> 59;
            case VENOM -> -102*turn;
        };
    }

    MastersRules.Move counter() {
        return switch(this) {
            case STONE,THUNDER,HOLLOW,CRIMSON,TIDE,DUNE,GALE,EMBER -> MastersRules.Move.SWEEP;
            case RIME,IRON,VENOM,ECHO -> MastersRules.Move.THRUST;
            case DAWN,VERDANT,HOURGLASS,STARLIT -> MastersRules.Move.CRESCENT;
        };
    }

    /** A named technique keeps its authored accents. Even its quickest
     * return needs enough room to show a second chamber. */
    int warning(int authored,int beat,boolean heavy,boolean quick) {
        int baseline=beat==0?Math.max(8,point):Math.max(6,(point*2+1)/3);
        if(heavy) baseline+=2;
        if(quick) baseline=Math.max(beat==0?8:6,baseline-1);
        return Math.max(baseline,authored);
    }

    private static double pulse(double t) {
        t=Math.clamp(t,0,1);
        return t*t*(3-2*t);
    }

    /** Fraction of the committed distance already travelled. Separate
     * curves for the glide, plant, delayed dash and broken double step. */
    double progress(double t) {
        if(t<=0 || t>=1) return Math.clamp(t,0,1);
        return switch(this) {
            case EMBER -> .22*pulse(t/.42)+.78*pulse((t-.53)/.47);
            case GALE -> Math.sin(t*Math.PI*.5);
            case STONE -> pulse(t/.62);
            case RIME -> pulse((t-.42)/.58);
            case THUNDER -> .09*pulse(t/.55)+.91*pulse((t-.66)/.34);
            case VERDANT -> .64*pulse(t/.57)+.36*pulse((t-.57)/.43);
            case HOLLOW -> .31*pulse(t/.31)+.69*pulse((t-.62)/.38);
            case STARLIT -> .5-.5*Math.cos(Math.PI*t);
            case HOURGLASS -> .5*pulse(t*3.1)+.5*pulse((t-.70)/.3);
            case CRIMSON -> 1-Math.pow(1-t,2.27);
            case TIDE -> t-.064*Math.sin(2*Math.PI*t);
            case IRON -> .72*pulse(t/.47)+.28*pulse((t-.48)/.37);
            case DUNE -> .68*t+.32*pulse(t);
            case ECHO -> .62*pulse(t/.48)+.38*pulse((t-.57)/.43);
            case DAWN -> pulse(t/.93);
            case VENOM -> .18*pulse(t/.38)+.82*pulse((t-.55)/.45);
        };
    }

    /** Signed excursion from the attack line, returning exactly to it.
     * Local space only. The announced strike remains fixed in the world. */
    double arc(double t) {
        if(t<=0 || t>=1) return 0;
        double bow=Math.sin(Math.PI*t);
        return switch(this) {
            case GALE -> .96*bow;
            case HOLLOW -> -.73*bow*bow;
            case STARLIT -> .48*bow;
            case CRIMSON -> -.36*Math.sin(2*Math.PI*t);
            case TIDE -> .49*bow*bow;
            case DUNE -> -.95*bow;
            case ECHO -> .27*Math.sin(2*Math.PI*t);
            case VENOM -> .64*Math.sin(2*Math.PI*t)*bow;
            default -> 0;
        };
    }
}
