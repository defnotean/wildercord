package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static dev.wildercord.aura.world.MasterPressure.Exit.*;
import static dev.wildercord.aura.world.SecondIntention.Habit.*;
import static org.junit.jupiter.api.Assertions.*;

class MasterPressureTest {
    private static final Vec3 TEACHER=new Vec3(-3,0,0);
    private static final Vec3 VISITOR=Vec3.ZERO;
    private static MasterTechniques.Technique form(int id){
        return SchoolForms.byId(id).combo();
    }
    private static void see(MasterPressure p,long first,long last,boolean raised){
        for(long i=first;i<=last;i++)p.observe(i,raised,true);
    }
    private static long pass(MasterPressure p,long at,int form,Vec3 end,boolean touched){
        var combo=form(form);
        p.observe(at,false,true);
        p.warning(at,combo,TEACHER,VISITOR);
        long impact=at+combo.impact(0);
        see(p,at+1,impact,false);
        p.finish(impact,end,touched);
        return impact;
    }

    @Test void aShieldCanStillChallengeAndCanRiseOnEitherArmAfterTheBell(){
        assertFalse(MasterPressure.raiseHere(false,true,true));
        assertFalse(MasterPressure.raiseHere(false,true,false));
        assertFalse(MasterPressure.raiseHere(false,false,true));
        assertFalse(MasterPressure.raiseHere(true,false,false));
        assertTrue(MasterPressure.raiseHere(true,false,true));
        assertTrue(MasterPressure.raiseHere(true,true,false));
    }

    @Test void dodgeMemoryBelongsToTheChamberAndTheChallenger(){
        var p=new MasterPressure();
        p.observe(0,false,false);
        var side=VISITOR.add(0,0,2.04);
        long first=pass(p,1,1200,side,false);
        assertSame(UNKNOWN,p.answer(form(1200),first));
        long next=pass(p,first+1,1201,side,false);
        assertSame(LEFT,p.answer(form(1200),next));
        assertSame(UNKNOWN,p.answer(form(1203),next));
        assertSame(UNKNOWN,p.answer(form(1212),next));
        assertSame(UNKNOWN,new MasterPressure().answer(form(1200),next));
        assertSame(MasterPressure.Tell.LOW,MasterPressure.tell(form(1203)));
        assertSame(MasterPressure.Tell.POINT,MasterPressure.tell(form(1212)));
        assertSame(MasterPressure.Tell.EDGE,MasterPressure.tell(form(1201)));
        var foot=p.anticipate(next,form(1202),TEACHER,VISITOR,VISITOR,SchoolReading.EMBER,1);
        assertTrue(foot.z>.9 && foot.z<1.9);
        assertSame(side,p.anticipate(next,form(1200),TEACHER,VISITOR,side,SchoolReading.EMBER,1));
        var reversed=side.scale(-1);
        assertSame(reversed,p.anticipate(next,form(1200),TEACHER,VISITOR,reversed,SchoolReading.EMBER,1));
        assertEquals(1,p.results().adjusted());
        long now=pass(p,next+1,1200,reversed,false);
        assertSame(UNKNOWN,p.answer(form(1200),now));
        assertSame(VISITOR,p.anticipate(now,form(1200),TEACHER,VISITOR,VISITOR,SchoolReading.EMBER,2));
        assertTrue(foot.distanceTo(reversed)>2.9);
        now=pass(p,now+1,1200,reversed,false);
        assertSame(RIGHT,p.answer(form(1200),now));
        see(p,now+1,now+127,false);
        assertSame(UNKNOWN,p.answer(form(1200),now+127));
    }

    @Test void noEvidenceFromObscuredCancelledOrLandedCuts(){
        var p=new MasterPressure();
        var back=VISITOR.add(1.56,0,.08);
        p.observe(0,false,false);
        long now=pass(p,1,1200,back,false);
        now=pass(p,now+1,1200,back,true);
        assertSame(UNKNOWN,p.answer(form(1200),now));
        now=pass(p,now+1,1200,back,false);
        assertSame(UNKNOWN,p.answer(form(1200),now));
        p.warning(now,form(1200),TEACHER,VISITOR);
        p.cancel();
        see(p,now+1,now+13,false);
        now+=13;
        p.finish(now,back,false);
        assertSame(UNKNOWN,p.answer(form(1200),now));
        p.warning(now,form(1200),TEACHER,VISITOR);
        see(p,now+2,now+13,false); // even one unseen tick spoils the sample
        now+=13;
        p.finish(now,back,false);
        assertSame(UNKNOWN,p.answer(form(1200),now));
        now=pass(p,now+1,1200,back,false);
        assertSame(BACK,p.answer(form(1200),now));
        p.observe(now+12,false,false);
        assertSame(UNKNOWN,p.answer(form(1200),now+12));
        now=pass(p,now+13,1200,back.scale(-1),false);
        now=pass(p,now+1,1200,back.scale(-1),false);
        assertSame(THROUGH,p.answer(form(1200),now));
    }

