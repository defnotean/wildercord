package dev.wildercord.aura.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static dev.wildercord.aura.world.MasterRematch.*;
import static dev.wildercord.aura.world.MasterRematch.Trial.*;
import static dev.wildercord.aura.world.SecondIntention.Habit;
import static dev.wildercord.aura.world.SecondIntention.Habit.*;
import static org.junit.jupiter.api.Assertions.*;

final class MasterRematchTest {
    private static final UUID EAST=new UUID(54312,481),WEST=new UUID(54312,482);
    private static final int EMBER=MastersRules.EMBER;
    private static final Note BRACED=new Note(EMBER,BRACE,10,1);
    private static MasterRematch returned(){
        return new MasterRematch(EAST,EMBER,CHALLENGE,Optional.of(BRACED));
    }

    @Test void anObservationRequiresThreeSeparateSightedWarningsFromTheRightVisitor(){
        var first=new MasterRematch(EAST,EMBER,CHALLENGE,Optional.empty());
        for(int i=0;i<5;i++)assertTrue(first.observe(WEST,i*33,BRACE).isEmpty());
        for(int i=0;i<9;i++)assertTrue(first.observe(EAST,i,BRACE).isEmpty());
        assertTrue(first.observe(EAST,17,ORBIT).isEmpty());
        assertTrue(first.observe(EAST,42,BRACE).isEmpty());
        assertTrue(first.observe(EAST,62,NONE).isEmpty());
        var note=first.observe(EAST,97,BRACE).orElseThrow();
        assertEquals(new Note(EMBER,BRACE,97,1),note);
        assertFalse(first.wants(BRACE,0,98),"A current impression is not a prior visit");
        assertTrue(first.observe(EAST,350,BRACE).isEmpty());
        assertTrue(first.observe(EAST,370,BRACE).isEmpty());
        assertTrue(first.observe(EAST,390,BRACE).isEmpty(),"No per-tick rewrites");
    }

    @Test void lateReversalsReplaceAProvenReadAndOldGuessesCannotFollowToAnotherSchool(){
        var visitor=returned();
        assertTrue(visitor.wants(BRACE,0,50));
        assertFalse(visitor.wants(ORBIT,0,50));
        assertFalse(visitor.wants(NONE,0,50));
        assertFalse(new MasterRematch(EAST,MastersRules.GALE,CHALLENGE,Optional.of(BRACED)).wants(BRACE,0,50));
        for(int t:new int[]{15,40,265,310})assertTrue(visitor.observe(EAST,t,ORBIT).isEmpty());
        assertEquals(new Note(EMBER,ORBIT,337,1),visitor.observe(EAST,337,ORBIT).orElseThrow());
        assertFalse(visitor.wants(BRACE,1,341));
        assertFalse(visitor.wants(ORBIT,1,341));
        assertFalse(returned().wants(BRACE,0,10+72_000));
        assertTrue(returned().wants(BRACE,0,10+71_999));
        assertFalse(returned().wants(BRACE,0,9));
    }

    @Test void repeatedVisitsReinforceALessonOncePerEncounterOnly(){
        var note=BRACED;
        for(int n=1;n<8;n++){
            var match=new MasterRematch(EAST,EMBER,CHALLENGE,Optional.of(note));
            var at=1000L*n;
            for(int i=0;i<2;i++)assertTrue(match.observe(EAST,at+40L*i,BRACE).isEmpty());
            note=match.observe(EAST,at+80,BRACE).orElseThrow();
            assertEquals(Math.min(3,n+1),note.meetings());
            assertTrue(match.observe(EAST,at+280,BRACE).isEmpty());
            assertFalse(note.recent(note.seen()+120_000));
        }
    }

    @Test void boundedSaveRoundTripsWithoutUuidsPositionsOrCrossingSchoolKeys(){
        var ledger=Ledger.EMPTY;
        for(int school=0;school<MastersRules.SCHOOLS;school++)
            ledger=ledger.write(new Note(school,school%2==0?REPLY:HEAL,1200+school,2));
        assertEquals(16,ledger.notes().size());
        var encoded=Ledger.CODEC.encodeStart(JsonOps.INSTANCE,ledger).getOrThrow();
        assertFalse(encoded.toString().contains(EAST.toString()));
        assertTrue(encoded.toString().length()<1536);
        var loaded=Ledger.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow();
        assertEquals(ledger,loaded);
        assertEquals(REPLY,loaded.find(0,2000).orElseThrow().habit());
        assertEquals(HEAL,loaded.find(1,2000).orElseThrow().habit());
        assertTrue(loaded.find(1,120_000).isEmpty());
        assertEquals(1,loaded.write(new Note(4,CLOSE,150_000,1)).notes().size());
        assertTrue(Ledger.CODEC.parse(JsonOps.INSTANCE,new JsonArray()).getOrThrow().notes().isEmpty());
        var old=JsonParser.parseString("""
            [{"school":0,"habit":"bow","seen":30},{"school":0,"habit":"orbit","seen":11},
             {"school":75,"habit":"bow","seen":20},{"school":1,"habit":"unknown","seen":61}]
            """);
        assertEquals(List.of(new Note(EMBER,BOW,30,1)),Ledger.CODEC.parse(JsonOps.INSTANCE,old).getOrThrow().notes());
    }

