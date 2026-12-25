package dev.wildercord.monster;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.monster.GiantRules.Bramble;
import dev.wildercord.monster.GiantRules.Kind;
import dev.wildercord.monster.GiantRules.Matriarch;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.Omen.*;
import static dev.wildercord.combat.StrikeField.draw;

/** Fifteen sequences, each extended by a third beat at half health.
 * No target correction between the first warning and the corresponding hit. */
public final class GiantArts {
    private GiantArts() {}

    private static final EncounterPattern[][][] FORMS=new EncounterPattern[Kind.values().length][2][];
    static {
        for(int p=0;p<2;p++) {
            FORMS[Kind.ELDER.ordinal()][p]=tree(p>0);
            FORMS[Kind.COLOSSUS.ordinal()][p]=furnace(p>0);
            FORMS[Kind.MATRIARCH.ordinal()][p]=pride(p>0);
        }
    }

    public static @Nullable EncounterPattern of(Kind kind,int move,boolean roused) {
        var forms=FORMS[kind.ordinal()][roused?1:0];
        return move>=0 && move<forms.length ? forms[move] : null;
    }

    private static EncounterPattern[] tree(boolean awake) {
        var a=new EncounterPattern[Bramble.MOVES];

        // A fork grows out of the first footprint. The trunk slams
        // between its arms, then the old footprint produces a rosette.
        var fork=beat(awake?21:29,MARK,draw().floor().line(-4.6,-5,0,2,1.07)
            .line(4.6,-5,0,2,1.07),.79,LAUNCH).play("m13",WILLOW);
        var bole=beat(17,MARK,draw().line(0,-4.6,0,4.6,1.38),.89,REPEL).play("m14",BRIAR);
        a[Bramble.PAIR]=awake?action("mother_root",19,fork,bole,
            beat(16,MARK,draw().spokes(0,0,5,33,1.5,6.6,.9),.71,DRAW).play("m15",TAIGA))
            :action("braided_roots",23,fork,bole);

        // The bells' high notes can be ducked. The bass lifts the turf.
        var treble=beat(awake?19:25,START,draw().high().ring(0,0,4,11.6),.68,DRAW).play("m16",CHIME);
        var reply=beat(18,START,draw().floor().ring(0,0,1,5.95),.88,LAUNCH).play("m17",WILLOW);
        a[Bramble.FLOW]=awake?action("sundown_peal",22,treble,reply,
            beat(17,START,draw().high().ring(0,0,2.81,10),.82,REPEL).play("m18",CHIME))
            :action("dawn_peal",25,treble,reply);

        var rake=beat(awake?17:23,START,draw().fan(0,0,-34,1.36,8.64,52),.81,RIGHT).play("m19",BRIAR);
        var scythe=beat(16,START,draw().floor().fan(0,0,45,.6,9.42,65),.82,LEFT).play("m20",WILLOW);
        a[Bramble.REACH]=awake?action("hedge_cutter",17,rake,scythe,
            beat(15,START,draw().line(-5.2,4.1,5.2,4.1,1.45),.76,DRAW).play("m21",WILLOW))
            :action("thorn_shears",21,rake,scythe);

        var pod=beat(awake?22:31,MARK,draw().circle(-2.31,0,2.62).circle(2.31,0,2.62),.88,DROP).play("m22",SPORE);
        var seed=beat(17,RETARGET,draw().floor().circle(0,0,2.76),.73,LAUNCH).play("m23",BLOOM);
        a[Bramble.VOLLEY]=awake?action("wind_sown",17,pod,seed,
            beat(19,MARK,draw().high().ring(0,0,1.95,6.48),.81,NONE).play("m24",SPORE))
            :action("catkins",18,pod,seed);

        var light=beat(awake?19:25,START,draw().spokes(0,0,5,13,1.2,9.2,1.12),.69,DRAW).play("m25",LANTERN);
        var turn=beat(18,START,draw().spokes(0,0,5,49,1.2,9.2,1.12),.78,DRAW).play("m26",LANTERN);
        a[Bramble.TURN]=awake?action("heartwood",21,light,turn,
            beat(19,START,draw().floor().circle(0,0,5.03),.92,REPEL).play("m27",WILLOW))
            :action("grove_wake",23,light,turn);
        return a;
    }

