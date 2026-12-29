package dev.wildercord.aura.world;

import static java.lang.Math.*;
import static dev.wildercord.aura.world.SecondIntention.Habit;

/**
 * The numbers are the four published forms of this school. A selection
 * is a preference, still subject to range, payment and recent moves.
 * A different school may read the same foot and cut a different door.
 */
enum SchoolReading {
    //       crossing, rush, shield, reach, landing, return, invitation, wait, limit
    EMBER    (2,1,0,0,3,1, 0, 7, .97),
    GALE     (1,3,2,3,2,0, 3, 5,1.11),
    STONE    (2,1,3,1,0,3, 3,13, .83),
    RIME     (2,1,0,3,2,0, 0, 9,1.04),
    THUNDER  (3,1,2,0,2,1, 2, 4,1.16),
    VERDANT  (2,0,1,1,3,0, 1,11, .92),
    HOLLOW   (1,2,3,0,2,3, 0, 8,1.07),
    STARLIT  (1,2,3,0,1,0, 3,10,1.01),
    HOURGLASS(0,2,1,3,3,0, 2,14, .85),
    CRIMSON  (3,0,2,1,0,2, 1, 6,1.14),
    TIDE     (2,3,1,1,0,3, 1,12, .93),
    IRON     (1,0,3,0,2,3, 3,10, .89),
    DUNE     (3,2,0,1,0,1, 0, 7,1.18),
    ECHO     (2,3,1,3,0,2, 1,11, .96),
    DAWN     (2,0,1,3,3,0, 3,12,1.06),
    VENOM    (1,3,2,0,3,2, 2, 5,1.09);

    final int cross,rush,guard,reach,drop,reply,draw,hold;
    final double lead;
    SchoolReading(int cross,int rush,int guard,int reach,int drop,int reply,int draw,int hold,double lead){
        this.cross=cross;this.rush=rush;this.guard=guard;this.reach=reach;
        this.drop=drop;this.reply=reply;this.draw=draw;this.hold=hold;this.lead=lead;
    }
    static SchoolReading of(int school){return ALL[school];}
    private static final SchoolReading[] ALL=values();

    int offer(){return SchoolForms.FIRST+ordinal()*SchoolForms.PER_SCHOOL+draw;}
    int selection(Habit h,int phase,boolean missed,int prior){
        // Relate the second intention to the first one. The method
        // changes with the phase, without turning a miss into a hit.
        int direct=switch(h){
            case ORBIT,SPRING->cross;
            case CLOSE->rush;
            case BRACE->guard;
            case LAND->drop;
            case BOW,FALL_BACK,HEAL->reach;
            default->reply;
        };
        if(phase==0&&!missed)return direct;
        if(phase==2 && h==Habit.ORBIT && prior>=0){
            // Read one beat at a time. A check, reversal or new outcome
            // can change the answer at the next draw. None is queued.
            switch(this){
                // A runner meets the short turn of Eye. A catch earns
                // the two vaults and low edge of Swallow Stairs.
                case GALE: return missed?circuit(prior,3,2,1):circuit(prior,2,1,3);
                // After a failed stamp, lead with the shoulder. After
                // contact, go low once more and threaten the same spot.
                case STONE: return missed?circuit(prior,1,2,3):circuit(prior,2,3,1);
                // Turn in place. Swing across a runner with Pendulum
                // Gate or return to the caught foot with Sands Recalled.
                case HOURGLASS: return missed?circuit(prior,2,1,3):circuit(prior,2,3,1);
                // Mark the path before climbing. After a catch, skip
                // straight to Sky Ladder and descend into the sweep.
                case DAWN: return missed?circuit(prior,1,3,2):circuit(prior,3,2,1);
                default:break;
            }
        }
        int answer=switch(this){
            case EMBER->missed?drop:rush;
            case GALE->h==Habit.SPRING?reply:cross;
            case STONE->h==Habit.BRACE?reach:guard;
            case RIME->missed?reply:reach;
            case THUNDER->missed?rush:drop;
            case VERDANT->h==Habit.CLOSE?guard:drop;
            case HOLLOW->h==Habit.ORBIT?rush:reply;
            case STARLIT->h==Habit.LAND?guard:cross;
            case HOURGLASS->missed?reach:cross;
            case CRIMSON->h==Habit.ORBIT?guard:rush;
            case TIDE->h==Habit.FALL_BACK?drop:cross;
            case IRON->missed?guard:cross;
            case DUNE->h==Habit.LAND?rush:reach;
            case ECHO->missed?cross:guard;
            case DAWN->h==Habit.BOW?guard:reply;
            case VENOM->missed?rush:drop;
        };
        if(phase==2 && prior==answer)return (direct+1+draw)%4;
        return prior==answer?direct:answer;
    }

