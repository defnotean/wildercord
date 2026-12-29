package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static dev.wildercord.world.sites.oathhold.WindowOrder.*;
import static dev.wildercord.world.sites.oathhold.WindowScene.*;
import static org.junit.jupiter.api.Assertions.*;

class WindowOrderTest {
    private static final UUID MAKER=new UUID(83,31),GUEST=new UUID(204,6),HELPER=new UUID(17,13);
    private static final BlockPos NEAR=new BlockPos(174,76,-401);
    private static WindowOrder order(Lane.Use trade,BlockPos desk,boolean change,boolean push,UUID who){
        return new WindowOrder(MAKER,GUEST,"A","B",desk,trade.ordinal(),change,who,push,17,0,WAITING);
    }
    private WindowOrder again(WindowOrder source){
        var data=WindowOrder.CODEC.encodeStart(JsonOps.INSTANCE,source).getOrThrow();
        var copy=WindowOrder.CODEC.parse(JsonOps.INSTANCE,data).getOrThrow();
        assertEquals(source,copy);
        return copy;
    }
    @BeforeAll static void load(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void everyTurnHasTheRightOwnerAndOriginalMarketCuesStayIntact(){
        long tick=8_968_018_307L;
        var openings=new HashSet<String>();
        var samples=new HashSet<String>();
        for(var trade:Lane.Use.values()){
            var story=WindowStory.at(trade);
            assertTrue(openings.add(story.trouble().one()));
            assertNotEquals(story.customer(),story.maker());
            assertNotEquals(story.first().suggest(),story.second().suggest());
            for(var plan:new WindowStory.Plan[]{story.first(),story.second()}){
                assertTrue(samples.add(plan.title()));
                assertNotEquals(Items.AIR,plan.scrap());
                assertTrue(plan.suggest().length()<=51);
            }
            for(var scene:WindowScene.values()){
                long a=scene.beginAt(tick,trade,true),b=scene.beginAt(tick,trade,false);
                assertEquals(tick,begin(a));assertEquals(tick,begin(b));
                assertEquals(scene,WindowScene.of(a));assertEquals(scene,WindowScene.of(b));
                assertEquals(trade,craft(a));assertEquals(trade,craft(b));
                assertTrue(seller(a));assertFalse(seller(b));
                for(int t=0;t<scene.spoken();t+=7){
                    boolean first=(t/CHANGE)%2==0;
                    var words=WindowTalk.words(first?b:a,t);
                    assertFalse(words.isBlank());
                    assertTrue(words.length()<=51,words);
                    assertEquals("",WindowTalk.words(first?a:b,t));
                    if(scene!=PASSING)assertEquals(scene.line(trade,t/CHANGE),words);
                }
                for(int t:new int[]{-1,scene.spoken(),CONTACT,scene.end()}){
                    assertEquals("",WindowTalk.words(a,t));assertEquals("",WindowTalk.words(b,t));
                }
            }
            long rear=cue(tick,Act.CHAT,trade,3,false)|REAR;
            assertEquals(PASSING,WindowScene.of(rear));assertEquals(tick,begin(rear));
            assertEquals(MarketWords.at(trade.ordinal(),true,0),WindowTalk.words(rear,0));
        }
        assertEquals(16,openings.size());assertEquals(32,samples.size());
    }

    @Test void bothPlansAtEveryWindowAdvanceFromTheActualDayOfTheHandover(){
        for(var trade:Lane.Use.values())for(boolean change:new boolean[]{true,false}){
            var job=again(order(trade,NEAR,change,false,HELPER));
            assertTrue(job.belongs(MAKER,GUEST,trade));assertFalse(job.belongs(GUEST,MAKER,trade));
            assertEquals(PASSING,job.next(17));assertSame(job,job.advance(GIVEN,17));
            assertSame(job,job.advance(RETURNED,99));
            assertEquals(change?REMADE:BRING,job.next(18));
            var given=again(job.advance(GIVEN,27));
            assertEquals(34,given.week());assertEquals(PASSING,given.next(33));
            assertSame(given,given.advance(RETURNED,33));
            assertEquals(change?RESULT:WEEK,given.next(34));
            assertFalse(given.redeemable(GUEST,HELPER));
            var returned=again(given.advance(RETURNED,38));
            assertTrue(returned.redeemable(GUEST,HELPER));
            assertFalse(returned.redeemable(MAKER,HELPER));assertFalse(returned.redeemable(GUEST,UUID.randomUUID()));
            var finalVisit=again(returned.advance(COLLECTED,45));
            assertEquals(PASSING,finalVisit.next(1023));assertFalse(finalVisit.redeemable(GUEST,HELPER));
            assertSame(finalVisit,finalVisit.advance(COLLECTED,46));
        }
        assertEquals(0,day(22499));assertEquals(1,day(22500));assertEquals(1,day(24000));
    }
    @Test void pressureDelaysWorkAndUninvolvedBystandersNeverEarnTheSample(){
        var pushed=order(Lane.Use.NETS,NEAR,true,true,HELPER);
        assertEquals(PASSING,pushed.next(18));assertEquals(REMADE,pushed.next(19));
        assertFalse(pushed.advance(GIVEN,19).advance(RETURNED,26).redeemable(GUEST,HELPER));
        var quiet=order(Lane.Use.SILKS,NEAR,true,false,LifeHistory.NONE);
        var done=quiet.advance(GIVEN,18).advance(RETURNED,25);
        assertFalse(done.redeemable(GUEST,LifeHistory.NONE));assertFalse(done.redeemable(GUEST,HELPER));
    }
    @Test void permissionUsesTheRelationshipNotAnOutfitOrOccupation(){
        var neutral=LifeHistory.EMPTY;
        assertFalse(WindowCall.privateMatter(neutral.toward(MAKER,HELPER,149)));
        var harm=new LifeHistory.Memory(HELPER,GUEST,LifeHistory.Event.REVEALED,"private",NEAR,150,0);
        var closed=neutral.learn(MAKER,harm);
        assertTrue(WindowCall.privateMatter(closed.toward(MAKER,HELPER,151)));
        assertFalse(WindowCall.privateMatter(closed.toward(MAKER,GUEST,151)));
    }
}