    @Test void damagedOrOversizedDataCannotRecreateSomebodyElsesRead(){
        var values=JsonParser.parseString("""
            [{"school":0,"habit":"orbit","seen":12,"meetings":42},
             {"school":1,"habit":"bow","seen":-1}]
            """);
        assertEquals(Ledger.EMPTY,Ledger.CODEC.parse(JsonOps.INSTANCE,values).getOrThrow());
        var oversized=new JsonArray();
        for(int i=0;i<=MastersRules.SCHOOLS;i++)oversized.add(JsonParser.parseString(
            "{\"school\":0,\"habit\":\"orbit\",\"seen\":"+i+"}"));
        assertEquals(Ledger.EMPTY,Ledger.CODEC.parse(JsonOps.INSTANCE,oversized).getOrThrow());
        assertEquals(Ledger.EMPTY,Ledger.CODEC.parse(JsonOps.INSTANCE,JsonParser.parseString("{}")).getOrThrow());
    }

    @Test void eachSchoolHasAnIndividualResponseToContactDefenceAndEscape(){
        var patterns=new HashSet<String>();
        int starts=0;
        for(var school:SchoolReading.values()){
            var response=new StringBuilder();
            for(int index=0;index<4;index++){
                var choices=new HashSet<Integer>();
                for(var outcome:Result.values()){
                    int reply=school.replyTo(index,outcome);
                    assertNotEquals(index,reply);
                    assertTrue(choices.add(reply),school+" "+choices);
                    response.append(reply);
                }
            }
            assertTrue(patterns.add(response.toString()),school.toString());
            for(var h:Habit.values())if(h!=NONE){
                var opening=new HashSet<Integer>();
                for(var mode:Trial.values()){
                    var phases=new HashSet<Integer>();
                    for(int phase=0;phase<=2;phase++){
                        var note=new Note(school.ordinal(),h,0,1);
                        var test=new MasterRematch(EAST,school.ordinal(),mode,Optional.of(note));
                        var first=test.choose(h,phase,60,0,0,3,100);
                        assertNotNull(first);
                        assertEquals(school.ordinal(),first.form().school());
                        assertNotEquals(0,(first.form().id()-SchoolForms.FIRST)%4);
                        assertTrue(phases.add(first.form().id()));
                        if(phase==0)assertTrue(opening.add(first.form().id()));
                        assertFalse(first.response());
                        starts++;
                    }
                }
            }
        }
        assertEquals(16*9*3*3,starts);
    }

    @Test void anExperiencedVisitorCanStillDistinguishEachTrial(){
        for(var school:SchoolReading.values())for(var h:Habit.values())if(h!=NONE){
            for(int phase=0;phase<=2;phase++)for(int n=1;n<=3;n++){
                var trials=new HashSet<Integer>();
                for(var trial:Trial.values())assertTrue(trials.add(school.rematch(h,phase,trial,n)));
                assertEquals(java.util.Set.of(1,2,3),trials);
                var repeats=new HashSet<Integer>();
                for(int visit=1;visit<=3;visit++)repeats.add(school.rematch(h,phase,Trial.values()[n-1],visit));
                assertEquals(trials,repeats);
            }
        }
    }

    @Test void theContinuationDependsOnTheActualCompletedFormAndCanExpire(){
        var responses=new HashSet<Integer>();
        for(int kind=0;kind<3;kind++){
            var visit=returned();
            var first=visit.choose(BRACE,0,45,0,0,3,100);
            assertNull(visit.choose(BRACE,0,45,0,0,3,1));
            assertNull(visit.choose(BRACE,0,45,0,0,10,100));
            assertNull(visit.choose(BRACE,0,45,first.form().id(),0,3,100));
            assertNull(visit.choose(BRACE,0,45,0,first.form().id(),3,100));
            assertNull(visit.choose(BRACE,0,45,0,0,Double.NaN,100));
            visit.committed(first,MasterPressure.Result.NONE);
            assertFalse(visit.wants(BRACE,0,50));
            var counts=new MasterPressure.Result(kind==1?1:0,0,0,0,0,2,kind==2?0:1,kind==0?1:0,0);
            visit.finished(80,counts);
            var next=visit.choose(NONE,0,110,first.form().id(),0,3,100);
            assertTrue(next.response());
            assertTrue(responses.add(next.form().id()));
            assertNull(visit.choose(NONE,0,110,first.form().id(),0,3,0));
            assertNull(visit.choose(NONE,0,171,first.form().id(),0,3,100));
            visit.committed(next,counts);
            assertEquals(1,visit.tests());
            assertEquals(1,visit.continuations());
            assertFalse(visit.wants(BRACE,0,180));
            assertTrue(visit.wants(BRACE,1,180));
        }
    }