    private static MasterPressure board(){
        var p=new MasterPressure();
        p.observe(0,true,false);
        see(p,1,20,true);
        assertFalse(p.bind(20,11));
        assertEquals(0,p.blocked(20,8));
        assertEquals(0,p.blocked(20,8));
        assertFalse(p.bind(20,12));
        see(p,21,34,true);
        assertEquals(0,p.blocked(34,8));
        assertTrue(p.ready(34));
        assertFalse(p.bind(34,8));
        assertTrue(p.bind(34,12));
        assertFalse(p.bind(34,12));
        return p;
    }

    @Test void onlyTheAnnouncedContactCanCatchAContinuouslyRaisedBoard(){
        var p=board();
        see(p,35,46,true);
        assertEquals(9,p.blocked(46,8));
        assertEquals(0,p.blocked(46,8));
        assertEquals(1,p.results().catches());
        assertEquals(1,p.results().binds());
        assertEquals(3,p.results().blocks());
        see(p,47,64,true);
        assertEquals(0,p.blocked(64,10));
        see(p,65,79,true);
        assertEquals(0,p.blocked(79,8));
        assertFalse(p.ready(79));
        see(p,80,139,true);
        assertTrue(p.ready(139));
        see(p,140,224,true);
        assertFalse(p.ready(224));
    }

    @Test void droppingShieldEvenBrieflyParryingOrMovingClearDefeatsTheBind(){
        for(int lapse=35;lapse<=46;lapse++){
            var p=board();
            see(p,35,lapse-1,true);p.observe(lapse,false,true);
            see(p,lapse+1,46,true);
            assertEquals(0,p.blocked(46,9));
            assertEquals(0,p.results().catches());
        }
        var cancelled=board();
        cancelled.cancel();
        see(cancelled,35,46,true);
        assertEquals(0,cancelled.blocked(46,8));
        var obscured=board();
        see(obscured,36,46,true);
        assertEquals(0,obscured.blocked(46,10));
        var dodged=board();
        see(dodged,35,54,true);
        assertEquals(0,dodged.blocked(54,0));
        assertEquals(0,dodged.results().catches());
    }

    @Test void eachSchoolCutsOffTheObservedLaneWithDistinctCommitments(){
        var shapes=new HashSet<MasterPressure.Route>();
        var answers=new HashSet<String>();
        var runner=new Vec3(8,0,0);
        for(var school:SchoolReading.values()){
            var p=new MasterPressure();
            var route=p.pursuit(school,TEACHER,runner,.153,.141,0);
            var reverse=p.pursuit(school,TEACHER,runner,-.153,.141,0);
            assertTrue(shapes.add(route),school.name());
            assertTrue(route.speed()<=2.12 && route.speed()>=1);
            assertEquals(-route.first().z,reverse.first().z,1e-9);
            assertEquals(-route.second().z,reverse.second().z,1e-9);
            assertTrue(route.turn()>0 && route.turn()<route.duration() && route.duration()<=35);
            assertTrue(route.advance(0));
            assertFalse(route.advance(-1));
            assertFalse(route.advance(route.duration()));
            assertEquals(route.first(),route.point(route.turn()-1));
            assertEquals(route.second(),route.point(route.turn()));
            assertTrue(route.first().distanceTo(TEACHER)<route.second().distanceTo(TEACHER));
            assertTrue(route.second().distanceTo(TEACHER)<14);
            var phrase=new StringBuilder();
            for(int phase=0;phase<3;phase++)for(var exit:List.of(LEFT,RIGHT,THROUGH,BACK)){
                int local=school.answer(exit,phase);
                assertTrue(local>=0 && local<4);
                assertEquals(school.ordinal(),form(SchoolForms.FIRST+school.ordinal()*4+local).school());
                phrase.append(local);
            }
            assertTrue(answers.add(phrase.toString()),school.toString());
        }
    }

    private static Vec3 orbit(int tick,double radius,double pace){
        double a=tick*pace/radius;
        return TEACHER.add(Math.cos(a)*radius,1,Math.sin(a)*radius);
    }
    private static double error(SchoolForms.Form form,SchoolForms.Beat beat,Vec3 at,Vec3 mark,
                                double radius,double pace){
        var path=SwordApproach.plan(TEACHER,mark,new Vec3(1,0,0),
            SchoolCadence.of(MastersRules.schoolId(form.school())),beat.tell(),beat.across(),
            beat.advance(),form.range(),beat.backhand());
        var pupil=at;
        for(int t=1;t<=beat.tell();t++){
            var dir=pupil.subtract(path.at(beat.tell()-t)).multiply(1,0,1);
            double inward=Math.clamp((dir.length()-radius)*.106,-.17,.17);
            var n=dir.normalize();
            pupil=pupil.add(-n.x*inward-n.z*pace,0,-n.z*inward+n.x*pace);
        }
        return mark.distanceTo(pupil);
    }

