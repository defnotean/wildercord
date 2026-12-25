package dev.wildercord.cast.events;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.Omen;
import dev.wildercord.town.InnRaid;
import java.util.List;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.combat.EncounterPattern.Anchor.*;
import static dev.wildercord.combat.EncounterPattern.Impulse.*;
import static dev.wildercord.combat.EncounterPattern.*;
import static dev.wildercord.combat.StrikeField.draw;

/**
 * The four event roles ride their original entities. This keeps equipment,
 * loot, event membership and the rival's captured spell intact. A stroke
 * gets its own animation clock and no spell field, a bound rune delegates
 * all damage to the original spell. Only a terrain attack has an exchange.
 */
public enum EventLeader {
    RIFTCALLER("riftcaller",0xf72ccb,Omen.FISSURE,rift()),
    CAPTAIN("bandit_captain",0xffb339,Omen.PLUNDER,raid()),
    HERALD("tribulation_herald",0x73ebd2,Omen.VOTIVE,trial()),
    SHADOW("tribulation_shadow",0xbd9cff,Omen.REFLECTION,mirror());

    public final String model;
    public final int color;
    public final Omen omen;
    private final List<Move> moves;

    EventLeader(String model,int color,Omen omen,List<Move> moves) {
        this.model=model;
        this.color=color;
        this.omen=omen;
        this.moves=moves;
    }

    public static @Nullable EventLeader of(Mob mob){
        var tags=mob.entityTags();
        if(tags.contains(Tribulation.SHADOW_TAG))return SHADOW;
        if(tags.contains(Tribulation.HERALD_TAG))return HERALD;
        if(tags.contains(RiftSiege.RIFTCALLER_TAG))return RIFTCALLER;
        if(tags.contains(InnRaid.CAPTAIN_TAG))return CAPTAIN;
        return null;
    }

    public record Move(String key,double near,double far,int warning,int active,
                       int duration,double stride,@Nullable EncounterPattern field) {
        public boolean steel(){return active>0;}
        public boolean rune(){return !steel() && field==null;}
        public int end(){return field==null?warning+active:field.contact(field.beats().size()-1);}

        public float time(float age){
            if(age<=warning)return Math.clamp(age/warning,0F,1F)*(steel()?.8F:1);
            if(!steel())return 1+(age-warning)/20;
            if(age<=end())return .8F+.4F*(age-warning)/active;
            return 1.2F+.6F*Math.clamp((age-end())/(duration-end()),0F,1F);
        }
        public double distance(float age){
            if(!steel())return 0;
            double t=Math.clamp((age-warning)/active,0F,1F);
            return stride*t*t*(3-2*t);
        }
    }

    public Move move(int index){return moves.get(index-1);}
    public int count(){return moves.size();}

    private static Move cut(String name,int load,int span,double stride,int rest,double near,double reach){
        return new Move(name,near,reach,load,span,load+span+rest,stride,null);
    }
    private static Move rune(String name,int tell){
        return new Move(name,0,16,tell,0,tell+15,0,null);
    }
    private static Move field(String name,double near,double far,int rest,Beat... contacts){
        var attack=action(name,rest,contacts);
        return new Move(name,near,far,contacts[0].warning(),0,attack.duration(),0,attack);
    }

    // Four hands hold a wound open. The last closure remembers the
    // original mark even when the second wound follows the fleeing player.
    private static List<Move> rift(){
        return List.of(
            field("loose_stitches",0,11,15,
                beat(23,START,draw().floor().fan(0,0,0,0,10.3,36),.83,DRAW).play("m1",Omen.FISSURE),
                beat(15,START,draw().circle(0,3.3,2.8),.93,LAUNCH).play("m7",Omen.FISSURE)),
            field("shifting_eye",0,15,18,
                beat(23,MARK,draw().circle(0,0,2.15),.77,LEFT).play("m2",Omen.FISSURE),
                beat(17,RETARGET,draw().floor().circle(0,0,2.76),.63,RIGHT).play("m8",Omen.FISSURE),
                beat(13,MARK,draw().high().ring(0,0,1.72,5.33),.62,REPEL).play("m9",Omen.FISSURE)),
            field("thread_the_needle",3,13,14,
                beat(24,START,draw().line(-3,1,1.6,13,1.08).line(3,1,-1.6,13,1.08),1.05,RIGHT)
                    .pass(-2.8,-.38).play("m3",Omen.FISSURE)),
            field("fold_inward",0,7,20,
                beat(21,START,draw().high().ring(0,0,2.34,7.56),.71,DRAW).play("m4",Omen.FISSURE),
                beat(16,START,draw().floor().circle(0,0,3.52),1.1,REPEL).play("m10",Omen.FISSURE)),
            field("mouths_of_night",2,15,14,
                beat(26,MARK,draw().spokes(0,0,3,0,.91,5.77,.84).circle(0,0,1.16),1.31,LAUNCH)
                    .pass(2.33,-1.48).play("m5",Omen.FISSURE)),
            rune("blackflame_split",24));
    }

