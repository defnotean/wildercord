package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static dev.wildercord.aura.world.SecondIntention.Habit.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class SecondIntentionTest {
    static final Vec3 STILL=new Vec3(0,0,0);
    static final Vec3 HERE=new Vec3(3,1,0);
    static Vec3 at(int t){return new Vec3(3*cos(t*.067),1,3*sin(t*.067));}
    static void step(SecondIntention b,int i,Vec3 p){b.observe(i,STILL,p,20,false,false,true);}
    @Test void earnALeadOnTheCircleAndLeaveTheDoorOpenOnReversal() {
        var b=new SecondIntention();
        for(int i=0;i<=14;i++)step(b,i,at(i));
        assertSame(NONE,b.habit(14));
        assertSame(HERE,b.mark(STILL,HERE,14,12,SchoolReading.STONE,1,false));
        for(int i=15;i<40;i++)step(b,i,at(i));
        assertSame(ORBIT,b.habit(39));
        for(SchoolReading school:SchoolReading.values()){
            var aim=b.mark(STILL,at(39),39,12,school,1,false);
            assertTrue(aim.distanceTo(at(51))<.56,school+" "+aim);
            assertTrue(aim.distanceTo(at(27))>3);
            assertEquals(1,aim.y);
            assertTrue(b.mark(STILL,at(39),39,55,school,2,false).distanceTo(at(39))<=3.1701);
        }
        var committed=b.mark(STILL,at(39),39,12,SchoolReading.GALE,1,false);
        for(int i=40;i<52;i++)step(b,i,at(78-i));
        assertSame(NONE,b.habit(51));
        assertTrue(committed.distanceTo(at(27))>3);
        for(int i=52;i<80;i++)step(b,i,at(78-i));
        assertSame(ORBIT,b.habit(79));
        assertSame(NONE,b.habit(86));
        step(b,220,HERE);
        assertSame(NONE,b.habit(220));
    }
    @Test void aSingleStepOrAPlayerWhoTurnsTheOtherWayDoesNotEarnARead(){
        var b=new SecondIntention();
        for(int i=0;i<45;i++)step(b,i,new Vec3(4,0,i>=6 && i<26?.62:0));
        assertSame(NONE,b.habit(44));
        for(int i=45;i<=65;i++)step(b,i,new Vec3(4,0,0));
        step(b,66,new Vec3(4,0,-.61));
        assertSame(SPRING,b.habit(66));
        for(int i=67;i<=122;i++)step(b,i,new Vec3(4,0,-.61));
        assertSame(NONE,b.habit(122));
        b.punished(123);b.punished(125);
        step(b,125,HERE);
        assertSame(NONE,b.habit(125));
        b.punished(137);
        for(int i=126;i<=137;i++)step(b,i,HERE);
        assertSame(REPLY,b.habit(137));
    }
    @Test void briefEventsRequireRepetitionAndSustainedPositionsNeedTime(){
        for(var h:new SecondIntention.Habit[]{CLOSE,BRACE,BOW,FALL_BACK,LAND,HEAL}){
            var b=new SecondIntention();
            for(int i=0;i<=44;i++){
                var p=h==CLOSE?new Vec3(.6,0,.4):h==BOW?new Vec3(9,1,0):h==FALL_BACK?HERE.add(i*.12,0,0):HERE;
                float hp=h==HEAL?11+i/14*2:20;
                b.observe(i,STILL,p,hp,h==BRACE,h==BOW,h!=LAND||i%14<7);
                if(i==10)assertSame(NONE,b.habit(i));
            }
            assertSame(h,b.habit(44));
            for(int i=45;i<185;i++)step(b,i,HERE);
            assertSame(NONE,b.habit(184));
        }
    }
    @Test void separateSchoolsUseTheirOwnStancesMethodsResponsesAndRestraint(){
        HashSet<String> replies=new HashSet<>();
        HashSet<String> sounds=new HashSet<>();
        assertEquals(MastersRules.SCHOOLS,SchoolReading.values().length);
        for(var s:SchoolReading.values()){
            assertSame(s,SchoolReading.of(s.ordinal()));
            assertEquals(s.name(),SchoolCadence.of(MastersRules.schoolId(s.ordinal())).name());
            assertEquals(s.ordinal(),SchoolForms.byId(s.offer()).school());
            assertTrue(sounds.add(s.cue()));
            StringBuilder sequence=new StringBuilder();
            for(int phase=0;phase<3;phase++)for(var h:SecondIntention.Habit.values()){
                int stop=s.delay(phase,false,84,84,4);
                assertTrue(stop>=5 && stop<=18);
                int plain=s.selection(h,phase,false,0);
                assertTrue(plain>=0 && plain<4);
                sequence.append(plain).append(s.selection(h,phase,true,plain));
                assertFalse(s.withdraw(0,10,3,phase,true));
                assertFalse(s.withdraw(2,2,3,phase,true));
                assertFalse(s.withdraw(1,10,3,phase,false));
                assertFalse(s.invites(NONE,phase,1));
            }
            assertTrue(replies.add(sequence.toString()));
        }
    }
    @Test void delayIsLimitedAndNoTestReplacesTheFirstRealAttack(){
        var b=new SecondIntention();
        for(int i=0;i<36;i++)step(b,i,at(i));
        assertFalse(b.draw(SchoolReading.STONE,35,0,0,3));
        assertFalse(b.draw(SchoolReading.STONE,35,2,0,.29));
        assertTrue(b.draw(SchoolReading.STONE,35,2,0,3));
        b.showed(35);
        assertTrue(b.testShown());
        b.answered();
        assertFalse(b.testShown());
        assertFalse(b.draw(SchoolReading.STONE,35,3,2,3));
        for(int i=36;i<161;i++)step(b,i,at(i));
        assertTrue(b.draw(SchoolReading.STONE,160,3,2,3));
    }
}
