package dev.wildercord.aura.world;

import dev.wildercord.aura.world.MasterAnimationRules.Joint;
import dev.wildercord.aura.world.MasterAnimationRules.Pose;
import dev.wildercord.aura.world.SwordGrip.Grip;
import dev.wildercord.aura.world.SwordGrip.Palm;
import dev.wildercord.aura.world.SwordGrip.Ready;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.aura.world.MasterAnimationRules.*;
import static dev.wildercord.aura.world.SchoolGesture.*;

/** Explicit paths of the weapon and both hands. Pivoting an arm alone
 * points a long blade behind the duellist for much of its useful arc.
 * Instead draw back, hold the chosen line, accelerate through the cut,
 * stop on contact, then let the shoulders carry the sword through. */
public final class SchoolStroke {
    private SchoolStroke() {}

    public record Action(Ready hands,Pose body,float charge,float relative,float force,int beat,SchoolGesture gesture,boolean reverse,float drive,float travel) {}

    private record Path(Grip chamber,Grip impact,Grip follow) {
        Path reverse() { return new Path(chamber.reverse(),impact.reverse(),follow.reverse()); }
    }

    private static Grip g(float x,float y,float z,float azimuth,float altitude,float roll) {
        return new Grip(x,y,z,azimuth,altitude,roll);
    }

    /** Chamber, contact and exit. The six columns give the palm in shoulder
     * space, bearing, elevation and the angle of the edge. Bearings are
     * relative to the facing that was accepted by the server. */
    private static Path blade(SchoolGesture gesture) {
        return switch(gesture) {
            case STOKE -> new Path(g(-4,-6,-3,-78,-19,19),g(-1,-2,-7,5,21,-6),g(0,2,-5,53,63,-20));
            case FIREBRAND -> new Path(g(-3,4,-4,-16,113,6),g(-2,-3,-6,-4,-18,0),g(-1,-6,-4,21,-26,19));
            case PINWHEEL -> new Path(g(-9,0,4,-132,3,-69),g(-3,0,-8,6,5,-82),g(1,1,-5,106,14,-101));
            case KITE -> new Path(g(-9,-4,2,-99,-13,21),g(-5,2,-7,-9,21,-37),g(0,5,-3,82,46,-69));
            case PILE_DRIVER -> new Path(g(-2,6,-3,-3,139,0),g(-1,-5,-6,0,-34,0),g(-1,-6,-5,-2,-47,0));
            case BUTTRESS -> new Path(g(-3,0,-6,-67,24,-16),g(-2,-3,-7,2,-23,4),g(0,-4,-6,39,-32,11));
            case NEEDLE -> new Path(g(-7,0,-2,-16,2,11),g(-4,-1,-9,1,0,4),g(-4,-1,-8,3,-2,21));
            case SHATTER -> new Path(g(-1,4,-5,86,39,20),g(-5,0,-8,-13,0,55),g(-10,-1,-3,-97,-12,81));
            case QUICKDRAW -> new Path(g(1,-5,-4,118,5,62),g(-4,-1,-8,-17,1,82),g(-12,0,1,-106,7,73));
            case ROD -> new Path(g(-6,6,-2,-43,81,29),g(-5,-2,-8,-3,-14,5),g(-3,-5,-7,14,-22,-3));
            case SOW -> new Path(g(-7,1,-5,-84,44,-29),g(-3,-6,-6,8,-18,-13),g(0,-5,-4,89,-16,-49));
            case BLOOM -> new Path(g(-4,-7,-2,-34,-11,-31),g(-3,1,-7,1,27,16),g(-6,6,-1,9,109,51));
            case UNRAVEL -> new Path(g(-1,4,-3,122,33,68),g(-4,1,-8,-5,4,83),g(-11,-2,3,-133,-19,104));
            case WRAITH -> new Path(g(-9,-3,6,-151,-17,-29),g(-6,-3,-8,-11,-7,-48),g(1,1,-6,81,38,-67));
            case ZENITH -> new Path(g(-9,-4,-2,-97,-12,-44),g(-4,3,-7,-3,59,40),g(0,4,-4,72,96,59));
            case COMET -> new Path(g(-8,4,2,-75,92,4),g(-3,-3,-8,9,-24,23),g(1,-5,-4,53,-30,42));
            case WIND -> new Path(g(-9,1,-3,-97,61,22),g(-4,-2,-7,-2,-4,-26),g(0,-4,-5,79,-13,-70));
            case UNWIND -> new Path(g(0,-4,-5,79,-13,-70),g(-4,1,-8,4,11,23),g(-8,2,-3,-103,51,42));
            case FANG -> new Path(g(-10,2,1,-122,52,0),g(-3,-2,-8,14,-6,-32),g(1,-6,-2,82,-26,-63));
            case SCISSORS -> new Path(g(0,4,-4,91,48,23),g(-6,-2,-8,-15,-13,42),g(-11,-3,1,-105,-3,87));
            case REEL -> new Path(g(-2,-2,-7,46,-13,31),g(-3,-3,-6,-7,6,71),g(-4,0,-3,-75,19,82));
            case BREAKER -> new Path(g(-3,3,-4,-81,59,-31),g(-2,0,-7,7,3,-38),g(0,-4,-4,69,-14,-62));
            case RAM -> new Path(g(-2,-2,-5,58,62,-49),g(-1,-2,-7,6,2,-64),g(-2,-3,-6,14,0,-36));
            case HAMMER -> new Path(g(-2,5,-4,-28,124,-18),g(-1,-4,-6,4,-28,3),g(0,-6,-4,19,-39,11));
            case SANDSKATE -> new Path(g(-11,-3,4,-133,-13,-77),g(-4,-6,-7,5,-12,-86),g(1,-3,-3,132,2,-102));
            case MIRAGE -> new Path(g(0,3,-4,124,49,-16),g(-6,1,-8,-7,8,47),g(-11,-1,-3,-124,-5,93));
            case CHIME -> new Path(g(-6,3,-5,-53,58,-6),g(-4,-1,-7,-2,7,-26),g(-4,1,-6,-24,28,-10));
            case RESONATE -> new Path(g(0,-2,-5,69,22,14),g(-6,0,-8,-6,1,49),g(-11,1,-2,-103,16,88));
            case SALUTE -> new Path(g(-2,-6,-4,-69,-16,-9),g(-1,1,-6,3,35,17),g(-2,4,-5,12,89,65));
            case DAYBREAK -> new Path(g(-3,3,-5,-69,73,-21),g(-2,0,-6,11,9,-43),g(0,-1,-5,87,-4,-74));
            case STING -> new Path(g(-10,3,2,-65,21,22),g(-5,-2,-9,0,-1,5),g(-8,0,-3,-41,13,36));
            case COIL -> new Path(g(0,-5,-4,94,-14,95),g(-5,0,-8,-4,5,52),g(-10,3,1,-97,47,18));
        };
    }

