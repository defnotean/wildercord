package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;
import static dev.wildercord.aura.world.LanternBearerRules.*;

/** A lantern is raised to the face, lowered to a grave or swung over
 * a row of graves. The flame follows the height of the crook. */
public final class Barrow {
    private Barrow(){}
    private static final EncounterPattern[][] SCORES=new EncounterPattern[2][RITE+1];

    static {
        for(int i=0;i<2;i++){
            boolean dark=i!=0;
            var rows=SCORES[i];

            var sickle=beat(dark?14:17,START,draw().floor().fan(0,0,8,.24,5,105),.82,LEFT)
                .pass(-.95,.75).play("m4",Omen.GRAVE);
            var hook=beat(14,FOOT,draw().high().fan(0,0,-41,.47,5.2,76),.61,DRAW)
                .pass(1.12,.47).play("m13",Omen.APPARITION);
            rows[REAP]=dark?action("last_harvest",8,sickle,hook,
                beat(13,MARK,draw().circle(0,0,1.94),.63,LAUNCH).play("m7",Omen.GRAVE))
                :action("first_harvest",8,sickle,hook);

            var counter=beat(dark?13:16,START,draw().fan(0,0,180,.22,5.36,77),.87,RIGHT)
                .pass(0,1.28).play("m13",Omen.LANTERN);
            var parting=beat(15,START,draw().line(-2.81,-4.64,-.73,3.54,.92)
                    .line(2.81,-4.64,.73,3.54,.92),.61,DRAW)
                .pass(0,-1.92).play("m5",Omen.CHAIN);
            rows[BACKSWEEP]=dark?action("the_last_mourner",9,counter,parting,
                beat(14,FOOT,draw().floor().circle(0,0,4.12),.64,REPEL).play("m12",Omen.GRAVE))
                :action("parting_glance",9,counter,parting);

            // Retreat through the halo to escape. The second blow starts
            // at the exact radius where the first ends.
            var lamp=beat(dark?16:21,START,draw().circle(0,0,3.72),.88,REPEL)
                .play("m11",Omen.LANTERN);
            var echo=beat(15,START,draw().floor().ring(0,0,3.72,8.33),.72,LAUNCH)
                .play("m6",Omen.APPARITION);
            rows[FLARE]=dark?action("candle_snuffer",8,lamp,echo,
                beat(16,START,draw().high().spokes(0,0,7,0,.8,11,.93),.54,DRAW)
                    .play("m10",Omen.LANTERN))
                :action("vigil",8,lamp,echo);

            var left=beat(dark?13:16,START,draw().fan(0,0,-31,.4,9.31,38),.66,RIGHT)
                .pass(-.83,1).play("m14",Omen.APPARITION);
            var right=beat(14,START,draw().fan(0,0,43,.4,9.31,47),.62,LEFT)
                .pass(1.65,.7).play("m8",Omen.LANTERN);
            var hush=beat(16,FOOT,draw().line(0,0,0,10,1.36),.65,DRAW)
                .pass(-.82,-1.2).play("m16",Omen.APPARITION);
            rows[BREATH]=dark?action("in_memoriam",11,left,right,hush,
                beat(14,MARK,draw().floor().spokes(0,0,4,45,0,5,.81),.43,REPEL)
                    .play("m11",Omen.LANTERN))
                :action("dirge",11,left,right,hush);
        }
    }
    public static @Nullable EncounterPattern of(int move,boolean roused){
        return move<0 || move>RITE?null:SCORES[roused?1:0][move];
    }
}
