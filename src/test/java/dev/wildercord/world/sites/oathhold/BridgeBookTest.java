package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.BridgeBook.*;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;
import static org.junit.jupiter.api.Assertions.*;

class BridgeBookTest {
    @org.junit.jupiter.api.BeforeAll static void init(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static final UUID A=new UUID(39,2),B=new UUID(37,2),C=new UUID(41,3);
    private static final UUID ONE=new UUID(55,1),TWO=new UUID(55,2);

    @Test void allEightCrewsMeetOnlyAfterTheExistingCallsFinish(){
        var said=new HashSet<String>();
        int crews=0;
        for(var f:GateHours.ALL){
            if(!f.atDrum()){
                for(int t=0;t<f.period();t++)assertFalse(f.canMeet(t));
                continue;
            }
            int window=0;
            var anchor=f.step(516-f.offset());
            for(int t=0;t<f.period();t++)if(f.canMeet(t)){
                window++;
                assertEquals(0,f.call(t));
                assertEquals(0,f.partner(DRUM).call(t));
                assertTrue(f.beat(t)>536);
                var mark=f.step(t);
                assertTrue(Math.hypot(mark.dx()-anchor.dx(),mark.dz()-anchor.dz())<.1);
                assertTrue(f.beat(t)+BridgeTalk.LIMIT-f.period()<300);
            }
            assertEquals(10,window);
            if(f.job()!=DRUM)continue;
            crews++;
            var story=BridgeStory.at(f.arch());
            int total=0;
            for(int n=0;n<4;n++){
                assertTrue(f.partner(story.speaker(n)).atDrum());
                var text=story.open(n);
                assertTrue(said.add(text));assertTrue(text.length()<=61);
                total+=Math.max(55,20+text.length())+7;
            }
            assertTrue(total+140<=BridgeTalk.LIMIT);
            for(int which=1;which<=3;which++){
                int span=0;
                for(var role:new GateHours.Job[]{ROPE,BRASS,DRUM}){
                    var line=story.trial(which).reply(role);
                    assertTrue(said.add(line));assertTrue(line.length()<=61);
                    span+=Math.max(55,20+line.length())+7;
                }
                assertTrue(span<BridgeTalk.LIMIT);
            }
        }
        assertEquals(8,crews);assertEquals(104,said.size());
    }
    @Test void anExpiredQuestionLeavesRoomForTheOtherWorkerToAnswer(){
        for(int arch=0;arch<8;arch++){
            int closing=BridgeTalk.closingTicks(BridgeStory.at(arch),arch);
            var chance=GuestTurn.free(14).ask(ONE,C,261,BridgeTalk.LIMIT-8-closing);
            assertFalse(chance.empty(),"no time to ask at "+arch);
            assertTrue(chance.expires()+closing<BridgeTalk.LIMIT);
            assertFalse(chance.holds(ONE,C,chance.expires()));
        }
    }
    @Test void conflictingVisitorsMustReserveBeforeQuotingAndConfirmTheExactLastChoice(){
        var free=GuestTurn.free(91);
        var one=free.ask(ONE,B,101,400);
        assertTrue(one.holds(ONE,B,103));assertFalse(one.holds(TWO,B,103));
        assertSame(one,one.ask(TWO,A,102,400));assertSame(one,one.ask(TWO,B,102,400));
        assertSame(one,one.quote(TWO,B,BOTH,108));assertSame(one,one.quote(ONE,C,BOTH,108));
        assertFalse(one.accepts(ONE,B,BOTH,one.version(),108));
        var first=one.quote(ONE,B,METAL,115);var paid=first.quote(ONE,B,BOTH,127);
        assertFalse(paid.accepts(ONE,B,BOTH,first.version(),128));
        assertFalse(paid.accepts(ONE,B,METAL,paid.version(),128));
        assertFalse(paid.accepts(TWO,B,BOTH,paid.version(),128));
        assertFalse(paid.accepts(ONE,A,BOTH,paid.version(),128));
        assertTrue(paid.accepts(ONE,B,BOTH,paid.version(),128));
        var released=paid.release();
        assertFalse(released.accepts(ONE,B,BOTH,paid.version(),128));
        var other=released.ask(TWO,C,135,400).quote(TWO,C,CORD,142);
        assertTrue(other.accepts(TWO,C,CORD,other.version(),155));
        assertFalse(other.accepts(ONE,B,BOTH,paid.version(),155));
    }
    @Test void hoveringAndRequotingCannotExtendOrReviveTheTurn(){
        var seat=GuestTurn.free(3).ask(ONE,A,27,180);
        var order=seat.quote(ONE,A,BOTH,172);
        assertEquals(180,order.expires());
        assertTrue(order.accepts(ONE,A,BOTH,order.version(),179));
        assertFalse(order.accepts(ONE,A,BOTH,order.version(),180));
        assertSame(order,order.quote(ONE,A,CORD,180));
        var late=order.release();
        assertSame(late,late.ask(TWO,C,183,250));
        assertSame(late,late.ask(LifeHistory.NONE,C,185,300));
    }
    @Test void sameCrewSamePromiseOneLaterRealTrial(){
        for(int gate=0;gate<8;gate++){
            var start=new BridgeBook(gate,A,B,C,LifeHistory.NONE,OPEN,234,7,false);
            assertFalse(start.pending());
            assertSame(start,start.choose(BOTH,LifeHistory.NONE,234,7));
            var signed=start.choose(BOTH,ONE,234,7);
            var data=CODEC.encodeStart(JsonOps.INSTANCE,signed).getOrThrow();
            var paid=CODEC.parse(JsonOps.INSTANCE,data).getOrThrow();
            assertEquals(signed,paid);assertTrue(paid.same(gate,A,B,C));assertTrue(paid.pending());
            assertFalse(paid.same(gate,A,TWO,C));assertFalse(paid.same((gate+1)%8,A,B,C));
            assertSame(paid,paid.finish(234,7));assertSame(paid,paid.choose(METAL,TWO,235,7));
            var complete=paid.finish(308,22);
            assertTrue(complete.tested());assertFalse(complete.pending());
            assertSame(complete,complete.finish(309,23));
            assertSame(complete,complete.choose(BOTH,TWO,310,23));
            assertFalse(complete.ready(309,28));assertTrue(complete.ready(317,29));
        }
    }
    @Test void changedTrustDispositionAndWeatherCanEachChangeTheDecision(){
        for(int gate=0;gate<8;gate++){
            var story=BridgeStory.at(gate);
            assertEquals(CORD,outcome(lean(story,90,10,80,20,30,5,false),OPEN,0));
            assertEquals(METAL,outcome(lean(story,10,90,20,80,5,30,false),OPEN,0));
            assertEquals(CORD,outcome(lean(story,50,50,50,50,30,5,false),OPEN,0));
            assertEquals(METAL,outcome(lean(story,50,50,50,50,5,30,false),OPEN,0));
        }
        var sun=BridgeStory.at(0);
        assertNotEquals(outcome(lean(sun,50,50,50,50,0,0,false),OPEN,0),
            outcome(lean(sun,50,50,50,50,0,0,true),OPEN,0));
        assertEquals(CORD,outcome(-20,CORD,0));
        assertEquals(METAL,outcome(-59,CORD,0));
        assertEquals(CORD,outcome(-59,CORD,30));
        assertEquals(BOTH,outcome(-81,BOTH,0));
    }
    @Test void aLateObserverGetsOneCurrentSpeakerNoStaleFlags(){
        for(long start:new long[]{230,9_374_308_241L,(1L<<41)-13}){
            long talking=BridgeTurn.cue(start,74,CORD,true,true,true);
            long listening=BridgeTurn.cue(start,74,CORD,false,true,false);
            long wire=((talking+1)<<7);
            assertEquals(talking,(wire>>>7)-1);
            assertEquals(0,BridgeTurn.frame(-1,start));
            assertEquals(0,BridgeTurn.frame(talking,start-1));
            for(int i=0;i<74;i++){
                int here=BridgeTurn.frame(talking,start+i),there=BridgeTurn.frame(listening,start+i);
                assertEquals(CORD,BridgeTurn.mark(here));assertTrue(BridgeTurn.test(here));
                assertTrue(BridgeTurn.speaking(here));assertFalse(BridgeTurn.speaking(there));
                assertEquals(0,BridgeTurn.lift(there));
            }
            assertEquals(1,BridgeTurn.lift(BridgeTurn.frame(talking,start+38)));
            assertEquals(0,BridgeTurn.frame(talking,start+82));
        }
    }
}
