package dev.wildercord.aura.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/** Private to a visitor. A resident is identified by their home and
 * position on its roll, independently of whether the entity is loaded.
 * Repeated clicking, replaying a story and winding back the clock do
 * not replace a different player's answer or grant duplicate rewards. */
public record Friendship(List<Memory> entries){
    public static final int LIMIT=1024;
    public enum Part {STORY, TRUST, MEAL, PRACTICE, WALK, HELP, PACK, EVENT, CHAT, LETTER, HISTORY, VERDICT, WING, HOMELETTER, PLEDGE, CLASS, CATCH, TURN, CAMP, KITCHEN, PRESS, LANTERN, STARS, WISH, RUSK, WRIST, DRESSING, STONE, FORGIVE, DELIVERED, FAVOUR}
    /** Independent daily marks. Working a shift doesn't consume the gift,
     * walk, letter or class that the same friend has been waiting for. */
    public enum Outing {
        FIELD(8), BROOM(4), COOK(6), TABLE(4), SKY(5);
        final int points;
        Outing(int points){this.points=points;}
    }
    public enum Tie {STRANGER, FAMILIAR, FRIEND, CLOSE, KIN}
    public static final Friendship EMPTY=new Friendship(List.of());
    public Friendship{
        entries=List.copyOf(entries.subList(Math.max(0,entries.size()-LIMIT),entries.size()));
    }
    public record Memory(String home,int affinity,int milestones,long lastDay,int today,
                         int practices,int defences,int gifts,int walks,int request,int outings,String practiceNote){
        public static final Codec<Memory> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.STRING.fieldOf("who").forGetter(Memory::home),
            Codec.intRange(0,100).fieldOf("bond").forGetter(Memory::affinity),
            Codec.INT.fieldOf("shared").forGetter(Memory::milestones),
            Codec.LONG.fieldOf("day").forGetter(Memory::lastDay),
            Codec.INT.fieldOf("today").forGetter(Memory::today),
            Codec.INT.fieldOf("lessons").forGetter(Memory::practices),
            Codec.INT.fieldOf("parries").forGetter(Memory::defences),
            Codec.INT.fieldOf("gifts").forGetter(Memory::gifts),
            Codec.INT.fieldOf("walks").forGetter(Memory::walks),
            Codec.intRange(0,2).fieldOf("request").forGetter(Memory::request),
            Codec.INT.optionalFieldOf("outings",0).forGetter(Memory::outings),
            Codec.string(0,96).optionalFieldOf("practice_note","").forGetter(Memory::practiceNote)
        ).apply(i,Memory::new));
        public Memory(String home,int affinity,int milestones,long lastDay,int today,
                      int practices,int defences,int gifts,int walks,int request){
            this(home,affinity,milestones,lastDay,today,practices,defences,gifts,walks,request,0);
        }
        public Memory(String home,int affinity,int milestones,long lastDay,int today,
                      int practices,int defences,int gifts,int walks,int request,int outings){
            this(home,affinity,milestones,lastDay,today,practices,defences,gifts,walks,request,outings,"");
        }
        /** A second bout can change tomorrow's lesson without consuming
         * a second day, growing the bond or changing the visit counters. */
        Memory note(String subject,long day){
            if(!shared(Part.PRACTICE) || day<lastDay || practiceNote.equals(subject) || subject.length()>96)return this;
            return new Memory(home,affinity,milestones,lastDay,today,practices,defences,gifts,walks,request,outings,subject);
        }
        public Memory(String key){this(key,0,0,Long.MIN_VALUE,0,0,0,0,0,0);}
        public Tie bond(){
            return affinity>=85?Tie.KIN:affinity>=62?Tie.CLOSE:affinity>=33?Tie.FRIEND:
                affinity>=8?Tie.FAMILIAR:Tie.STRANGER;
        }
        public boolean shared(Part kind){return (milestones&(1<<kind.ordinal()))!=0;}
        public boolean available(Part kind,long day){
            return switch(kind){
                case STORY,TRUST,HELP,PACK,LETTER,HISTORY,VERDICT,WING,PLEDGE,WISH,WRIST,DRESSING,STONE,FORGIVE,DELIVERED,FAVOUR -> !shared(kind);
                default -> day>lastDay || (day==lastDay && (today&(1<<kind.ordinal()))==0);
            };
        }
        public boolean available(Outing kind,long day){
            return day>lastDay || day==lastDay && (outings&(1<<kind.ordinal()))==0;
        }
        Memory spend(Outing kind,long day){
            if(!available(kind,day))return this;
            boolean fresh=day>lastDay;
            return new Memory(home,Math.min(100,affinity+kind.points),milestones,day,fresh?0:today,
                practices,defences,gifts,walks,request,(fresh?0:outings)|(1<<kind.ordinal()),practiceNote);
        }
        public Memory accept(int path){
            if(request!=0 || shared(Part.HELP) || path<1 || path>2)return this;
            return new Memory(home,affinity,milestones,lastDay,today,practices,defences,gifts,walks,path,outings,practiceNote);
        }
        public Memory share(Part kind,int points,long day,int score){
            if(!available(kind,day))return this;
            int mark=1<<kind.ordinal();
            boolean lesson=kind==Part.PRACTICE;
            return new Memory(home,Math.clamp(affinity+points,0,100),milestones|mark,Math.max(lastDay,day),
                (day>lastDay?0:today)|mark,practices+(lesson?1:0),defences+(lesson?Math.clamp(score,0,3):0),
                gifts+(kind==Part.MEAL || kind==Part.KITCHEN?1:0),walks+(kind==Part.WALK?1:0),request,day>lastDay?0:outings,practiceNote);
        }
    }

    private static final Codec<Friendship> CODEC=Memory.CODEC.listOf().xmap(Friendship::new,Friendship::entries);
    private static final class Data {
        static final AttachmentType<Friendship> VISITS=AttachmentRegistry.create(
            Wildercord.id("school_friends"),builder->builder.persistent(CODEC).copyOnDeath());
    }

    public Memory find(String key){
        for(int i=entries.size()-1;i>=0;i--){
            var memory=entries.get(i);
            if(memory.home.equals(key))return memory;
        }
        return new Memory(key);
    }
    public Friendship with(Memory next){
        var all=new ArrayList<>(entries);
        all.removeIf(m->m.home.equals(next.home));
        all.add(next);
        return new Friendship(all);
    }

    public static void init(){java.util.Objects.requireNonNull(Data.VISITS);RibbonLesson.init();CourtHistories.init();FallenChalk.init();}

    private static Friendship journal(ServerPlayer guest){
        return guest.getAttachedOrElse(Data.VISITS,EMPTY);
    }
    public static boolean helpedThree(ServerPlayer guest){
        return journal(guest).entries.stream().filter(m->m.shared(Part.HELP)).limit(3).count()==3;
    }

    public static Memory of(ServerPlayer guest,SectMember pupil){
        return journal(guest).find(pupil.visitorKey(pupil.person()));
    }
    public static void write(ServerPlayer guest,Memory reply){
        guest.setAttached(Data.VISITS,journal(guest).with(reply));
    }
    public static long day(SectMember pupil){return Math.floorDiv(pupil.level().getOverworldClockTime(),24000);}
    static boolean record(ServerPlayer guest,SectMember pupil,Part kind,int points,int score){
        Memory before=of(guest,pupil);
        Memory after=before.share(kind,points,day(pupil),score);
        if(after==before)return false;
        write(guest,after);
        if(kind==Part.HELP && helpedThree(guest))
            dev.wildercord.lore.Postbag.grant(guest,dev.wildercord.lore.Keepsake.FIREFLIES);
        pupil.life().brighten(pupil.level().getGameTime());
        pupil.updateFitness();
        return true;
    }
}