    /** Use each of the four forms before repeating if the challenger
     * keeps getting the same result. A new result immediately changes
     * the route from the form actually used. The opener is slot zero. */
    private static int circuit(int prior,int first,int second,int third){
        return prior==0?first:prior==first?second:prior==second?third:0;
    }

    /** Leave the crescent lane after watching a runner. The first leg
     * either cuts the visible stride, gives ground across it or closes
     * straight. The second leg aims at where that run would end. */
    record Chase(double first,double angle,double intercept,int turn,int limit,double speed){}
    Chase pursuit(double lead,int visits,int phase){
        double hand=visits%2==0?1:-1;
        boolean late=phase>0;
        return switch(this){
            // Bellows draws a diagonal. Kite cuts beyond the outside shoulder.
            case EMBER -> new Chase(.52,-hand*1.27,lead,8,25,1.69);
            case GALE -> new Chase(.47,lead+2.15,lead+.41,7,23,1.92);
            // Keep a narrow front. Wait for the sidestep before the slide.
            case STONE -> new Chase(.42,.13,lead*.46,13,35,1.17);
            case RIME -> new Chase(.19,-1.28,lead+.72,7,28,1.62);
            case THUNDER -> new Chase(.18,hand*.56,lead,4,21,2.12);
            case VERDANT -> new Chase(.42,lead+1.81,lead*.42,11,30,1.58);
            // Walk across the old firing line. Step inside the opposing arc.
            case HOLLOW -> new Chase(.35,1.41,-.84,7,24,1.84);
            case STARLIT -> new Chase(.63,lead*.43,lead+1.03,11,29,1.49);
            case HOURGLASS -> new Chase(.27,-.74*hand,lead*.76,late?5:11,31,1.57);
            case CRIMSON -> new Chase(.66,lead+1.09,-.83,8,21,2.09);
            case TIDE -> new Chase(.45,-1.81,lead+1.14,10,30,1.55);
            case IRON -> new Chase(.76,lead*.48,lead,15,33,1.28);
            // Change sides on another pass. Echo repeats the first entry in pairs.
            case DUNE -> new Chase(.43,hand*(2.31+lead*.28),lead-.35*hand,9,26,1.93);
            case ECHO -> new Chase(.47,(visits%4<2?1:-1)*1.33,lead*.82,8,27,1.61);
            case DAWN -> new Chase(.41,lead*.98,lead*.24,9,29,1.52);
            case VENOM -> new Chase(.32,-hand*1.99,lead+hand*.68,6,24,1.97);
        };
    }

    /** Choose by what actually cleared the student's last two threats
     * of this type. Indices are local to the four published forms. The
     * normal range, aura and two-move history checks still apply. */
    int answer(MasterPressure.Exit exit,int phase){
        boolean late=phase==2;
        return switch(this){
            //                         Left   Right   Through  Back
            case EMBER     -> exit.choose(phase==0?2:3,phase==0?2:3,1,0); // fan gives way to bonfire
            case GALE      -> exit.choose(0,late?2:1,2,3);                // cut across the other wing
            case STONE     -> exit.choose(2,phase>0?1:0,1,3);             // press or wait on the stamp
            case RIME      -> exit.choose(late?3:0,2,1,3);                // lattice and weave
            case THUNDER   -> exit.choose(phase==0?1:2,phase==0?1:2,3,0); // two aimed drops, then draw
            case VERDANT   -> exit.choose(2,late?1:0,3,1);                // turn the hook or close the roots
            case HOLLOW    -> exit.choose(late?3:1,3,2,0);                // two flanks on a single mark
            case STARLIT   -> exit.choose(phase==0?3:1,phase==0?3:1,2,0); // one mark becomes three
            case HOURGLASS -> exit.choose(3,0,2,phase>0?0:1);             // meet a return to the old spot
            case CRIMSON   -> exit.choose(0,3,late?3:2,1);                // reach, vise or closing shears
            case TIDE      -> exit.choose(2,0,phase>0?2:3,1);             // sweep low or reel in
            case IRON      -> exit.choose(phase>0?0:1,2,3,0);             // hammer or charge
            case DUNE      -> exit.choose(0,late?0:3,1,2);                // change flanks on the slide
            case ECHO      -> exit.choose(phase==0?0:2,phase==0?0:2,3,1); // second point turns
            case DAWN      -> exit.choose(2,3,late?3:0,1);                // turn twice or climb
            case VENOM     -> exit.choose(1,phase>0?3:2,3,0);             // hook the return or chase
        };
    }

