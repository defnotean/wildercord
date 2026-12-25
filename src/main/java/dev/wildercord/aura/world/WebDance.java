package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.aura.world.HollowMatronRules.*;

/** Hinged mandibles, a pair of scythes and barbs fired from the abdomen. */
public final class WebDance {
    private WebDance(){}
    private static final EncounterPattern[][] SCORES=new EncounterPattern[2][ROUSE+1];
    static {
        for(int i=0;i<2;i++){
            var rows=SCORES[i];
            boolean rage=i>0;

            var feint=beat(rage?14:18,START,draw().line(-2.35,.54,-1.11,4.91,.91)
                .line(2.35,.54,1.11,4.91,.91),.55,DRAW).pass(0,.97).play("m16",Omen.GOSSAMER);
            var snap=beat(14,START,draw().line(0,.64,0,5.68,1.17).circle(0,4.1,1.69),.95,REPEL)
                .pass(0,1.74).play("m4",Omen.VENOM);
            rows[BITE]=rage?action("the_wedding",8,feint,snap,
                beat(15,FOOT,draw().floor().fan(0,0,0,1,4.35,126),.66,LAUNCH)
                    .pass(0,.62).play("m13",Omen.BONE))
                :action("pincers",9,feint,snap);

            var up=beat(rage?13:18,START,draw().high().fan(0,0,-22,.51,5.62,106),.72,RIGHT)
                .pass(-1.27,.86).play("m5",Omen.GOSSAMER);
            var low=beat(13,FOOT,draw().floor().fan(0,0,62,.38,6.1,106),.81,LEFT)
                .pass(2.15,.53).play("m8",Omen.NET);
            rows[SCYTHE]=rage?action("white_lace",8,up,low,
                beat(15,MARK,draw().line(-3.76,-3,3.76,3,.82).line(3.76,-3,-3.76,3,.82),.66,DRAW)
                    .pass(-.7,-1.03).play("m19",Omen.GOSSAMER))
                :action("cross_stitch",8,up,low);

            // The abdomen faces the mark. First two side fans, then the gap.
            var wings=beat(rage?15:20,START,draw().fan(0,0,-42,1,7.46,23).fan(0,0,42,1,7.46,23),
                .77,REPEL).pass(0,-.91).play("m18",Omen.VENOM);
            var dart=beat(13,START,draw().fan(0,0,0,.28,8.76,22),.87,LAUNCH)
                .pass(0,-.7).play("m6",Omen.BRIAR);
            rows[BRISTLE]=rage?action("burr_crown",10,wings,dart,
                beat(16,FOOT,draw().high().ring(0,0,2.55,7.63),.68,REPEL)
                    .play("m21",Omen.VENOM))
                :action("thistledown",10,wings,dart);
        }
    }
    public static @Nullable EncounterPattern of(int move,boolean roused) {
        return move<0 || move>ROUSE?null:SCORES[roused?1:0][move];
    }
}