    /**
     * A distinct preparation for every form, followed by the appropriate
     * high, low or open cut. At a glance the Master shows which of its
     * four patterns it is committing to, even before a sign appears.
     */
    private static Path opening(SchoolForms.Form form,int beat,Path path) {
        Grip start=path.chamber,hit=path.impact,finish=path.follow;
        if(beat==0) start=switch(form.combo().key()) {
            // Ember: axe head, hearth, wide fan, planted fire.
            case "bellows_path" -> g(-2,5,-4,-8,117,4);
            case "hearth_spill" -> g(-3,-5,-4,-62,-14,34);
            case "wildfire_fan" -> g(-4,-1,-5,-111,2,-52);
            case "bonfire_heart" -> g(-2,2,-6,-61,78,44);
            // Gale: passing wing, vertical vault, low cross, full turn.
            case "returning_kite" -> g(-10,-3,2,-108,0,7);
            case "vane_vault" -> g(-7,4,3,-136,59,14);
            case "swallow_stairs" -> g(-4,-5,-6,-53,-8,35);
            case "eye_of_the_gust" -> g(-11,1,0,-128,3,-87);
            case "quarry_steps" -> g(-2,6,-2,-6,127,-8);
            case "dolmen_press" -> g(-3,1,-5,-81,45,10);
            case "granite_drum" -> g(-2,3,-5,-37,81,33);
            case "split_monolith" -> g(-1,-1,-6,61,36,-16);
            case "hoarfrost_lattice" -> g(-7,1,-3,-21,0,19);
            case "frozen_window" -> g(0,2,-5,87,58,14);
            case "skaters_weave" -> g(-8,-4,-4,-54,-8,51);
            case "whiteout_shards" -> g(-6,5,-3,-107,37,-19);
            case "rod_and_fork" -> g(0,-6,-4,103,0,71);
            case "storm_switch" -> g(-8,4,-2,-66,78,29);
            case "thrice_struck" -> g(-4,6,-2,19,103,34);
            case "flashover" -> g(-2,-1,-6,134,16,84);
            case "seed_and_thorn" -> g(-7,2,-5,-83,48,-29);
            case "trellis_vault" -> g(-4,-7,-2,-51,-13,13);
            case "briar_crook" -> g(-8,4,1,-114,18,-43);
            case "roots_underfoot" -> g(-4,0,-5,-29,83,57);
            case "negative_space" -> g(0,2,-4,135,39,65);
            case "empty_corridor" -> g(-10,-4,4,-139,-13,-33);
            case "dark_between" -> g(-2,0,-6,92,7,58);
            case "noonday_void" -> g(-7,-5,-1,-93,17,7);
            case "north_star" -> g(-10,-4,1,-94,-17,-29);
            case "hunting_stars" -> g(-7,6,1,-51,103,39);
            case "fallen_lyre" -> g(-4,2,-6,76,22,0);
            case "five_lanterns" -> g(-8,1,-4,-69,36,-9);
            case "borrowed_second" -> g(-8,2,-3,-92,58,22);
            case "pendulum_gate" -> g(-9,-4,0,-102,1,11);
            case "clockwise" -> g(0,-1,-4,97,8,-83);
            case "sands_recalled" -> g(-4,4,-5,-12,76,57);
            case "red_shears" -> g(-9,4,0,-108,58,6);
            case "heartseeker" -> g(-6,-1,-1,-34,-8,-39);
            case "scarlet_vise" -> g(1,2,-4,97,29,43);
            case "three_claws" -> g(-10,-2,3,-119,31,-22);
            case "shore_break" -> g(-3,4,-4,-81,61,-25);
            case "undertow_channel" -> g(-1,-5,-5,43,-13,21);
            case "whirlpool_stair" -> g(-3,-1,-4,95,7,-76);
            case "split_stream" -> g(-4,-3,-5,-112,22,47);
            case "battering_line" -> g(-2,-3,-5,42,58,-63);
            case "anvil_and_pin" -> g(-2,5,-3,-21,128,-26);
            case "riveted_wall" -> g(-1,0,-5,21,81,67);
            case "foundry_lock" -> g(-3,1,-5,-76,4,-83);
            case "shifting_sickle" -> g(-10,-4,2,-122,-13,-74);
            case "glasswind" -> g(0,2,-4,116,35,-39);
            case "lost_oasis" -> g(-6,4,1,-133,71,18);
            case "drifting_walls" -> g(-7,-4,-5,-69,0,-66);
            case "aftertone" -> g(-7,3,-4,-62,53,-3);
            case "chamber_music" -> g(-3,1,-6,71,32,-34);
            case "answering_bells" -> g(-6,4,-4,-37,92,48);
            case "twin_overtones" -> g(-9,-2,-4,-103,4,68);
            case "eastern_shutters" -> g(-3,-5,-4,-71,-13,-8);
            case "solar_disc" -> g(-1,-2,-6,63,14,46);
            case "sundial_sweep" -> g(-2,1,-5,-37,84,56);
            case "sky_ladder" -> g(-4,-5,-3,-109,8,7);
            case "adder_trail" -> g(0,-5,-4,96,-13,81);
            case "shed_skin" -> g(-10,2,2,-71,31,12);
            case "hooked_fangs" -> g(-7,-2,-4,-18,15,-29);
            case "snakes_nest" -> g(-2,-3,-5,71,6,63);
            default -> start;
        };
        switch(form.beats().get(beat).plane()) {
            case FLOOR -> {
                hit=new Grip(hit.x(),Math.min(hit.y(),-5),hit.z(),hit.bearing(),Math.min(hit.elevation(),-18),hit.twist());
                finish=finish.vary(0,-.94F,0,0,-9,0);
            }
            case HIGH -> {
                hit=new Grip(hit.x(),2,hit.z(),hit.bearing(),4,hit.twist());
                finish=finish.vary(0,1.21F,0,0,12,0);
            }
            case FULL -> { }
        }
        return new Path(start,hit,finish);
    }

