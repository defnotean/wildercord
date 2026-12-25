package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.aura.world.FrostWyrmlingRules.*;

/** Four ways of breaking the ice, with extra finishes once the shell cracks. */
public final class Glacier {
    private Glacier(){}
    private static final EncounterPattern[][] SCORES=new EncounterPattern[2][SHELL+1];

    static {
        for(int i=0;i<2;i++){
            var rows=SCORES[i];
            boolean fury=i!=0;

            var hook=beat(fury?13:17,START,draw().fan(0,0,-37,.4,4.75,54),.69,RIGHT)
                .pass(-1.2,1.18).play("m8",Omen.JAWS);
            var jaws=beat(14,START,draw().line(-1.2,1,1.6,5.75,1.26).circle(1.6,5.75,1.49),.93,DRAW)
                .pass(1.86,1.52).play("m4",Omen.ICE);
            rows[BITE]=fury?action("wolf_moon",8,hook,jaws,
                beat(15,MARK,draw().circle(0,0,2.28),.58,LAUNCH)
                    .pass(-.48,-.6).play("m11",Omen.CRYSTAL))
                :action("crossbite",8,hook,jaws);

            var flick=beat(fury?14:19,START,draw().floor().fan(0,0,180,.53,6.48,126),.89,RIGHT)
                .pass(.43,.7).play("m5",Omen.ICE);
            var sleet=beat(14,FOOT,draw().high().fan(0,0,-12,.56,8.25,72),.6,REPEL)
                .pass(-.8,0).play("m13",Omen.GALE);
            rows[TAIL]=fury?action("frozen_wake",8,flick,sleet,
                beat(14,START,draw().line(-4.9,-5.8,0,-1.4,1.2).line(4.9,-5.8,0,-1.4,1.2),.64,LAUNCH)
                    .play("m16",Omen.CRYSTAL))
                :action("snow_plume",9,flick,sleet);

            var pull=beat(fury?13:18,START,draw().fan(0,0,0,2.3,9.8,52),.48,DRAW)
                .pass(0,-.7).play("m14",Omen.GALE);
            var shelter=beat(14,START,draw().line(-.58,0,-4.14,9,1.51).line(.58,0,4.14,9,1.51),.55,LAUNCH)
                .pass(0,1.45).play("m6",Omen.STORM);
            var gust=beat(13,START,draw().high().line(0,0,0,11,2.55),.75,REPEL)
                .pass(0,1.02).play("m7",Omen.GALE);
            rows[GALE]=fury?action("whiteout",7,pull,shelter,gust,
                beat(14,START,draw().floor().ring(0,0,3,10.3),.57,REPEL)
                    .pass(0,-1.12).play("m9",Omen.ICE))
                :action("downburst",8,pull,shelter,gust);
        }
        // Plant two six-pointed stars, half a spoke apart. The last impact
        // leaves a safe path between the crown and the broken centre.
        SCORES[1][LANCES]=action("winter_court",10,
            beat(21,START,draw().spokes(0,0,6,0,1.6,13,.85),.92,LAUNCH)
                .play("m11",Omen.CRYSTAL),
            beat(17,START,draw().spokes(0,0,6,30,1.6,13,.85),.76,LAUNCH)
                .play("m8",Omen.ICE),
            beat(16,START,draw().circle(0,0,3.6).ring(0,0,7.2,10.4),.71,REPEL)
                .play("m16",Omen.CRYSTAL));
    }

    public static @Nullable EncounterPattern of(int move,boolean fierce) {
        return move<0 || move>SHELL?null:SCORES[fierce?1:0][move];
    }
}
