package dev.wildercord.world.kilnwidow;

import dev.wildercord.combat.EncounterPattern;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.MARK;
import static dev.wildercord.combat.EncounterPattern.Anchor.START;
import static dev.wildercord.combat.EncounterPattern.Anchor.RETARGET;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.combat.Omen.FLUE;
import static dev.wildercord.combat.Omen.GLAZE;
import static dev.wildercord.combat.Omen.SHERD;
import static dev.wildercord.world.kilnwidow.KilnWidowRules.*;

/** Six firing cycles. A pot boils over, a chimney draws air, opposing legs
 * scissor together. Broken glaze marks old positions even after a new
 * shower is committed elsewhere. */
public final class Firing {
    private Firing() {}
    private static final EncounterPattern[][] FIRINGS=new EncounterPattern[2][BOIL+1];

    private static Beat vent(int t,int side,int pose) {
        return beat(t,START,draw().fan(0,0,side*37,.72,11.1,28)
            .fan(0,0,side*142,1,9.5,27),.83,DRAW).play("m"+pose,FLUE);
    }

    private static Beat step(int t,int side,boolean back) {
        var cut=draw().line(4.3*side,-1,side*.57,8.6,1.22)
            .circle(side*4.33,-1.56,1.92).circle(side*3.24,-6.67,2.26);
        return beat(t,START,cut,.71,side==1?LEFT:RIGHT).play(back?"m10":"m4",SHERD);
    }

    private static Beat sweep(int t,int side,int pose) {
        var plume=draw().high();
        for(int i=0;i<3;i++) {
            double edge=SAFE_HALF_WIDTH+i*2.86;
            plume.line(side*(edge+1.43),-6.4+i,side*(edge+1.43),13.81-i*1.64,1.43);
        }
        return beat(t,START,plume,
            .87,side>0?LEFT:RIGHT).play("m"+pose,FLUE);
    }

    static {
        var cool=FIRINGS[0];
        cool[DRAFT]=action("feed_the_flue",26,
            vent(36,1,1),vent(24,-1,7));
        cool[SLAG]=action("molten_glaze",33,
            beat(39,MARK,draw().circle(0,0,SLAG_RADIUS),1.22,DROP).play("m2",GLAZE),
            beat(19,MARK,draw().floor().spokes(0,0,5,18,1.7,7.74,.84),.84,LAUNCH).play("m8",SHERD));
        cool[SWEEP]=action("turning_flue",31,
            sweep(40,-1,3),sweep(24,1,9));
        cool[PINCERS]=action("potters_tongs",27,
            step(33,1,false),step(18,-1,true),
            beat(19,START,draw().fan(0,0,0,.65,7.42,38),.96,DRAW).play("m4",SHERD));
        cool[SPALL]=action("broken_china",24,
            beat(31,START,draw().circle(-3.5,3.2,3).circle(3.5,3.2,3).circle(0,-3,2.81),.87,REPEL).play("m5",SHERD),
            beat(21,START,draw().high().spokes(0,0,8,0,.63,11.43,1.24),1.19,NONE).play("m11",GLAZE));
        cool[BOIL]=action("boil_over",35,
            beat(43,START,draw().floor().circle(0,0,4.4),.7,REPEL).play("m6",GLAZE),
            beat(21,START,draw().floor().ring(0,0,4.4,8.96),.72,LAUNCH).play("m1",FLUE),
            beat(22,MARK,draw().circle(0,0,2.85),.87,DROP).play("m12",GLAZE));

        var hot=FIRINGS[1];
        hot[DRAFT]=action("cross_draft",25,
            vent(32,-1,7),vent(20,1,1),
            beat(18,START,draw().high().fan(0,0,0,.6,12,48),.76,REPEL).play("m9",FLUE));
        hot[SLAG]=action("runoff",30,
            beat(36,MARK,draw().circle(-1.66,0,2.4).circle(1.66,0,2.4),.8,DROP).play("m8",GLAZE),
            beat(22,RETARGET,draw().floor().line(0,-4.32,0,4.32,1.47),.79,REPEL).play("m2",GLAZE),
            beat(17,MARK,draw().spokes(0,0,6,30,.37,6.91,.93),.82,LAUNCH).play("m11",SHERD));
        hot[SWEEP]=action("down_draught",26,
            sweep(38,1,9),sweep(21,-1,3),
            beat(22,START,draw().floor().line(0,-14,0,14,2.87),.68,LAUNCH).play("m7",FLUE));
        hot[PINCERS]=action("scissor_kiln",26,
            vent(32,-1,7),step(18,1,false),
            beat(17,START,draw().line(-4,-2,5,8,1.12).line(4,-2,-5,8,1.12),.88,DRAW).play("m10",SHERD));
        hot[SPALL]=action("porcelain_rain",27,
            beat(34,MARK,draw().circle(0,0,2.63),.6,DROP).play("m11",SHERD),
            beat(17,RETARGET,draw().circle(0,0,1.94),.5,DROP).play("m5",SHERD),
            beat(16,RETARGET,draw().circle(0,0,1.89),.55,DROP).play("m11",SHERD),
            beat(21,MARK,draw().floor().ring(0,0,2.32,7.4),.7,LAUNCH).play("m8",GLAZE));
        hot[BOIL]=action("final_firing",35,
            beat(40,START,draw().fan(0,0,0,1,10.24,62),.71,REPEL).play("m12",FLUE),
            beat(22,START,draw().floor().spokes(0,0,6,30,.67,13,1.6),.53,LAUNCH).play("m6",GLAZE),
            beat(20,START,draw().floor().spokes(0,0,6,0,.67,13,1.36),.53,LAUNCH).play("m12",GLAZE),
            beat(22,START,draw().high().ring(0,0,2.3,10.7),.63,NONE).play("m6",SHERD));
    }

    public static @Nullable EncounterPattern of(int move,boolean fired) {
        return move>0 && move<=BOIL ? FIRINGS[fired?1:0][move] : null;
    }
}
