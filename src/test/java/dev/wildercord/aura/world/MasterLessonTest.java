package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static dev.wildercord.aura.world.MasterLesson.*;
import static dev.wildercord.aura.world.MasterLesson.Outcome.*;
import static org.junit.jupiter.api.Assertions.*;

final class MasterLessonTest {
    private static final UUID STUDENT=UUID.fromString("32445316-575c-4a31-91bc-fa235cbfce92");
    private static final UUID FRIEND=UUID.fromString("42445316-575c-4a31-91bc-fa235cbfce92");
    private static final MasterHitReceipt.Contact CUT=new MasterHitReceipt.Contact(2,false,true,false);
    private static final MasterHitReceipt.Contact HELD=new MasterHitReceipt.Contact(0,true,false,false);
    private static final MasterHitReceipt.Contact ABSORBED=new MasterHitReceipt.Contact(0,false,false,false);
    private static final MasterHitReceipt.Contact OUTSIDE=new MasterHitReceipt.Contact(2,false,false,false);
    private static final MasterHitReceipt.Contact CAUGHT=new MasterHitReceipt.Contact(0,false,false,true);
    private static SchoolForms.Form first(){return SchoolForms.byId(SchoolForms.FIRST);}
    private static Exchange fresh(){return new Exchange(STUDENT,first());}

    @Test void everyFormHasAnAccurateBeatForBothSteelAndARealBlock(){
        var voices=new HashSet<String>();
        for(var form:SchoolForms.all()){
            int count=form.beats().size();
            for(int beat=0;beat<count;beat++){
                var lost=new Exchange(STUDENT,form);
                var held=new Exchange(STUDENT,form);
                for(int i=0;i<beat;i++){
                    assertTrue(lost.finish(STUDENT,i,true,71).isEmpty());
                    assertTrue(held.finish(STUDENT,i,true,71).isEmpty());
                }
                var scar=lost.contact(STUDENT,beat,CUT,80).orElseThrow();
                assertEquals(new Note(form.id(),beat+1,WOUND,80),scar);
                assertTrue(scar.valid());
                voices.add(scar.line());
                assertTrue(lost.finish(STUDENT,beat,true,81).isEmpty());
                assertTrue(held.contact(STUDENT,beat,HELD,80).isEmpty());
                for(int i=beat;i<count-1;i++)assertTrue(held.finish(STUDENT,i,true,83).isEmpty());
                var guard=held.finish(STUDENT,count-1,true,90).orElseThrow();
                assertEquals(new Note(form.id(),beat+1,BLOCK,90),guard);
                assertTrue(guard.valid());
                voices.add(guard.line());
            }
            var clear=new Exchange(STUDENT,form);
            for(int i=0;i<count-1;i++)assertTrue(clear.finish(STUDENT,i,true,85).isEmpty());
            var answer=clear.finish(STUDENT,count-1,true,91).orElseThrow();
            assertEquals(new Note(form.id(),0,CLEAR,91),answer);
            assertTrue(answer.valid());
            voices.add(answer.line());
            assertTrue(clear.finish(STUDENT,count-1,true,92).isEmpty());
        }
        assertEquals(3*MastersRules.SCHOOLS,voices.size());
    }

    @Test void aPaidParryCanBeRememberedWithoutMistakingItForAFullClear(){
        var lines=new HashSet<String>();
        for(var form:SchoolForms.all()){
            var decision=new Exchange(STUDENT,form);
            var first=decision.contact(STUDENT,0,CAUGHT,28).orElseThrow();
            assertEquals(new Note(form.id(),1,PARRY,28),first);
            assertTrue(first.valid());
            lines.add(first.line());
            assertTrue(decision.contact(STUDENT,0,CAUGHT,28).isEmpty());
            assertTrue(decision.finish(STUDENT,0,true,28).isEmpty());
            for(int i=1;i<form.beats().size();i++){
                assertTrue(decision.contact(STUDENT,i,HELD,30+i).isEmpty());
                assertTrue(decision.finish(STUDENT,i,true,30+i).isEmpty());
            }
        }
        assertEquals(MastersRules.SCHOOLS,lines.size());
    }

    @Test void aLaterCutAfterTheParryBecomesTheLesson(){
        var trial=fresh();
        var caught=trial.contact(STUDENT,0,CAUGHT,12).orElseThrow();
        assertTrue(trial.finish(STUDENT,0,true,12).isEmpty());
        var answer=trial.contact(STUDENT,1,CUT,19).orElseThrow();
        var after=Book.EMPTY.write(caught).write(answer);
        assertEquals(List.of(new Note(first().id(),2,WOUND,19)),after.notes());
        assertTrue(trial.finish(STUDENT,1,true,19).isEmpty());
    }

    @Test void aWoundOutweighsAnEarlierBlockEvenWhenTheTrialEndsImmediately(){
        var trial=fresh();
        assertTrue(trial.contact(STUDENT,0,HELD,10).isEmpty());
        assertTrue(trial.finish(STUDENT,0,true,10).isEmpty());
        var loss=new Note(first().id(),2,WOUND,12);
        assertEquals(loss,trial.contact(STUDENT,1,CUT,12).orElseThrow());
        assertTrue(trial.contact(STUDENT,1,CUT,13).isEmpty());
        assertTrue(trial.finish(STUDENT,1,true,13).isEmpty());
    }

