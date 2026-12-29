package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.SchoolVisit.Answer;
import dev.wildercord.aura.world.SchoolVisit.Matter;
import dev.wildercord.folk.LifeHistory.Event;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.SchoolVisit.*;
import static dev.wildercord.aura.world.SectCast.*;
import static org.junit.jupiter.api.Assertions.*;

class SchoolVisitTest {
    @Test void askingToJoinNeverSpendsAnotherVisitAndEveryMenuFitsTheWire(){
        assertFalse(accepts(0));
        assertFalse(accepts(-1));
        assertFalse(accepts(DECIDE+1));
        assertFalse(accepts(DECIDE-Answer.values().length));
        var actions=new HashSet<Integer>();
        for(int id:new int[]{ASK,ABOUT,OFFER,GIVE,LEAVE})assertTrue(actions.add(id));
        for(var reply:Answer.values()){
            assertTrue(actions.add(reply.route()));
            assertEquals(reply,branch(reply.topic()));
            assertTrue(CourtPeers.known(NOVICE,reply.topic()));
        }
        for(int id:actions){
            assertTrue(accepts(id));
            assertFalse(TheBandage.accepts(id));
            assertFalse(SectOutingTalk.accepts(id));
            assertFalse(CourtStory.accepts(id));
            assertFalse(SchoolPledge.accepts(id));
        }
        assertNull(branch("guest_WRISTS"));
        var offered=new HashSet<Answer>();
        for(var topic:Matter.values())for(int turn=0;turn<4;turn++){
            var menu=choices(topic,turn);
            int extras=topic==Matter.PRIVATE || topic==Matter.PLATFORM?2:3;
            assertTrue(menu.size()+extras<=6);
            assertFalse(menu.contains(Answer.BREAD));
            offered.addAll(menu);
        }
        assertEquals(Answer.values().length-1,offered.size());
    }

    @Test void aClosedOrChangedTurnCannotSpendAnOldChoice(){
        assertFalse(current(ASK,true,false,false));
        assertTrue(current(ASK,false,false,false));
        assertTrue(current(LEAVE,false,false,false));
        assertFalse(current(GIVE,true,false,false));
        assertTrue(current(GIVE,true,true,false));
        assertFalse(current(OFFER,true,true,false));
        assertFalse(current(ABOUT,true,true,false));
        assertFalse(current(DECIDE+1,true,false,false));
        for(var reply:Answer.values()){
            int route=reply.route();
            assertFalse(current(route,false,false,false));
            assertFalse(current(route,true,true,false));
            assertFalse(current(route,true,false,true));
            assertFalse(current(route,false,false,true));
            assertEquals(reply!=Answer.BREAD,current(route,true,false,false));
        }
    }

    @Test void aPrivateMatterRequiresBothPeopleToBeComfortable(){
        assertTrue(willing(Matter.TRAINING,0,false,0,0));
        for(String key:new String[]{"quiet","confide","after_home","after_rest","reply_votary"}){
            var topic=subject(key);
            assertEquals(Matter.PRIVATE,topic);
            assertFalse(willing(topic,32,false,0,0));
            assertTrue(willing(topic,33,false,0,0));
            assertTrue(willing(topic,12,true,0,0));
            assertFalse(willing(topic,100,true,12,0));
            assertFalse(willing(topic,100,true,0,13));
            assertEquals(java.util.List.of(Answer.LISTEN),choices(topic,2));
        }
        assertEquals(Matter.KNOT,subject("reply_novice"));
        assertEquals(Matter.TRAINING,subject("art_dawn"));
        assertEquals(Matter.TRAINING,subject("bout_rise"));
        assertEquals(Matter.WORK,subject("job_watercourse"));
    }

    @Test void hearingBothAccountsChangesTheAvailableInterventions(){
        var question=subject("quarrel");
        assertEquals(java.util.List.of(Answer.SHARE),choices(question,0));
        assertEquals(java.util.List.of(Answer.SHARE),choices(question,1));
        for(var side:new Answer[]{Answer.FIRST,Answer.LATE}){
            assertTrue(choices(question,2).contains(side));
            assertTrue(side.dispute());
            assertNotEquals(side.toPlayer(true),side.toPlayer(false));
            assertEquals(Event.RIVAL,side.toPlayer(side!=Answer.FIRST));
            assertEquals(Event.SHARED,side.toPlayer(side==Answer.FIRST));
            var a=new SectFriends(INNER,72);
            var b=new SectFriends(INTERMEDIATE,72);
            int prior=a.affinity(INTERMEDIATE);
            var decision=new CourtPeers.Scene(side.topic());
            assertTrue(decision.record(a,b,19));
            assertFalse(decision.record(a,b,19));
            assertEquals(prior-3,a.affinity(INTERMEDIATE));
            var later=CourtPeers.pick(a,b,27,4,false,true,SchoolCadence.DAWN,
                SectErrand.NONE,SectErrand.NONE,0,0);
            assertEquals("after_repair",later.topic());
            assertTrue(later.record(a,b,27));
            assertTrue(a.affinity(INTERMEDIATE)>prior);
        }
        assertTrue(Answer.SHARE.change()>0);
        assertEquals(Event.REPAIR,Answer.SHARE.toPlayer(false));
        assertEquals(Event.FED,Answer.BREAD.toPlayer(true));
        assertEquals(Event.MET,Answer.BREAD.toPlayer(false));
    }

    @Test void eachChoiceHasItsOwnAnswerPerformanceAndPrivateRecollection() throws Exception {
        var data=JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/wildercord/lang/en_us.json")))
            .getAsJsonObject();
        var openings=new HashSet<String>();
        String join="sect.wildercord.join.";
        for(var matter:Matter.values())assertTrue(data.has(join+"welcome."+matter.name().toLowerCase(Locale.ROOT)));
        for(var end:Answer.values()){
            String key=end.topic();
            assertTrue(data.has(join+"answer."+end.id()));
            assertTrue(data.get(join+"choice."+end.id()).getAsString().length()<=18);
            for(int i=0;i<4;i++){
                String heard=data.get("sect.wildercord.live.pair."+key+"."+i).getAsString();
                assertTrue(heard.length()<=56 && !heard.isBlank());
                if(i==0)assertTrue(openings.add(heard));
            }
            String publicKey="sect.wildercord.company.heard."+key+".";
            assertNotEquals(data.get(publicKey+0),data.get(publicKey+1));
            String privateKey=join+"remember."+end.id()+".";
            assertNotEquals(data.get(privateKey+0),data.get(privateKey+1));
        }
    }
}
