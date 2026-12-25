package dev.wildercord.cast;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.StrikeField.draw;

/**
 * The altar fights share a beat clock with their rigs. The first
 * warning also identifies a chained version on a remote client.
 */
public final class DungeonDance {
    private DungeonDance() {}

    private static final EncounterPattern[][] KILN=new EncounterPattern[2][9];
    private static final EncounterPattern[][] STACKS=new EncounterPattern[2][9];

    static {
        for(int i=0;i<2;i++) {
            boolean link=i==1;
            for(int move=1;move<=8;move++) {
                KILN[i][move]=kiln(move,CinderWardenRules.tell(move,link));
                STACKS[i][move]=stacks(move,ArchivistRules.tell(move,link));
            }
        }
    }

    public static @Nullable EncounterPattern warden(int move,int tell) {
        if(move<1 || move>8) return null;
        return KILN[tell==CinderWardenRules.tell(move,true)?1:0][move];
    }

    public static @Nullable EncounterPattern library(int move,int tell) {
        if(move<1 || move>8) return null;
        return STACKS[tell==ArchivistRules.tell(move,true)?1:0][move];
    }

    private static @Nullable EncounterPattern kiln(int move,int tell) {
        return switch(move) {
            case CinderWardenRules.HAMMERFALL -> action("kiln_piston",7,
                beat(tell,START,draw().line(-1.4,.6,-1.4,4.7,1.05),.46,RIGHT)
                    .pass(-.64,1.58).play("knuckle_run",Omen.RIVET),
                beat(15,FOOT,draw().circle(.73,2.25,2.43)
                    .floor().spokes(.73,2.25,4,25,1.71,6.54,.64),.94,LAUNCH)
                    .pass(.67,.46).play("hammerfall",Omen.MAGMA),
                beat(13,FOOT,draw().floor().ring(.06,1.79,4.5,8.4),.46,REPEL).play("seam",Omen.SLAG));
            case CinderWardenRules.SWEEP -> action("kiln_scissors",13,
                beat(tell,START,draw().floor().fan(0,0,-59,2.14,7.28,119),.81,RIGHT)
                    .play("chain_sweep",Omen.CHAIN),
                beat(14,START,draw().high().fan(0,0,59,1.75,6.84,119),.86,LEFT)
                    .play("haul",Omen.CHAIN));
            case CinderWardenRules.SEAM -> action("kiln_seam",14,
                beat(tell,START,draw().line(0,.72,0,12.94,1.23),.86,REPEL).play("seam",Omen.FAULT),
                beat(13,START,draw().line(-.79,1,-6.41,12,1.12).line(.79,1,6.41,12,1.12),.74,LAUNCH)
                    .play("hammerfall",Omen.MAGMA),
                beat(13,MARK,draw().floor().line(-5.89,0,5.89,0,1.12),.55,DROP)
                    .play("flare_roar",Omen.CINDER));
            case CinderWardenRules.VENT -> action("kiln_backdraft",11,
                beat(tell,START,draw().fan(0,0,180,0,7.73,52),.89,REPEL).play("vent",Omen.VENT),
                beat(13,START,draw().fan(0,0,-99,.5,6,36).fan(0,0,99,.5,6,36),.68,REPEL)
                    .pass(0,1.15).play("bellows",Omen.VENT));
            default -> null;
        };
    }

    private static @Nullable EncounterPattern stacks(int move,int tell) {
        return switch(move) {
            case ArchivistRules.QUILL -> action("redaction",11,
                beat(tell,START,draw().line(-3,.38,1.9,12,.92).line(3,.38,-1.9,12,.92),.78,LEFT)
                    .pass(2.35,.47).play("quill",Omen.QUILL),
                beat(12,MARK,draw().line(-6,0,6,0,1.22),.7,RIGHT)
                    .pass(-3.47,.91).play("bookmark_throw",Omen.INK),
                beat(11,FOOT,draw().high().fan(0,0,0,.56,11.68,37),.67,REPEL).play("erase",Omen.QUILL));
            case ArchivistRules.RECITE -> action("palindrome",12,
                beat(tell,MARK,draw().floor().ring(0,0,3.21,6.45),.71,DRAW)
                    .play("recite",Omen.FOLIO),
                beat(13,MARK,draw().circle(0,0,2.71),.92,LAUNCH).play("snap",Omen.INK),
                beat(14,MARK,draw().high().ring(0,0,2.92,7.25),.79,DRAW)
                    .play("recite",Omen.FOLIO));
            case ArchivistRules.SNAP -> action("double_binding",7,
                beat(tell,START,draw().fan(0,0,-49,.3,5.46,66),.66,RIGHT)
                    .pass(-1.1,1.29).play("trick_slam",Omen.FOLIO),
                beat(12,START,draw().fan(0,0,49,.3,5.46,66),.72,LEFT)
                    .pass(2.2,0).play("snap",Omen.FOLIO),
                beat(14,FOOT,draw().floor().circle(-1.1,1,3.74),.77,REPEL)
                    .pass(-1.1,-.63).play("hush",Omen.INK));
            case ArchivistRules.ERASE -> action("missing_leaf",8,
                beat(tell,MARK,draw().line(-6,-1.89,6,-1.89,1.06).line(-6,1.89,6,1.89,1.06),.78,NONE)
                    .pass(-2,-1).play("erase",Omen.INK),
                beat(15,MARK,draw().line(-6,0,6,0,1.2).line(0,-5,0,5,1.2),1.02,LAUNCH)
                    .pass(2,-.06).play("rewrite",Omen.QUILL));
            default -> null;
        };
    }
}
