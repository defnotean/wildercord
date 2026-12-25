package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.aura.world.SerpentRules.*;
import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.Omen.*;
import static dev.wildercord.combat.StrikeField.draw;

/** The long neck and the trunk take turns. The first tell is different
 * after the swim, so the client can select the whole phrase from one
 * snapshot, even when it starts tracking in mid-strike. */
public final class Canopy {
    private Canopy(){}
    private static final EncounterPattern[][] TABLE=new EncounterPattern[2][ORCHID+1];
    static {
        for(int phase=0;phase<2;phase++) {
            var a=TABLE[phase];
            boolean wet=phase>0;
            // A living arch. Stand between the uprights, then get
            // below the high branches or slip outside.
            var ribs=beat(wet?22:28,START,draw()
                .line(-3.8,1,-1.85,12,1.34).line(3.8,1,1.85,12,1.34),.79,DRAW)
                .play("raise",BRIAR);
            var ceiling=beat(17,START,draw().high().fan(0,0,0,1.81,12.7,39),.8,DROP)
                .play("vault",JUNGLE);
            a[ARBOR]=wet?action("arch_fall",17,ribs,ceiling,
                beat(16,START,draw().floor().line(0,1.22,0,12.65,1.88),.8,LAUNCH).play("stake",TIDE))
                :action("living_arch",19,ribs,ceiling);

            var left=beat(wet?18:22,START,draw().fan(0,0,-39,.2,5.9,45),.83,RIGHT)
                .play("left",VIPER);
            var right=beat(16,START,draw().fan(0,0,49,.2,6.6,58),.78,LEFT)
                .play("right",VIPER);
            a[FORK]=wet?action("third_fang",14,left,right,
                beat(14,START,draw().line(0,.4,0,7.35,1.55),.81,REPEL).play("spear",JAWS))
                :action("split_tongue",15,left,right);

            // Drops burst on the leaves, flowing along the veins.
            var rain=beat(wet?24:30,MARK,draw().circle(0,0,2.43),.89,DROP).play("rattle",SPORE);
            var veins=beat(18,MARK,draw().floor().spokes(0,0,6,30,.42,6.25,1.01),.77,LAUNCH)
                .play("stake",JUNGLE);
            a[RAINFOIL]=wet?action("after_rain",16,rain,veins,
                beat(18,RETARGET,draw().ring(0,0,2.32,5.16),.73,DRAW).play("blow",VENOM))
                :action("leaf_veins",17,rain,veins);

            var back=beat(wet?20:26,START,draw().floor().fan(0,0,180,.48,7.55,114),.83,LAUNCH)
                .play("glance",JUNGLE);
            var front=beat(17,START,draw().fan(0,0,0,.4,6.12,78),.87,REPEL)
                .play("spear",VIPER);
            a[BOA]=wet?action("backwater",13,back,front,
                beat(16,START,draw().floor().ring(0,0,2.45,8.3),.66,DRAW).play("knot",MAELSTROM))
                :action("tail_and_tooth",16,back,front);

            // A flower closes upon its rising stem. The final spray
            // only crosses the places between the five petals.
            var petals=beat(wet?23:31,START,draw().spokes(0,0,5,0,2,10.25,1.44),.83,DRAW)
                .play("bloom",BLOOM);
            var seed=beat(18,START,draw().circle(0,0,3.56),.83,REPEL).play("knot",PETAL);
            a[ORCHID]=wet?action("night_orchid",19,petals,seed,
                beat(17,START,draw().high().spokes(0,0,5,36,1,10.25,1.5),.76,NONE).play("blow",SPORE))
                :action("sun_orchid",20,petals,seed);
        }
    }
    public static @Nullable EncounterPattern of(int move,boolean wet){
        return move>=ARBOR && move<=ORCHID ? TABLE[wet?1:0][move] : null;
    }
    public static @Nullable EncounterPattern of(int move,int tell){
        var wet=of(move,true);
        return wet!=null && wet.contact(0)==tell ? wet : of(move,false);
    }
}
