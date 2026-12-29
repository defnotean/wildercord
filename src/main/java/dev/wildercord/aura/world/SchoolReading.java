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