    /** Choose a school motion even for an ordinary reply. A legacy named
     * combo retains its own body keys and high, low or point constraints. */
    private static SchoolGesture gesture(SchoolCadence school,boolean line) {
        return switch(school) {
            case EMBER -> line?FIREBRAND:STOKE;
            case GALE -> line?KITE:PINWHEEL;
            case STONE -> line?PILE_DRIVER:BUTTRESS;
            case RIME -> line?NEEDLE:SHATTER;
            case THUNDER -> line?ROD:QUICKDRAW;
            case VERDANT -> line?BLOOM:SOW;
            case HOLLOW -> line?WRAITH:UNRAVEL;
            case STARLIT -> line?COMET:ZENITH;
            case HOURGLASS -> line?WIND:UNWIND;
            case CRIMSON -> line?FANG:SCISSORS;
            case TIDE -> line?REEL:BREAKER;
            case IRON -> line?RAM:HAMMER;
            case DUNE -> line?MIRAGE:SANDSKATE;
            case ECHO -> line?CHIME:RESONATE;
            case DAWN -> line?SALUTE:DAYBREAK;
            case VENOM -> line?STING:COIL;
        };
    }

    private record Keys(Path path,Pose wind,Pose hit,Pose follow,boolean heavy,boolean palm,SchoolGesture gesture,boolean reverse) {}