    private static EncounterPattern[] furnace(boolean hot) {
        var a=new EncounterPattern[Bramble.MOVES];
        var hammer=beat(hot?19:28,START,draw().circle(2.11,3.69,2.56),.89,LEFT).play("m13",ANVIL);
        var returnBlow=beat(17,START,draw().circle(-2.18,3.37,2.68),.81,RIGHT).play("m14",ANVIL);
        a[Bramble.PAIR]=hot?action("drop_forge",22,hammer,returnBlow,
            beat(18,START,draw().floor().ring(0,2.8,1.59,6.51),.74,LAUNCH).play("m15",CALDERA))
            :action("twin_press",25,hammer,returnBlow);

        var split=beat(hot?20:27,START,draw().floor().line(-2.41,0,-2.41,13.7,1.43)
            .line(2.41,0,2.41,13.7,1.43),.76,NONE).play("m16",MAGMA);
        var fill=beat(16,START,draw().line(0,0,0,13.7,1.62),.85,LAUNCH).play("m17",VENT);
        a[Bramble.FLOW]=hot?action("slag_channel",16,split,fill,
            beat(16,RETARGET,draw().floor().line(-4.66,0,4.66,0,1.52),.79,REPEL).play("m18",MAGMA))
            :action("runnels",19,split,fill);

        var l=beat(hot?18:24,START,draw().line(.8,.55,1.41,9.3,1.76),.8,LEFT)
            .pass(.48,1.71).play("m19",RIVET);
        var r=beat(16,FOOT,draw().line(-1.73,-.13,-1.05,9.72,1.76),.74,RIGHT)
            .pass(-.48,1.73).play("m20",RIVET);
        a[Bramble.REACH]=hot?action("stamp_mill",16,l,r,
            beat(18,FOOT,draw().fan(0,0,0,1.24,8.61,37),.9,REPEL)
                .pass(0,1.18).play("m21",CALDERA))
            :action("pistons",19,l,r);

        var flare=beat(hot?25:32,MARK,draw().circle(0,0,2.94),.79,DROP).play("m22",FLUE);
        var shatter=beat(17,MARK,draw().floor().spokes(0,0,6,5,1.77,7.26,1.17),.81,REPEL).play("m23",SLAG);
        a[Bramble.VOLLEY]=hot?action("cinder_rain",16,flare,shatter,
            beat(18,RETARGET,draw().circle(0,0,2.81),.78,LAUNCH).play("m24",CALDERA))
            :action("volcanic_bomb",18,flare,shatter);

        var axle=beat(hot?18:24,START,draw().high().fan(0,0,64,1.08,7.26,100),.8,DRAW).play("m25",RIVET);
        var wheel=beat(16,START,draw().high().fan(0,0,-84,1.48,8.42,111),.81,REPEL).play("m26",RIVET);
        a[Bramble.TURN]=hot?action("millstone",16,axle,wheel,
            beat(14,START,draw().floor().circle(0,0,6.57),.83,LAUNCH).play("m27",FAULT))
            :action("grinding_wheel",22,axle,wheel);
        return a;
    }

    private static EncounterPattern[] pride(boolean hunting) {
        var a=new EncounterPattern[Matriarch.MOVES];
        var hook=beat(hunting?16:21,START,draw().fan(0,0,-35,1,5.45,50),.78,RIGHT)
            .pass(-.7,.55).play("m11",CLAW);
        var rip=beat(14,FOOT,draw().fan(0,0,39,.6,5.21,58),.78,LEFT)
            .pass(.78,.4).play("m12",CLAW);
        a[Matriarch.HOOK]=hunting?action("snow_sickle",16,hook,rip,
            beat(15,FOOT,draw().floor().fan(0,0,0,0,6.2,75),.75,LAUNCH).play("m13",HOARFROST))
            :action("snow_hook",17,hook,rip);

        // A slalom to the inside of an icy zigzag. The marks stay in
        // world space even if the body catches a snowbank on the way.
        var dash=beat(hunting?17:24,START,draw().line(0,1,3.35,5.39,1.56),.74,RIGHT)
            .pass(2.6,3.06).play("m14",HOARFROST);
        var cut=beat(15,START,draw().line(3.35,5.39,-2.88,9.43,1.51),.83,LEFT)
            .pass(-4.6,3.15).play("m15",CLAW);
        a[Matriarch.MIRROR]=hunting?action("mirror_shards",17,dash,cut,
            beat(16,START,draw().floor().line(-2.88,9.43,0,1,1.58),.84,LAUNCH)
                .pass(1.8,-3).play("m16",ICE))
            :action("mirror_bound",19,dash,cut);

        var curl=beat(hunting?17:23,START,draw().floor().ring(0,0,2,7.49),.81,DRAW).play("m17",HOARFROST);
        var crest=beat(16,START,draw().high().circle(0,0,6.71),.77,REPEL).play("m18",ICE);
        a[Matriarch.CURL]=hunting?action("drifting_snow",16,curl,crest,
            beat(14,MARK,draw().floor().circle(0,0,3.55),.83,LAUNCH).play("m13",CLAW))
            :action("crosswind",18,curl,crest);

        var hail=beat(hunting?20:28,MARK,draw().circle(0,0,2.27),.77,DROP).play("m19",CRYSTAL);
        var star=beat(16,MARK,draw().spokes(0,0,7,14,1.32,7.31,.89),.77,REPEL).play("m20",ICE);
        a[Matriarch.CROWN]=hunting?action("frozen_sunrise",17,hail,star,
            beat(16,MARK,draw().spokes(0,0,7,39.7,0,6.9,.79),.82,NONE).play("m24",HOARFROST))
            :action("crown_fall",19,hail,star);

        var run=beat(hunting?16:22,START,draw().line(0,.35,0,9.8,1.18),.8,REPEL)
            .pass(0,3.2).play("m21",HOARFROST);
        var flurry=beat(15,FOOT,draw().fan(0,0,13,.88,6.11,48),.72,RIGHT)
            .pass(1.36,.87).play("m22",CLAW);
        a[Matriarch.PURSUIT]=hunting?action("whiteout",15,run,
            beat(15,FOOT,draw().fan(0,0,-37,.88,6.41,63),.77,LEFT).pass(-1.36,.87).play("m23",CLAW),
            beat(17,RETARGET,draw().floor().ring(0,0,.88,4.81),.81,LAUNCH).play("m25",HOARFROST))
            :action("frozen_pursuit",18,run,flurry);
        return a;
    }
}
