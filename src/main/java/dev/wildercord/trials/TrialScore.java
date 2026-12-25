package dev.wildercord.trials;

import dev.wildercord.combat.EncounterPattern;
import org.jspecify.annotations.Nullable;
import java.util.List;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;

/** Each guardian has an independent score. The second and third slots
 * remain the interruptible objective and the party's shared burden. */
public enum TrialScore {
    KHARVOK(0xff842f,new int[]{2,3,5,6,7,3,8},new int[]{2,3,4,6,5,8,3,7,4},
        action("anvil_shatter",16,
            beat(KharvokRules.SHATTER_TELL_TICKS,START,draw().circle(.42,3.62,2.4)
                .floor().line(-3.9,4.67,3.9,4.67,.82).line(.4,1,.4,7.1,.73),1,LAUNCH)),
        action("riveter",15,
            beat(17,MARK,draw().circle(0,0,2.22),.63,REPEL),
            beat(12,RETARGET,draw().circle(0,0,2.46),.61,REPEL),
            beat(14,MARK,draw().ring(0,0,1.9,4.9),.74,LAUNCH)),
        action("slag_walk",16,
            beat(14,START,draw().line(-1.86,-.6,-1.86,11.6,1.41),.59,RIGHT).pass(-1.86,3),
            beat(12,START,draw().line(1.86,1,1.86,13,1.49),.64,LEFT).pass(3.72,2.3),
            beat(12,FOOT,draw().floor().circle(0,0,5.63),.73,LAUNCH)),
        action("shear_press",18,
            beat(18,START,draw().line(-5.4,0,-2.1,9,1.64).line(5.4,0,2.1,9,1.64),.78,DRAW),
            beat(13,START,draw().line(0,0,0,10.2,2.21),1.03,REPEL)),
        action("bellows_burst",21,
            beat(22,START,draw().ring(0,0,3.7,10.4),.56,DRAW),
            beat(16,START,draw().circle(0,0,4.62).spokes(0,0,6,0,4.6,12.2,.87),1.1,REPEL))),
    NYXARA(0xde88ff,new int[]{2,3,6,5,8,3,7},new int[]{2,3,4,8,6,7,4,5,3},
        action("crescent_sever",17,
            beat(NyxaraRules.SEVER_TELL_TICKS,START,draw().line(-4,1.7,0,4.3,1)
                .line(4,1.7,0,4.3,1).high().ring(0,0,4.2,6.82),1,RIGHT).pass(-1.62,1.19)),
        action("starfall",18,
            beat(19,MARK,draw().circle(0,0,1.97).circle(4,1,1.37).circle(-3,2,1.36),.61,NONE),
            beat(12,RETARGET,draw().circle(0,0,1.83).circle(2.3,-2,1.41).circle(-2.3,-2,1.41),.61,NONE),
            beat(12,MARK,draw().spokes(0,0,5,18,1.4,9.8,.84),.82,LAUNCH)),
        action("moon_shears",13,
            beat(14,START,draw().line(-6,-.4,5,9.7,1.42),.76,RIGHT).pass(-2.88,1.83),
            beat(11,START,draw().line(6,-.4,-5,9.7,1.42),.79,LEFT).pass(4.92,1.14)),
        action("silken_cage",17,
            beat(18,MARK,draw().ring(0,0,2.22,4.46),.57,DRAW),
            beat(12,MARK,draw().high().line(-5.28,0,5.28,0,2.53),.65,DROP),
            beat(12,MARK,draw().floor().circle(0,0,4.71),.86,LAUNCH)),
        action("lunar_dive",15,
            beat(17,START,draw().line(0,-.5,0,13.5,1.82),1,REPEL).pass(0,7),
            beat(11,FOOT,draw().ring(0,0,2.46,6.81),.81,DRAW).pass(2.31,-1))),
    VAELKHOR(0xffcb65,new int[]{2,3,2,7,6,3,5,8},new int[]{2,3,4,5,7,6,3,8,4,7},
        action("halberd_cleave",17,
            beat(VaelkhorRules.CLEAVE_TELL_TICKS,START,draw().line(-4.5,1.6,4.5,5.82,1.31)
                .line(0,1,0,6.6,.91),1,LEFT)),
        action("sentence",17,
            beat(21,MARK,draw().line(0,-9,0,9,1.12),.72,NONE),
            beat(12,MARK,draw().line(-9,0,9,0,1.12),.83,NONE),
            beat(12,MARK,draw().circle(0,0,3.13),.76,LAUNCH)),
        action("vespers",16,
            beat(16,ARENA,draw().floor().ring(0,0,1,5),.66,REPEL),
            beat(11,ARENA,draw().floor().ring(0,0,5,9.8),.64,REPEL),
            beat(11,ARENA,draw().floor().ring(0,0,9.8,16.4),.71,REPEL)),
        action("spires",18,
            beat(23,ARENA,draw().spokes(0,0,8,0,2,16,.91),.73,LAUNCH),
            beat(14,ARENA,draw().spokes(0,0,8,22.5,2,16,.91).circle(0,0,2.61),.95,LAUNCH)),
        action("tithe",16,
            beat(18,START,draw().circle(0,0,4.1),.54,REPEL),
            beat(12,MARK,draw().ring(0,0,1.71,5.14),.69,DRAW),
            beat(15,START,draw().high().ring(0,0,2.5,11),.84,DROP)));

    public final int color;
    private final int[] first,second;
    private final List<EncounterPattern> actions;

    TrialScore(int color,int[] first,int[] second,EncounterPattern... actions) {
        this.color=color;
        this.first=first;
        this.second=second;
        this.actions=List.of(actions);
    }

    public int move(int completed,boolean phase) {
        int[] sequence=phase?second:first;
        return sequence[Math.floorMod(completed,sequence.length)];
    }

    public @Nullable EncounterPattern pattern(int slot) {
        if(slot==2) return actions.getFirst();
        return slot>=5 && slot<=8?actions.get(slot-4):null;
    }
}
