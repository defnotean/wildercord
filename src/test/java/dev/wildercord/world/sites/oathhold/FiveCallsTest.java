package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FiveCalls.*;
import static org.junit.jupiter.api.Assertions.*;

class FiveCallsTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void anEmptyHandCannotEarnTheCarvingWithoutTheStory(){
        for(int i=0;i<1024;i++){
            var b=read(i);
            assertEquals(b,read(b.ink()));
            assertEquals(b,SAVE.parse(com.mojang.serialization.JsonOps.INSTANCE,
                SAVE.encodeStart(com.mojang.serialization.JsonOps.INSTANCE,b).getOrThrow()).getOrThrow());
            assertTrue(b.next()>=0 && b.next()<7);
            assertTrue(b.count()>=0 && b.count()<=8);
            if(b.has(ROLL))assertTrue(b.has(LINE|ASK));
            if(b.has(LINK))assertTrue(b.has(DESK|PAGE));
            if(b.carving()!=0)assertTrue(b.has(TRAINED|STORY));
            if(b.earned())assertNotEquals(0,b.carving());
            if(b.shared())assertTrue(b.earned());
            if(!b.ready())for(int tag:new int[]{BOY,HOUND})assertEquals(b,b.mark(tag));
            assertEquals(0,b.award(b));
            assertFalse(b.nextHint().isBlank());
            for(int j=0;j<7;j++)assertTrue(RopeDogs.stop(j,b.ink()).hint().length()<=165);
        }
        assertEquals(NEW,read(ROLL|HOME|HOUND|BOY|LINK|FED));
    }
    @Test void bothPortraitsGiveTheSameRewardAndNeitherCanOverwriteTheOther(){
        for(int mark:new int[]{BOY,HOUND}){
            for(boolean first:new boolean[]{true,false}){
                var b=NEW;
                int xp=0;
                for(int m:first?new int[]{DESK,PAGE,LINK,ASK,LINE,ROLL,mark,HOME,FED}:
                    new int[]{ASK,LINE,ROLL,PAGE,DESK,LINK,mark,HOME,FED}){
                    var next=b.mark(m);
                    xp+=next.award(b);
                    assertEquals(next,next.mark(m));
                    assertTrue(next.award(b)>=0);
                    b=next;
                }
                assertEquals(420,xp);
                assertEquals(8,b.count());
                assertEquals(mark,b.carving());
                assertEquals(b,b.mark(mark==BOY?HOUND:BOY));
                assertTrue(b.shared());
            }
        }
    }
    @Test void nelWillWaitWhileTheListenerDecides(){
        var v=VisitorBook.EMPTY;
        for(int j:new int[]{1,7}){
            var b=v.with("turnkey/"+j,1);
            var old=RopeDogs.memory(read(TRAINED),b);
            assertEquals(j==1?4:3,old.next());
            var crew=Visitors.get(4);
            var intro=LuggageVoice.scene(crew,0,b,old);
            assertEquals(2,intro.menu().size());
            var reply=b.with("turnkey/"+(8-j),3);
            var n=RopeDogs.memory(old,reply);
            assertTrue(n.ready());
            var options=LuggageVoice.scene(crew,0,reply,n);
            assertEquals(LuggageVoice.TELL,options.menu().get(2).next());
            var ask=LuggageVoice.scene(crew,LuggageVoice.TELL,reply,n);
            assertEquals(3,ask.menu().size());
            assertEquals(0,ask.menu().get(2).next());
            var later=LuggageVoice.scene(crew,0,reply,n.mark(BOY));
            assertEquals(LuggageVoice.AGAIN,later.menu().get(2).next());
            assertNotEquals(LuggageVoice.scene(crew,LuggageVoice.AGAIN,reply,n.mark(BOY)).words(),
                LuggageVoice.scene(crew,LuggageVoice.AGAIN,reply,n.mark(HOUND)).words());
        }
    }
}
