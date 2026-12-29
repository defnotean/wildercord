package dev.wildercord.aura.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static dev.wildercord.aura.world.SecondIntention.Habit;
import static dev.wildercord.aura.world.SecondIntention.Habit.NONE;

/**
 * A school can recognize a visitor. Only a broad tendency survives the
 * encounter. Never copy aim, exact movement, cooldowns, blocks or the
 * current exchange to a different person or a subsequent duel.
 */
final class MasterRematch {
    enum Trial { CHALLENGE, RETURN, GAUNTLET }
    enum Result {
        LANDED, CHECKED, EVADED;

        int follow(int hit,int stop,int miss){
            return switch(this){case LANDED -> hit;case CHECKED -> stop;case EVADED -> miss;};
        }
    }

    private static final long DAY=24_000;
    private static final int WINDOW=5;
    private static final int REQUIRED=3;
    private static final Habit[] HABITS=Habit.values();

    private static String id(Habit habit){return habit.name().toLowerCase(Locale.ROOT);}
    private static Habit habit(String id){
        for(var h:HABITS)if(id(h).equals(id))return h;
        return NONE;
    }

    record Note(int school,Habit habit,long seen,int meetings){
        private static final Codec<Note> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.INT.fieldOf("school").forGetter(Note::school),
            Codec.STRING.xmap(MasterRematch::habit,MasterRematch::id).fieldOf("habit").forGetter(Note::habit),
            Codec.LONG.fieldOf("seen").forGetter(Note::seen),
            Codec.INT.optionalFieldOf("meetings",1).forGetter(Note::meetings)
        ).apply(i,Note::new));

        boolean valid(){
            return MastersRules.knownSchool(school) && habit!=null && habit!=NONE && seen>=0 && meetings>=1 && meetings<=3;
        }
        boolean recent(long now){return valid() && now>=seen && now-seen<DAY*(meetings+2);}
    }

    /** This attachment belongs exclusively to the enrolled player.
     * Nothing is synced to tracking clients or to other party members. */
    record Ledger(List<Note> notes){
        static final Ledger EMPTY=new Ledger(List.of());
        static final Codec<Ledger> CODEC=Note.CODEC.listOf(0,MastersRules.SCHOOLS)
            .xmap(Ledger::new,Ledger::notes).orElse(EMPTY);

        Ledger {
            var kept=new ArrayList<Note>();
            for(var note:notes){
                if(!note.valid())continue;
                int existing=-1;
                for(int i=0;i<kept.size();i++)if(kept.get(i).school==note.school){existing=i;break;}
                if(existing<0)kept.add(note);
                else if(kept.get(existing).seen<note.seen)kept.set(existing,note);
            }
            notes=List.copyOf(kept);
        }
        Optional<Note> find(int school,long now){
            for(var note:notes)if(note.school==school && note.recent(now))return Optional.of(note);
            return Optional.empty();
        }
        Ledger write(Note next){
            if(!next.valid())return this;
            var keep=new ArrayList<Note>();
            for(var n:notes){
                if(n.school!=next.school && n.recent(next.seen))keep.add(n);
            }
            keep.add(next);
            return new Ledger(keep);
        }
    }

    private static final class Storage {
        static final AttachmentType<Ledger> RECORD=AttachmentRegistry.create(
            Wildercord.id("master_rematches"),b->b.persistent(Ledger.CODEC).copyOnDeath());
        static void init(){}
    }

    static void init(){Storage.init();MasterLesson.init();}
    static Ledger ledger(ServerPlayer player){return player.getAttachedOrElse(Storage.RECORD,Ledger.EMPTY);}
    static MasterRematch arrive(ServerPlayer player,int school,long now,boolean gauntlet){
        Trial kind=gauntlet?Trial.GAUNTLET:
            MasterVictories.progress(player).cleared(school)?Trial.RETURN:Trial.CHALLENGE;
        return new MasterRematch(player.getUUID(),school,kind,ledger(player).find(school,now));
    }

    private final UUID visitor;
    private final int school;
    private final Trial trial;
    private final Optional<Note> memory;
    private final Habit[] sample=new Habit[WINDOW];
    private int cursor,writes,used,signaturePhases;
    private long last=-1000,written=-1000,until;
    private Habit recorded=NONE;
    private boolean relearned;
    private MasterPressure.Result before;
    private int opener=-1,reply=-1;
    private boolean signature;
    private int exchanges,continuations;

    MasterRematch(UUID visitor,int school,Trial trial,Optional<Note> entry){
        this.visitor=visitor;
        this.school=school;
        this.trial=trial;
        this.memory=entry.filter(n->n.school==school && n.valid());
        Arrays.fill(sample,NONE);
    }

    /** Sample once per admitted warning, never once a tick. A false
     * start, a single dash or an unseen spectator teaches nothing. */
    void observe(ServerPlayer person,long now,Habit current){
        if(!visitor.equals(person.getUUID()))return;
        // A new paid move supersedes an unused response. Its actual
        // opening, if any, is registered only after successful payment.
        cancel();
        var note=observe(person.getUUID(),now,current);
        note.ifPresent(n->person.setAttached(Storage.RECORD,ledger(person).write(n)));
    }

    Optional<Note> observe(UUID person,long now,Habit current){
        if(!visitor.equals(person) || now<0 || now-last<10)return Optional.empty();
        if(now-last>170)Arrays.fill(sample,NONE);
        last=now;
        sample[cursor]=current;
        cursor=(cursor+1)%WINDOW;
        if(current==NONE)return Optional.empty();
        if(observations(current)<REQUIRED)return Optional.empty();
        boolean familiar=memory.filter(n->n.recent(now) && n.habit==current).isPresent();
        if(!familiar)relearned=true;
        if(recorded==current || now-written<80 || writes>=4)return Optional.empty();
        written=now;
        writes++;
        recorded=current;
        int meetings=familiar?Math.min(3,memory.orElseThrow().meetings+1):1;
        return Optional.of(new Note(school,current,now,meetings));
    }

    private int observations(Habit current){
        int count=0;
        for(var h:sample)if(h==current)count++;
        return count;
    }

    private static final class Signatures {
        static final Map<Integer,MasterTechniques.Technique> BY_SCHOOL=MasterTechniques.all().stream()
            .filter(t->MethodsBMasters.owns(t.school()) && MethodsBMasters.signature(t.key())!=null)
            .collect(Collectors.toUnmodifiableMap(MasterTechniques.Technique::school,t->t));
    }

    /** One deliberate signature per phase. A natural draw counts, and
     * the ordinary six-move exclusion and guard reserve still apply. */
    MasterTechniques.Technique signature(Habit current,int phase,long now,double gap,double aura,
                                         Collection<Integer> recent){
        if(!MethodsBMasters.owns(school) || phase<0 || phase>2 || (signaturePhases&(1<<phase))!=0 ||
                !Double.isFinite(gap+aura) || gap<0 || before!=null || wants(current,phase,now) ||
                !SchoolReading.of(school).invitesSignature(current) ||
                now<last || now-last>170 || observations(current)<2)return null;
        var combo=Signatures.BY_SCHOOL.get(school);
        if(combo==null || recent.contains(combo.id()) || gap>combo.openingReach() ||
                aura<combo.cost()+MastersRules.GUARD_COST)return null;
        return combo;
    }

    void playedSignature(int phase,MasterPressure.Result counts,boolean deliberate){
        if((signaturePhases&(1<<phase))!=0)return;
        signaturePhases|=1<<phase;
        if(deliberate){
            before=counts;
            signature=true;
        }
    }

    /** The old read earns one test per phase, and only if the same
     * habit can be seen again in this fight. The continuation is a new
     * decision after recovery, subject to all ordinary eligibility. */
    record Choice(SchoolForms.Form form,int phase,boolean response){}

    boolean wants(Habit current,int phase,long now){
        if(phase<0 || phase>2 || now<0)return false;
        if(reply>=0 && now<=until)return true;
        return before==null && !relearned && (used&(1<<phase))==0 &&
            memory.filter(n->n.recent(now) && n.habit==current).isPresent();
    }

    Choice choose(Habit current,int phase,long now,int recent,int prior,double gap,double aura){
        if(!wants(current,phase,now))return null;
        boolean response=reply>=0 && now<=until;
        int slot=response?reply:SchoolReading.of(school).rematch(current,phase,trial,memory.orElseThrow().meetings);
        var candidate=SchoolForms.preferred(school,gap,aura,recent,prior,slot);
        return candidate==null?null:new Choice(candidate,phase,response);
    }

    /** Called only after a legal form consumes its actual aura. */
    void committed(Choice choice,MasterPressure.Result counts){
        if(choice.response){
            reply=-1;
            continuations++;
            return;
        }
        used|=1<<choice.phase;
        exchanges++;
        before=counts;
        opener=(choice.form.id()-SchoolForms.FIRST)%SchoolForms.PER_SCHOOL;
        reply=-1;
    }

    void finished(long now,MasterPressure.Result counts){
        if(before==null)return;
        if(counts.beats()<=before.beats()){cancel();return;}
        var result=counts.wounds()>before.wounds()?Result.LANDED:
            counts.contacts()>before.contacts()?Result.CHECKED:Result.EVADED;
        var schoolPlan=SchoolReading.of(school);
        reply=signature?schoolPlan.afterSignature(result):schoolPlan.replyTo(opener,result);
        signature=false;
        until=now+90;
        before=null;
        opener=-1;
    }

    void cancel(){
        before=null;
        signature=false;
        opener=reply=-1;
    }

    int tests(){return exchanges;}
    int continuations(){return continuations;}
    String line(){return "message.wildercord.master.remember."+MastersRules.schoolId(school)+"."+id(memory.orElseThrow().habit);}
}
