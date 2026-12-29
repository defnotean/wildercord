package dev.wildercord.aura.world;

import dev.wildercord.aura.world.SchoolVisit.Answer;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A promise belongs to one pupil, one classmate and the particular guest
 * who suggested it. It can wait for a drill, but can never train someone
 * in a sleeping chunk. Only a completed pass survives an interruption. */
final class CourtCoach {
    private static final String KEY="sect.wildercord.coach.";
    private static final String RECORD="form/";
    static final int LIGHT_HEEL=1,SET_HEEL=2,OPEN_HAND=3,SET_HAND=4;
    enum Step {WAIT, START, TURN, FIRST, FINISH}
    private UUID guest;
    private long slot=Long.MIN_VALUE;
    private SectCast peer;
    private Answer lesson;
    private boolean replied,first;
    private long began=-1,previous=-1;
    private int length;

    static boolean teach(Answer answer){return answer==Answer.HEELS || answer==Answer.WRISTS;}
    static boolean teach(String topic){return teach(SchoolVisit.branch(topic));}
    boolean waiting(){return guest!=null;}
    private boolean available(long day){
        return !waiting() && (slot==Long.MIN_VALUE || Math.floorDiv(slot,8)<day);
    }
    static boolean free(SectMember student){
        return student.rank().sword() && student.coach.available(Friendship.day(student));
    }
    static Component recall(String subject){
        return switch(subject){
            case RECORD+"heels/0" -> text("heels.0.result");
            case RECORD+"heels/1" -> text("heels.1.result");
            case RECORD+"wrists/0" -> text("wrists.0.result");
            case RECORD+"wrists/1" -> text("wrists.1.result");
            default -> null;
        };
    }
    private static Component text(String id){return Component.translatable(KEY+id);}
    private String path(){return lesson.id()+"/"+(replied?1:0);}
    String subject(){return lesson==null || waiting()?"":RECORD+path();}
    private Component part(String line){return text(lesson.id()+"."+(replied?1:0)+"."+line);}
    int motion(){
        return began<0?0:(lesson==Answer.HEELS?LIGHT_HEEL:OPEN_HAND)+(first?1:0);
    }
    boolean promise(UUID source,SectCast partner,Answer advice,boolean replying,long turn){
        if(source==null || LifeHistory.NONE.equals(source) || !teach(advice) || partner==null
                || turn==Long.MIN_VALUE || !available(Math.floorDiv(turn,8)))return false;
        guest=source;
        peer=partner;
        slot=turn;
        lesson=advice;
        replied=replying;
        first=false;
        return true;
    }
    String compare(SectCast owner,CourtCoach other,SectCast friend){
        if(lesson==null || peer!=friend || other.peer!=owner || slot!=other.slot || lesson!=other.lesson
                || waiting() || other.waiting() || replied==other.replied)return "";
        return "after_"+lesson.id();
    }

    void pause(){
        began=previous=-1;
        length=0;
    }
    /** The current cycle starts with the feet still. A skipped, repeated
     * or incomplete interval never fills in the missing movement. */
    Step advance(long now,int tick,int duration){
        if(!waiting() || tick<0 || tick>=duration || duration<44 || duration>216){
            pause();
            return Step.WAIT;
        }
        if(began>=0 && (previous+1!=now || duration!=length || now-began!=tick))pause();
        if(began<0){
            if(tick!=0)return Step.WAIT;
            began=previous=now;
            length=duration;
            return Step.START;
        }
        previous=now;
        if(tick<length-1)return Step.TURN;
        pause();
        if(first){
            guest=null;
            return Step.FINISH;
        }
        first=true;
        return Step.FIRST;
    }

    void tick(SectMember pupil,long now,boolean drilling){
        if(!drilling){
            pause();
            pupil.coaching(0);
            return;
        }
        var stroke=pupil.practice(0);
        var beneficiary=guest;
        var progress=advance(now,Math.round(stroke.phase()*stroke.duration()),stroke.duration());
        pupil.coaching(motion());
        if(progress==Step.START && pupil.speechEnd()<=now)
            pupil.tell(part(first?"retry":"attempt"),now+Math.min(68,stroke.duration()-4));
        if(progress!=Step.FINISH)return;
        pupil.life().improve(replied?48:54,now);
        pupil.updateFitness();
        Life.remember(pupil,beneficiary,LifeHistory.Event.TRAINED,subject(),null,0);
        if(pupil.speechEnd()<=now)pupil.tell(part("done"),now+65);
    }

    void write(ValueOutput out){
        if(lesson==null)return;
        out.putLong("DrillPromise",slot);
        out.putString("Correction",lesson.id());
        out.putBoolean("SecondPupil",replied);
        out.putInt("DrillFriend",peer.ordinal());
        if(waiting()){
            out.store("DrillVisitor",UUIDUtil.CODEC,guest);
            if(first)out.putBoolean("TriedOnce",true);
        }else out.putBoolean("WorkedItOut",true);
    }

    void read(ValueInput in,SectCast owner){
        int id=in.getIntOr("DrillFriend",-1);
        long when=in.getLongOr("DrillPromise",Long.MIN_VALUE);
        var help=SchoolVisit.branch("guest_"+in.getStringOr("Correction",""));
        if(id<0 || id>=SectCast.ROLL.size() || id==owner.ordinal() || when==Long.MIN_VALUE || !teach(help))return;
        var visitor=in.read("DrillVisitor",UUIDUtil.CODEC).orElse(null);
        if(visitor==null?!in.getBooleanOr("WorkedItOut",false):LifeHistory.NONE.equals(visitor))return;
        lesson=help;
        slot=when;
        guest=visitor;
        peer=SectCast.at(id);
        first=waiting() && in.getBooleanOr("TriedOnce",false);
        replied=in.getBooleanOr("SecondPupil",false);
        pause();
    }
}
