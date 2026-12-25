package dev.wildercord.aura.world;

import dev.wildercord.combat.StrikeField;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static dev.wildercord.aura.world.SchoolGesture.*;
import static dev.wildercord.aura.world.SchoolForms.Anchor.*;
import static dev.wildercord.combat.StrikeField.draw;

/** Each school has four field techniques with its own timing, footwork and
 * counters. They occupy a separate range in the existing technique channel.
 * The original 417 numbered blade techniques retain their keys and IDs. */
public final class SchoolForms {
    private SchoolForms() {}
    public static final int FIRST = 1200;
    public static final int PER_SCHOOL = 4;
    private static final Form[] FORMS = new Form[MastersRules.SCHOOLS*PER_SCHOOL];

    /** BASE is the first footprint, MARK the first target point. FOOT and
     * AIM lock again at the next tell, never after its warning has appeared. */
    public enum Anchor { BASE, MARK, FOOT, AIM }
    public record Beat(SchoolGesture motion, int tell, double share, Anchor anchor, double across, double advance,
                       boolean turn, boolean backhand, StrikeField field) {
        Beat spin() { return new Beat(motion,tell,share,anchor,across,advance,true,backhand,field); }
        Beat reverse() { return new Beat(motion,tell,share,anchor,-across,advance,turn,!backhand,field); }
    }

    public record Form(MasterTechniques.Technique combo, double range, List<Beat> beats) {
        public int school() { return combo.school(); }
        public int id() { return combo.id(); }
        public String hintKey() { return "message.wildercord.master.read."+combo.key(); }
    }

    private static Beat beat(SchoolGesture motion,int tell,double share, Anchor origin, double across, double advance,
                             StrikeField.Builder field) {
        return new Beat(motion,tell,share,origin,across,advance,false,false,field.build());
    }

    private static void form(int id, String name, String answer, double range, int recovery, Beat... beats) {
        int index=id-FIRST;
        List<MasterTechniques.Strike> strikes=new ArrayList<>();
        int elapsed=0;
        int[] impacts=new int[beats.length];
        double sum=0;
        for (int i=0;i<beats.length;i++) {
            var b=beats[i];
            if (b.tell()<(i==0?9:6) || b.share()<=0 || Math.hypot(b.across(),b.advance())>b.tell()*.55)
                throw new IllegalArgumentException(name+" beat "+i);
            impacts[i]=elapsed+=b.tell();
            sum+=b.share();
            strikes.add(new MasterTechniques.Strike(b.motion().primitive(range),b.backhand(),b.turn(),0,
                b.tell()<=8,b.share()>=.88,b.tell(),b.share()));
        }
        if (sum>MasterTechniques.MAX_SHARE || beats.length==0 || beats.length>4 || recovery<7 || FORMS[index]!=null
                || answer.isBlank()) throw new IllegalArgumentException(name);
        var combo=new MasterTechniques.Technique(id,name,index/PER_SCHOOL,List.copyOf(strikes),impacts,recovery,
            MastersRules.ATTACK_COST+3*(beats.length-1));
        FORMS[index]=new Form(combo,range,List.of(beats));
    }

    public static Form byId(int id) {
        return id>=FIRST && id<FIRST+FORMS.length?FORMS[id-FIRST]:null;
    }

    public static List<Form> all() { return List.of(FORMS); }

    /** A school-specific first exchange, then a rotation with no immediate
     * repeats. Avoid the last two forms when range and aura permit. */
    static Form choose(int school,double distance,double aura,int phase,int last,int prior,int roll) {
        if (school<0 || school>=MastersRules.SCHOOLS || !Double.isFinite(distance+aura) || distance<0) return null;
        int start=school*PER_SCHOOL;
        int first=last==0?0:Math.floorMod(roll+phase,PER_SCHOOL);
        Form fallback=null;
        for (int i=0;i<PER_SCHOOL;i++) {
            var candidate=FORMS[start+(first+i)%PER_SCHOOL];
            if (candidate.id()==last || distance>candidate.range() || aura<candidate.combo().cost()+MastersRules.GUARD_COST) continue;
            if (candidate.id()!=prior) return candidate;
            fallback=candidate;
        }
        return fallback;
    }