    /** The four local slots in the published catalogue. The reserve
     * fills a collision with the opening. The other three are chosen
     * by a completed strike, a checked one or a complete escape. */
    private record Return(int reserve,int landed,int checked,int escaped){}
    private Return returns(){
        return switch(this){
            //                      spare  hit  stop  miss
            case EMBER     -> new Return(1, 3, 2, 0); // Bonfire on a hit, fan on the shield
            case GALE      -> new Return(2, 0, 1, 3); // vault over the brace, turn on a runner
            case STONE     -> new Return(3, 2, 0, 1); // go under a guard or press a sidestep
            case RIME      -> new Return(1, 2, 3, 0); // skate through, split or pin
            case THUNDER   -> new Return(2, 3, 1, 0); // change height after contact
            case VERDANT   -> new Return(3, 1, 2, 0); // vault to hook, gather a checked edge
            case HOLLOW    -> new Return(2, 1, 0, 3); // catch the abandoned mark from both sides
            case STARLIT   -> new Return(1, 3, 0, 2); // hold a block under the falling point
            case HOURGLASS -> new Return(3, 0, 1, 2); // pendulum a shield, wind round a miss
            case CRIMSON   -> new Return(1, 0, 2, 3); // cross, squeeze or chase with claws
            case TIDE      -> new Return(2, 0, 3, 1); // return from the crest or reel the runner
            case IRON      -> new Return(3, 1, 0, 2); // pin after a hit, ram a brace
            case DUNE      -> new Return(3, 2, 1, 0); // slide under a guard or change flanks
            case ECHO      -> new Return(2, 1, 3, 0); // fold the fork against a stop
            case DAWN      -> new Return(1, 2, 0, 3); // salute a guard, climb after a miss
            case VENOM     -> new Return(2, 3, 0, 1); // bury the fangs or leave a coil
        };
    }

    int replyTo(int opening,MasterRematch.Result result){
        Return route=returns();
        int pick=result.follow(route.landed,route.checked,route.escaped);
        return pick==opening?route.reserve:pick;
    }

    int rematch(Habit habit,int phase,MasterRematch.Trial trial,int meetings){
        // A school remembers the visitor's particular habit. Their
        // previous win, later phases and the Gauntlet change which
        // answer opens the test. A new visitor still sees the primer.
        int first=selection(habit,0,false,-1);
        if(first==0)first=returns().reserve;
        var response=switch(habit){
            case BRACE,REPLY -> MasterRematch.Result.CHECKED;
            case CLOSE,LAND -> MasterRematch.Result.LANDED;
            default -> MasterRematch.Result.EVADED;
        };
        int next=replyTo(first,response);
        if(next==0)next=replyTo(first,response==MasterRematch.Result.EVADED?
            MasterRematch.Result.CHECKED:MasterRematch.Result.EVADED);
        // The third distinct choice among local forms 1, 2 and 3.
        int last=6-first-next;
        // Recognition grows over three meetings. Rotate every mode
        // together so the same pupil can still tell which trial it is.
        int offset=switch(trial){
            case CHALLENGE -> 0;
            case RETURN -> 1;
            case GAUNTLET -> 2;
        };
        return switch((phase+offset+meetings-1)%3){
            case 0 -> first;
            case 1 -> next;
            default -> last;
        };
    }

