package dev.wildercord.aura.world;

import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.SchoolReading.*;
import static dev.wildercord.aura.world.SecondIntention.Habit.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class MasterFinalTurnTest {
    private static final List<SchoolReading> SCHOOLS=List.of(GALE,STONE,HOURGLASS,DAWN);

    private static Vec3 circle(int tick){
        return new Vec3(3*cos(tick*.07),0,3*sin(tick*.07));
    }

    private static SecondIntention steps(int ticks){
        var guest=new SecondIntention();
        for(int i=0;i<=ticks;i++)guest.observe(i,Vec3.ZERO,circle(i),20,false,false,true);
        return guest;
    }

    private static SchoolForms.Form next(SchoolReading teacher,SecondIntention guest,
            int stage,int last,int prior,double gap,double aura){
        int local=last-(SchoolForms.FIRST+teacher.ordinal()*SchoolForms.PER_SCHOOL);
        int wanted=teacher.selection(guest.habit(36),stage,guest.missed(),local);
        return SchoolForms.choose(teacher.ordinal(),gap,aura,stage,last,prior,wanted-stage);
    }

    private static void change(SchoolReading teacher,int opener,int middle,int late,int caught){
        int second=MastersRules.phase(41,100),third=MastersRules.phase(11,100);
        var guest=steps(36);
        assertSame(ORBIT,guest.habit(36));
        guest.last(false);
        assertEquals(opener,next(teacher,guest,third,0,0,3,100).id());
        assertEquals(middle,next(teacher,guest,second,opener,0,3,100).id());
        assertEquals(late,next(teacher,guest,third,opener,0,3,100).id());
        guest.last(true);
        assertEquals(caught,next(teacher,guest,third,opener,0,3,100).id());
    }

    @Test void theSameRunnerSeesAnotherLessonAfterTheLastThreshold(){
        change(GALE,1204,1205,1207,1206);
        change(STONE,1208,1211,1209,1210);
        change(HOURGLASS,1232,1235,1234,1234);
        change(DAWN,1256,1258,1257,1259);
    }

    @Test void theNextBeatCanDivertAnExchangeWithoutFinishingASequence(){
        var guest=steps(36);
        for(var teacher:SCHOOLS){
            int first=SchoolForms.FIRST+teacher.ordinal()*SchoolForms.PER_SCHOOL;
            boolean diverged=false;
            for(int last=first;last<first+4;last++){
                guest.last(true);
                int landed=next(teacher,guest,2,last,0,3,100).id();
                guest.last(false);
                int slipped=next(teacher,guest,2,last,0,3,100).id();
                diverged|=landed!=slipped;
            }
            assertTrue(diverged,teacher.name());
        }
        guest.last(false);
        assertEquals(1233,next(HOURGLASS,guest,2,1234,1232,3,100).id());
        guest.last(true);
        assertEquals(1235,next(HOURGLASS,guest,2,1234,1232,3,100).id());
    }

    @Test void noThreeMoveLoopWhenTheRunnerAlwaysSlipsOrAlwaysGetsCaught(){
        var guest=steps(36);
        var routes=new HashSet<String>();
        for(var teacher:SCHOOLS){
            var route=new StringBuilder();
            for(boolean hit:new boolean[]{false,true}){
                int last=0,prior=0;
                var seen=new HashSet<Integer>();
                for(int i=0;i<4;i++){
                    guest.last(hit);
                    var chosen=next(teacher,guest,2,last,prior,3,100);
                    assertTrue(seen.add(chosen.id()),teacher+" "+hit+" "+chosen.id());
                    assertEquals(teacher.ordinal(),chosen.school());
                    route.append(chosen.id()%4);
                    prior=last;last=chosen.id();
                }
            }
            assertTrue(routes.add(route.toString()),teacher.name());
        }
    }

    @Test void onAReversalTheOriginalThreatCanMissAndNoFurtherTurnIsDue(){
        for(var teacher:SCHOOLS){
            var guest=steps(36);
            assertSame(ORBIT,guest.habit(36));
            guest.last(false);
            var opener=next(teacher,guest,2,0,0,3,100);
            var announced=next(teacher,guest,2,opener.id(),0,3,100);
            int tell=announced.beats().getFirst().tell();
            var aim=guest.mark(Vec3.ZERO,circle(36),36,tell,teacher,2,false);
            for(int t=1;t<=tell;t++)
                guest.observe(36+t,Vec3.ZERO,circle(36-t),20,false,false,true);
            assertTrue(aim.distanceTo(circle(36-tell))>3,teacher.name());
            assertSame(NONE,guest.habit(36+tell));
            var point=circle(36-tell);
            assertSame(point,guest.mark(Vec3.ZERO,point,36+tell,tell,teacher,2,false));
        }
    }

    @Test void noExtraRangeOrAuraAndRespectBothRecentForms(){
        var guest=steps(36);
        for(var teacher:SCHOOLS){
            for(boolean hit:new boolean[]{false,true}){
                guest.last(hit);
                int first=next(teacher,guest,2,0,0,3,100).id();
                for(int last=first;last<first+4;last++){
                    var open=next(teacher,guest,2,last,0,3,100);
                    var other=next(teacher,guest,2,last,open.id(),3,100);
                    assertNotEquals(last,other.id());
                    assertNotEquals(open.id(),other.id());
                    assertNull(next(teacher,guest,2,last,0,12,100));
                    assertNull(next(teacher,guest,2,last,0,3,MastersRules.GUARD_COST));
                    var shortPayment=next(teacher,guest,2,last,0,3,
                        open.combo().cost()+MastersRules.GUARD_COST-.1);
                    if(shortPayment!=null)assertNotEquals(open.id(),shortPayment.id());
                }
            }
        }
    }
}