    static {
        // Ember. Fire starts at the cut, catches on the ground and spreads.
        form(1200, "bellows_path", "Leave the red lane, then jump the flare.", 10,11,
            beat(FIREBRAND,13,.63,BASE,0,1.8,draw().line(0,-.3,0,10.4,.93)),
            beat(STOKE,9,.65,BASE,0,-.6,draw().floor().line(-2.7,0,-2.7,10,1.73).line(2.7,0,2.7,10,1.73)));
        form(1201, "hearth_spill", "Clear the coals, then step back inside.", 9,13,
            beat(STOKE,12,.58,MARK,-1.5,0,draw().circle(0,0,1.9)),
            beat(FIREBRAND,11,.84,MARK,0,1.6,draw().ring(0,0,2,4.1)));
        form(1202, "wildfire_fan", "Slip between the forks. Duck the return.", 8,10,
            beat(STOKE,11,.7,BASE,0,1,draw().line(0,0,0,9,.65).line(0,0,-5,7,.65).line(0,0,5,7,.65)),
            beat(STOKE,9,.52,FOOT,1.25,0,draw().high().line(-4,2.6,4,2.6,2.7)).reverse());
        form(1203, "bonfire_heart", "Jump the first blast. Move out of the next two.", 5.8,15,
            beat(FIREBRAND,13,.58,BASE,0,0,draw().floor().circle(0,0,5.9)),
            beat(STOKE,7,.44,AIM,1.6,0,draw().circle(0,0,1.52)),
            beat(FIREBRAND,9,.62,AIM,0,2.3,draw().circle(0,0,2.1)));

        // Gale. Each cut opens a route across the duel, then turns in the air.
        form(1204, "returning_kite", "Dodge the diagonal. Turn to face the return.", 9,9,
            beat(KITE,10,.57,BASE,-3.3,2.25,draw().line(-3,1,0,4.5,.79).line(0,4.5,3,9,.79)),
            beat(PINWHEEL,8,.63,FOOT,3.3,2,draw().line(0,-.2,0,9,.93)));
        form(1205, "vane_vault", "Step past the landing and duck the high spin.", 10,8,
            beat(KITE,12,.7,MARK,2.4,3.25,draw().circle(0,0,2.2)),
            beat(PINWHEEL,7,.52,FOOT,0,1,draw().high().circle(0,0,4.8)).spin());
        form(1206, "swallow_stairs", "Cross the first gust and keep moving sideways.", 8,10,
            beat(KITE,10,.48,BASE,-2.3,1.4,draw().line(-3,0,3,7,.76)),
            beat(KITE,7,.47,BASE,-2.55,1.3,draw().line(3,0,-3,7,.8)).reverse(),
            beat(PINWHEEL,8,.57,FOOT,0,1.8,draw().floor().circle(0,0,4.45)));
        form(1207, "eye_of_the_gust", "Enter the eye, then leave by the open side.", 6,12,
            beat(PINWHEEL,13,.78,BASE,1.8,-.6,draw().ring(0,0,2,6.15)).spin(),
            beat(KITE,9,.62,BASE,2.5,2,draw().line(-4,0,0,0,2.4).circle(0,0,2.4)).reverse());

        // Stone. Slow, planted impacts promote jumping and finding the fault gap.
        form(1208, "quarry_steps", "Jump each advancing ledge.", 10,15,
            beat(PILE_DRIVER,15,.56,BASE,0,.28,draw().floor().line(-3.8,1.72,3.8,1.72,1.79)),
            beat(BUTTRESS,8,.48,BASE,0,.53,draw().floor().line(-4.4,5.16,4.4,5.16,1.82)),
            beat(PILE_DRIVER,9,.58,BASE,0,.43,draw().floor().line(-5.1,8.7,5.1,8.7,1.86)));
        form(1209, "dolmen_press", "Stand on the seam, then abandon it.", 9,14,
            beat(BUTTRESS,14,.69,BASE,0,0,draw().line(-2.9,-1,-2.9,10,2.05).line(2.9,-1,2.9,10,2.05)),
            beat(PILE_DRIVER,11,.9,BASE,0,.94,draw().line(0,-1,0,10,1.43)));
        form(1210, "granite_drum", "Jump the first ring and run in close.", 6.4,16,
            beat(PILE_DRIVER,16,.83,BASE,0,0,draw().floor().circle(0,0,3.15)),
            beat(BUTTRESS,9,.78,BASE,0,0,draw().ring(0,0,3,6.8)));
        form(1211, "split_monolith", "Clear the slab. Move diagonally at the cracks.", 10,17,
            beat(BUTTRESS,16,.75,MARK,0,-.55,draw().circle(0,0,2.22)),
            beat(PILE_DRIVER,11,.92,MARK,0,.56,draw().spokes(0,0,4,0,0,5,.9)));

        // Rime. Straight crystal lines alternate with safe pockets.
        form(1212, "hoarfrost_lattice", "Leave the point, then stand between the ice spokes.", 10,11,
            beat(NEEDLE,12,.51,MARK,0,1.7,draw().circle(0,0,1.35)),
            beat(SHATTER,12,.86,MARK,0,-1,draw().spokes(0,0,6,30,0,5.2,.58)));
        form(1213, "frozen_window", "Stay inside the ice until the centre flashes.", 10,12,
            beat(SHATTER,12,.56,MARK,0,0,draw().ring(0,0,1.88,4.3)),
            beat(NEEDLE,10,.81,MARK,0,1.25,draw().circle(0,0,2.03)));
        form(1214, "skaters_weave", "Follow the moving gaps in the three rows.", 9,10,
            beat(NEEDLE,13,.6,BASE,2,1,draw().line(0,0,0,9.2,.82).line(-4,0,-4,9.2,.82).line(4,0,4,9.2,.82)),
            beat(NEEDLE,8,.56,BASE,2,1,draw().line(-2,0,-2,9.2,.91).line(2,0,2,9.2,.91)).reverse(),
            beat(SHATTER,8,.48,BASE,0,-1,draw().floor().line(-5,4.5,5,4.5,4.5)));
        form(1215, "whiteout_shards", "Sidestep twice. The second thrust takes a new bearing.", 11,12,
            beat(SHATTER,14,.72,BASE,0,0,draw().line(-4.1,0,0,7,.9).line(4.1,0,0,7,.9).line(0,7,0,11,.9)),
            beat(NEEDLE,9,.73,FOOT,0,3.6,draw().line(0,-1,0,11,1.05)));

        // Thunder. A rod marks the point where the returning flash will fork.
        form(1216, "rod_and_fork", "Step off the line, then dodge the three branches.", 11,11,
            beat(QUICKDRAW,10,.54,BASE,0,3.38,draw().line(0,-.24,0,11,.67)),
            beat(ROD,8,.82,MARK,0,0,draw().circle(0,0,1.12).spokes(0,0,3,0,.95,5,.77)));
        form(1217, "storm_switch", "Cross the zigzag before the second flash.", 10,12,
            beat(ROD,12,.63,BASE,-1.8,1.8,draw().line(0,0,-2.55,3,.74).line(-2.55,3,2.55,6.7,.74).line(2.55,6.7,0,10,.74)),
            beat(QUICKDRAW,8,.75,BASE,3.6,2,draw().line(0,0,2.55,3,.74).line(2.55,3,-2.55,6.7,.74).line(-2.55,6.7,0,10,.74)));
        form(1218, "thrice_struck", "Three lightning marks. Move after each flash.", 10,12,
            beat(ROD,10,.47,AIM,1.1,0,draw().circle(0,0,1.33)),
            beat(ROD,7,.48,AIM,1.7,0,draw().circle(0,0,1.45)).reverse(),
            beat(QUICKDRAW,9,.66,AIM,0,3.3,draw().circle(0,0,1.94)));
        form(1219, "flashover", "Duck the blue band, then jump the ground current.", 6,9,
            beat(QUICKDRAW,11,.74,BASE,0,1,draw().high().line(-4,3,4,3,3.3)),
            beat(ROD,7,.63,BASE,0,-.94,draw().floor().spokes(0,3,5,0,0,5.1,1.1)));

        // Verdant. A seed spot sprouts outward. The unmarked gaps remain open.
        form(1220, "seed_and_thorn", "Leave the seed and find a gap between the petals.", 10,12,
            beat(SOW,12,.56,MARK,1.36,0,draw().circle(0,0,1.68)),
            beat(BLOOM,10,.7,MARK,0,-.74,draw().circle(-2.6,0,1.46).circle(2.6,0,1.46).circle(0,-2.6,1.46).circle(0,2.6,1.46)));
        form(1221, "trellis_vault", "Jump the vines. Avoid the rose at your feet.", 8,10,
            beat(BLOOM,13,.55,BASE,0,0,draw().floor().line(-4,2,4,2,.9).line(-4,5,4,5,.9).line(-4,8,4,8,.9)),
            beat(SOW,9,.71,AIM,0,1.18,draw().circle(0,0,1.95)));
        form(1222, "briar_crook", "Slip through the open end of the hedge.", 9,13,
            beat(SOW,12,.58,MARK,-1,0,draw().line(-2.4,-2,-2.4,2,.87).line(-2.4,2,2.4,2,.87).line(2.4,2,2.4,-2,.87)),
            beat(BLOOM,11,.89,MARK,0,1,draw().circle(0,.78,2.88)));
        form(1223, "roots_underfoot", "Jump the roots twice and leave the trunk.", 6.5,13,
            beat(SOW,11,.46,MARK,0,0,draw().floor().circle(0,0,3)),
            beat(SOW,8,.49,AIM,0,0,draw().floor().circle(0,0,3.25)).reverse(),
            beat(BLOOM,9,.67,BASE,0,0,draw().circle(0,0,3.7)));

        // Hollow. Inside-out patterns and seams left deliberately empty.
        form(1224, "negative_space", "Hug the centre, then run through the split.", 10,13,
            beat(UNRAVEL,14,.76,MARK,-2.5,.85,draw().ring(0,0,1.25,5.67)),
            beat(WRAITH,11,.75,MARK,2.5,1.6,draw().line(0,-5,0,5,1.48)));
        form(1225, "empty_corridor", "Keep to the centre. Duck the closing gate.", 10,11,
            beat(WRAITH,11,.76,BASE,2.6,2.3,draw().line(-3,0,-3,10,2.25).line(3,0,3,10,2.25)),
            beat(UNRAVEL,9,.69,BASE,0,-1.4,draw().high().line(0,0,0,10,3.9)));
        form(1226, "dark_between", "Stand between the dark rings. Jump the last pulse.", 7,13,
            beat(UNRAVEL,13,.71,BASE,0,0,draw().circle(0,0,2.24).ring(0,0,4.2,7.4)),
            beat(WRAITH,9,.68,BASE,0,2,draw().floor().ring(0,0,1.89,4.53)).spin());
        form(1227, "noonday_void", "Leave the dark mark, then cross the open diagonal.", 9,12,
            beat(WRAITH,11,.56,MARK,-2.67,1.2,draw().circle(0,0,1.83)),
            beat(UNRAVEL,9,.51,MARK,0,-.87,draw().line(-5,-5,5,5,1.07)),
            beat(WRAITH,8,.53,MARK,2.67,1.2,draw().line(5,-5,-5,5,1.07)));

        // Starlit. The first target fixes the constellation on the ground.
        form(1228, "north_star", "Move off the star. Keep clear of its four points.", 11,12,
            beat(ZENITH,15,.65,MARK,0,-.73,draw().circle(0,0,2.25)),
            beat(COMET,10,.79,MARK,0,2.61,draw().spokes(0,0,4,45,1.21,6,.9).ring(0,0,3.8,4.83)));
        form(1229, "hunting_stars", "The stars follow twice. Leave the third cluster.", 11,14,
            beat(COMET,12,.53,AIM,-1.82,1.4,draw().circle(0,0,1.74)),
            beat(COMET,10,.52,AIM,-1.82,1.4,draw().circle(0,0,1.74)).reverse(),
            beat(ZENITH,11,.57,AIM,0,-.61,draw().circle(0,0,1.67).circle(-3,1.2,1.6).circle(3,1.2,1.6)));
        form(1230, "fallen_lyre", "Step off the strings. The bridge falls across them.", 9,13,
            beat(ZENITH,13,.7,BASE,0,0,draw().line(0,0,0,10,.61).line(-1,0,-4,10,.61).line(1,0,4,10,.61)),
            beat(COMET,9,.74,MARK,1.74,2.67,draw().line(-5,0,5,0,1.38)));
        form(1231, "five_lanterns", "Stay close until the outer stars fall.", 8,14,
            beat(ZENITH,14,.74,MARK,0,.31,draw().circle(-3,0,1.45).circle(3,0,1.45).circle(0,3,1.45).circle(0,-3,1.45)),
            beat(COMET,11,.91,MARK,0,2.51,draw().circle(0,0,2.72)));

        // Hourglass. The original mark survives both forward and reverse motion.
        form(1232, "borrowed_second", "Keep the first mark clear. Time returns to it.", 10,13,
            beat(WIND,13,.46,MARK,1.78,.83,draw().circle(0,0,1.64)),
            beat(WIND,8,.43,AIM,0,1.6,draw().circle(0,0,1.44)),
            beat(UNWIND,12,.72,MARK,-1.78,-2.2,draw().circle(0,0,2.6)));
        form(1233, "pendulum_gate", "Cross to the opposite side at each swing.", 9,12,
            beat(WIND,13,.59,BASE,-1.24,0,draw().line(-4,0,0,9,1.82)),
            beat(UNWIND,9,.45,BASE,2.48,0,draw().line(4,0,0,9,1.82)),
            beat(WIND,9,.56,BASE,-1.24,0,draw().line(-4,0,0,9,1.82)));
        form(1234, "clockwise", "Wait in the gap. The hands turn onto the diagonals.", 7,11,
            beat(UNWIND,13,.71,BASE,0,0,draw().line(0,-4,0,7,.91).line(-5,1,5,1,.91)),
            beat(WIND,11,.8,BASE,0,0,draw().line(-5,-4,5,6,.91).line(-5,6,5,-4,.91)).spin());
        form(1235, "sands_recalled", "Run out, return to the mark, then leave it.", 10,14,
            beat(WIND,12,.53,MARK,0,1,draw().circle(0,0,1.89)),
            beat(UNWIND,10,.43,MARK,0,1,draw().ring(0,0,2,5)),
            beat(UNWIND,10,.66,MARK,0,-2,draw().circle(0,0,2)));

        // Crimson. A short, relentless rush through scissoring cuts.
        form(1236, "red_shears", "Move off the crossing. Duck the finishing cut.", 9,12,
            beat(FANG,10,.52,BASE,2.5,2.2,draw().line(-3.7,0,3.7,9,1.07)),
            beat(FANG,7,.51,BASE,2.5,2,draw().line(3.7,0,-3.7,9,1.07)).reverse(),
            beat(SCISSORS,8,.65,FOOT,0,1.5,draw().high().circle(0,0,4.2)));
        form(1237, "heartseeker", "Escape the hook and sidestep the point.", 8,10,
            beat(FANG,11,.63,MARK,-1.65,2.28,draw().line(-3.45,-1.38,0,.87,1).line(0,.87,3.45,-1.38,1)),
            beat(SCISSORS,9,.83,FOOT,0,3.91,draw().line(0,0,0,9,.93)));
        form(1238, "scarlet_vise", "Cross the open centre before it shuts.", 9,11,
            beat(SCISSORS,12,.72,BASE,0,1.2,draw().line(-4.6,0,-.74,9,.93).line(4.6,0,.74,9,.93)),
            beat(FANG,9,.82,BASE,0,2.67,draw().line(0,0,0,9,1.45)));
        form(1239, "three_claws", "Keep circling. Jump the last sweep.", 6.5,11,
            beat(FANG,10,.49,FOOT,2.4,1.22,draw().line(0,0,0,6.7,1.05)),
            beat(FANG,7,.48,FOOT,2.4,1.22,draw().line(0,0,0,6,1.15)).reverse(),
            beat(SCISSORS,8,.62,FOOT,0,.86,draw().floor().circle(0,0,4.1)).spin());

        // Tide. Wide fronts alternate with rips and a pull toward the master.
        form(1240, "shore_break", "Jump the wave. It washes back across the same shore.", 10,13,
            beat(BREAKER,14,.55,MARK,0,1.2,draw().floor().line(-6,0,6,0,1.88)),
            beat(REEL,10,.54,MARK,0,-1.83,draw().floor().line(-6,2,6,2,1.79)),
            beat(REEL,8,.5,MARK,0,-.8,draw().floor().line(-6,-1,6,-1,1.79)));
        form(1241, "undertow_channel", "Leave the current, then get clear of the caster.", 10,14,
            beat(REEL,13,.54,BASE,0,0,draw().line(0,-1,0,10,2.14)),
            beat(BREAKER,11,.89,BASE,0,0,draw().circle(0,0,4.05)));
        form(1242, "whirlpool_stair", "Walk into the shrinking eye.", 8.5,12,
            beat(REEL,13,.55,MARK,1.3,-.5,draw().ring(0,0,3.4,5.9)),
            beat(REEL,9,.49,MARK,-2,.63,draw().ring(0,0,1.75,3.61)),
            beat(BREAKER,10,.62,MARK,.7,.85,draw().ring(0,0,.81,2.28)));
        form(1243, "split_stream", "Jump the turn or stay between both currents.", 9.4,12,
            beat(BREAKER,11,.72,BASE,1.4,1.18,draw().line(-1,0,-3.6,10,1.61).line(1,0,3.6,10,1.61)),
            beat(REEL,10,.74,BASE,0,-1,draw().floor().line(-5,4.5,5,4.5,3.2)));

        // Iron. Hold the line, drive forward and follow the guard with a pommel blow.
        form(1244, "battering_line", "Leave the ram path. Sidestep the hammer.", 10,15,
            beat(RAM,16,.76,BASE,0,4.32,draw().line(0,-1,0,10.2,1.24)),
            beat(HAMMER,10,.81,FOOT,0,.6,draw().line(0,-.33,0,5.3,1.47)));
        form(1245, "anvil_and_pin", "Evade the overhead strike, then jump.", 8.3,16,
            beat(HAMMER,15,.89,MARK,0,1.32,draw().line(0,-2.42,0,2.42,1.46)),
            beat(RAM,9,.66,MARK,0,1.37,draw().floor().spokes(0,0,4,0,.18,5.1,1.19)));
        form(1246, "riveted_wall", "Slip along the centre until the hammer drops.", 9,13,
            beat(RAM,14,.64,BASE,0,2.1,draw().line(-2.21,-.4,-2.21,9,1.24).line(2.21,-.4,2.21,9,1.24)),
            beat(HAMMER,12,.86,MARK,0,0,draw().circle(0,0,2.53)));
        form(1247, "foundry_lock", "Duck the guard and escape the close crush.", 5.3,14,
            beat(RAM,13,.71,BASE,0,1.55,draw().high().line(-3.4,2.42,3.4,2.42,3)),
            beat(HAMMER,10,.8,FOOT,0,0,draw().circle(0,0,3.3)));

        // Dune. The outer lanes are mirages of the first slide.
        form(1248, "shifting_sickle", "Jump the sand, then take the opening between the crescents.", 9,11,
            beat(SANDSKATE,11,.64,MARK,-3.2,1.7,draw().floor().line(-3.78,0,3.78,0,1.85)),
            beat(MIRAGE,9,.76,MARK,3.3,.74,draw().circle(-2.93,.2,2.13).circle(2.93,.2,2.13)));
        form(1249, "glasswind", "Duck the false horizon. Jump the returning edge.", 8,11,
            beat(MIRAGE,12,.63,BASE,1.71,.31,draw().high().line(-5,0,4.58,8,1.55)),
            beat(SANDSKATE,9,.72,BASE,-2.41,2.36,draw().floor().line(5,0,-4.58,8,1.69)));
        form(1250, "lost_oasis", "The oasis moves. Find the second safe centre.", 10,13,
            beat(MIRAGE,14,.73,MARK,-1,0,draw().ring(1.3,0,1.96,5)),
            beat(MIRAGE,12,.77,MARK,-2,0,draw().ring(-1.3,0,1.46,5)).reverse());
        form(1251, "drifting_walls", "Follow the corridor as it slides across the sand.", 9,11,
            beat(SANDSKATE,13,.52,BASE,1.5,1.15,draw().line(-4,0,-4,9,2.21).line(2,0,2,9,2.21)),
            beat(SANDSKATE,9,.46,BASE,2.9,1.15,draw().line(-2,0,-2,9,2.21).line(4,0,4,9,2.21)).reverse(),
            beat(MIRAGE,9,.6,BASE,1.4,-.46,draw().floor().line(0,0,0,9,3)));

        // Echo. Old paths ring out unchanged while the duelist circles away.
        form(1252, "aftertone", "Avoid the first line twice. Leave the reflected line.", 11,12,
            beat(CHIME,12,.54,BASE,1.42,1.6,draw().line(0,0,0,11,.85)),
            beat(RESONATE,8,.47,BASE,1.13,0,draw().line(-2.6,0,-2.6,11,.8).line(2.6,0,2.6,11,.8)),
            beat(CHIME,9,.66,BASE,-2.55,0,draw().line(0,0,0,11,1.36)).reverse());
        form(1253, "chamber_music", "Leave the mark. The echoes close in on it.", 10,12,
            beat(CHIME,13,.48,MARK,0,0,draw().circle(0,0,1.4)),
            beat(RESONATE,8,.5,MARK,0,0,draw().ring(0,0,2.83,4.72)),
            beat(RESONATE,9,.65,MARK,0,0,draw().circle(0,0,2.49)));
        form(1254, "answering_bells", "Dodge the new note and the old one.", 10,13,
            beat(CHIME,11,.46,MARK,-2,1,draw().line(-4,0,4,0,1.25)),
            beat(CHIME,8,.46,AIM,0,0,draw().line(0,-4,0,4,1.17)).reverse(),
            beat(RESONATE,10,.69,MARK,2,1,draw().line(-4,0,4,0,1.25).line(0,-4,0,4,1.17)));
        form(1255, "twin_overtones", "Jump the first note. Duck its echo.", 7,10,
            beat(CHIME,11,.73,MARK,0,1.7,draw().floor().circle(0,0,4.1)),
            beat(RESONATE,10,.76,MARK,0,-1.7,draw().high().circle(0,0,4.1)));

        // Dawn. Narrow rays open like shutters until only the gaps remain.
        form(1256, "eastern_shutters", "Cross the centre ray, then stay between the outer rays.", 11,13,
            beat(SALUTE,12,.68,BASE,0,0,draw().line(0,0,0,11,.82)),
            beat(DAYBREAK,10,.81,BASE,0,.8,draw().line(-1.1,0,-6,10,1.03).line(1.1,0,6,10,1.03)));
        form(1257, "solar_disc", "Run out of the disc, then back through the halo.", 10,12,
            beat(SALUTE,14,.76,MARK,0,.5,draw().circle(0,0,2.41)),
            beat(DAYBREAK,11,.79,MARK,0,1,draw().ring(0,0,2.41,5.57)));
        form(1258, "sundial_sweep", "Follow the blade of light from one side to the other.", 10,11,
            beat(DAYBREAK,12,.44,BASE,0,.53,draw().line(0,0,-5,10,1.24)),
            beat(SALUTE,8,.48,BASE,0,.53,draw().line(0,0,0,11,1.24)),
            beat(DAYBREAK,8,.66,BASE,0,.53,draw().line(0,0,5,10,1.24)).reverse());
        form(1259, "sky_ladder", "Jump the first light. Duck the next. Escape the summit.", 8.5,14,
            beat(SALUTE,13,.47,BASE,0,.84,draw().floor().line(-4,4,4,4,4.3)),
            beat(DAYBREAK,10,.52,BASE,0,.84,draw().high().line(-4,4,4,4,4.3)),
            beat(SALUTE,11,.59,AIM,0,0,draw().circle(0,0,2.07)));

        // Venom. The coiling trail is traced in overlapping pools.
        form(1260, "adder_trail", "Cross the winding trail and dodge the fang.", 10,12,
            beat(COIL,13,.68,BASE,-2.15,1,draw().circle(0,1,1.31).circle(-1.4,2.9,1.42).circle(0,4.8,1.42)
                .circle(1.4,6.73,1.42).circle(0,8.84,1.48)),
            beat(STING,9,.8,FOOT,0,3.39,draw().line(0,-.4,0,10,.84)));
        form(1261, "shed_skin", "Escape the first pool. It bursts a second time.", 10,12,
            beat(STING,12,.49,MARK,0,2.2,draw().circle(0,0,1.39)),
            beat(COIL,9,.5,AIM,2.4,0,draw().ring(0,0,1.6,3.14)),
            beat(COIL,11,.59,MARK,2.4,-1.93,draw().circle(0,0,3.04)).reverse());
        form(1262, "hooked_fangs", "Stay between the fangs, then leave the centre.", 9.5,10,
            beat(STING,11,.61,BASE,1.36,2.3,draw().line(-2,0,-1.49,10,.84).line(2,0,1.49,10,.84)),
            beat(STING,9,.78,BASE,1.5,2.3,draw().line(0,-.3,0,10,1.06)).reverse());
        form(1263, "snakes_nest", "Jump the coil. Sidestep the two bites.", 6.8,12,
            beat(COIL,12,.54,BASE,0,0,draw().floor().ring(0,0,1.45,6.76)).spin(),
            beat(STING,8,.47,FOOT,1.91,1.94,draw().line(0,0,0,7.51,.93)),
            beat(STING,9,.58,FOOT,1.91,1.94,draw().line(0,0,0,7.51,.84)).reverse());

        if (Arrays.stream(FORMS).anyMatch(java.util.Objects::isNull))
            throw new IllegalStateException("Missing school form");
    }
}