    /** The three signatures drawn as ordinary blade techniques also
     * have a deliberate entry against a familiar habit. The other
     * schools already have their own dedicated signature slots. */
    boolean invitesSignature(Habit current){
        return switch(this){
            case ECHO -> current==Habit.BRACE || current==Habit.CLOSE || current==Habit.REPLY || current==Habit.ORBIT;
            case DAWN -> current==Habit.BRACE || current==Habit.LAND || current==Habit.REPLY || current==Habit.ORBIT;
            case VENOM -> current==Habit.BRACE || current==Habit.CLOSE || current==Habit.SPRING || current==Habit.ORBIT;
            default -> false;
        };
    }

    int afterSignature(MasterRematch.Result result){
        // Echo tests the same line twice, then asks for a change of
        // height or a new mark. Dawn and Venom both punish a missed
        // turn, but only the former asks the pupil to look away.
        return switch(this){
            //                     hit  stop  miss
            case ECHO  -> result.follow(1, 3, 2); // Chamber Music, Twin Overtones, Answering Bells
            case DAWN  -> result.follow(1, 2, 3); // Solar Disc, Sundial Sweep, Sky Ladder
            case VENOM -> result.follow(3, 2, 1); // Snake's Nest, Hooked Fangs, Shed Skin
            default -> -1;
        };
    }

    /** A false start is a piece of the *first* chamber. Never enter the
     * active part of the motion or draw projected steel before payment. */
    boolean invites(Habit h,int phase,int count){
        if(h==Habit.NONE)return false;
        return switch(this){
            case EMBER->h==Habit.BRACE || count%3==1;
            case GALE->h==Habit.SPRING || count%4==2;
            case STONE->h==Habit.CLOSE || h==Habit.ORBIT || phase>0;
            case RIME->h==Habit.ORBIT || h==Habit.REPLY;
            case THUNDER->h==Habit.HEAL || h==Habit.REPLY || count%4==3;
            case VERDANT->h==Habit.LAND || h==Habit.SPRING || count%3==2;
            case HOLLOW->h!=Habit.BOW && h!=Habit.FALL_BACK;
            case STARLIT->h==Habit.LAND || h==Habit.ORBIT || count%4==1;
            case HOURGLASS->count%3!=0;
            case CRIMSON->h==Habit.REPLY || h==Habit.BRACE;
            case TIDE->h==Habit.CLOSE || (count&1)==0;
            case IRON->h==Habit.BRACE || h==Habit.REPLY || count%3==2;
            case DUNE->h==Habit.ORBIT || h==Habit.SPRING;
            case ECHO->h==Habit.REPLY || (count&1)==1;
            case DAWN->h==Habit.BOW || h==Habit.SPRING || phase>0;
            case VENOM->h==Habit.CLOSE || h==Habit.REPLY || count%4==1;
        };
    }

    /** Meetings after a first victory start with a more restrained
     * teacher. Pressure and the observed habit can still change it. */
    int delay(int phase,boolean prior,int patience,int pride,int variance){
        int time=hold+(prior?2:0)-phase+floorMod(variance,5)-2;
        if(patience>=68)time+=2;
        if(pride>74)time--;
        return clamp(time,5,18);
    }
    String cue(){
        return "aura_art_"+switch(this){
            case EMBER->"kindling_draw";
            case GALE->"tailwind";
            case STONE->"unmoved";
            case RIME->"winters_hush";
            case THUNDER->"crackle";
            case VERDANT->"rooted_parry";
            case HOLLOW->"null_parry";
            case STARLIT->"star_needle";
            case HOURGLASS->"stopped_moment";
            case CRIMSON->"sanguine_parry";
            case TIDE->"riptide_cut";
            case IRON->"forge_charge";
            case DUNE->"grit_flick";
            case ECHO->"resonant_chord";
            case DAWN->"first_light";
            case VENOM->"serpent_slither";
        };
    }

    /** How soon to let a failed approach go. A late weapon cannot
     * catch up with a runner by skipping the last few blocks. */
    boolean withdraw(int index,double range,double reach,int phase,boolean missed){
        if(index==0 || range<=reach || !missed)return false;
        return switch(this){
            case GALE,THUNDER,CRIMSON,VENOM->range>reach+2.75 && index>1;
            case STONE,HOURGLASS,IRON,HOLLOW->true;
            case TIDE,VERDANT,EMBER,DAWN->range>reach+1.85 || phase==2;
            case DUNE,RIME,ECHO,STARLIT->range>reach+.92 && phase!=0;
        };
    }
}
