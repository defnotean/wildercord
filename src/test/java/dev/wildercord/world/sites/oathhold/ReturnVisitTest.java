package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import static org.junit.jupiter.api.Assertions.*;

class ReturnVisitTest {
    private static final UUID OWNER=new UUID(0,711),GUEST=new UUID(0,772),OTHER=new UUID(0,773),HOST=new UUID(0,774);
    private static final BlockPos HERE=new BlockPos(-41,89,88);

    private static MarketStop stop(Stop kind,UUID host,BlockPos at){
        var where=new MarketPath.Spot(at,kind==BENCH?Direction.NORTH:null);
        return new MarketStop(kind,host,"Tyne",where,MarketPath.across(BlockPos.ZERO,at.east(5),at,q->true),350);
    }
    private static LifeHistory mind(MarketStop stop,int branch){
        var where=stop.place().seat();
        var book=LifeHistory.EMPTY;
        if(stop.kind()!=BENCH)book=book.learn(OWNER,new LifeHistory.Memory(stop.target(),LifeHistory.NONE,MET,
            MarketTalk.subject(stop),where,510,0));
        return book.learn(OWNER,new LifeHistory.Memory(GUEST,LifeHistory.NONE,SHARED,
            MarketTalk.memory(stop,branch),where,592,0));
    }
    @Test void thePersonWhoWasThereGetsTheNextTurnAndBothEndingsAreRemembered(){
        var keys=new HashSet<String>();
        for(var kind:Stop.values()){
            var booth=stop(kind,HOST,HERE);
            var first=mind(booth,1);
            var second=mind(booth,2);
            var a=ReturnVisit.recall(first,1473,GUEST,booth);
            var b=ReturnVisit.recall(second,1473,GUEST,booth);
            assertNotNull(a);
            assertNotNull(b);
            assertTrue(a.first());
            assertFalse(b.first());
            assertNotEquals(a.question(),b.question());
            assertNotEquals(a.words().line(),b.words().line());
            assertNotEquals(MarketTalk.words(booth).line(),a.words().line());
            assertNotEquals(a.words().one(),a.words().two());
            assertTrue(a.bonus(kind,HOST)>0);
            assertEquals(a,ReturnVisit.recall(first,1473,null,null));
            assertNull(ReturnVisit.recall(first,592,GUEST,booth));
            assertNull(ReturnVisit.recall(first,1473,OTHER,booth));
            assertNull(ReturnVisit.recall(first,1473+7L*CityHours.DAY,GUEST,booth));
            for(int choice=1;choice<=2;choice++){
                var topic=a.memory(choice);
                assertTrue(keys.add(topic));
                assertNotNull(MarketTalk.later(topic));
                var next=first;
                if(kind!=BENCH)next=next.learn(OWNER,new LifeHistory.Memory(HOST,LifeHistory.NONE,MET,
                    MarketTalk.subject(booth),booth.place().seat(),2051,0));
                next=next.learn(OWNER,new LifeHistory.Memory(GUEST,LifeHistory.NONE,SHARED,topic,
                    booth.place().seat(),2166,0));
                var c=ReturnVisit.recall(next,2825,GUEST,booth);
                assertTrue(c.finished());
                assertEquals(0,c.bonus(kind,HOST));
                assertNotEquals(c.question(),a.question());
                assertNotEquals(c.words().line(),a.words().line());
            }
        }
    }
    @Test void matchingNamesOrOnlyHearingAboutAPerformanceCannotSubstituteForBeingThere(){
        var dance=stop(STAGE,HOST,HERE);
        var first=mind(dance,1);
        var rumour=LifeHistory.EMPTY.learn(OWNER,new LifeHistory.Memory(GUEST,HOST,RUMOUR,
            MarketTalk.memory(dance,1),HERE,442,0));
        assertNull(ReturnVisit.recall(rumour,510,GUEST,dance));
        assertNull(ReturnVisit.recall(first,800,GUEST,stop(STAGE,OTHER,HERE)));
        assertNull(ReturnVisit.recall(first,800,GUEST,stop(WINDOW,HOST,HERE)));
        assertNull(ReturnVisit.recall(mind(stop(BENCH,OWNER,HERE),1),800,GUEST,stop(BENCH,OWNER,HERE.east())));
        var far=LifeHistory.EMPTY.learn(OWNER,new LifeHistory.Memory(HOST,LifeHistory.NONE,MET,
            MarketTalk.subject(dance),HERE.above(4),347,0));
        var old=LifeHistory.EMPTY.learn(OWNER,new LifeHistory.Memory(HOST,LifeHistory.NONE,MET,
            MarketTalk.subject(dance),HERE,10,0));
        var next=new LifeHistory.Memory(GUEST,LifeHistory.NONE,SHARED,MarketTalk.memory(dance,1),HERE,1267,0);
        assertNull(ReturnVisit.recall(old.learn(OWNER,next),1300,GUEST,dance));
        assertNull(ReturnVisit.recall(far.learn(OWNER,next),1300,GUEST,dance));
    }
}
