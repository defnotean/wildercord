package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.wildercord.world.sites.oathhold.LampBook;
import dev.wildercord.world.sites.oathhold.LanternStory;
import dev.wildercord.world.sites.oathhold.SealedStory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.RoadLetter.*;
import static dev.wildercord.folk.RoadHand.*;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;
import static org.junit.jupiter.api.Assertions.*;

final class RoadLetterTest {
    private static final UUID GUEST=new UUID(11,12),FRIEND=new UUID(16,8),OTHER=new UUID(17,8);
    private static final BlockPos HOME=new BlockPos(-107,63,413),PLACE=HOME.west(4);

    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private RoadLetter begin(LanternStory story,boolean other,boolean quiet){
        return RoadLetter.begin(new SealedStory(story,other),FRIEND,MILLER,"minecraft:overworld",HOME,100,quiet);
    }
    private RoadLetter see(RoadLetter draft,Moment moment){
        return draft.witness(FRIEND,MILLER,moment,PLACE,103,296);
    }
    private RoadLetter roundTrip(RoadLetter draft){
        var encoded=CODEC.encodeStart(JsonOps.INSTANCE,draft).getOrThrow();
        var result=CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow();
        assertEquals(draft,result);
        return result;
    }

    @Test void everyEndingHasOneOrMoreRealWitnessesAndNoCrossCredit(){
        var seen=EnumSet.noneOf(LanternStory.class);
        for(var event:Moment.values()){
            seen.add(event.source);
            for(boolean branch:List.of(true,false))for(var story:LanternStory.ALL){
                var initial=begin(story,branch,false);
                assertTrue(initial.matches(new SealedStory(story,branch)));
                assertFalse(initial.matches(new SealedStory(story,!branch)));
                assertFalse(initial.matches(null));
                var observed=see(initial,event);
                if(event.source!=story){assertSame(initial,observed);continue;}
                assertEquals(Step.SHARED,roundTrip(observed).step());
                assertEquals(PLACE,observed.memory().get().where());
                assertSame(observed,see(observed,event));
            }
        }
        assertEquals(EnumSet.allOf(LanternStory.class),seen);
        assertEquals(LampBook.COUNT,seen.size());
    }

    @Test void anOlderOutingNewEmployeeOrAChangedTradeCannotStandInForOurDay(){
        var start=begin(DAWN,true,false);
        var first=Moment.DAWNLIGHT;
        assertSame(start,start.witness(FRIEND,MILLER,first,PLACE,90,150));
        assertSame(start,start.witness(FRIEND,MILLER,first,PLACE,170,150));
        assertSame(start,start.witness(OTHER,MILLER,first,PLACE,130,150));
        assertSame(start,start.witness(FRIEND,FACTOR,first,PLACE,130,150));
        assertSame(start,start.finish(FRIEND,false));
        var actual=see(start,first);
        assertSame(actual,actual.finish(OTHER,false));
        assertSame(actual,actual.tell(FRIEND));
    }

    @Test void anExplicitConfidenceCannotBeMailedAndAnUnsentDraftCanStillBePrivate(){
        for(boolean initial:List.of(false,true)){
            var past=see(begin(WEDDING,true,initial),Moment.PICNIC);
            if(initial)assertSame(past,past.finish(FRIEND,false));
            var secret=roundTrip(past.finish(FRIEND,true));
            assertTrue(secret.privateWord());
            assertEquals(Step.PRIVATE,secret.step());
            assertSame(secret,secret.finish(FRIEND,false));
            assertSame(secret,secret.post(OTHER,"Courier",300,3));
            assertSame(secret,secret.receive(OTHER,700,7));
            var bag=new Bag(List.of(secret));
            assertSame(bag,bag.revise(secret,null));
        }
    }

