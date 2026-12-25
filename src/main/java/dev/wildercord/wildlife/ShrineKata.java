package dev.wildercord.wildlife;

import dev.wildercord.cast.MoveDeck;
import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.wildlife.ShrineCatRules.Variant;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.Omen.*;
import static dev.wildercord.combat.StrikeField.draw;

/** A cat's four floor sequences, with a third response once the second
 * half begins. The high bit of the zero-based selection is frozen at
 * commitment, so damage taken mid-swing cannot change a warning. */
public final class ShrineKata {
    private ShrineKata() {}
    private static final int[] ID={1,2,3,4};
    private static final EncounterPattern[][] FORMS=new EncounterPattern[4][9];

    static {
        // Yuki. Pin an opening with the lifted paw, then sweep the
        // displaced leaves back through it. Paper tears in a crosswind.
        var y=FORMS[Variant.YUKI.id];
        var press=beat(24,START,draw().fan(0,0,-36,.47,5.87,53),.61,RIGHT).pass(-.65,.7).play("m1",PAPER);
        var toss=beat(17,FOOT,draw().floor().fan(0,0,42,.42,6.14,62),.7,LAUNCH).play("m2",PAPER);
        y[1]=action("raised_paw",18,press,toss);
        y[5]=action("temple_sentry",16,press,toss,
            beat(17,START,draw().high().fan(0,0,0,1.7,7.9,71),.63,REPEL).play("m3",PAPER));

        var spring=beat(23,START,draw().line(0,.18,-2.1,7.72,1.37),.62,LEFT)
            .pass(-1.67,2.89).play("m4",PAPER);
        var whisker=beat(18,FOOT,draw().line(-2.14,3.8,5.11,2,1.24),.74,DRAW)
            .pass(1.6,1.1).play("m5",GALE);
        y[2]=action("whisker_cut",18,spring,whisker);
        y[6]=action("tabby_guard",17,spring,whisker,
            beat(15,FOOT,draw().high().ring(0,0,.88,5.12),.72,REPEL).play("m6",PAPER));

        var scroll=beat(25,MARK,draw().floor().line(-4.11,-3,4.08,3,1.43),.72,LEFT).play("m7",PAPER);
        var tear=beat(18,MARK,draw().line(-3.9,4,3.91,-4,1.39),.78,RIGHT).play("m8",PAPER);
        y[3]=action("torn_paper",21,scroll,tear);
        y[7]=action("folded_prayer",18,scroll,tear,
            beat(17,MARK,draw().floor().circle(0,0,2.81),.66,LAUNCH).play("m9",GALE));

        var bind=beat(24,MARK,draw().ring(0,0,1.55,5.23),.68,DRAW).play("m10",PAPER);
        var snap=beat(19,RETARGET,draw().circle(0,0,2.38),.64,REPEL).play("m11",PAPER);
        y[4]=action("woven_shrine",20,bind,snap);
        y[8]=action("shide_knot",17,bind,snap,
            beat(18,MARK,draw().spokes(0,0,4,45,1.45,6.71,1.09),.74,LEFT).play("m12",PAPER));

        // Odie. The cat stays close to his hearth. Advance through
        // cooling bands of embers and follow the gaps in the sun rays.
        var o=FORMS[Variant.ODIE.id];
        var inhale=beat(28,START,draw().high().ring(0,0,2.38,7.92),.66,DRAW).play("m1",HEARTH);
        var sleep=beat(19,START,draw().floor().circle(0,0,4.71),.74,LAUNCH).play("m2",HEARTH);
        o[1]=action("drowsy_purr",21,inhale,sleep);
        o[5]=action("sunbeam_loaf",19,inhale,sleep,
            beat(17,START,draw().floor().ring(0,0,3.3,7.96),.66,REPEL).play("m3",HEARTH));

        var east=beat(24,START,draw().fan(0,0,-48,.8,8.55,54),.68,RIGHT).play("m4",HEARTH);
        var west=beat(18,START,draw().fan(0,0,48,.8,8.55,54),.66,LEFT).play("m5",HEARTH);
        o[2]=action("hearth_roll",22,east,west);
        o[6]=action("red_scarf",18,east,west,
            beat(16,START,draw().high().fan(0,0,0,0,9.17,40),.77,REPEL).play("m6",HEARTH));

        var hearth=beat(28,MARK,draw().circle(-1.68,0,2.08),.76,DROP).play("m7",HEARTH);
        var ladle=beat(17,MARK,draw().circle(1.68,.45,2.32),.68,DROP).play("m8",HEARTH);
        o[3]=action("hot_coals",19,hearth,ladle);
        o[7]=action("banked_fire",18,hearth,ladle,
            beat(18,MARK,draw().floor().ring(0,0,1.41,5.7),.67,LAUNCH).play("m9",HEARTH));

        var rays=beat(26,MARK,draw().spokes(0,0,6,11,1.36,7.4,.87),.74,NONE).play("m10",HEARTH);
        var wheel=beat(19,MARK,draw().spokes(0,0,6,41,1.36,7.4,.85),.73,NONE).play("m11",HEARTH);
        o[4]=action("sunwheel",23,rays,wheel);
        o[8]=action("high_noon",19,rays,wheel,
            beat(17,MARK,draw().circle(0,0,2.91),.8,REPEL).play("m12",HEARTH));

        // Freya. A note high enough to duck, a silent center and
        // petals displaced by a swinging bell. The repeats change height.
        var f=FORMS[Variant.FREYA.id];
        var low=beat(22,START,draw().floor().circle(0,0,6.18),.7,LAUNCH).play("m1",SUZU);
        var high=beat(17,START,draw().high().circle(0,0,8.1),.61,REPEL).play("m2",CHIME);
        f[1]=action("bell_lesson",18,low,high);
        f[5]=action("bell_verse",16,low,high,
            beat(18,START,draw().floor().ring(0,0,2.52,8.1),.71,DRAW).play("m3",SUZU));

        var pull=beat(20,START,draw().high().line(-5.3,1.21,4.84,5.13,1.51),.68,RIGHT).play("m4",SUZU);
        var push=beat(14,START,draw().high().line(5.3,1.21,-4.84,5.13,1.51),.68,LEFT).play("m5",SUZU);
        f[2]=action("swinging_suzu",18,pull,push);
        f[6]=action("silver_return",18,pull,push,
            beat(18,START,draw().floor().line(.05,1,.05,9.85,1.43),.8,LAUNCH).play("m6",SUZU));

        var bloom=beat(25,MARK,draw().floor().circle(0,0,2.86),.64,LAUNCH).play("m7",SUZU);
        var echo=beat(17,MARK,draw().high().ring(0,0,1.95,6.3),.76,DRAW).play("m8",SUZU);
        f[3]=action("sakura_bell",19,bloom,echo);
        f[7]=action("petal_cascade",16,bloom,echo,
            beat(18,RETARGET,draw().floor().circle(0,0,2.87),.78,LAUNCH).play("m9",SUZU));

        var two=beat(26,MARK,draw().ring(2.82,0,1.27,3.35).ring(-2.82,0,1.27,3.35),
            .74,REPEL).play("m10",SUZU);
        var beatBack=beat(16,MARK,draw().circle(2.82,0,1.57).circle(-2.82,0,1.57),.77,DROP).play("m11",SUZU);
        f[4]=action("silver_tassels",20,two,beatBack);
        f[8]=action("shrine_chorus",18,two,beatBack,
            beat(17,MARK,draw().high().line(-6,0,6,0,2.11),.78,REPEL).play("m12",CHIME));

        // Kuro never warps into a player. Follow the cloth through a
        // crossing. His next pass can cut across his previous position.
        var k=FORMS[Variant.KURO.id];
        var first=beat(18,START,draw().line(-1.82,.64,1.9,5.25,1.38),.65,RIGHT)
            .pass(1.73,2.96).play("m1",NIGHTFALL);
        var second=beat(15,START,draw().line(2.15,1.22,-2.15,5.96,1.34),.66,LEFT)
            .pass(-3.24,.77).play("m2",NIGHTFALL);
        k[1]=action("notched_cross",16,first,second);
        k[5]=action("roof_walker",13,first,second,
            beat(15,START,draw().line(-1.85,5.7,1.71,6.93,1.63),.69,REPEL)
                .pass(1.97,1.85).play("m3",NIGHTFALL));

        var lash=beat(19,START,draw().floor().fan(0,0,-49,.6,6.3,83),.7,DRAW).play("m4",NIGHTFALL);
        var hem=beat(16,START,draw().high().fan(0,0,59,.9,6.89,79),.72,RIGHT).play("m5",NIGHTFALL);
        k[2]=action("violet_sleeve",15,lash,hem);
        k[6]=action("moon_cloak",15,lash,hem,
            beat(15,START,draw().floor().circle(0,0,4.29),.82,LAUNCH).play("m6",NIGHTFALL));

        var shadow=beat(20,START,draw().line(0,.55,0,10.3,1.04),.7,REPEL)
            .pass(.02,4.11).play("m7",NIGHTFALL);
        var returnPath=beat(16,FOOT,draw().fan(0,0,0,.24,6.97,49),.77,LEFT)
            .pass(-2.23,1.73).play("m8",NIGHTFALL);
        k[3]=action("night_dash",15,shadow,returnPath);
        k[7]=action("long_shadow",15,shadow,returnPath,
            beat(15,FOOT,draw().fan(0,0,137,1,7.04,64),.76,REPEL)
                .pass(1.9,-3.37).play("m9",NIGHTFALL));

        var eyes=beat(21,MARK,draw().line(-5,2.4,.5,-.13,1.13)
            .line(5,2.4,-.5,-.13,1.13),.66,DRAW).play("m10",NIGHTFALL);
        var moon=beat(16,MARK,draw().ring(0,0,1.93,5.15),.77,LAUNCH).play("m11",NIGHTFALL);
        k[4]=action("cat_eyes",16,eyes,moon);
        k[8]=action("roof_eclipse",15,eyes,moon,
            beat(16,RETARGET,draw().circle(0,0,2.41),.78,REPEL).play("m12",NIGHTFALL));
    }

    public static @Nullable EncounterPattern of(Variant house,int action) {
        return action<1 || action>8 ? null : FORMS[house.id][action];
    }
    public static boolean late(int action){return action>=5 && action<=8;}
    static int base(int action){return late(action)?action-4:action;}

    static int choose(Variant house,MoveDeck deck,double distance,boolean late,double roll) {
        if(distance>19 || distance<0 || !Double.isFinite(distance))return 0;
        double[] weights=switch(house) {
            case YUKI -> new double[]{distance<=5.1?5:0,distance<=7.5?3:0,2,2};
            case ODIE -> new double[]{distance<=7.8?4:0,distance<=8.5?3:0,3,2};
            case FREYA -> new double[]{distance<=7.1?4:0,distance<=5.5?4:0,2,3};
            case KURO -> new double[]{distance<=6?4:0,distance<=5?4:0,distance<=10?5:0,3};
        };
        int slot=deck.pick(ID,weights,roll);
        return slot<1 || slot==deck.last()?0:slot+(late?4:0);
    }
}
