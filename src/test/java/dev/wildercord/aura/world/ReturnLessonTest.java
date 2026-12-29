package dev.wildercord.aura.world;

import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.Friendship.Memory;
import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.aura.world.ReturnLesson.Report;
import dev.wildercord.aura.world.RoadForm.Cut;
import dev.wildercord.aura.world.TrainingNotes.Mark;
import dev.wildercord.aura.world.TrainingNotes.Outcome;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.TrainingNotes.Outcome.*;
import static org.junit.jupiter.api.Assertions.*;

class ReturnLessonTest {
    private static final Vec3 HOME=new Vec3(-29222193.55,74,23448990.5);
    private static final Vec3 VISITOR=HOME.add(0,0,2.21);
    private static final Vec3 STEP=HOME.add(0,0,1.61);
    private static final AABB BODY=new AABB(-.29,0,-.29,.29,1.73,.29).move(HOME);
    private static final Mark GAP=new Mark(Cut.SCYTHE,TOUCH);
    private static final Mark TURN=new Mark(Cut.SCYTHE,PARRY);
    private static final Mark SLIP=new Mark(Cut.PIERCE,DODGE);

    private static Vec3 use(ReturnLesson lesson,long when,Vec3 feet,boolean clear){
        var eye=feet.add(0,1.62,0);
        return lesson.mark(when,HOME,BODY,feet,eye,HOME.add(0,1.08,0).subtract(eye),1,p->clear);
    }

    @Test void takeAnActualStepWithinTheOpeningAndMarkTheJacketOnce(){
        for(Outcome outcome:Outcome.values())for(int age=-1;age<=27;age++){
            var lesson=new ReturnLesson(GAP,null);
            assertNull(use(lesson,10,STEP,true));
            lesson.review(new Mark(Cut.SCYTHE,outcome),100,VISITOR,HOME);
            boolean earned=(outcome==PARRY || outcome==DODGE) && age>=2 && age<=23;
            assertNull(use(lesson,100+age,STEP,false));
            assertEquals(0,lesson.count());
            var at=use(lesson,100+age,STEP,true);
            assertEquals(earned,at!=null,outcome+" "+age);
            if(earned){
                assertTrue(BODY.inflate(.0001).contains(at));
                assertTrue(lesson.answered());
                assertNull(use(lesson,100+age,STEP,true));
                assertEquals(1,lesson.count());
            }
            assertNull(lesson.report());
            lesson.start();
            assertNull(use(lesson,109,STEP,true));
        }
    }

    @Test void noCreditForTurningAwayHangingBackTeleportingOrAimingAtTheHead(){
        var lesson=new ReturnLesson(GAP,null);
        lesson.review(TURN,100,VISITOR,HOME);
        for(var feet:List.of(VISITOR,VISITOR.add(0,0,-.12),HOME.add(0,0,-1),HOME,
                STEP.add(0,1,0),STEP.add(1.6,0,0)))assertNull(use(lesson,110,feet,true));
        var eye=STEP.add(0,1.62,0);
        for(var aim:List.of(Vec3.ZERO,new Vec3(0,0,1),new Vec3(0,0,-1),new Vec3(.8,-.1,-1)))
            assertNull(lesson.mark(113,HOME,BODY,STEP,eye,aim,1,q->true));
        assertNull(lesson.mark(113,HOME,BODY,STEP,eye,new Vec3(0,-.18,-1),.4F,q->true));
        assertEquals(0,lesson.count());
        assertNotNull(use(lesson,113,STEP,true));
    }

    private static Report realThree(){
        var lesson=new ReturnLesson(GAP,null);
        lesson.review(GAP,100,VISITOR,HOME);
        assertNull(use(lesson,108,STEP,true));
        lesson.start();
        lesson.review(TURN,176,VISITOR,HOME);
        assertNotNull(use(lesson,184,STEP,true));
        assertNull(lesson.report());
        lesson.start();
        lesson.review(SLIP,289,VISITOR,HOME);
        assertNotNull(use(lesson,300,STEP,true));
        return lesson.report();
    }

