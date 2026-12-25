package dev.wildercord.monster;

import dev.wildercord.combat.EncounterPattern;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.Omen.DUNE;
import static dev.wildercord.combat.Omen.OBSIDIAN;
import static dev.wildercord.combat.Omen.MAW;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.monster.SandmawRules.*;

/** Strikes delivered by the body and the fan of plates on its back.
 * Airborne lunges, geysers, suction and the grit jet use separate
 * collision and commitment rules in the wyrm. */
public final class FaultSands {
    private FaultSands(){}
    private static final EncounterPattern[][] TABLE=new EncounterPattern[2][SCREE+1];

    private static Beat spines(int t,double turn,int pose) {
        return beat(t,START,draw().spokes(0,0,QUILL_RAYS,turn,.5,QUILL_LENGTH,QUILL_WIDTH),.75,REPEL)
            .play("m"+pose,OBSIDIAN);
    }
    static {
        for(int i=0;i<2;i++){
            var forms=TABLE[i];
            boolean hot=i>0;
            var bite=beat(hot?ROUSED_SLAM_TELL:SLAM_TELL,START,
                draw().line(0,-.5,0,SLAM_LENGTH,SLAM_WIDTH),1,REPEL).play("m5",MAW);
            var fall=beat(16,START,draw().floor().ring(0,SLAM_LENGTH-.87,1.17,4.54),
                .66,LAUNCH).play("m6",DUNE);
            forms[SLAM]=hot?action("jawbreaker",9,bite,
                beat(SLAM_AGAIN_TELL,START,draw().fan(0,0,0,.46,6.8,57),.73,DRAW).play("m8",MAW),fall)
                :action("tusk_fault",9,bite,fall);
            var first=spines(QUILL_TELL,0,13);
            var after=beat(16,START,draw().high().ring(0,0,2,7.83),.79,NONE).play("m17",OBSIDIAN);
            forms[QUILLS]=hot?action("porcupine",12,first,spines(QUILL_AGAIN,180.0/QUILL_RAYS,18),after)
                :action("spine_crown",14,first,after);
            var hump=beat(hot?17:22,START,draw().circle(0,-3.6,3.57).circle(-2.74,.14,2.1)
                .circle(2.74,.14,2.1),.89,LAUNCH).play("m17",DUNE);
            var skin=beat(17,START,draw().floor().fan(0,0,178,3,10,98),.89,REPEL).play("m13",OBSIDIAN);
            forms[MOLT]=hot?action("iron_moult",14,hump,skin,
                beat(15,MARK,draw().circle(0,0,2.6),.61,DROP).play("m12",OBSIDIAN))
                :action("cast_skin",17,hump,skin);
            var cut=beat(hot?15:21,START,draw().fan(0,0,-34,.33,6.53,54),.83,RIGHT).play("m18",MAW);
            var back=beat(16,START,draw().fan(0,0,46,.71,7.12,62),.86,LEFT).play("m19",MAW);
            forms[SHEAR]=hot?action("four_hooks",12,back,cut,
                beat(16,START,draw().floor().spokes(0,0,4,0,.46,9.24,1.41),.74,LAUNCH).play("m5",DUNE))
                :action("half_turn",16,cut,back);
            var spill=beat(hot?19:24,MARK,draw().circle(0,0,2.63),.87,DROP).play("m12",OBSIDIAN);
            var rebound=beat(16,MARK,draw().floor().spokes(0,0,5,45,.3,6.43,1.2),.67,LAUNCH).play("m19",DUNE);
            forms[SCREE]=hot?action("dune_break",15,spill,rebound,
                beat(18,RETARGET,draw().ring(0,0,1.77,4.92),.85,REPEL).play("m17",OBSIDIAN))
                :action("scree_fall",16,spill,rebound);
        }
    }
    public static @Nullable EncounterPattern of(int move,boolean hot){
        return move>0 && move<=SCREE ? TABLE[hot?1:0][move] : null;
    }
    public static double force(int move){
        return switch(move){
            case SLAM -> SLAM_DAMAGE;
            case QUILLS -> QUILL_DAMAGE;
            case MOLT -> 7;
            case SHEAR -> 9;
            case SCREE -> 8;
            default -> 0;
        };
    }
}
