package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.aura.world.BellWardenRules.*;

/** Big staggered knuckles, the split keel and the sound that escapes it. */
public final class Belfry {
    private Belfry() {}
    private static final EncounterPattern[][] SCORES=new EncounterPattern[2][CRACK+1];

    static {
        for(int i=0;i<2;i++){
            boolean split=i!=0;
            var rows=SCORES[i];
            var arm=beat(split?14:19,START,draw().fan(0,0,-42,.44,5.46,75),.82,LEFT)
                .pass(-.87,1.1).play("m4",Omen.CHAIN);
            var backswing=beat(15,FOOT,draw().floor().fan(0,0,93,.58,5.9,112),.73,RIGHT)
                .pass(1.36,1.19).play("m12",Omen.SURGE);
            rows[SWING]=split?action("capsize",9,arm,backswing,
                beat(14,FOOT,draw().high().fan(0,0,0,1.36,6.73,129),.62,DRAW)
                    .play("m7",Omen.NET)):action("swinging_yard",8,arm,backswing);

            rows[HAMMER]=action(split?"keelhaul":"broken_keel",8,
                beat(split?15:19,START,draw().line(0,0,0,4.9,1.38),.94,LAUNCH)
                    .pass(0,1.23).play("m5",Omen.FAULT),
                beat(14,START,draw().line(0,4.1,-4.47,9.65,.94).line(0,4.1,4.47,9.65,.94),
                    .55,REPEL).play("m6",Omen.BREACH),
                beat(split?14:18,START,draw().floor().line(0,4,0,10,split?2.12:1.32)
                    .circle(0,3.57,1.86),.68,DRAW).pass(0,-.47).play("m16",Omen.CHAIN));

            var fling=beat(split?14:17,START,draw().high().line(-1.54,.62,2.76,9.76,1.05)
                    .line(1.54,.62,-2.76,9.76,1.05),.83,DRAW)
                .pass(0,-.76).play("m12",Omen.CHAIN);
            var catchNet=beat(16,START,draw().floor().line(-3.43,7.81,0,3.12,.94)
                    .line(3.43,7.81,0,3.12,.94).circle(0,3.12,1.74),.71,DRAW)
                .pass(0,1.26).play("m15",Omen.NET);
            rows[LASH]=split?action("wreckers_noose",8,fling,catchNet,
                beat(13,FOOT,draw().circle(0,2.31,2.17),.68,LAUNCH)
                    .play("m13",Omen.BELL)):action("drag_net",8,fling,catchNet);

            rows[PEAL]=action(split?"choir_of_iron":"flooded_choir",9,
                beat(split?13:16,START,draw().fan(0,0,-32,1,10,41),.97,RIGHT).play("m14",Omen.BELL),
                beat(14,START,draw().fan(0,0,55,.55,10,51),1,LEFT).play("m11",Omen.SURGE),
                beat(16,START,draw().high().spokes(0,0,split?8:5,0,.6,12.4,1.42),.48,REPEL)
                    .play("m18",Omen.BELL));
        }
    }

    public static @Nullable EncounterPattern of(int move,boolean cracked) {
        return move<0 || move>CRACK?null:SCORES[cracked?1:0][move];
    }
}