    private static Keys keys(SchoolCadence school,int code,MasterTechniques.@Nullable Technique combo,
                             int beat,float targetPitch) {
        var strike=combo==null?null:combo.strikes().get(beat);
        var form=combo==null?null:SchoolForms.byId(combo.id());
        boolean lane=strike==null?code==THRUST || code==BREAK_CAST || code==PURSUIT_BREAK || code==CROSSWIND_REPRISE || code==STONE_FRACTURE: strike.shape()==MasterTechniques.Shape.LANE;
        SchoolGesture move=form==null?gesture(school,lane):form.beats().get(beat).motion();
        Path path=blade(move);
        boolean palm=false;
        if(form!=null) path=opening(form,beat,path);
        else {
            Grip start=path.chamber, hit=path.impact, finish=path.follow;
            String kind=strike!=null?strike.primitive().name():switch(code) {
                case THRUST, PURSUIT_BREAK -> "THRUST";
                case CROSSWIND_REPRISE -> "REPLY";
                case STONE_FRACTURE -> "PLUNGE";
                case CINDER_WAKE -> "LOW";
                case BREAK_CAST -> "DROP";
                case CRESCENT -> "CAST";
                default -> "SWEEP";
            };
            switch(kind) {
                case "THRUST","DRIVE","LUNGE","REPLY" -> {
                    start=start.mix(g(-5,0,-2,-18,6,20),kind.equals("REPLY")?.38F:.61F);
                    hit=g(hit.x(),-1,-8.9F,hit.bearing()*.26F,0,hit.twist()*.83F);
                    finish=hit.mix(finish,kind.equals("LUNGE")?.24F:.48F);
                }
                case "CAST" -> {
                    start=start.vary(0,-1,0,0,-21,-21);
                    hit=g(-3,0,-7.6F,3,-targetPitch,hit.twist());
                    finish=finish.vary(0,3,0,0,29,12);
                }
                case "HIGH" -> {
                    start=start.vary(0,2,0,0,16,0);
                    hit=g(-4,1,-7,6,3,-81);
                    finish=finish.vary(0,2,0,0,17,0);
                }
                case "LOW" -> {
                    start=start.mix(g(-7,-4,0,-117,-17,-67),.62F);
                    hit=g(-4,-6,-7,6,-15,-81);
                    finish=finish.mix(g(1,-5,-4,91,-14,-86),.61F);
                }
                case "RISING","UPPER" -> {
                    start=start.mix(g(-6,-6,-2,-76,-22,12),.68F);
                    hit=g(-3,1,-8,1,24,-6);
                    finish=finish.mix(g(-1,4,-5,43,79,8),.74F);
                }
                case "DROP","PLUNGE","CLEAVE","FALLING" -> {
                    start=start.mix(g(-3,5,-3,-17,121,0),kind.equals("DROP")?.58F:.78F);
                    hit=g(hit.x(),-4,-7,-3,-23,6);
                    finish=finish.mix(g(-1,-6,-4,11,-34,9),.63F);
                }
                case "WHIRL" -> {
                    hit=g(-6,-1,-7,-12,0,78);
                    finish=finish.vary(0,1,0,16,7,26);
                }
                case "PALM" -> {
                    palm=true;
                    hit=g(-6,-2,-7,12,-4,42);
                    finish=start.vary(1,-2,-1,-27,-19,-11);
                }
                default -> {
                    // Preserve the school's native sweep plane at chest height.
                    hit=hit.mix(g(-4,-2,-7,4,0,-74),.59F);
                }
            }
            path=new Path(start,hit,finish);
        }
        if(strike!=null && strike.mirrored()) path=path.reverse();
        return strike==null?new Keys(path,move.key(0),move.key(1),move.key(2),
                code==BREAK_CAST || school.stop>1,palm,move,false):
            new Keys(path,strike.key(0),strike.key(1),strike.key(2),strike.heavy(),palm,move,strike.mirrored());
    }

