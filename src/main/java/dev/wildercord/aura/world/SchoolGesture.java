package dev.wildercord.aura.world;

import dev.wildercord.aura.world.MasterAnimationRules.Joint;
import dev.wildercord.aura.world.MasterAnimationRules.Pose;

/**
 * Three authored key poses per motion. Body pitch, yaw and roll, sword arm,
 * free arm, wrist tilt and foot spread, in degrees. These are shared by the
 * jointed model and the lightweight humanoid model.
 */
public enum SchoolGesture {
    // Ember: stove the ground, then fan the sparks up and away.
    STOKE(k(22,33,8, -45,48,-28, -105,-6,26, 52,29),
          k(-15,-29,-5, -151,-16,-24, -48,30,38, -14,16),
          k(-20,-43,-3, -166,-37,9, -26,43,27, -7,21)),
    FIREBRAND(k(-11,15,-8, -176,25,-21, -141,-9,17, -23,11),
              k(37,-9,6, -59,-16,3, -68,13,4, 31,35),
              k(43,-18,9, -38,-29,6, -45,12,7, 39,31)),
    // Gale: whole-body rotations and a high, single-leg vault.
    PINWHEEL(k(18,46,19, -78,11,-82, -99,15,53, -21,26),
             k(-2,-35,-18, -93,-21,-59, -63,22,60, 12,32),
             k(18,-62,-8, -116,-38,14, -41,4,39, 7,26)),
    KITE(k(25,-29,-16, -61,-55,6, -14,33,11, 10,38),
         k(-16,32,22, -142,42,-62, -82,-54,69, -13,13),
         k(18,53,19, -112,68,-31, -125,-26,16, 6,33)),
    // Stone: sit into the strike. The free hand closes on the hilt.
    PILE_DRIVER(k(-18,5,0, -185,-10,16, -175,13,-15, -32,22),
                k(49,0,0, -53,-9,13, -56,10,-13, 56,38),
                k(48,0,0, -44,-9,12, -46,10,-12, 62,35)),
    BUTTRESS(k(12,38,9, -88,-30,22, -83,26,-12, 43,36),
             k(24,-17,4, -100,-6,7, -88,-17,15, -21,39),
             k(21,-29,2, -91,-17,9, -76,-11,28, -12,33)),
    // Rime: draw the point to a still centre, then shatter outwards.
    NEEDLE(k(-9,29,0, -53,17,-11, -102,3,11, -24,5),
           k(12,-27,-4, -94,-5,-4, 26,-11,24, -3,32),
           k(18,-36,-6, -87,-9,-6, 38,-20,21, 6,30)),
    SHATTER(k(6,-8,0, -133,-33,16, -132,38,-12, 34,12),
            k(-14,6,0, -117,43,-83, -121,-43,82, -25,18),
            k(-9,0,0, -72,47,-72, -69,-42,69, -18,23)),
    // Thunder: hand on the scabbard, a flat draw, point raised as a rod.
    QUICKDRAW(k(30,-61,6, -66,-51,18, -54,6,-13, 61,34),
              k(9,44,-12, -84,57,-42, -21,-6,32, 7,31),
              k(-4,64,-13, -101,68,-34, 15,-17,26, -5,32)),
    ROD(k(-7,12,-13, -180,23,-16, -36,-13,61, -50,11),
        k(27,-24,-12, -91,-31,-19, 33,-12,31, 17,33),
        k(34,-43,-8, -85,-44,-21, 55,20,15, 12,30)),
    // Verdant: sow by hand and draw roots up with both arms.
    SOW(k(-6,-29,12, -101,-31,-11, -130,43,10, 27,19),
        k(36,31,19, 13,34,-44, -46,-24,14, -32,34),
        k(30,49,15, 36,10,-63, -64,-49,12, -16,35)),
    BLOOM(k(35,0,0, -48,-7,5, -50,9,-6, 32,39),
          k(-19,0,0, -155,24,-41, -156,-24,40, -21,12),
          k(-11,0,0, -124,31,-69, -121,-33,72, -10,21)),
    // Hollow: turn away to leave the void open, cut from a crouch.
    UNRAVEL(k(-14,8,0, -135,37,-80, -133,-36,80, 23,21),
            k(18,0,0, -107,-45,24, -90,48,-29, 42,11),
            k(33,-18,6, -82,-58,31, -59,53,-24, 56,18)),
    WRAITH(k(33,61,-17, 22,52,-51, -56,-46,28, -13,32),
           k(27,-30,-18, -111,-54,-22, -25,41,58, 32,35),
           k(6,-58,-12, -135,-70,6, 17,18,44, 17,29)),
    // Starlit: mark a point overhead, then cast down from a turn.
    ZENITH(k(12,-15,-3, -52,12,-43, -173,0,16, 31,19),
           k(-24,9,9, -171,14,-15, -92,-29,51, -45,7),
           k(-18,22,12, -165,33,-30, -68,-42,57, -27,11)),
    COMET(k(-19,46,16, -165,45,-34, -84,-10,21, -20,14),
          k(46,-34,-16, -68,-39,-22, 37,-27,49, 24,34),
          k(41,-59,-17, -41,-62,-6, 52,-25,42, 37,32)),
    // Hourglass: wind and unwind the very same motion.
    WIND(k(0,-54,-8, -106,-55,-14, -91,4,32, 46,18),
         k(-8,5,0, -153,-5,9, -140,11,-5, -39,10),
         k(0,53,8, -102,60,-14, -67,42,24, -19,18)),
    UNWIND(k(0,53,8, -102,60,-14, -67,42,24, -19,18),
           k(-8,5,0, -153,-5,9, -140,11,-5, -39,10),
           k(0,-54,-8, -106,-55,-14, -91,4,32, 46,18)),
    // Crimson: a close hook followed by a wide scissor action.
    FANG(k(18,37,12, -48,58,-51, -104,-21,22, 43,27),
         k(31,-39,-9, -75,-52,17, -82,31,-14, 27,39),
         k(16,-55,-14, -114,-52,7, -55,52,-6, 32,34)),
    SCISSORS(k(14,-9,-12, -122,-44,11, -133,39,-5, 40,23),
             k(25,24,8, -74,54,-54, -65,-55,47, -4,32),
             k(-5,39,3, -96,69,-67, -80,-61,49, -12,27)),
    // Tide: row against the current, crest the wave, let it break.
    REEL(k(28,-18,-14, -94,-13,8, -88,19,-12, 8,31),
         k(-14,41,17, -50,51,-47, -71,-24,32, 46,24),
         k(-22,49,14, -32,54,-49, -51,-38,26, 42,19)),
    BREAKER(k(-13,-40,-17, -145,-49,11, -99,38,12, -24,21),
            k(26,26,23, -96,42,-44, -129,-41,51, 17,32),
            k(32,49,19, -51,66,-72, -152,-32,45, 36,27)),
    // Iron: hilt-first ram or a downward strike from a tight guard.
    RAM(k(4,29,0, -52,-26,16, -79,28,-18, 57,30),
        k(23,-26,-1, -74,-16,8, -92,0,3, 62,37),
        k(30,-30,-4, -67,-12,7, -90,8,-2, 70,34)),
    HAMMER(k(0,-26,0, -136,-12,13, -146,12,-13, -38,19),
           k(28,-2,0, -75,-2,6, -71,11,-6, 41,24),
           k(34,14,4, -54,18,4, -48,4,-2, 52,23)),
    // Dune: a low sliding crescent and a feint over the shoulder.
    SANDSKATE(k(37,52,-21, 14,61,-49, -103,24,9, 32,42),
              k(29,-17,26, -53,-1,-70, -80,-21,72, 18,44),
              k(14,-47,16, -79,-49,-54, -35,-17,50, 21,36)),
    MIRAGE(k(-22,-36,17, -157,-49,18, -37,6,41, -49,11),
           k(13,39,-14, -112,59,-22, -132,-26,33, 13,19),
           k(29,64,-14, -81,71,-23, -128,-7,41, 22,27)),
    // Echo: strike an invisible chime, then open both hands to resonate.
    CHIME(k(0,47,3, -137,57,-36, -97,1,6, 10,14),
          k(11,-8,0, -95,-23,-5, -91,14,-13, 15,25),
          k(-4,9,2, -115,7,-36, -106,-13,22, -13,21)),
    RESONATE(k(3,0,1, -92,-27,5, -97,26,-9, 21,23),
             k(-11,0,-6, -75,52,-75, -75,-52,75, -27,14),
             k(8,0,0, -33,41,-71, -33,-41,71, -22,21)),
    // Dawn: present the blade, then open a fan of light.
    SALUTE(k(14,-19,11, -85,-12,9, -94,27,-8, 78,26),
           k(-13,-4,-4, -154,-9,8, -152,11,-9, -38,9),
           k(-18,11,-9, -168,8,6, -127,-22,19, -41,14)),
    DAYBREAK(k(4,35,-14, -94,56,-60, -54,5,25, -28,19),
             k(-17,-24,-7, -122,-17,-21, -134,-26,42, -15,24),
             k(8,-49,-3, -123,-53,7, -97,-54,64, 10,31)),
    // Venom: folded, then a long stab, then snap the blade back.
    STING(k(23,50,-23, -132,58,-32, -63,-36,12, -46,35),
          k(41,-9,11, -101,-6,-5, 61,-41,39, -3,41),
          k(21,33,14, -58,31,-21, -79,-37,28, -11,33)),
    COIL(k(29,-47,-16, -84,-62,4, -122,42,-16, 33,35),
         k(-7,33,19, -137,41,-31, -73,-43,33, -24,21),
         k(19,52,17, -61,55,-43, -61,-57,44, 29,37));

    private final Pose chamber, impact, follow;

    SchoolGesture(Pose chamber,Pose impact,Pose follow) {
        this.chamber=chamber;
        this.impact=impact;
        this.follow=follow;
    }

    private static Joint joint(float x,float y,float z) {
        float d=(float)Math.PI/180;
        return new Joint(x*d,y*d,z*d);
    }

    private static Pose k(int x,int y,int z,int sx,int sy,int sz,int ox,int oy,int oz,int tilt,int stance) {
        return new Pose(1,joint(x,y,z),joint(-.26F*x,-.26F*y,-.35F*z),joint(sx,sy,sz),joint(ox,oy,oz),
            stance*(float)Math.PI/180,tilt);
    }

    /** Three whole-body poses shared with ordinary attacks in this style. */
    public Pose key(int index) {
        return switch(index) {
            case 0 -> chamber;
            case 1 -> impact;
            case 2 -> follow;
            default -> throw new IndexOutOfBoundsException(index);
        };
    }

    MasterTechniques.Primitive primitive(double reach) {
        // The shared timeline only needs keys. StrikeField resolves the actual shape.
        return new MasterTechniques.Primitive(name(),chamber,impact,follow,MasterTechniques.Shape.LANE,reach,1,1);
    }
}