    @Test void aRealSecondWorkerTwoMorningsAndAFreeGuestControlDelivery(){
        var draft=roundTrip(see(begin(GLASS,false,false),Moment.CRAFT).finish(FRIEND,false));
        assertSame(draft,draft.post(FRIEND,"Maker",782,16));
        assertSame(draft,draft.post(OTHER,"",782,16));
        assertSame(draft,draft.post(OTHER,"Runner",178,16));
        var posted=roundTrip(draft.post(OTHER,"Runner",782,16));
        assertEquals(Step.POSTED,posted.step());
        assertSame(posted,posted.post(GUEST,"Stranger",782,16));
        assertFalse(posted.claimable(OTHER,881,18));
        assertFalse(posted.claimable(OTHER,900,17));
        assertTrue(posted.claimable(OTHER,882,18));
        assertTrue(posted.claimable(FRIEND,882,18));
        assertFalse(posted.claimable(GUEST,900,20));
        assertTrue(posted.claimable(GUEST,900,21));
        var letter=roundTrip(posted.receive(OTHER,927,18));
        assertSame(letter,letter.receive(FRIEND,1200,19));
        assertSame(letter,letter.tell(OTHER));
        var told=roundTrip(letter.tell(FRIEND));
        assertEquals(Step.TOLD,told.step());
        assertSame(told,told.tell(FRIEND));
    }

    @Test void onlyOneActiveDraftStaleDecisionsAndAnotherPlayersBookStaySeparate(){
        var old=begin(LINE,false,false);
        var second=begin(RAIN,true,false);
        var started=Bag.EMPTY.revise(null,old);
        assertSame(old,started.active());
        assertSame(started,started.revise(null,second));
        var day=see(old,Moment.WAYPOINT);
        var changed=started.revise(old,day);
        assertSame(changed,changed.revise(old,null));
        assertSame(changed,changed.revise(day,second));
        assertSame(changed,changed.revise(day,see(begin(LINE,true,false),Moment.WAYPOINT).finish(FRIEND,false)));
        var advanced=day.finish(FRIEND,false).post(OTHER,"Runner",782,16);
        assertSame(changed,changed.revise(day,advanced));
        var fresh=changed.revise(day,null).revise(null,second);
        assertEquals(second,fresh.active());
        assertNull(Bag.EMPTY.active());
        assertNull(Bag.EMPTY.find(LINE));
        assertTrue(Bag.CODEC.encodeStart(JsonOps.INSTANCE,new Bag(List.of(old,second))).error().isPresent());
    }

    @Test void theWholePrivateArchiveIsBoundedAndUnknownOrForgedStoriesFailClosed(){
        var history=Bag.EMPTY;
        for(var story:LanternStory.ALL){
            var moment=java.util.Arrays.stream(Moment.values()).filter(v->v.source==story).findFirst().orElseThrow();
            var draft=begin(story,true,false);
            var day=see(draft,moment);
            history=history.revise(null,draft).revise(draft,day).revise(day,day.finish(FRIEND,true));
        }
        assertEquals(LampBook.COUNT,history.pages().size());
        var encoded=Bag.CODEC.encodeStart(JsonOps.INSTANCE,history).getOrThrow();
        assertEquals(history,Bag.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow());
        var page=encoded.getAsJsonArray().get(0).getAsJsonObject();
        page.addProperty("story","missing");
        assertTrue(Bag.CODEC.parse(JsonOps.INSTANCE,encoded).error().isPresent());
        page.addProperty("story","DAWN");
        page.addProperty("step","POSTED");
        assertTrue(Bag.CODEC.parse(JsonOps.INSTANCE,encoded).error().isPresent());
    }

    @Test void everyWriterEndingAndObservedTurnHasAnIndividualLine()throws Exception{
        var lang=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        String prefix="company.wildercord.reply.";
        var keys=new HashSet<String>();
        for(var story:LanternStory.ALL)for(String suffix:List.of("plan","answer.a","answer.b",
                "quiet.a","quiet.b","reaction.a","reaction.b"))keys.add(story.key+"."+suffix);
        for(var event:Moment.values())keys.add("moment."+RoadTrip.id(event));
        for(var role:RoadHand.values())keys.add("thought."+role.id);
        for(var step:Step.values())keys.add("step."+RoadTrip.id(step));
        var seen=new HashSet<String>();
        for(var key:keys){
            assertTrue(lang.has(prefix+key),key);
            var line=lang.get(prefix+key).getAsString();
            assertTrue(seen.add(line) && !line.isBlank() && line.length()<171,key);
        }
    }
}