    @Test void threeNamedSignaturesAreStillRealBladeTechniquesAndCanBeBaited(){
        int[] ids={371,394,417};
        int[][] answers={{1253,1255,1254},{1257,1258,1259},{1263,1262,1261}};
        for(int school=0;school<MastersRules.SCHOOLS;school++){
            for(var outcome:Result.values()){
                var visit=new MasterRematch(EAST,school,CHALLENGE,Optional.empty());
                var noHistory=List.<Integer>of();
                visit.observe(EAST,0,BRACE);
                visit.observe(WEST,22,BRACE);
                assertNull(visit.signature(BRACE,0,42,2,100,noHistory));
                visit.observe(EAST,46,BRACE);
                var attack=visit.signature(BRACE,0,75,2,100,noHistory);
                if(!MethodsBMasters.owns(school)){
                    assertNull(attack);
                    continue;
                }
                int index=school-MethodsBMasters.ECHO;
                assertNotNull(attack);
                assertEquals(ids[index],attack.id());
                assertEquals(school,attack.school());
                assertNotNull(MethodsBMasters.signature(attack.key()));
                assertNull(visit.signature(BRACE,0,75,2,100,List.of(attack.id())));
                assertNull(visit.signature(BRACE,0,75,2,attack.cost()+MastersRules.GUARD_COST-.01,noHistory));
                assertNull(visit.signature(BRACE,0,75,attack.openingReach()+.01,100,noHistory));
                assertNull(visit.signature(BRACE,0,75,Double.NaN,100,noHistory));
                assertNull(visit.signature(BRACE,0,235,2,100,noHistory));
                assertNull(visit.signature(NONE,0,75,2,100,noHistory));
                assertNull(visit.signature(CLOSE,0,75,2,100,noHistory));
                visit.playedSignature(0,MasterPressure.Result.NONE,true);
                assertFalse(visit.wants(BRACE,0,76));
                visit.finished(101,new MasterPressure.Result(0,0,0,0,0,2,
                    outcome==Result.EVADED?0:1,outcome==Result.LANDED?1:0,0));
                var continuation=visit.choose(NONE,0,117,0,0,2,100);
                assertNotNull(continuation);
                assertTrue(continuation.response());
                assertEquals(answers[index][outcome.ordinal()],continuation.form().id());
                visit.committed(continuation,MasterPressure.Result.NONE);
                assertNull(visit.signature(BRACE,0,140,2,100,noHistory));
                assertNotNull(visit.signature(BRACE,1,140,2,100,noHistory));
                visit.playedSignature(1,MasterPressure.Result.NONE,false);
                visit.finished(170,new MasterPressure.Result(0,0,0,0,0,2,1,1,0));
                assertNull(visit.signature(BRACE,1,171,2,100,noHistory));
                assertFalse(visit.wants(BRACE,1,171),"a random draw should not force a sequence");
            }
        }
    }

    @Test void eachSignatureHasItsOwnInvitation(){
        var echo=SchoolReading.ECHO;
        var dawn=SchoolReading.DAWN;
        var venom=SchoolReading.VENOM;
        assertTrue(echo.invitesSignature(REPLY));
        assertTrue(echo.invitesSignature(CLOSE));
        assertFalse(echo.invitesSignature(LAND));
        assertFalse(echo.invitesSignature(SPRING));
        assertTrue(dawn.invitesSignature(LAND));
        assertFalse(dawn.invitesSignature(CLOSE));
        assertFalse(dawn.invitesSignature(SPRING));
        assertTrue(venom.invitesSignature(SPRING));
        assertFalse(venom.invitesSignature(REPLY));
        assertFalse(venom.invitesSignature(LAND));
        for(var school:SchoolReading.values())for(var h:List.of(NONE,HEAL,BOW,FALL_BACK))
            assertFalse(school.invitesSignature(h));
    }

    @Test void changingPartnersOrInterruptingAFightCannotHandOverAPendingReply(){
        var east=returned();
        var west=new MasterRematch(WEST,EMBER,CHALLENGE,Optional.empty());
        var first=east.choose(BRACE,1,45,0,0,3,100);
        east.committed(first,MasterPressure.Result.NONE);
        east.cancel();
        east.finished(72,new MasterPressure.Result(0,0,0,0,0,2,1,1,0));
        assertFalse(east.wants(BRACE,1,76));
        assertFalse(west.wants(BRACE,1,76));
        assertEquals(0,west.tests());
    }
}
