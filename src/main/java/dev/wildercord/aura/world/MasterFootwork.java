package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraRules;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.MasterPressure.Exit;
import static dev.wildercord.aura.world.MasterPressure.Exit.*;
import static java.lang.Math.*;

/**
 * A visitor can cross left and right in turn even when each warning
 * is different. Read the final stride of four consecutive visible
 * warnings, before their first impact. The next guess is a point, not
 * a new target. It must survive the same travel and reach limits.
 */
final class MasterFootwork {
    private static final int MINIMUM=4, WATCH=7, GAP=110;
    // A visible step can follow ordinary lateral movement within the
    // same warning. Scheduler.later(0) and later(1) run together, so the
    // first two segments of the three-tick Aura Step can arrive at once.
    private static final double SEGMENT=2*AuraRules.STEP_DISTANCE/AuraRules.STEP_TICKS+.5;
    private static final double WINDOW=AuraRules.STEP_DISTANCE+WATCH*.3;
    private long due,last=-1,seen;
    private Vec3 axis,start,previous;
    private float health;
    private int alternating;
    private double pace;
    private Exit foot=UNKNOWN;
    private long proposed=-1;
    private Exit expected=UNKNOWN;
    private int turns,longest,attempts,correct,wrong;

    void clear(){
        start=previous=null;
        axis=null;
        alternating=0;
        pace=0;
        foot=expected=UNKNOWN;
        proposed=last=-1;
    }

    /** The bearing is the line between the two people at commitment.
     * Do not measure against a turning or advancing sword. */
    void warn(long now,long impact,Vec3 master,Vec3 visitor,float hp){
        if(start!=null)clear();
        var gap=visitor.subtract(master).multiply(1,0,1);
        if(impact-now<WATCH || impact-now>45 || !(gap.lengthSqr()>=1.15*1.15 && gap.lengthSqr()<=100)){
            clear();
            return;
        }
        expected=proposed==now?guess(now):UNKNOWN;
        proposed=-1;
        axis=gap.normalize();
        start=previous=visitor;
        seen=now;
        health=hp;
        due=impact;
    }

    /** Called from sighted observation *before* the server deals an
     * impact. Any lost sight, skipped tick or injury voids a sample. */
    void watch(long now,Vec3 at,float hp){
        if(start==null)return;
        if(now!=seen+1 || now>due || hp!=health || !(at.distanceToSqr(previous)<=SEGMENT*SEGMENT)
                || !(at.distanceToSqr(start)<=WINDOW*WINDOW)){
            clear();
            return;
        }
        seen=now;
        previous=at;
        if(now<=due-WATCH)start=at;
        if(now<due)return;
        var delta=at.subtract(start).multiply(1,0,1);
        double across=axis.x*delta.z-axis.z*delta.x;
        double out=axis.dot(delta);
        if(!(abs(across)>=.9 && abs(across)>abs(out)*.78)){
            clear();
            return;
        }
        Exit step=across>0?LEFT:RIGHT;
        if(expected!=UNKNOWN){
            if(expected==step)correct++;
            else wrong++;
        }
        turns++;
        boolean switched=foot!=UNKNOWN && step!=foot && now>last && now-last<=GAP;
        alternating=switched?min(8,alternating+1):1;
        longest=max(longest,alternating);
        pace=switched?pace*.64+abs(across)*.36:abs(across);
        foot=step;
        last=now;
        start=axis=previous=null;
        expected=UNKNOWN;
    }

    Exit guess(long now){
        if(start!=null || alternating<MINIMUM || now<last || now-last>GAP)return UNKNOWN;
        return foot==LEFT?RIGHT:LEFT;
    }

    double offset(double range,SchoolReading school){
        // Leave some of the lane uncovered. Repeating the last turn,
        // pausing and stepping through are all legitimate answers.
        return min(.68*range,clamp(pace*.87*school.lead,.84,2.38));
    }

    void proposed(long now){
        if(proposed!=now && guess(now)!=UNKNOWN){
            proposed=now;
            attempts++;
        }
    }

    record Counts(int turns,int longest,int attempts,int correct,int wrong){
        static final Counts NONE=new Counts(0,0,0,0,0);
    }
    Counts counts(){return new Counts(turns,longest,attempts,correct,wrong);}
}
