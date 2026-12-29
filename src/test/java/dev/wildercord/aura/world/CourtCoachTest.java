package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.FenceSound.Cut;
import dev.wildercord.aura.world.SchoolVisit.Answer;
import dev.wildercord.folk.LifeHistory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.CourtCoach.*;
import static dev.wildercord.aura.world.CourtCoach.Step.*;
import static dev.wildercord.aura.world.SectCast.*;
import static org.junit.jupiter.api.Assertions.*;

class CourtCoachTest {
    private static final UUID guest=new UUID(312,9),neighbour=new UUID(530,71);

    private void pass(CourtCoach c,long now,int style,Step result){
        assertEquals(START,c.advance(now,0,64));
        for(int i=1;i<63;i++){
            assertEquals(TURN,c.advance(now+i,i,64));
            assertEquals(style,c.motion());
            assertTrue(c.subject().isEmpty());
        }
        assertEquals(result,c.advance(now+63,63,64));
        assertEquals(0,c.motion());
    }

    @Test void aTimeJumpSkippedFrameOrNewVisitorCannotFinishTheExercise(){
        var c=new CourtCoach();
        assertFalse(c.promise(guest,RUNNER,Answer.SHARE,false,4));
        assertFalse(c.promise(LifeHistory.NONE,RUNNER,Answer.HEELS,false,4));
        assertTrue(c.promise(guest,RUNNER,Answer.HEELS,false,4));
        assertFalse(c.promise(neighbour,COPYIST,Answer.WRISTS,true,12));
        assertEquals(WAIT,c.advance(0,0,34));
        assertEquals(WAIT,c.advance(61,61,64));
        assertEquals(START,c.advance(64,0,64));
        assertEquals(WAIT,c.advance(127,63,64));
        assertEquals(START,c.advance(128,0,64));
        assertEquals(WAIT,c.advance(129,1,67));
        pass(c,192,LIGHT_HEEL,FIRST);
        assertTrue(c.waiting());
        assertEquals(START,c.advance(256,0,64));
        c.pause();
        assertEquals(0,c.motion());
        assertEquals(WAIT,c.advance(319,63,64));
        pass(c,3584,SET_HEEL,FINISH);
        assertFalse(c.waiting());
        assertEquals("form/heels/0",c.subject());
        assertEquals(WAIT,c.advance(3648,0,64));
        assertFalse(c.promise(guest,RUNNER,Answer.HEELS,false,6));
        assertTrue(c.promise(neighbour,ANGLER,Answer.WRISTS,true,8));
    }

    @Test void theSameConversationHasToSurviveOnBothSides(){
        var a=new SectFriends(NOVICE,17);
        var b=new SectFriends(RUNNER,17);
        var coaching=new CourtPeers.Scene("guest_wrists",false,0,0,guest);
        coaching.pause(a,b,4,2);
        var answer=b.interrupted(NOVICE);
        assertTrue(a.interrupted(RUNNER).matches(NOVICE,answer,12));
        assertFalse(a.interrupted(RUNNER).matches(NOVICE,
            new CourtPeers.Pause(NOVICE,"guest_wrists",true,4,2,0,neighbour),12));
        var resumed=CourtPeers.pick(b,a,12,3,false,true,SchoolCadence.DAWN,SectErrand.NONE,SectErrand.NONE,0,0);
        assertEquals(guest,resumed.advisor());
        assertTrue(resumed.reversed());
        assertEquals(2,resumed.resume());
        assertTrue(resumed.record(b,a,12));
        var first=new CourtCoach();
        var second=new CourtCoach();
        assertTrue(first.promise(guest,RUNNER,Answer.WRISTS,false,12));
        assertTrue(second.promise(guest,NOVICE,Answer.WRISTS,true,12));
        pass(first,0,OPEN_HAND,FIRST);
        pass(first,90,SET_HAND,FINISH);
        pass(second,68,OPEN_HAND,FIRST);
        assertEquals("",first.compare(NOVICE,second,RUNNER));
        pass(second,282,SET_HAND,FINISH);
        assertEquals("after_wrists",first.compare(NOVICE,second,RUNNER));
        assertEquals("after_wrists",second.compare(RUNNER,first,NOVICE));
        assertEquals("",first.compare(NOVICE,second,ANGLER));
        assertEquals("form/wrists/1",second.subject());
        assertTrue(second.promise(neighbour,NOVICE,Answer.WRISTS,true,26));
        pass(second,378,OPEN_HAND,FIRST);
        pass(second,457,SET_HAND,FINISH);
        assertEquals("",first.compare(NOVICE,second,RUNNER));
    }

