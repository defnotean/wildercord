package dev.wildercord.cast;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;

/** Committed sequences of the four vault keepers. The same beat clock
 * drives the model, the disturbed surfaces and the server. Actions which
 * depend on a live flood, rods, mirrors or roots stay with their owners. */
public final class KeeperDance {
    private KeeperDance() {}

    private static final EncounterPattern[] TIDE=new EncounterPattern[11];
    private static final EncounterPattern[] SKY=new EncounterPattern[11];
    private static final EncounterPattern[] STORM=new EncounterPattern[11];
    private static final EncounterPattern[] GROVE=new EncounterPattern[11];

    public static @Nullable EncounterPattern of(String keeper,int move) {
        if(move<=0 || move>=TIDE.length) return null;
        return switch(keeper) {
            case "tide_scribe" -> TIDE[move];
            case "star_eater" -> SKY[move];
            case "storm_conductor" -> STORM[move];
            case "root_guardian" -> GROVE[move];
            default -> null;
        };
    }

    static {
        // Cross the nibs at the original mark, then rake down the spine.
        TIDE[TideScribeRules.QUILLS]=action("split_nib",10,
            beat(19,MARK,draw().line(-5,-5,5,5,.79).line(5,-5,-5,5,.79),.78,DRAW)
                .pass(2,1.15).play("m1",Omen.QUILL),
            beat(14,START,draw().line(0,.45,0,15,.92).line(-4,1,-4,13,.58)
                .line(4,1,4,13,.58),.83,LEFT).pass(-3.25,-1.06).play("m4",Omen.INK));
        // Ink closes like the two valves of a shell. Blind only on the central jet.
        TIDE[TideScribeRules.INK]=action("sepia_valves",14,
            beat(15,START,draw().fan(0,0,-53,1.4,8,32).fan(0,0,53,1.4,8,32),.69,DRAW)
                .pass(0,-.85).play("m5",Omen.INK),
            beat(15,START,draw().fan(0,0,0,.4,10.2,24),1.16,REPEL)
                .pass(0,2.47).play("m8",Omen.SURGE));
        TIDE[TideScribeRules.PAGES]=action("paper_gyre",9,
            beat(18,START,draw().ring(0,0,3,6),.91,RIGHT)
                .pass(1.3,0).play("m6",Omen.FOLIO),
            beat(13,START,draw().high().spokes(0,0,6,30,1.2,9.5,.82),.71,LEFT)
                .pass(-1.3,1.3).play("m3",Omen.QUILL),
            beat(13,START,draw().floor().spokes(0,0,6,0,2.32,11,1.04),.78,LAUNCH)
                .pass(-1.3,-1.3).play("m2",Omen.FOLIO));
        // Jump the shoals, or get underneath both breakers in a flooded pit.
        TIDE[TideScribeRules.BREAKER]=action("backwash",11,
            beat(17,MARK,draw().floor().ring(0,0,2.35,5.6),.84,DRAW)
                .pass(0,1.47).play("m7",Omen.TIDE),
            beat(16,MARK,draw().floor().circle(0,0,2.38).ring(0,0,5.86,9.45),.98,LAUNCH)
                .pass(0,-1.47).play("m9",Omen.BREACH));

        // A five-lobed shockfront changes height as it turns inside out.
        SKY[StarEaterRules.NOVA]=action("star_corona",13,
            beat(18,START,draw().floor().spokes(0,0,5,0,1.5,12,1.36)
                .circle(0,0,2.1),.68,LAUNCH).play("m4",Omen.STAR),
            beat(15,START,draw().high().ring(0,0,3.5,11.3),.76,DRAW).play("m9",Omen.ECLIPSE),
            beat(14,START,draw().floor().spokes(0,0,5,36,1.43,12,1.36)
                .circle(0,0,2.1),.7,REPEL).play("m1",Omen.CRYSTAL));
        // Sink the first two orbits and break open the hollow center.
        SKY[StarEaterRules.HORIZON]=action("event_horizon",19,
            beat(21,MARK,draw().ring(0,0,4.46,8.63),.51,DRAW)
                .pass(0,1.36).play("m8",Omen.ECLIPSE),
            beat(15,MARK,draw().ring(0,0,1.8,4.48),.62,DRAW)
                .pass(-1.63,.3).play("m6",Omen.RIFT),
            beat(17,MARK,draw().circle(0,0,2.36).spokes(0,0,5,0,2,10,.68),1.16,REPEL)
                .pass(1.63,-1.66).play("m3",Omen.METEOR));
        SKY[StarEaterRules.LASH]=action("broken_constellation",19,
            beat(14,START,draw().fan(0,0,-54,.3,4.74,99),.97,RIGHT)
                .pass(-.81,.73).play("m10",Omen.CRYSTAL),
            beat(13,FOOT,draw().fan(0,0,103,.52,5.81,97),.94,LEFT)
                .pass(1.54,-.64).play("m2",Omen.STAR));

        // The wing pipes take turns on either side of the podium.
        STORM[StormConductorRules.CRESCENDO]=action("ascending_thirds",12,
            beat(19,ARENA,draw().floor().ring(0,0,2,4.9),.58,REPEL)
                .play("m2",Omen.STATIC),
            beat(14,ARENA,draw().floor().ring(0,0,4.9,8.2),.72,REPEL)
                .play("m9",Omen.STORM),
            beat(12,ARENA,draw().high().ring(0,0,8.2,12.6).floor().circle(0,0,3.6),1.04,LAUNCH)
                .play("m6",Omen.BELL));
        STORM[StormConductorRules.STACCATO]=action("syncopation",11,
            beat(15,MARK,draw().circle(-2,0,1.55).circle(2,0,1.55),.64,RIGHT)
                .pass(.85,0).play("m3",Omen.STATIC),
            beat(11,MARK,draw().line(-3.4,0,3.4,0,1.13).circle(0,2.1,1.28),.68,LEFT)
                .pass(-1.7,0).play("m8",Omen.STORM),
            beat(13,RETARGET,draw().circle(0,0,1.57).floor().spokes(0,0,4,45,1.55,4.6,.55),.98,REPEL)
                .pass(.85,0).play("m1",Omen.STATIC));
        STORM[StormConductorRules.GALE]=action("crosswinds",12,
            beat(16,START,draw().high().fan(0,0,-63,.8,10,68),.93,RIGHT)
                .pass(-1.81,.32).play("m5",Omen.GALE),
            beat(12,START,draw().high().fan(0,0,63,.8,10,68),.93,LEFT)
                .pass(3.62,0).play("m7",Omen.GALE),
            beat(14,START,draw().floor().line(0,.9,0,11.4,1.45),.56,LAUNCH)
                .pass(-1.81,-.32).play("m2",Omen.STORM));
        STORM[StormConductorRules.DISCHARGE]=action("short_circuit",8,
            beat(16,ARENA,draw().spokes(0,0,6,0,2.4,7.6,.7),.54,DRAW)
                .play("m4",Omen.STATIC),
            beat(16,ARENA,draw().circle(0,0,3.8).floor().spokes(0,0,6,30,3.71,6.6,.64),1.04,REPEL)
                .play("m6",Omen.STORM));
        STORM[StormConductorRules.ROLL]=action("thunderclap",10,
            beat(19,ARENA,draw().floor().line(-7,-9,-7,9,2.14).line(7,-9,7,9,2.14),.68,DRAW)
                .play("m9",Omen.STORM),
            beat(13,ARENA,draw().floor().line(-3.22,-10,-3.22,10,1.65).line(3.22,-10,3.22,10,1.65),.73,DRAW)
                .play("m10",Omen.STORM),
            beat(13,ARENA,draw().line(0,-12,0,12,1.65).high().line(-11,0,11,0,1.72),.92,REPEL)
                .play("m8",Omen.BELL));

        // The load shifts into the forward claw before the other arm
        // whips back. An empty pair of swings leaves the binding buried.
        GROVE[RootGuardianRules.LASH]=action("willow_hook",9,
            beat(17,START,draw().fan(0,0,-62,1.05,6.4,71),.72,RIGHT)
                .pass(-1.04,.32).play("m2",Omen.BRIAR),
            beat(16,FOOT,draw().high().fan(0,0,64,1.22,6.56,71)
                .floor().circle(1.37,2.67,1.44),.86,LEFT)
                .pass(1.41,.34).play("m5",Omen.BLOOM));
        GROVE[RootGuardianRules.THORNS]=action("thorn_rosette",13,
            beat(19,START,draw().spokes(0,0,4,45,1.56,10,.87),.72,DRAW)
                .play("m6",Omen.BRIAR),
            beat(13,START,draw().floor().ring(0,0,3.29,6.58),.64,LAUNCH)
                .play("m1",Omen.FAULT),
            beat(16,START,draw().spokes(0,0,4,0,2.8,10,.86).circle(0,0,2.88),.94,REPEL)
                .play("m7",Omen.BRIAR));
    }
}
