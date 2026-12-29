package dev.wildercord.aura.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static dev.wildercord.aura.world.SchoolGesture.*;
import static dev.wildercord.aura.world.SchoolForms.Anchor.*;
import static dev.wildercord.aura.world.SchoolForms.Plane.*;

/** Each school has four close combat sequences with its own timing, footwork and
 * counters. They occupy a separate range in the existing technique channel.
 * The original 417 numbered blade techniques retain their keys and IDs. */
public final class SchoolForms {
    private SchoolForms() {}
    public static final int FIRST = 1200;
    public static final int PER_SCHOOL = 4;
    private static final Form[] FORMS = new Form[MastersRules.SCHOOLS*PER_SCHOOL];

    /** BASE is the first footprint, MARK the first target point. FOOT and
     * AIM lock again at the next tell, never after its warning has appeared. */
    public enum Plane { FLOOR, FULL, HIGH }
    public enum Anchor { BASE, MARK, FOOT, AIM }
    public record Beat(SchoolGesture motion, int tell, double share, Anchor anchor, double across, double advance,
                       boolean turn, boolean backhand, Plane plane) {
        Beat spin() { return new Beat(motion,tell,share,anchor,across,advance,true,backhand,plane); }
        Beat reverse() { return new Beat(motion,tell,share,anchor,-across,advance,turn,!backhand,plane); }
    }

    public record Form(MasterTechniques.Technique combo, double range, List<Beat> beats) {
        public int school() { return combo.school(); }
        public int id() { return combo.id(); }
        public String hintKey() { return "message.wildercord.master.read."+combo.key(); }
    }