    @Test void autosaveRetainsASignedDecisionWithoutSpendingTheLiveConversation(){
        var a=new SectFriends(NOVICE,17);
        var b=new SectFriends(RUNNER,17);
        var unsigned=new CourtPeers.Scene("guest_heels");
        assertNull(unsigned.bookmark(a,RUNNER,true,3,0));
        var suggestion=new CourtPeers.Scene("guest_heels",true,0,0,guest);
        var left=suggestion.bookmark(a,RUNNER,true,3,0);
        var right=suggestion.bookmark(b,NOVICE,false,3,0);
        assertTrue(left.matches(NOVICE,right,11));
        assertTrue(left.listening());
        assertTrue(a.free(3) && b.free(3));
        assertFalse(left.matches(NOVICE,right,16));
        assertFalse(left.matches(NOVICE,right,3));
        assertFalse(left.matches(COPYIST,right,11));
        assertNull(suggestion.bookmark(a,NOVICE,true,3,0));
        assertNull(suggestion.bookmark(a,RUNNER,true,3,4));
        assertTrue(suggestion.record(a,b,3));
        assertEquals("heard.guest_heels.1",a.recall());
        a=new SectFriends(NOVICE,17);
        b=new SectFriends(RUNNER,17);
        a.pause(left);
        b.pause(right);
        var resumed=CourtPeers.pick(b,a,11,9,false,true,SchoolCadence.DAWN,SectErrand.NONE,SectErrand.NONE,0,0);
        assertEquals(guest,resumed.advisor());
        assertFalse(resumed.reversed());
        assertEquals(0,resumed.resume());
        resumed.pause(b,a,11,0);
        assertEquals(3,a.interrupted(RUNNER).slot(),"waiting cannot renew a bookmark");
        resumed.pause(b,a,11,2);
        assertEquals(11,a.interrupted(RUNNER).slot());
        assertEquals(2,b.interrupted(NOVICE).turns());
    }

    @Test void theFourVariantsKeepEverySchoolBeatAndHaveTheirOwnPreparation(){
        var opening=new Cut[]{Cut.PIVOT,Cut.PLANT,Cut.LOOSE,Cut.GRIP};
        int tested=0;
        for(var who:SectCast.ROLL)if(who.rank.sword())for(int school=0;school<16;school++){
            var form=DiscipleForm.of(who);
            long clock=PracticeClock.next(0,500,form,school,7,32,28,73);
            long start=PracticeClock.start(clock);
            var still=PracticeClock.sample(clock,start,0,form,school);
            int n=still.duration();
            float foot=-.51F*form.hit(0)*n;
            float grip=-form.hit(0)*n;
            assertTrue(still.coached(LIGHT_HEEL).weight(foot)<still.coached(SET_HEEL).weight(foot));
            assertTrue(still.coached(OPEN_HAND).weight(grip)<still.coached(SET_HAND).weight(grip));
            assertTrue(still.coached(SET_HAND).wake()>still.coached(OPEN_HAND).wake());
            for(int code=1;code<=4;code++){
                var lesson=still.coached(code);
                float previous=-1;
                for(int t=0;t<=256;t++){
                    float pos=lesson.seconds(-t*n/256F);
                    assertTrue(pos>previous);
                    previous=pos;
                }
                for(int i=0;i<form.beats();i++)assertEquals(4.8F*form.hit(i),lesson.seconds(-form.hit(i)*n),.00001F);
                int motions=0,preparations=0;
                for(int i=0;i<n;i++){
                    var step=PracticeClock.sample(clock,start+i,0,form,school).coached(code);
                    assertTrue(step.weight()>=.58F && step.weight()<=1);
                    var sound=PracticeSound.cue(school,step);
                    if(sound==null)continue;
                    if(sound.cut()==opening[code-1]){
                        preparations++;
                        assertEquals(code<=2,sound.foot());
                    }else{
                        motions++;
                        assertEquals(0,step.offset()+PracticeSound.advance(sound.cut(),sound.rate()),.501F);
                    }
                }
                assertEquals(1,preparations);
                assertEquals(form.beats(),motions);
                tested++;
            }
        }
        assertEquals(1024,tested);
    }

    @Test void neitherPupilSpeaksForTheOther() throws Exception {
        var file=Path.of("src/main/resources/assets/wildercord/lang/en_us.json");
        var lines=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var seen=new HashSet<String>();
        for(String lesson:new String[]{"wrists","heels"}){
            String topic="after_"+lesson;
            assertTrue(CourtPeers.known(NOVICE,topic));
            for(int index=0;index<4;index++){
                String cue=lines.get("sect.wildercord.live.pair."+topic+"."+index).getAsString();
                assertTrue(seen.add(cue) && cue.length()<=56);
            }
            for(int side=0;side<=1;side++){
                assertNotNull(recall("form/"+lesson+"/"+side));
                assertTrue(seen.add(lines.get("sect.wildercord.company.heard."+topic+"."+side).getAsString()));
                for(String part:new String[]{"attempt","retry","done","result"}){
                    String line=lines.get("sect.wildercord.coach."+lesson+"."+side+"."+part).getAsString();
                    assertTrue(seen.add(line) && !line.isBlank());
                    if(!part.equals("result"))assertTrue(line.length()<=56);
                }
            }
            assertNull(recall("form/"+lesson+"/2"));
        }
    }
}
