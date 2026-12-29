package dev.wildercord.aura.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/** One personal recollection per school. This survives death and does not
 * feed the Master's short-lived tactical read, rewards or admission. */
final class MasterLesson {
    private MasterLesson(){}

    enum Outcome {
        WOUND, BLOCK, CLEAR, PARRY;
        String id(){return name().toLowerCase(Locale.ROOT);}
        static Outcome byId(String key){
            for(var event:values())if(event.id().equals(key))return event;
            return null;
        }
    }

    /** Human beat numbers start at one. A clear belongs to the whole form. */
    record Note(int form,int beat,Outcome outcome,long seen){
        private static final Codec<Note> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.INT.fieldOf("form").forGetter(Note::form),
            Codec.INT.fieldOf("beat").forGetter(Note::beat),
            Codec.STRING.fieldOf("event").forGetter(n->n.outcome.id()),
            Codec.LONG.fieldOf("seen").forGetter(Note::seen)
        ).apply(i,(form,beat,key,seen)->new Note(form,beat,Outcome.byId(key),seen)));

        boolean valid(){
            var source=SchoolForms.byId(form);
            return source!=null && outcome!=null && seen>=0 &&
                (outcome==Outcome.CLEAR?beat==0:beat>=1 && beat<=source.beats().size());
        }
        int school(){return SchoolForms.byId(form).school();}
        String line(){
            return "message.wildercord.master.lesson."+MastersRules.schoolId(school())+"."+outcome.id();
        }
    }

    record Book(List<Note> notes){
        static final Book EMPTY=new Book(List.of());
        static final Codec<Book> CODEC=Note.CODEC.listOf(0,MastersRules.SCHOOLS)
            .xmap(Book::new,Book::notes).orElse(EMPTY);
        Book {
            var kept=new Note[MastersRules.SCHOOLS];
            for(var note:notes){
                if(!note.valid())continue;
                var old=kept[note.school()];
                if(old==null || old.seen<=note.seen)kept[note.school()]=note;
            }
            var clean=new ArrayList<Note>();
            for(var note:kept)if(note!=null)clean.add(note);
            notes=List.copyOf(clean);
        }
        Optional<Note> find(int school,long now){
            for(var note:notes)if(note.school()==school && note.seen<=now)return Optional.of(note);
            return Optional.empty();
        }
        Book write(Note next){
            if(!next.valid())return this;
            var updated=new ArrayList<>(notes);
            updated.add(next);
            return new Book(updated);
        }
    }

    private static final class Storage {
        static final AttachmentType<Book> BOOK=AttachmentRegistry.create(
            Wildercord.id("master_lessons"),b->b.persistent(Book.CODEC).copyOnDeath());
        static void init(){}
    }

    static void init(){Storage.init();}
    static Book book(ServerPlayer visitor){return visitor.getAttachedOrElse(Storage.BOOK,Book.EMPTY);}
    static void remember(ServerPlayer visitor,Optional<Note> note){
        note.ifPresent(n->visitor.setAttached(Storage.BOOK,book(visitor).write(n)));
    }

    /** Bound to the challenger facing the original tell. A canceled form,
     * broken sight or missing sweep cannot prove a dodge. A real wound is
     * final even if the challenger falls before the next beat. */
    static final class Exchange {
        private final UUID challenger;
        private final SchoolForms.Form form;
        private int next,blocked,contactAt=-1;
        private boolean touched,parried,done;

        Exchange(UUID challenger,SchoolForms.Form form){
            this.challenger=challenger;
            this.form=form;
        }

        private boolean accepts(UUID visitor,int index){
            if(!challenger.equals(visitor) || index!=next || index>=form.beats().size())done=true;
            return !done;
        }

        Optional<Note> contact(UUID visitor,int index,MasterHitReceipt.Contact hit,long now){
            if(!accepts(visitor,index) || contactAt==index)return Optional.empty();
            contactAt=index;
            touched=true;
            if(hit.wounded()){
                done=true;
                return Optional.of(new Note(form.id(),index+1,Outcome.WOUND,now));
            }
            // A perfect Aura Guard may break the Master's stance and
            // cancel the sequence before finish(). Keep the catch now.
            // If the form continues, a later wound still takes priority.
            if(hit.parried() && !parried){
                parried=true;
                return Optional.of(new Note(form.id(),index+1,Outcome.PARRY,now));
            }
            if(hit.blocked())blocked=index+1;
            return Optional.empty();
        }

        Optional<Note> finish(UUID visitor,int index,boolean visible,long now){
            if(!visible)done=true;
            if(!accepts(visitor,index) || ++next<form.beats().size())return Optional.empty();
            done=true;
            if(parried)return Optional.empty();
            if(blocked>0)return Optional.of(new Note(form.id(),blocked,Outcome.BLOCK,now));
            if(touched)return Optional.empty(); // Absorption or an unmeasured defence.
            return Optional.of(new Note(form.id(),0,Outcome.CLEAR,now));
        }
    }

    static int show(ServerPlayer visitor,int school){
        if(!MastersRules.knownSchool(school))return 0;
        var saved=book(visitor).find(school,visitor.level().getGameTime());
        var note=saved.orElse(null);
        int opener=SchoolForms.FIRST+school*SchoolForms.PER_SCHOOL;
        var form=SchoolForms.byId(note==null?opener:note.form);
        if(form==null)return 0;
        var name=MasterVictories.schoolName(school);
        var move=Component.translatable(form.combo().translationKey());
        String prefix="message.wildercord.master.lesson.";
        var title=note==null?Component.translatable(prefix+"first",name,move):
            note.beat==0?Component.translatable(prefix+"whole",name,move):
            Component.translatable(prefix+"beat",name,move,note.beat);
        var line=Component.translatable(note==null?prefix+"new":note.line());
        visitor.sendSystemMessage(title.withColor(0xF4CB89).append("\n")
            .append(line.withColor(0xFFFFFF)).append(" ")
            .append(Component.translatable(form.hintKey()).withColor(0xB6E3E1)));
        return 1;
    }
}
