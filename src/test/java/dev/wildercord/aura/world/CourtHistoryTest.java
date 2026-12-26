package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.CourtHistories.*;
import static dev.wildercord.aura.world.SectCast.*;
import static org.junit.jupiter.api.Assertions.*;

class CourtHistoryTest {
    @Test void threeIndependentCirclesAtAnyHome(){
        assertEquals(21,ROLL.size());
        assertEquals(Sheet.ALL,(1<<ROLL.size())-1);
        for(int seed=-20;seed<=50;seed++)for(var first:ROLL){
            var sheet=EMPTY.in("home").listen(first);
            assertSame(sheet,sheet.listen(first));
            for(int count=1;count<21;count++){
                assertEquals(count,sheet.heard());
                assertEquals(count<3,sheet.missing()!=-1);
                if(count<3)assertSame(sheet,sheet.choose(2));
                var next=sheet.suggest(seed);
                assertFalse(sheet.heard(next));
                if(count<3)assertEquals(sheet.missing(),circle(next));
                sheet=sheet.listen(next);
            }
            assertEquals(Sheet.ALL,sheet.witnesses());
        }
    }

    @Test void threeStudentsCannotStandInForTheOtherCircles(){
        var student=EMPTY.in("home").listen(NOVICE).listen(COPYIST).listen(SPRINTER);
        assertEquals(1,student.missing());
        var staff=student.listen(ELDER);
        assertSame(staff,staff.choose(1));
        var all=staff.listen(SENTINEL);
        assertSame(all,all.choose(0));
        assertSame(all,all.choose(3));
        var a=all.choose(1);
        assertEquals(1,a.ending());
        assertSame(a,a.choose(2));
        assertEquals(2,all.choose(2).listen(ORCHARD).ending());
    }

    @Test void personalDecisionsTravelBetweenSaves(){
        var book=EMPTY;
        for(int i=0;i<LIMIT+9;i++){
            var s=book.in("home"+i).listen(RINGER).listen(GARDENER).listen(ANGLER);
            book=book.with(s).with(s.choose(1+i%2));
        }
        assertEquals(LIMIT,book.sheets().size());
        assertEquals(0,book.in("home8").heard());
        assertEquals(2,book.in("home9").ending());
        assertEquals(1,book.in("home10").ending());
        var json=CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        assertEquals(book,CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        assertEquals(0,EMPTY.in("home9").ending());
        var m=new Friendship.Memory("a").share(Friendship.Part.HISTORY,4,0,0)
            .share(Friendship.Part.VERDICT,9,0,0);
        assertEquals(13,m.affinity());
        assertSame(m,m.share(Friendship.Part.HISTORY,4,1,0));
        assertSame(m,m.share(Friendship.Part.VERDICT,9,1,0));
    }

    @Test void everyoneHasTheirOwnAccountAndEachAnswerHasAnExercise()throws Exception{
        var lang=JsonParser.parseString(Files.readString(Path.of(
            "src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var prose=new HashSet<String>();
        var forms=new HashSet<List<RoadForm.Cut>>();
        assertEquals(MastersRules.SCHOOLS,CourtLesson.values().length);
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var house=MastersRules.schoolId(i);
            var prefix="sect.wildercord.history."+house+".";
            var lesson=CourtLesson.of(i);
            assertEquals(house,lesson.name().toLowerCase(Locale.ROOT));
            for(var who:ROLL){
                String key=prefix+"saw."+who.rig();
                assertTrue(lang.has(key),key);
                assertTrue(prose.add(lang.get(key).getAsString()),key);
            }
            for(var key:List.of("title","question","left","right","first","second","a","b","last"))
                assertTrue(lang.has(prefix+key),prefix+key);
            assertNotEquals(lang.get(prefix+"a"),lang.get(prefix+"b"));
            for(int choice=1;choice<=2;choice++){
                assertTrue(lang.has("journal.wildercord.entry.learned.court_"+house+(choice==1?"_a":"_b")));
                var moves=lesson.form(choice);
                assertEquals(3,moves.size());
                assertTrue(forms.add(moves),house+" "+choice);
                for(var cut:moves)for(int seat=0;seat<16;seat++){
                    var actor=new RoadForm.Figure(RoadForm.Kind.TEACHER,i,seat%4,seat);
                    var form=new RoadForm(actor,cut,1+seat%5,false,0);
                    assertTrue(form.launch>=14);
                    for(float t=0;t<=form.length;t+=.25F){
                        var step=form.sample(t);
                        assertEquals(0,step.z(true),1e-6);
                        assertEquals(0,step.x(true),1e-6);
                        assertTrue(actor.weapon().lowest(form.frame(t,false).weapon())>=-.01F,
                            house+" "+cut+" at "+t+" seat "+seat);
                    }
                }
            }
        }
        assertEquals(336,prose.size());
        assertEquals(32,forms.size());
        assertThrows(IllegalArgumentException.class,()->CourtLesson.EMBER.form(0));
    }
}