    private static float smooth(float v) {
        v=Mth.clamp(v,0,1);
        return v*v*(3-2*v);
    }

    private static Joint mix(Joint a,Joint b,float t) {
        return new Joint(Mth.lerp(t,a.x(),b.x()),Mth.lerp(t,a.y(),b.y()),Mth.lerp(t,a.z(),b.z()));
    }

    private static Pose mix(Pose a,Pose b,float t) {
        return new Pose(1,mix(a.body(),b.body(),t),mix(a.head(),b.head(),t),mix(a.sword(),b.sword(),t),
                mix(a.offhand(),b.offhand(),t),Mth.lerp(t,a.stance(),b.stance()),Mth.lerp(t,a.bladeTilt(),b.bladeTilt()));
    }

    private static float carry(SchoolCadence pace,int space) {
        return Math.min(.36F*space,pace.stop+2.2F);
    }

    public static @Nullable Action sample(String school,Ready ready,int code,int id,float age,int tell,int rest,float targetPitch) {
        if(!Float.isFinite(age) || age<0 || age>=tell+rest || code<1) return null;
        var combo=MasterTechniques.phrase(code,id);
        if(combo==null && code>STONE_FRACTURE) return null;
        // Specialist steps and braces keep their own body animation up
        // to the last plant. Only then does the weapon start its reply.
        int window=switch(code) {
            case CROSSWIND_REPRISE -> GaleRepriseRules.REPLY_TELL;
            case STONE_FRACTURE -> StoneFractureRules.REPLY_TELL;
            case PURSUIT_BREAK -> MasterPursuitRules.STRIKE_TELL;
            default -> tell;
        };
        if(age<tell-window || code==CINDER_WAKE && age>=tell+6) return null;
        SchoolCadence pace=SchoolCadence.of(school);
        int i=0, count=combo==null?1:combo.strikes().size();
        if(combo!=null) {
            while(i+1<count && age>combo.impact(i)+carry(pace,combo.strikes().get(i+1).tell())) i++;
        }
        var keys=keys(pace,code,combo,i,targetPitch);
        Path path=keys.path;
        int hit=combo==null?tell:combo.impact(i);
        int duration=combo==null?window:combo.strikes().get(i).tell();
        float start=hit-duration+(i==0?0:carry(pace,duration));
        float space=hit-start;
        float release=hit-Math.min(space*.44F,pace.cut);
        float loaded=Math.min(release-.18F,start+space*pace.chamber);
        float offset=age-hit;
        float charge=smooth((age-start)/Math.max(1,loaded-start))*(1-smooth(offset/2.6F));
        float stop=pace.stop*(keys.heavy?1.14F:1);
        float arc=carry(pace,i+1<count?combo.strikes().get(i+1).tell():rest);
        float hang=Math.min(arc*.62F,stop);
        float weight=1;
        Grip grip;
        Pose body;
        if(age<loaded) {
            float t=smooth((age-start)/(loaded-start));
            if(i==0) {
                weight=t;
                body=keys.wind;
                grip=ready.sword().mix(path.chamber,t);
            } else {
                Keys previous=keys(pace,code,combo,i-1,targetPitch);
                body=mix(previous.follow,keys.wind,t);
                grip=previous.path.follow.mix(path.chamber,t);
            }
        } else if(age<hit) {
            // Hips lead the hands. Both arrive on the server's hit tick.
            float t=Mth.clamp((age-release)/(hit-release),0,1);
            float trunk=Mth.clamp((age-release+.66F)/(hit-release+.66F),0,1);
            body=mix(keys.wind,keys.hit,smooth(trunk));
            grip=path.chamber.mix(path.impact,t*t*(1.58F-.58F*t));
        } else if(offset<=arc) {
            float t=smooth((offset-hang)/(arc-hang));
            grip=path.impact.mix(path.follow,t);
            body=mix(keys.hit,keys.follow,t);
        } else {
            float t=smooth((offset-arc)/(rest-arc));
            weight=1-t;
            grip=path.follow.mix(ready.sword(),t);
            body=keys.follow;
        }
        float turn=combo==null?0:MasterTechniques.yaw(combo,age);
        float impact=offset<0?0:1-smooth(offset/(stop+2.67F));
        // Recoil is in the shoulders and knees. The hands remain on the hilt.
        float force=impact*(keys.heavy?1.24F:1);
        float shock=force*Mth.sin(offset*4.35F);
        Joint spine=body.body();
        body=new Pose(weight,new Joint(spine.x()+shock*.074F,spine.y(),spine.z()+shock*.021F),body.head(),
                body.sword(),body.offhand(),body.stance()+force*.078F,body.bladeTilt(),turn);
        Palm free=ready.free();
        if(keys.palm) free=new Palm(2,-1,-8);
        else if(free!=null) {
            // A reaching counterweight for a passing cut, tucked in on a
            // needle thrust. Read the exact free-arm gesture of this beat.
            var off=body.offhand();
            float stretch=-Mth.sin(off.x());
            free=new Palm(Mth.lerp(weight,free.x(),5+4*Mth.sin(off.z())+2*Mth.sin(off.y())),
                Mth.lerp(weight,free.y(),-6*Mth.cos(off.x())+force),
                Mth.lerp(weight,free.z(),-6*stretch));
        }
        float drive=smooth((age-release+.8F)/(hit-release+.8F));
        // Both turns of Rewind use the same leg compression. Using the
        // total beat length would move the replay's shoulder as it cuts.
        float travelWindow=code==MastersRules.Move.HOURGLASS_REWIND.ordinal()+1?8:space;
        float travel=Math.max(0,Mth.sin(Mth.PI*Mth.clamp(1+offset/travelWindow,0,1)));
        var form=combo==null?null:SchoolForms.byId(combo.id());
        var plane=form!=null?form.beats().get(i).plane():
            combo==null?(code==CINDER_WAKE?SchoolForms.Plane.FLOOR:SchoolForms.Plane.FULL):
            switch(combo.strikes().get(i).primitive().shape()) {
                case ARC_LOW -> SchoolForms.Plane.FLOOR;
                case ARC_HIGH -> SchoolForms.Plane.HIGH;
                default -> SchoolForms.Plane.FULL;
            };
        float recover=1-smooth((offset-hang)/(arc-hang));
        float planeWeight=code==CRESCENT?0:smooth((offset+2.1F)/1.1F)*recover;
        float point=code==CRESCENT?0:smooth((offset+1.1F)/1.1F)*recover;
        return new Action(new Ready(grip,free,plane,planeWeight,point),body,charge,offset,force,i,keys.gesture,keys.reverse,drive,travel);
    }
}