    @Test void anIncompleteFormOrUnverifiedCauseCannotManufactureSuccess(){
        for(var hit:List.of(ABSORBED,OUTSIDE)){
            var trial=fresh();
            assertTrue(trial.contact(STUDENT,0,hit,10).isEmpty());
            for(int i=0;i<first().beats().size();i++)
                assertTrue(trial.finish(STUDENT,i,true,10+i).isEmpty());
        }
        var unseen=fresh();
        var skipped=fresh();
        var repeated=fresh();
        var interrupted=fresh();
        assertTrue(unseen.finish(STUDENT,0,false,10).isEmpty());
        assertTrue(repeated.finish(STUDENT,0,true,10).isEmpty());
        assertTrue(repeated.finish(STUDENT,0,true,10).isEmpty());
        assertTrue(interrupted.contact(STUDENT,0,HELD,10).isEmpty());
        assertTrue(interrupted.finish(STUDENT,0,true,10).isEmpty());
        for(int i=1;i<first().beats().size();i++){
            assertTrue(unseen.finish(STUDENT,i,true,10+i).isEmpty());
            assertTrue(skipped.finish(STUDENT,i,true,10+i).isEmpty());
            assertTrue(repeated.finish(STUDENT,i,true,10+i).isEmpty());
            assertTrue(interrupted.finish(STUDENT,i,false,10+i).isEmpty());
        }
    }

    @Test void noPartyMemberBorrowsTheOriginalCommitment(){
        var guest=new Exchange(FRIEND,first());
        var visitor=fresh();
        assertTrue(guest.contact(STUDENT,0,CUT,17).isEmpty());
        assertTrue(guest.finish(FRIEND,0,true,17).isEmpty());
        assertTrue(guest.contact(FRIEND,1,CUT,18).isEmpty());
        var scar=visitor.contact(STUDENT,0,CUT,17).orElseThrow();
        var own=Book.EMPTY.write(scar);
        assertEquals(Optional.of(scar),own.find(MastersRules.EMBER,17));
        assertTrue(own.find(MastersRules.GALE,17).isEmpty());
        assertTrue(Book.EMPTY.find(MastersRules.EMBER,17).isEmpty());
    }

    @Test void personalNotesRoundTripOnlyTheLatestValidExamplePerSchool(){
        var book=Book.EMPTY;
        for(var form:SchoolForms.all()){
            long time=form.id();
            book=book.write(new Note(form.id(),1,BLOCK,time));
            book=book.write(new Note(form.id(),1,WOUND,time-1));
            assertTrue(book.find(form.school(),time-1).isEmpty());
            assertEquals(form.id(),book.find(form.school(),time).orElseThrow().form());
        }
        assertEquals(MastersRules.SCHOOLS,book.notes().size());
        var encoded=Book.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        assertEquals(book,Book.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow());
        var latest=book;
        assertThrows(UnsupportedOperationException.class,()->latest.notes().clear());
        for(int school=0;school<MastersRules.SCHOOLS;school++)
            assertEquals(BLOCK,book.find(school,Long.MAX_VALUE).orElseThrow().outcome());
    }

    @Test void obsoleteFormsUnknownEventsAndImpossibleBeatsDoNotEraseAValidEntry(){
        var old=JsonParser.parseString("""
            [
              {"form":1200,"event":"wound","beat":1,"seen":1},
              {"form":1200,"event":"unrecognized","beat":1,"seen":9},
              {"form":9000,"event":"wound","beat":1,"seen":10},
              {"form":1200,"event":"block","beat":99,"seen":16},
              {"form":1200,"event":"block","beat":0,"seen":17},
              {"form":1200,"event":"clear","beat":2,"seen":18},
              {"form":1200,"event":"clear","beat":0,"seen":-3}
            ]
            """);
        assertEquals(List.of(new Note(1200,1,WOUND,1)),Book.CODEC.parse(JsonOps.INSTANCE,old).getOrThrow().notes());
        assertSame(Book.EMPTY,Book.EMPTY.write(new Note(9999,1,BLOCK,12)));
    }

    @Test void recognitionBelongsToBothSchoolAndHabit(){
        var words=new HashSet<String>();
        for(int school=0;school<MastersRules.SCHOOLS;school++)
            for(var habit:SecondIntention.Habit.values()){
                if(habit==SecondIntention.Habit.NONE)continue;
                var memory=new MasterRematch.Note(school,habit,12,1);
                var actor=new MasterRematch(STUDENT,school,MasterRematch.Trial.CHALLENGE,Optional.of(memory));
                assertTrue(words.add(actor.line()));
                assertTrue(actor.line().contains("."+MastersRules.schoolId(school)+"."));
            }
        assertEquals(MastersRules.SCHOOLS*(SecondIntention.Habit.values().length-1),words.size());
    }
}
