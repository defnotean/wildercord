package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;

/** Physical steps and secondary hazards share a clock with each creature's
 * rig. The first tell distinguishes fast follow-ups on remote clients. */
public final class WildDance {
    private WildDance() {}

    private static final EncounterPattern[][] TOMB=new EncounterPattern[3][14];
    private static final EncounterPattern[][] GLADE=new EncounterPattern[2][21];

    static {
        for(int speed=0;speed<3;speed++) {
            int t=speed==0?SwordTombRules.WINDUP:speed==1?SwordTombRules.ROUSED_WINDUP:SwordTombRules.CHAIN_WINDUP;
            TOMB[speed][SwordTombRules.SWEEP]=action("spade_and_shroud",9,
                beat(t,START,draw().fan(0,0,-36,.64,5.15,68),.97,RIGHT)
                    .pass(-.81,1.26).play("m1",Omen.BONE),
                beat(15,FOOT,draw().floor().fan(0,0,67,1.08,5.47,68),.78,LEFT)
                    .pass(1.29,-.57).play("m9",Omen.CHAIN));
            TOMB[speed][SwordTombRules.THRUST]=action("burial_trench",11,
                beat(t,START,draw().line(0,.21,0,7.4,.83),.94,REPEL)
                    .pass(0,2.54).play("m2",Omen.FAULT),
                beat(15,START,draw().line(-1.32,1,-1.32,6.7,.63)
                    .line(1.32,1,1.32,6.7,.63),.66,DRAW)
                    .pass(0,-1.9).play("m8",Omen.BONE));
            TOMB[speed][SwordTombRules.HEEL]=action("undertakers_turn",9,
                beat(16,START,draw().floor().fan(0,0,180,.66,4.7,104),.98,RIGHT)
                    .play("m9",Omen.CHAIN),
                beat(14,START,draw().high().fan(0,0,0,1,5.23,91),.91,LEFT)
                    .play("m1",Omen.SHADE));
            TOMB[speed][SwordTombRules.RITE]=action("wake_the_rows",8,
                beat(19,START,draw().ring(0,0,3.46,6.63),.71,DRAW)
                    .play("m12",Omen.SHADE),
                beat(17,START,draw().circle(0,0,3.49).floor().spokes(0,0,6,0,3.43,9,.75),1.16,LAUNCH)
                    .play("m7",Omen.BONE));
        }
        for(int heat=0;heat<2;heat++) {
            boolean wild=heat>0;
            GLADE[heat][AshenStagRules.TOSS]=action("scorched_tines",9,
                beat(wild?13:17,START,draw().line(-1.44,.82,-.5,4.6,.72).line(1.44,.82,.5,4.6,.72),.58,DRAW)
                    .pass(0,.92).play("m12",Omen.ASH),
                beat(wild?12:16,FOOT,draw().fan(0,0,0,.37,3.73,36),.94,LAUNCH)
                    .pass(0,.95).play("m4",Omen.CINDER));
            GLADE[heat][AshenStagRules.BUCK]=action("coal_kick",8,
                beat(wild?13:16,START,draw().circle(-.78,-2.32,1.1).circle(.78,-2.32,1.1),.97,REPEL)
                    .play("m5",Omen.FAULT),
                beat(wild?12:15,START,draw().floor().fan(0,0,180,2.86,6.75,wild?55:41),.54,LAUNCH)
                    .pass(0,1.27).play("m17",Omen.CINDER));
            GLADE[heat][AshenStagRules.REAR]=action("split_hoof",12,
                beat(wild?15:20,START,draw().circle(-.93,2.44,1.46).circle(.93,2.44,1.46),.86,REPEL)
                    .pass(0,.68).play("m6",Omen.FAULT),
                beat(14,START,draw().floor().ring(0,2.44,2.49,6.42),.59,LAUNCH)
                    .play("m19",Omen.SLAG),
                beat(15,START,draw().floor().ring(0,2.44,6.42,10.23)
                    .fan(0,2.44,0,0,2.5,wild?135:76),.63,LAUNCH)
                    .play("m13",Omen.CINDER));
        }
    }

    public static @Nullable EncounterPattern tomb(int move,int tell) {
        int speed=tell==SwordTombRules.CHAIN_WINDUP?2:tell==SwordTombRules.ROUSED_WINDUP?1:0;
        return move>=0 && move<TOMB[speed].length?TOMB[speed][move]:null;
    }

    public static @Nullable EncounterPattern glade(int move,boolean kindled) {
        return move>=0 && move<GLADE[0].length?GLADE[kindled?1:0][move]:null;
    }
}