    @Test void aMovingCentreMattersOnlyAfterLearningWhichWayThePupilWheels(){
        int reads=0,baits=0;
        double planted=0,moving=0;
        for(double speed:new double[]{-.2,.166,.21})for(double radius:new double[]{2.66,3.3}){
            var book=new SecondIntention();
            for(int t=-39;t<=0;t++)book.observe(t,TEACHER,orbit(t,radius,speed),20,false,false,true);
            var at=orbit(0,radius,speed);
            for(var form:SchoolForms.all()){
                var school=SchoolReading.of(form.school());
                var beat=form.beats().getFirst();
                var aim=book.mark(TEACHER,at,0,beat.tell(),school,0,false);
                var turn=book.pivot(TEACHER,at,0,beat,new Vec3(1,0,0),school,form.range(),aim);
                if(turn==aim)continue;
                reads++;
                assertTrue(turn.distanceTo(at)<3.17001);
                assertTrue(turn.distanceTo(aim)<.981);
                assertSame(aim,book.pivot(TEACHER,at,1,beat,new Vec3(1,0,0),school,form.range(),aim));
                planted+=error(form,beat,at,aim,radius,speed);
                moving+=error(form,beat,at,turn,radius,speed);
                if(error(form,beat,at,turn,radius,-speed)>1.2)baits++;
            }
        }
        assertTrue(reads>96 && baits>.84*reads,reads+" turns, "+baits+" reversals");
        assertTrue(moving<.85*planted,"forecast sum "+moving+" vs stationary centre "+planted);
    }

    @Test void aCrossingConsumesSomeOfTheTravelAvailableForClosing(){
        Vec3 facing=new Vec3(1,0,0);
        for(var form:SchoolForms.all()){
            var step=form.beats().getFirst();
            var target=facing.scale(SwordApproach.opening(form));
            var path=SwordApproach.plan(Vec3.ZERO,target,facing,SchoolCadence.of(MastersRules.schoolId(form.school())),
                step.tell(),step.across(),step.advance(),form.range(),step.backhand());
            double budget=Math.min(form.range(),(step.tell()-2)*.39);
            assertEquals(budget,path.landing().length(),1e-6,form.combo().key());
            assertEquals(Math.clamp(2.53-.19*step.advance(),1.72,2.77),
                path.landing().distanceTo(target),1e-6,form.combo().key());
        }
    }

    @Test void archersCanBaitARunByHoldingStillThenAdvancing(){
        var p=new MasterPressure();
        var from=new Vec3(10,0,0);
        var base=p.pursuit(SchoolReading.TIDE,VISITOR,from,.12,0,0);
        for(int t=1;t<=8;t++){
            p.observe(t,false,true);
            p.retreat(t,true,.16);
        }
        assertEquals(base,p.pursuit(SchoolReading.TIDE,VISITOR,from,.12,0,0));
        p.observe(9,false,true);p.retreat(9,true,.16);
        var committed=p.pursuit(SchoolReading.TIDE,VISITOR,from,.12,0,0);
        assertTrue(committed.second().x>base.second().x+2);
        assertTrue(committed.close(2.8));
        assertFalse(committed.close(5.9));
        p.observe(10,false,true);p.retreat(10,true,-.14);
        assertEquals(base,p.pursuit(SchoolReading.TIDE,VISITOR,from,.12,0,0));
        assertTrue(committed.second().x>10);
        for(int t=11;t<=20;t++){
            p.observe(t,false,true);
            p.retreat(t,true,.16);
        }
        see(p,21,93,false);
        assertEquals(base,p.pursuit(SchoolReading.TIDE,VISITOR,from,.12,0,0));
    }

    @Test void rangePursuitNeedsAnObservedHabitActualVolleyAndReachableTarget(){
        var p=new MasterPressure();
        p.observe(0,false,false);
        assertFalse(p.fence(0,10,0,BOW));
        p.committed(true,0);
        assertTrue(p.fence(0,10,0,BOW));
        assertTrue(p.fence(0,9,.75,FALL_BACK));
        assertTrue(p.fence(0,14,-1,HEAL));
        assertFalse(p.fence(0,10,0,NONE));
        assertFalse(p.fence(0,6,0,BOW));
        assertFalse(p.fence(0,17,0,BOW));
        assertFalse(p.fence(0,11,-1.26,BOW));
        assertFalse(p.fence(0,Double.NaN,0,BOW));
        assertFalse(p.fence(1,10,0,BOW));
        see(p,1,121,false);
        assertFalse(p.fence(121,10,0,BOW));
        p.committed(true,121);
        p.committed(false,121);
        assertFalse(p.fence(121,10,0,BOW));
    }
}
