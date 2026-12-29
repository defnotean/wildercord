package dev.wildercord.aura.world;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.server.level.ServerPlayer;
import dev.wildercord.aura.world.RoadForm.Cut;

/**
 * A held guard is a decision. Only the intersection of the moving
 * steel with the student's bounds can turn it into a parry. Keep the
 * private lesson in this person's existing, bounded history.
 */
final class TrainingNotes {
    private TrainingNotes(){}
    enum Outcome {
        TOUCH(false), PARRY(true), CHECK(true), DODGE(true), SET(true), SHORT(false), OUT(false);
        final boolean earned;
        Outcome(boolean earned){this.earned=earned;}
    }

    static Outcome result(boolean offered,boolean met,boolean moved,boolean fair){
        return result(offered,met,moved,fair,offered && met);
    }
    static Outcome result(boolean offered,boolean met,boolean moved,boolean fair,boolean bound){
        if(!fair)return Outcome.OUT;
        if(offered && met && !bound)return Outcome.CHECK;
        if(met)return offered?Outcome.PARRY:Outcome.TOUCH;
        if(moved)return Outcome.DODGE;
        return offered?Outcome.SET:Outcome.SHORT;
    }

    record Mark(Cut cut,Outcome result){
        private static final String PREFIX="yard/";
        String key(){return PREFIX+cut.name()+"/"+result.name();}
        static Mark parse(String subject){
            if(!subject.startsWith(PREFIX))return null;
            String[] parts=subject.split("/",-1);
            if(parts.length!=3)return null;
            try{
                var style=Cut.valueOf(parts[1]);
                return style==Cut.WAVE?null:new Mark(style,Outcome.valueOf(parts[2]));
            }catch(IllegalArgumentException ex){return null;}
        }
        boolean repeat(){return result==Outcome.TOUCH || result==Outcome.OUT;}
        String advice(){
            return switch(cut){
                case SCYTHE->"Watch the hem. My hip turns before that low cut.";
                case ANSWER->"Let my point pass. It comes back along the other side.";
                case PIERCE->"Leave the line of the thrust with one short step.";
                case HEW->"Move across me when I lift my elbow.";
                case ASCEND->"Leave room for the rising edge under your wrist.";
                case SWITCH->"The first shoulder lies. Wait for the other one.";
                case HEAD->"Raise your guard before my heel comes down.";
                case BAIT->"Let the point hang. It moves again when I breathe.";
                case BELL->"Wait through the high guard. Watch my front foot.";
                case RUSH->"One step aside. Running back gives me the whole lane.";
                case RIPOSTE->"Keep your back hand up after the first catch.";
                case SNARE,WAVE->"Leave a place to put your back foot.";
            };
        }
        String answer(){
            return switch(result){
                case TOUCH->"I found a gap. "+advice();
                case CHECK->"Good timing. I'll check my edge while you practise that guard.";
                case PARRY->"I felt you turn the blade. Keep that angle.";
                case DODGE->"I cut through empty air. You were already clear.";
                case SET->"Your guard was ready. My point fell short.";
                case SHORT->"That fell short. Come half a step closer.";
                case OUT->"Too far apart. Let's take the centre.";
            };
        }
        String recall(){
            return switch(result){
                case TOUCH->"I owe you another try. "+advice();
                case CHECK->"Last time I checked my cut at your sleeve. Try catching it with a sword.";
                case PARRY->"I still remember the jolt when you turned my sword.";
                case DODGE->"Last time we practised, I found empty air where you'd been.";
                case SET->"Your guard was there before I could reach it.";
                case SHORT->"I was out of reach last time. I'll mark the distance first.";
                case OUT->"Let's keep the next lesson inside the court.";
            };
        }
    }

    static Mark remember(Mark old,Mark next){
        // One specific correction is more useful than a list of scores.
        if(old==null || next.result==Outcome.TOUCH)return next;
        if(old.repeat())return old;
        return next.result==Outcome.PARRY || old.result!=Outcome.PARRY?next:old;
    }
    static Mark last(SectMember host,ServerPlayer guest){
        var current=Friendship.of(guest,host).practiceNote();
        var report=ReturnLesson.Report.parse(current);
        if(report!=null)return report.last();
        Mark saved=Mark.parse(current);
        if(saved!=null)return saved;
        var book=Life.history(host).memories();
        var id=Life.identity(guest);
        for(int i=book.size()-1;i>=0;i--){
            var note=book.get(i);
            if(note.what()!=LifeHistory.Event.TRAINED || !note.other().equals(id))continue;
            Mark mark=Mark.parse(note.subject());
            if(mark!=null)return mark;
        }
        return null;
    }
    static void save(SectMember host,ServerPlayer guest,Mark mark,ReturnLesson.Report report,boolean daily){
        if(mark==null)return;
        var before=Friendship.of(guest,host);
        var after=before.note(report==null?mark.key():report.key(),Friendship.day(host));
        if(after!=before)Friendship.write(guest,after);
        // A Life event changes the pupil's trust and respect as well as
        // adding a story. Keep it on the original daily reward cadence.
        if(daily)Life.remember(host,guest,LifeHistory.Event.TRAINED,mark.key());
    }
}