    private static Beat beat(SchoolGesture motion,int tell,double share, Anchor origin, double across, double advance,
                             Plane plane) {
        return new Beat(motion,tell,share,origin,across,advance,false,false,plane);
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

    private static boolean available(Form form,double distance,double aura,int last){
        return form.id()!=last && distance<=form.range() && aura>=form.combo().cost()+MastersRules.GUARD_COST;
    }

    /** A returning visitor can elicit a particular form. Never label a
     * fallback as that response or revive either of the last two. */
    static Form preferred(int school,double distance,double aura,int last,int prior,int local){
        if(school<0 || school>=MastersRules.SCHOOLS || local<0 || local>=PER_SCHOOL ||
                !Double.isFinite(distance+aura) || distance<0)return null;
        var form=FORMS[school*PER_SCHOOL+local];
        return form.id()!=prior && available(form,distance,aura,last)?form:null;
    }

    /** A school-specific first exchange, then a rotation with no immediate
     * repeats. Avoid the last two forms when range and aura permit. */
    static Form choose(int school,double distance,double aura,int phase,int last,int prior,int roll) {
        if (school<0 || school>=MastersRules.SCHOOLS || !Double.isFinite(distance+aura) || distance<0) return null;
        int start=school*PER_SCHOOL;
        int first=last==0?0:Math.floorMod(roll+phase,PER_SCHOOL);
        Form fallback=null;
        for (int i=0;i<PER_SCHOOL;i++) {
            var candidate=FORMS[start+(first+i)%PER_SCHOOL];
            if (!available(candidate,distance,aura,last)) continue;
            if (candidate.id()!=prior) return candidate;
            fallback=candidate;
        }
        return fallback;
    }

    static {
        // ember
        form(1200, "bellows_path", "Sidestep the downward chop, then jump the low return.", 6.0,11,
            beat(FIREBRAND,13,.63,BASE,0,1.8,FULL),
            beat(STOKE,9,.65,BASE,0,-.6,FLOOR));
        form(1201, "hearth_spill", "Move away from the rising edge. The heavy drop follows.", 5.7,13,
            beat(STOKE,12,.58,MARK,-1.5,0,FULL),
            beat(FIREBRAND,11,.84,MARK,0,1.6,FULL));
        form(1202, "wildfire_fan", "Back out of the first slash. Duck under the return.", 5.3,10,
            beat(STOKE,11,.7,BASE,0,1,FULL),
            beat(STOKE,9,.52,FOOT,1.25,0,HIGH).reverse());
        form(1203, "bonfire_heart", "Jump the ankle cut. Two more blows follow your landing.", 5.8,15,
            beat(FIREBRAND,13,.58,BASE,0,0,FLOOR),
            beat(STOKE,7,.44,AIM,1.6,0,FULL),
            beat(FIREBRAND,9,.62,AIM,0,2.3,FULL));

        // gale
        form(1204, "returning_kite", "Watch the leaping hand. Clear the far wing on its return.", 5.0,9,
            beat(KITE,10,.57,BASE,-3.3,2.25,FULL),
            beat(PINWHEEL,8,.63,FOOT,3.3,2,FULL));
        form(1205, "vane_vault", "Step off the landing point, then duck the high turn.", 5.7,8,
            beat(KITE,12,.7,MARK,2.4,3.25,FULL),
            beat(PINWHEEL,7,.52,FOOT,0,1,HIGH).spin());
        form(1206, "swallow_stairs", "Two vaults change sides. Jump the final sweep.", 5.0,10,
            beat(KITE,10,.48,BASE,-2.3,1.4,FULL),
            beat(KITE,7,.47,BASE,-2.55,1.3,FULL).reverse(),
            beat(PINWHEEL,8,.57,FOOT,0,1.8,FLOOR));
        form(1207, "eye_of_the_gust", "Wait for the turn to commit before dodging the leap.", 6.0,12,
            beat(PINWHEEL,13,.78,BASE,1.8,-.6,FULL).spin(),
            beat(KITE,9,.62,BASE,2.5,2,FULL).reverse());

        // stone
        form(1208, "quarry_steps", "Three cuts near the ground. Keep clear until the last slam.", 6.7,15,
            beat(PILE_DRIVER,15,.56,BASE,0,.28,FLOOR),
            beat(BUTTRESS,8,.48,BASE,0,.53,FLOOR),
            beat(PILE_DRIVER,9,.58,BASE,0,.43,FLOOR));
        form(1209, "dolmen_press", "Give the shoulder room, then slip beside the overhead strike.", 6.3,14,
            beat(BUTTRESS,14,.69,BASE,0,0,FULL),
            beat(PILE_DRIVER,11,.9,BASE,0,.94,FULL));
        form(1210, "granite_drum", "Jump the first cut. The second comes through the middle.", 6.4,16,
            beat(PILE_DRIVER,16,.83,BASE,0,0,FLOOR),
            beat(BUTTRESS,9,.78,BASE,0,0,FULL));
        form(1211, "split_monolith", "The sword comes back down on the same spot. Leave it.", 7.0,17,
            beat(BUTTRESS,16,.75,MARK,0,-.55,FULL),
            beat(PILE_DRIVER,11,.92,MARK,0,.56,FULL));

        // rime
        form(1212, "hoarfrost_lattice", "Move across the point and keep going through the riposte.", 5.7,11,
            beat(NEEDLE,12,.51,MARK,0,1.7,FULL),
            beat(SHATTER,12,.86,MARK,0,-1,FULL));
        form(1213, "frozen_window", "Back off the first cut. Sidestep the long thrust.", 5.7,12,
            beat(SHATTER,12,.56,MARK,0,0,FULL),
            beat(NEEDLE,10,.81,MARK,0,1.25,FULL));
        form(1214, "skaters_weave", "Two skating thrusts cross over. Jump the low finish.", 6.0,10,
            beat(NEEDLE,13,.6,BASE,2,1,FULL),
            beat(NEEDLE,8,.56,BASE,2,1,FULL).reverse(),
            beat(SHATTER,8,.48,BASE,0,-1,FLOOR));
        form(1215, "whiteout_shards", "Move outside the cut, then step across the thrust.", 6.3,12,
            beat(SHATTER,14,.72,BASE,0,0,FULL),
            beat(NEEDLE,9,.73,FOOT,0,3.6,FULL));

        // thunder
        form(1216, "rod_and_fork", "Leave the drawing side. The next strike comes down.", 5.0,11,
            beat(QUICKDRAW,10,.54,BASE,0,3.38,FULL),
            beat(ROD,8,.82,MARK,0,0,FULL));
        form(1217, "storm_switch", "The overhead cut changes sides into a quick draw.", 5.7,12,
            beat(ROD,12,.63,BASE,-1.8,1.8,FULL),
            beat(QUICKDRAW,8,.75,BASE,3.6,2,FULL));
        form(1218, "thrice_struck", "Two aimed drops precede the draw. Keep moving.", 5.0,12,
            beat(ROD,10,.47,AIM,1.1,0,FULL),
            beat(ROD,7,.48,AIM,1.7,0,FULL).reverse(),
            beat(QUICKDRAW,9,.66,AIM,0,3.3,FULL));
        form(1219, "flashover", "Duck the blade, then jump its return at ankle height.", 5.3,9,
            beat(QUICKDRAW,11,.74,BASE,0,1,HIGH),
            beat(ROD,7,.63,BASE,0,-.94,FLOOR));

        // verdant
        form(1220, "seed_and_thorn", "Cross away from the hooked edge. Watch for the rising point.", 5.7,12,
            beat(SOW,12,.56,MARK,1.36,0,FULL),
            beat(BLOOM,10,.7,MARK,0,-.74,FULL));
        form(1221, "trellis_vault", "Jump the low cut, then dodge the newly aimed hook.", 6.0,10,
            beat(BLOOM,13,.55,BASE,0,0,FLOOR),
            beat(SOW,9,.71,AIM,0,1.18,FULL));
        form(1222, "briar_crook", "Wait for the edge to turn. Slip outside the rising blade.", 5.7,13,
            beat(SOW,12,.58,MARK,-1,0,FULL),
            beat(BLOOM,11,.89,MARK,0,1,FULL));
        form(1223, "roots_underfoot", "Two low cuts, then a rising blow. Move clear before landing.", 5.3,13,
            beat(SOW,11,.46,MARK,0,0,FLOOR),
            beat(SOW,8,.49,AIM,0,0,FLOOR).reverse(),
            beat(BLOOM,9,.67,BASE,0,0,FULL));

        // hollow
        form(1224, "negative_space", "Leave your first footprint. Both passes return there.", 6.3,13,
            beat(UNRAVEL,14,.76,MARK,-2.5,.85,FULL),
            beat(WRAITH,11,.75,MARK,2.5,1.6,FULL));
        form(1225, "empty_corridor", "Watch the dragging point. Duck under the returning edge.", 5.3,11,
            beat(WRAITH,11,.76,BASE,2.6,2.3,FULL),
            beat(UNRAVEL,9,.69,BASE,0,-1.4,HIGH));
        form(1226, "dark_between", "Clear the first sweep. Jump the low turn that follows.", 6.0,13,
            beat(UNRAVEL,13,.71,BASE,0,0,FULL),
            beat(WRAITH,9,.68,BASE,0,2,FLOOR).spin());
        form(1227, "noonday_void", "Both flanks threaten the same mark. Back out of reach.", 5.3,12,
            beat(WRAITH,11,.56,MARK,-2.67,1.2,FULL),
            beat(UNRAVEL,9,.51,MARK,0,-.87,FULL),
            beat(WRAITH,8,.53,MARK,2.67,1.2,FULL));

        // starlit
        form(1228, "north_star", "Watch the lifted point. The heavy fall targets the same spot.", 6.7,12,
            beat(ZENITH,15,.65,MARK,0,-.73,FULL),
            beat(COMET,10,.79,MARK,0,2.61,FULL));
        form(1229, "hunting_stars", "Two drops follow your feet. Move again before the lift.", 5.7,14,
            beat(COMET,12,.53,AIM,-1.82,1.4,FULL),
            beat(COMET,10,.52,AIM,-1.82,1.4,FULL).reverse(),
            beat(ZENITH,11,.57,AIM,0,-.61,FULL));
        form(1230, "fallen_lyre", "Clear the rising blade and stay away from its landing.", 6.0,13,
            beat(ZENITH,13,.7,BASE,0,0,FULL),
            beat(COMET,9,.74,MARK,1.74,2.67,FULL));
        form(1231, "five_lanterns", "Wait for the blade to rise, then move off your mark.", 6.3,14,
            beat(ZENITH,14,.74,MARK,0,.31,FULL),
            beat(COMET,11,.91,MARK,0,2.51,FULL));

        // hourglass
        form(1232, "borrowed_second", "The middle cut follows you. The last returns to your first position.", 6.0,13,
            beat(WIND,13,.46,MARK,1.78,.83,FULL),
            beat(WIND,8,.43,AIM,0,1.6,FULL),
            beat(UNWIND,12,.72,MARK,-1.78,-2.2,FULL));
        form(1233, "pendulum_gate", "Step back through all three passes of the pendulum.", 6.0,12,
            beat(WIND,13,.59,BASE,-1.24,0,FULL),
            beat(UNWIND,9,.45,BASE,2.48,0,FULL),
            beat(WIND,9,.56,BASE,-1.24,0,FULL));
        form(1234, "clockwise", "Hold outside the first cut until the turn is over.", 6.0,11,
            beat(UNWIND,13,.71,BASE,0,0,FULL),
            beat(WIND,11,.8,BASE,0,0,FULL).spin());
        form(1235, "sands_recalled", "The final backhand returns to the mark. Leave it empty.", 5.7,14,
            beat(WIND,12,.53,MARK,0,1,FULL),
            beat(UNWIND,10,.43,MARK,0,1,FULL),
            beat(UNWIND,10,.66,MARK,0,-2,FULL));

        // crimson
        form(1236, "red_shears", "Step away from both crossings, then duck the closing edge.", 5.0,12,
            beat(FANG,10,.52,BASE,2.5,2.2,FULL),
            beat(FANG,7,.51,BASE,2.5,2,FULL).reverse(),
            beat(SCISSORS,8,.65,FOOT,0,1.5,HIGH));
        form(1237, "heartseeker", "Leave the first claw. Dodge again after the second lunge commits.", 5.3,10,
            beat(FANG,11,.63,MARK,-1.65,2.28,FULL),
            beat(SCISSORS,9,.83,FOOT,0,3.91,FULL));
        form(1238, "scarlet_vise", "The thrust follows the crossing cut. Sidestep the point.", 5.7,11,
            beat(SCISSORS,12,.72,BASE,0,1.2,FULL),
            beat(FANG,9,.82,BASE,0,2.67,FULL));
        form(1239, "three_claws", "Two passing cuts, then a low turn. Jump the finish.", 5.0,11,
            beat(FANG,10,.49,FOOT,2.4,1.22,FULL),
            beat(FANG,7,.48,FOOT,2.4,1.22,FULL).reverse(),
            beat(SCISSORS,8,.62,FOOT,0,.86,FLOOR).spin());

        // tide
        form(1240, "shore_break", "The blade stays low. Get outside its reach before landing.", 6.3,13,
            beat(BREAKER,14,.55,MARK,0,1.2,FLOOR),
            beat(REEL,10,.54,MARK,0,-1.83,FLOOR),
            beat(REEL,8,.5,MARK,0,-.8,FLOOR));
        form(1241, "undertow_channel", "Move off the hook early. The return drives you farther.", 6.0,14,
            beat(REEL,13,.54,BASE,0,0,FULL),
            beat(BREAKER,11,.89,BASE,0,0,FULL));
        form(1242, "whirlpool_stair", "Leave the centre before the two hooks pull you in.", 6.0,12,
            beat(REEL,13,.55,MARK,1.3,-.5,FULL),
            beat(REEL,9,.49,MARK,-2,.63,FULL),
            beat(BREAKER,10,.62,MARK,.7,.85,FULL));
        form(1243, "split_stream", "Slip the breaking crest, then jump the low return.", 5.3,12,
            beat(BREAKER,11,.72,BASE,1.4,1.18,FULL),
            beat(REEL,10,.74,BASE,0,-1,FLOOR));

        // iron
        form(1244, "battering_line", "Sidestep the charge. The hammer follows your new position.", 7.0,15,
            beat(RAM,16,.76,BASE,0,4.32,FULL),
            beat(HAMMER,10,.81,FOOT,0,.6,FULL));
        form(1245, "anvil_and_pin", "Leave the hammer's mark, then jump the low point.", 6.7,16,
            beat(HAMMER,15,.89,MARK,0,1.32,FULL),
            beat(RAM,9,.66,MARK,0,1.37,FLOOR));
        form(1246, "riveted_wall", "Clear the braced sword. The drop comes back to the same place.", 6.3,13,
            beat(RAM,14,.64,BASE,0,2.1,FULL),
            beat(HAMMER,12,.86,MARK,0,0,FULL));
        form(1247, "foundry_lock", "Duck the high brace. Sidestep the follow-up slam.", 5.3,14,
            beat(RAM,13,.71,BASE,0,1.55,HIGH),
            beat(HAMMER,10,.8,FOOT,0,0,FULL));

        // dune
        form(1248, "shifting_sickle", "Jump the passing edge, then clear the opposite flank.", 5.3,11,
            beat(SANDSKATE,11,.64,MARK,-3.2,1.7,FLOOR),
            beat(MIRAGE,9,.76,MARK,3.3,.74,FULL));
        form(1249, "glasswind", "Duck the high mirage. Jump the sliding cut.", 5.7,11,
            beat(MIRAGE,12,.63,BASE,1.71,.31,HIGH),
            beat(SANDSKATE,9,.72,BASE,-2.41,2.36,FLOOR));
        form(1250, "lost_oasis", "Two cuts meet at your first footprint. Leave it.", 6.3,13,
            beat(MIRAGE,14,.73,MARK,-1,0,FULL),
            beat(MIRAGE,12,.77,MARK,-2,0,FULL).reverse());
        form(1251, "drifting_walls", "Watch the sword change sides twice, then jump.", 6.0,11,
            beat(SANDSKATE,13,.52,BASE,1.5,1.15,FULL),
            beat(SANDSKATE,9,.46,BASE,2.9,1.15,FULL).reverse(),
            beat(MIRAGE,9,.6,BASE,1.4,-.46,FLOOR));

        // echo
        form(1252, "aftertone", "Slip the point and stay away from the first mark for the reply.", 5.7,12,
            beat(CHIME,12,.54,BASE,1.42,1.6,FULL),
            beat(RESONATE,8,.47,BASE,1.13,0,FULL),
            beat(CHIME,9,.66,BASE,-2.55,0,FULL).reverse());
        form(1253, "chamber_music", "One point, two broad answers. Retreat past the fork.", 6.0,12,
            beat(CHIME,13,.48,MARK,0,0,FULL),
            beat(RESONATE,8,.5,MARK,0,0,FULL),
            beat(RESONATE,9,.65,MARK,0,0,FULL));
        form(1254, "answering_bells", "The second thrust aims again. The last returns to the first.", 5.3,13,
            beat(CHIME,11,.46,MARK,-2,1,FULL),
            beat(CHIME,8,.46,AIM,0,0,FULL).reverse(),
            beat(RESONATE,10,.69,MARK,2,1,FULL));
        form(1255, "twin_overtones", "Jump the fork, then duck the ringing edge.", 5.3,10,
            beat(CHIME,11,.73,MARK,0,1.7,FLOOR),
            beat(RESONATE,10,.76,MARK,0,-1.7,HIGH));

        // dawn
        form(1256, "eastern_shutters", "Slip the salute and step away from the descending edge.", 5.7,13,
            beat(SALUTE,12,.68,BASE,0,0,FULL),
            beat(DAYBREAK,10,.81,BASE,0,.8,FULL));
        form(1257, "solar_disc", "Leave the raised blade's mark before the return.", 6.3,12,
            beat(SALUTE,14,.76,MARK,0,.5,FULL),
            beat(DAYBREAK,11,.79,MARK,0,1,FULL));
        form(1258, "sundial_sweep", "The edge changes direction twice. Step out of reach.", 5.7,11,
            beat(DAYBREAK,12,.44,BASE,0,.53,FULL),
            beat(SALUTE,8,.48,BASE,0,.53,FULL),
            beat(DAYBREAK,8,.66,BASE,0,.53,FULL).reverse());
        form(1259, "sky_ladder", "Jump, duck, then dodge the new mark.", 6.0,14,
            beat(SALUTE,13,.47,BASE,0,.84,FLOOR),
            beat(DAYBREAK,10,.52,BASE,0,.84,HIGH),
            beat(SALUTE,11,.59,AIM,0,0,FULL));

        // venom
        form(1260, "adder_trail", "Avoid the uncoiling edge. Step across the following thrust.", 6.0,12,
            beat(COIL,13,.68,BASE,-2.15,1,FULL),
            beat(STING,9,.8,FOOT,0,3.39,FULL));
        form(1261, "shed_skin", "Dodge the point, then leave the place the coil first closed.", 5.7,12,
            beat(STING,12,.49,MARK,0,2.2,FULL),
            beat(COIL,9,.5,AIM,2.4,0,FULL),
            beat(COIL,11,.59,MARK,2.4,-1.93,FULL).reverse());
        form(1262, "hooked_fangs", "Watch the approach change sides. Step across each thrust.", 5.3,10,
            beat(STING,11,.61,BASE,1.36,2.3,FULL),
            beat(STING,9,.78,BASE,1.5,2.3,FULL).reverse());
        form(1263, "snakes_nest", "Jump the low turn. Both thrusts follow your new position.", 5.7,12,
            beat(COIL,12,.54,BASE,0,0,FLOOR).spin(),
            beat(STING,8,.47,FOOT,1.91,1.94,FULL),
            beat(STING,9,.58,FOOT,1.91,1.94,FULL).reverse());

        if (Arrays.stream(FORMS).anyMatch(java.util.Objects::isNull))
            throw new IllegalStateException("Missing school form");
    }
}