    // All three axe techniques strike with the honed cheek. The two
    // raids from range throw gold and move the captain into the fight.
    private static List<Move> raid(){
        return List.of(
            cut("boarders_hook",18,6,.94,12,0,2.58),
            cut("keel_splitter",23,6,2.43,17,2.1,3.99),
            cut("reverse_tax",15,5,-.41,13,0,1.98),
            field("spilled_purse",0,7,13,
                beat(19,START,draw().high().fan(0,0,-12,.2,7.41,71),.7,LEFT).play("m4",Omen.PLUNDER),
                beat(14,START,draw().floor().fan(0,0,23,.4,6.44,51),.8,RIGHT).play("m7",Omen.PLUNDER)),
            field("press_gang",2.1,10,17,
                beat(22,START,draw().floor().line(0,.8,0,10,1.21),.87,LAUNCH)
                    .pass(0,4.28).play("m5",Omen.PLUNDER),
                beat(16,FOOT,draw().ring(0,0,1.43,4.1),.7,REPEL).play("m8",Omen.PLUNDER)),
            field("dead_mans_share",3,12,19,
                beat(26,MARK,draw().circle(0,0,2.15).floor().ring(0,0,2.93,4.17),1.24,REPEL)
                    .play("m6",Omen.PLUNDER)));
    }

    // A bell and a fan of votive tablets. The processions leave upright
    // columns to shelter between or a real step over a low drumbeat.
    private static List<Move> trial(){
        return List.of(
            field("first_peal",0,8,16,
                beat(23,START,draw().floor().circle(0,0,4.16),.87,LAUNCH).play("m1",Omen.VOTIVE),
                beat(14,START,draw().high().ring(0,0,2.66,8.24),.9,DROP).play("m7",Omen.VOTIVE)),
            field("processional",2.2,13,15,
                beat(24,START,draw().line(-2.7,1,-2.7,13,1.01).line(2.7,1,2.7,13,1.01),.78,DRAW)
                    .pass(0,2.34).play("m2",Omen.VOTIVE),
                beat(16,START,draw().floor().line(0,1,0,13,1.61),1.03,LAUNCH).play("m8",Omen.VOTIVE)),
            field("the_ninth_vow",0,14,22,
                beat(31,MARK,draw().spokes(0,0,9,20,1.88,6.98,.67).high().circle(0,0,1.66),1.44,REPEL)
                    .play("m3",Omen.VOTIVE)),
            field("staff_of_office",0,6,15,
                beat(17,START,draw().high().fan(0,0,0,0,6.85,92),.66,RIGHT).play("m4",Omen.VOTIVE),
                beat(15,MARK,draw().circle(0,0,2.27),1.02,REPEL).play("m9",Omen.VOTIVE)),
            field("benediction",0,15,17,
                beat(23,MARK,draw().floor().ring(0,0,1.41,5.53),.92,DRAW).play("m5",Omen.VOTIVE),
                beat(18,MARK,draw().circle(0,0,2.28),1.02,LAUNCH).play("m10",Omen.VOTIVE)),
            rune("word_of_trial",27));
    }

    // Shards cross from opposite directions. The stolen equipment remains
    // visible but cannot inflict any additional vanilla melee attacks.
    private static List<Move> mirror(){
        return List.of(
            field("looking_glass",0,12,14,
                beat(19,START,draw().fan(0,0,-21,0,11.96,30),.65,LEFT)
                    .pass(-3.12,1.45).play("m1",Omen.REFLECTION),
                beat(13,START,draw().fan(0,0,21,0,11.96,30),.94,RIGHT)
                    .pass(6.12,0).play("m7",Omen.REFLECTION)),
            field("after_you",0,16,19,
                beat(22,MARK,draw().floor().circle(0,0,2.33),.72,LEFT).play("m2",Omen.REFLECTION),
                beat(16,RETARGET,draw().circle(0,0,1.78),.68,RIGHT).play("m8",Omen.REFLECTION),
                beat(15,MARK,draw().spokes(0,0,4,45,.11,5.59,.9),.87,REPEL).play("m9",Omen.REFLECTION)),
            field("folded_step",1.6,11,14,
                beat(21,START,draw().floor().line(-.7,0,.74,11.11,1.35),.83,LAUNCH)
                    .pass(0,5.2).play("m3",Omen.REFLECTION),
                beat(15,FOOT,draw().high().circle(0,0,4.23),.91,REPEL).play("m10",Omen.REFLECTION)),
            field("splintered_self",0,6,14,
                beat(22,START,draw().circle(0,0,2.82).ring(0,0,4.43,6.47),1.14,REPEL)
                    .pass(-2.9,-3.1).play("m4",Omen.REFLECTION)),
            field("refraction",0,15,15,
                beat(23,MARK,draw().line(-4,-1,4,1,1).line(-1,-4,1,4,1).floor().ring(0,0,2.71,4.03),
                    1.08,LAUNCH).pass(2.66,.2).play("m5",Omen.REFLECTION)),
            rune("spell_in_the_mirror",24));
    }
}
