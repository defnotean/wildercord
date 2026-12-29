package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.aura.world.SectErrand.NONE;
import static org.junit.jupiter.api.Assertions.*;

class CourtPeersTest {
    private static SectFriends book(SectCast who){return new SectFriends(who,187);}
    private static CourtPeers.Scene returnTo(SectFriends a,SectFriends b,long time){
        return CourtPeers.pick(a,b,time,4,false,true,SchoolCadence.GALE,NONE,NONE,0,0);
    }

    @Test void teachingRemainsWithTheTwoWhoWereActuallyThere(){
        for(var who:SectCast.ROLL){
            var a=book(who);
            var b=book(who.friend());
            var first=returnTo(a,b,3);
            assertEquals(who.rig(),first.topic());
            assertTrue(first.record(a,b,3));
            var c=book(ROLL.stream().filter(x->x!=who && x!=who.friend()).findFirst().orElseThrow());
            assertTrue(SectFriends.exchange(a,c,5,1,"news3"));
            assertEquals(who.rig(),a.subject(who.friend()));
            assertEquals("news3",a.subject(c.owner()));
            assertEquals(who.rig(),b.subject(who));
            var again=returnTo(b,a,11);
            assertTrue(again.reversed());
            assertEquals("reply_"+who.rig(),again.topic());
            int before=a.affinity(who.friend());
            assertTrue(again.record(b,a,11));
            assertFalse(again.record(a,b,11));
            assertEquals("heard.reply_"+who.rig()+".0",a.recall());
            assertEquals("heard.reply_"+who.rig()+".1",b.recall());
            assertEquals(before+6,a.affinity(who.friend()));
            assertEquals(2,b.meetings(who));
            assertEquals(2,a.meetings(who.friend()));
            assertEquals("news3",c.subject(who));
            assertFalse(CourtPeers.known(c.owner(),again.topic()));
        }
    }

    @Test void lastTwoTurnsCannotCountAsAnEarlierConversation(){
        var turns=new CourtPeers.Hearing(0);
        for(int i=0;i<4;i++)turns.heard(true,i);
        assertEquals(0,turns.together());
        turns.heard(false,0);
        turns.heard(false,2);
        turns.heard(false,3);
        assertEquals(1,turns.together());
        assertFalse(turns.complete());
        turns.heard(false,1);
        assertTrue(turns.complete());
        var resumed=new CourtPeers.Hearing(2);
        assertEquals(2,resumed.together());
        for(int i=2;i<4;i++){
            resumed.heard(true,i);
            resumed.heard(false,i);
        }
        assertTrue(resumed.complete());
    }

    @Test void bothHalvesMustAgreeToPickUpAnUnfinishedConversation(){
        var a=book(NOVICE);
        var b=book(RUNNER);
        var third=book(SPRINTER);
        assertTrue(SectFriends.exchange(a,b,3,5,"novice"));
        var next=returnTo(a,b,11);
        int trust=a.affinity(RUNNER);
        next.pause(a,b,11,2);
        assertFalse(a.free(11));
        assertFalse(b.free(11));
        assertEquals("heard.novice.1",b.recall());
        assertEquals(1,b.meetings(NOVICE));
        assertEquals(0,returnTo(third,a,19).resume());
        assertEquals(0,returnTo(a,b,28).resume());
        var restored=returnTo(b,a,19);
        assertEquals(2,restored.resume());
        assertTrue(restored.reversed());
        assertEquals(next.topic(),restored.topic());
        assertEquals(trust,a.affinity(RUNNER));
        b.pause(new CourtPeers.Pause(NOVICE,"reply_novice",true,11,1,0));
        assertEquals(0,returnTo(a,b,19).resume());
        b.pause(new CourtPeers.Pause(NOVICE,"reply_novice",true,11,2,0));
        assertTrue(restored.record(b,a,19));
        assertEquals(2,b.meetings(NOVICE));
        assertNull(b.interrupted(NOVICE));
        assertNull(a.interrupted(RUNNER));
    }

