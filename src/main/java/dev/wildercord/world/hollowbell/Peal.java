package dev.wildercord.world.hollowbell;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.MARK;
import static dev.wildercord.combat.EncounterPattern.Anchor.START;
import static dev.wildercord.combat.EncounterPattern.Anchor.RETARGET;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.world.hollowbell.HollowBellRules.*;

/** The bell rings the room, then the things in it. Deep notes travel
 * across the ground. Glass harmonics pass over a crouching listener.
 * Each individual note has a definite pitch, a physical source and a
 * second or more to read most changes of register. */
public final class Peal {
    private Peal() {}
    private static final EncounterPattern[][] NOTES=new EncounterPattern[2][SILENCE+1];
    private static final Omen BASS=Omen.RESONANCE, TREBLE=Omen.CHIME;

    private static Beat pulse(int t,double inside,double outside,int pose,double power) {
        return beat(t,START,draw().floor().ring(0,0,inside,outside),power,REPEL).play("m"+pose,BASS);
    }

    private static Beat chord(int t,boolean cross,int pose) {
        double mid=(15.25+SAFE_HALF_WIDTH)/2, width=mid-SAFE_HALF_WIDTH;
        var field=draw();
        for(int i:new int[]{-1,1}) {
            if(cross)field.line(-15,mid*i,15,mid*i,width);
            else field.line(mid*i,-15,mid*i,15,width);
        }
        return beat(t,START,field,.69,NONE).play("m"+pose,TREBLE);
    }

    static {
        var hall=NOTES[0];
        hall[TOLL]=action("toll",24,
            pulse(32,RING_INNER,RING_OUTER,1,.98),pulse(20,6.5,10,7,.79));
        hall[CLAPPER]=action("clapper",32,
            beat(44,MARK,draw().circle(0,0,CLAPPER_RADIUS),1.12,DRAW).play("m2",BASS),
            beat(21,MARK,draw().high().ring(0,0,2.25,6.15),.83,NONE).play("m8",TREBLE));
        hall[CHORD]=action("chord",40,
            chord(56,false,3),chord(30,true,9));
        hall[CANON]=action("canon",25,
            beat(38,MARK,draw().floor().circle(-2,0,2.4),.74,RIGHT).play("m4",BASS),
            beat(19,MARK,draw().floor().circle(2,0,2.4),.74,LEFT).play("m10",BASS),
            beat(18,MARK,draw().high().circle(0,0,4.83),.83,NONE).play("m3",TREBLE));
        hall[VESPERS]=action("vesper_tongue",32,
            beat(36,START,draw().fan(0,0,0,1,13,26),1.11,REPEL).play("m5",BASS),
            beat(25,START,draw().fan(0,0,64,1,13,32).fan(0,0,-64,1,13,32),.86,DRAW).play("m11",TREBLE));
        hall[SILENCE]=action("closing_service",37,
            pulse(42,8,14.15,6,.62),pulse(21,4,8,1,.69),
            beat(20,START,draw().circle(0,0,4.07),.94,LAUNCH).play("m12",BASS));

        var split=NOTES[1];
        split[TOLL]=action("octaves",25,
            pulse(34,3,6.5,7,.66),
            beat(18,START,draw().high().ring(0,0,.3,8.3),.66,NONE).play("m1",TREBLE),
            pulse(17,5.9,11,7,.76));
        split[CLAPPER]=action("answering_clapper",29,
            beat(40,MARK,draw().circle(0,0,CLAPPER_RADIUS),.86,DRAW).play("m8",BASS),
            beat(20,RETARGET,draw().circle(0,0,1.95),.76,RIGHT).play("m2",TREBLE),
            beat(19,MARK,draw().spokes(0,0,5,0,.26,6.1,.69),.79,LEFT).play("m8",BASS));
        split[CHORD]=action("antiphon",34,
            chord(48,true,9),chord(28,false,3),
            beat(23,START,draw().high().line(0,-14,0,14,3.18),.91,NONE).play("m9",TREBLE));
        split[CANON]=action("double_canon",26,
            beat(34,MARK,draw().circle(-2,1.4,2.65).circle(2,-1.4,2.65),.61,LEFT).play("m10",TREBLE),
            beat(20,MARK,draw().circle(2,1.4,2.65).circle(-2,-1.4,2.65),.61,RIGHT).play("m4",TREBLE),
            beat(17,MARK,draw().floor().ring(0,0,2.02,5.86),.58,LAUNCH).play("m12",BASS),
            beat(16,MARK,draw().high().circle(0,0,3.55),.58,NONE).play("m6",TREBLE));
        split[VESPERS]=action("midnight_bell",30,
            beat(32,START,draw().high().fan(0,0,-28,.2,13,58),.69,NONE).play("m11",TREBLE),
            beat(18,START,draw().floor().fan(0,0,35,.2,13,62),.72,RIGHT).play("m5",BASS),
            beat(22,START,draw().fan(0,0,174,.2,13,96),.91,REPEL).play("m9",TREBLE));
        split[SILENCE]=action("the_last_stroke",38,
            pulse(44,6,14,12,.51),
            beat(20,START,draw().high().circle(0,0,7.32),.51,NONE).play("m3",TREBLE),
            beat(17,START,draw().floor().spokes(0,0,6,0,.27,12,1.28),.61,DRAW).play("m7",BASS),
            beat(21,RETARGET,draw().ring(0,0,1.81,6.2),.74,REPEL).play("m6",TREBLE));
    }

    public static @Nullable EncounterPattern of(int move,boolean split) {
        return move>0 && move<=SILENCE ? NOTES[split?1:0][move] : null;
    }
}