    @Test void aMissEarnsARepeatAndEachPupilCanProbeAgainAfterACleanAnswer(){
        var voices=new HashSet<String>();
        int varied=0;
        for(var pupil:SectCast.ROLL)if(pupil.rank.sword()){
            assertTrue(voices.add(ReturnLesson.credit(pupil)));
            for(int school=0;school<16;school++){
                var teacher=new RoadForm.Figure(RoadForm.Kind.TEACHER,school);
                int seat=pupil.ordinal();
                var style=new HashSet<Cut>();
                for(int i=0;i<4;i++)style.add(teacher.decide(i,false,false,false));
                var repeat=new ReturnLesson(GAP,null);
                assertEquals(GAP.cut(),repeat.opening(teacher,seat));
                assertEquals(3,repeat.level(4));
                assertEquals(1,repeat.level(1));
                repeat.review(TURN,90,VISITOR,HOME);
                assertEquals(GAP.cut(),repeat.opening(teacher,seat));
                assertNotNull(use(repeat,102,STEP,true));
                var test=repeat.opening(teacher,seat);
                assertEquals(4,repeat.level(4));
                assertNotEquals(GAP.cut(),test);
                assertTrue(style.contains(test));
                var slip=new ReturnLesson(GAP,null);
                slip.review(new Mark(GAP.cut(),DODGE),90,VISITOR,HOME);
                assertNotNull(use(slip,102,STEP,true));
                if(test!=slip.opening(teacher,seat))varied++;
                repeat.start();
                repeat.review(new Mark(test,CHECK),162,VISITOR,HOME);
                assertEquals(test,repeat.opening(teacher,seat));
                assertNull(use(repeat,175,STEP,true));
            }
        }
        assertEquals(16,voices.size());
        assertTrue(varied>=128,"unchanged counters "+varied);
        var complete=realThree();
        assertEquals(6,complete.points());
        assertTrue(complete.recall().contains("repeated my low sweep"));
        assertTrue(complete.closed());
        var again=new ReturnLesson(complete.last(),Report.parse(complete.key()));
        assertNotEquals(Cut.PIERCE,again.opening(new RoadForm.Figure(RoadForm.Kind.TEACHER,1),1));
    }

    @Test void onlyTheLastCompletedReportStaysWithTheRightPupilAtTheSameDailyCost(){
        var saved=new Memory("ember/first").share(Part.PRACTICE,15,12,2).note(GAP.key(),12);
        var report=realThree();
        var corrected=saved.note(report.key(),12);
        assertEquals(saved.affinity(),corrected.affinity());
        assertEquals(1,corrected.practices());
        assertEquals(2,corrected.defences());
        assertSame(corrected,corrected.share(Part.PRACTICE,19,12,3));
        assertSame(corrected,corrected.note(GAP.key(),11));
        assertSame(corrected,corrected.note("x".repeat(97),12));
        assertEquals("",new Memory("another").note(report.key(),12).practiceNote());
        var changed=corrected.accept(1).share(Part.HELP,8,14,0).spend(Friendship.Outing.FIELD,16);
        var visitor=Friendship.EMPTY.with(changed).with(new Memory("ember/second"));
        assertEquals("",visitor.find("ember/second").practiceNote());
        assertEquals("",Friendship.EMPTY.find("ember/first").practiceNote());
        var out=Memory.CODEC.encodeStart(JsonOps.INSTANCE,visitor.find("ember/first")).getOrThrow();
        var read=Memory.CODEC.parse(JsonOps.INSTANCE,out).getOrThrow();
        assertEquals(report,Report.parse(read.practiceNote()));
        assertEquals(2,read.share(Part.PRACTICE,11,17,1).practices());
        out.getAsJsonObject().remove("practice_note");
        assertEquals("",Memory.CODEC.parse(JsonOps.INSTANCE,out).getOrThrow().practiceNote());
    }

    @Test void corruptedNotesCannotInventReturnsAndEveryCutRoundTrips(){
        for(String input:List.of("","yard/HEW/TOUCH","return/MISS/PARRY","return/WAVE/PARRY/HEW/PARRY/HEW/PARRY/7",
                "return/HEW/PARRY/HEW/PARRY/HEW/SET/5","return/HEW/PARRY/HEW/PARRY/HEW/PARRY/8",
                "return/HEW/PARRY/HEW/TOUCH/HEW/PARRY/7","return/HEW/PARRY/HEW/PARRY/HEW/PARRY/7/"))
            assertNull(Report.parse(input));
        for(var cut:Cut.values())if(cut!=Cut.WAVE)for(Outcome result:Outcome.values()){
            Mark answer=new Mark(cut,result);
            var card=new Report(List.of(TURN,answer,answer),ReturnLesson.opened(answer)?7:1);
            assertEquals(card,Report.parse(card.key()));
            assertTrue(card.key().length()<=96);
            assertFalse(card.recall().isBlank());
            var still=new Report(List.of(answer,answer,answer),0);
            assertFalse(still.closed());
            assertFalse(still.recall().isBlank());
        }
    }

    @Test void aRealEmberOpeningCanBeCheckedAtTheLessonMark(){
        for(int grade=0;grade<=1;grade++)for(int level=1;level<=2;level++){
            var figure=new RoadForm.Figure(RoadForm.Kind.TEACHER,RoadForm.school("ember"),grade,0);
            var form=new RoadForm(figure,Cut.SCYTHE,level,false,0);
            var box=new AABB(-.3,0,-.3,.3,1.8,.3).move(VISITOR);
            Vec3 point=null;
            for(int t=form.launch+1;t<=form.finish;t++){
                var touch=form.sweep(t,0,0,0).touch(HOME,box,box);
                if(touch==null)continue;
                long guard=LessonGuard.select(form,LessonGuard.raise(1,form.launch-5),
                    (float)(t-1+touch.t()),HOME,0,VISITOR,false,false,1);
                point=LessonGuard.place(form,HOME,0,guard);
                break;
            }
            assertNotNull(point,"invalid native mark "+grade+" "+level);
        }
    }
}
