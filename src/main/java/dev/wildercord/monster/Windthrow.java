package dev.wildercord.monster;

import dev.wildercord.combat.EncounterPattern;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.Omen.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.monster.TimbermaulRules.*;

/** The forest it carries comes loose, one shoulder at a time. */
public final class Windthrow {
    private Windthrow(){}
    private static final EncounterPattern[][] TABLE=new EncounterPattern[2][SCATTER+1];
    static {
        for(int phase=0;phase<2;phase++) {
            boolean hot=phase>0;
            var forms=TABLE[phase];

            // Fell a birch down one shoulder. The crown slaps low
            // after its trunk has come down. An angry bear rolls it.
            var timber=beat(hot?21:28,START,draw().line(-1,0,1.35,9.5,1.34),1,RIGHT)
                .play("m16",TAIGA);
            var crown=beat(17,START,draw().floor().fan(1.35,9.5,180,.74,5.82,73),.7,LAUNCH)
                .play("m17",WILLOW);
            forms[FELL]=hot?action("logging_road",18,timber,crown,
                beat(14,START,draw().floor().line(-4.6,3,4.2,3.8,1.73),.65,REPEL).play("m21",TAIGA))
                :action("falling_birch",20,timber,crown);

            var r=beat(hot?16:22,START,draw().line(3.14,-.38,-.41,4.78,1.29),.84,LEFT).play("m19",CLAW);
            var l=beat(14,START,draw().line(-3.43,-.71,1.22,4.49,1.28),.79,RIGHT).play("m16",CLAW);
            forms[REND]=hot?action("bone_splitter",17,r,l,
                beat(16,START,draw().circle(0,3.3,2.52),.81,REPEL).play("m22",CLAW))
                :action("crosscut",15,r,l);

            var spores=beat(hot?19:25,START,draw().high().ring(0,0,1.85,7.82),.71,NONE).play("m18",SPORE);
            var bedding=beat(16,START,draw().circle(0,0,3.58),.83,REPEL).play("m20",TAIGA);
            forms[SPORES]=hot?action("thorny_den",16,spores,bedding,
                beat(17,MARK,draw().floor().spokes(0,0,5,1,.26,5.63,1.16),.73,LAUNCH).play("m11",WILLOW))
                :action("shelf_bloom",18,spores,bedding);

            var crash=beat(hot?20:26,MARK,draw().line(-4,-3.8,3.8,4.2,1.36),.85,DROP).play("m22",TAIGA);
            var topple=beat(16,MARK,draw().line(-3.5,4.1,4.6,-2.6,1.15),.76,RIGHT).play("m21",CLAW);
            forms[CROSSING]=hot?action("limb_break",18,crash,topple,
                beat(18,MARK,draw().ring(0,0,1.95,5.41),.77,DRAW).play("m17",TAIGA))
                :action("windfall",22,crash,topple);

            var fling=beat(hot?19:25,MARK,draw().circle(0,0,2.27),.8,DROP).play("m10",TAIGA);
            var thud=beat(18,RETARGET,draw().floor().circle(0,0,2.81),.8,LAUNCH).play("m17",CLAW);
            forms[SCATTER]=hot?action("hot_scatter",15,fling,thud,
                beat(16,MARK,draw().high().spokes(0,0,6,30,0,6.52,1.27),.81,NONE).play("m20",SPORE))
                :action("root_ball",17,fling,thud);
        }
    }
    public static @Nullable EncounterPattern of(int id,boolean hot) {
        return id>=FELL && id<=SCATTER ? TABLE[hot?1:0][id] : null;
    }
}