    @Test void repairAndRumourNeedProvenance(){
        var a=book(INTERMEDIATE);
        var b=book(INNER);
        assertTrue(SectFriends.exchange(a,b,1,-4,"quarrel"));
        var repair=returnTo(a,b,2);
        assertEquals("after_repair",repair.topic());
        assertTrue(repair.record(a,b,2));
        assertNotEquals("after_repair",returnTo(a,b,3).topic());
        assertTrue(SectFriends.exchange(a,b,4,1,"news2"));
        assertEquals("after_lantern",returnTo(a,b,5).topic());
        assertTrue(SectFriends.exchange(a,b,6,1,"confide"));
        assertEquals("after_home",returnTo(a,b,7).topic());
        assertTrue(SectFriends.exchange(a,b,8,1,"quiet"));
        assertEquals("after_rest",returnTo(a,b,9).topic());
        assertTrue(SectFriends.exchange(a,b,10,1,"reply_novice"));
        assertEquals("",b.recall());
        assertFalse(CourtPeers.known(INNER,"reply_novice"));
        assertFalse(CourtPeers.known(SWEEPER,"bout_undecided"));
    }

    @Test void everyDebriefNeedsAFinishedPassAndOnlyCreditsItOnce(){
        var a=book(INTERMEDIATE);
        var b=book(INNER);
        var c=book(SENTINEL);
        int round=1;
        for(var turn:ExchangeRead.Turn.values())if(turn!=ExchangeRead.Turn.UNDECIDED){
            var pass=CourtPeers.pick(a,b,round,0,false,true,SchoolCadence.STONE,NONE,NONE,round,turn.ordinal());
            assertEquals("bout_"+turn.name().toLowerCase(Locale.ROOT),pass.topic());
            assertTrue(pass.record(a,b,round));
            assertEquals(round,b.reviewed());
            var again=CourtPeers.pick(a,b,round+1,0,false,true,SchoolCadence.STONE,NONE,NONE,round,turn.ordinal());
            assertFalse(again.topic().startsWith("bout_"));
            assertFalse(CourtPeers.pick(a,c,round+1,0,false,true,SchoolCadence.STONE,NONE,NONE,round+1,turn.ordinal())
                .topic().startsWith("bout_"));
            round++;
        }
    }

    @Test void practiceAndChoresActuallyReachTheirOwnLanguageKeys(){
        for(var school:SchoolCadence.values()){
            var a=book(COPYIST);
            var b=book(ORCHARD);
            assertTrue(SectFriends.exchange(a,b,2,1,"reply_copyist"));
            var art=CourtPeers.pick(a,b,3,4,false,true,school,NONE,NONE,0,0);
            assertEquals("art_"+school.name().toLowerCase(Locale.ROOT),art.topic());
            assertFalse(CourtPeers.pick(a,b,3,4,false,false,school,NONE,NONE,0,0).topic().startsWith("art_"));
            for(var task:SectErrand.values())if(task!=NONE){
                var work=CourtPeers.pick(a,b,3,4,false,true,school,NONE,task,0,0);
                assertTrue(work.reversed());
                assertEquals("job_"+task.id(),work.topic());
            }
        }
    }

    @Test void everyExchangeHasFourShortTurnsAndTwoDistinctRetellings() throws Exception {
        var file=Path.of("src/main/resources/assets/wildercord/lang/en_us.json");
        var lines=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var keys=new HashSet<String>();
        for(var who:ROLL)keys.add("reply_"+who.rig());
        for(var type:SchoolCadence.values())keys.add("art_"+type.name().toLowerCase(Locale.ROOT));
        for(var type:SectErrand.values())if(type!=NONE)keys.add("job_"+type.id());
        for(var type:ExchangeRead.Turn.values())if(type!=ExchangeRead.Turn.UNDECIDED)
            keys.add("bout_"+type.name().toLowerCase(Locale.ROOT));
        keys.addAll(java.util.List.of("after_repair","after_home","after_rest","after_lantern"));
        var openings=new HashSet<String>();
        for(String key:keys){
            for(int i=0;i<4;i++){
                String live=lines.get("sect.wildercord.live.pair."+key+"."+i).getAsString();
                assertTrue(live.length()<=56 && !live.isBlank(),key);
                if(i==0)assertTrue(openings.add(live),key);
            }
            String prefix="sect.wildercord.company.heard."+key+".";
            assertNotEquals(lines.get(prefix+0).getAsString(),lines.get(prefix+1).getAsString());
        }
        assertEquals(52,openings.size());
    }
}
