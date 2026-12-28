package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.RelayLetters.*;

class RelayLettersTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    static FirstPost save(FirstPost b){
        var json=FirstPost.CODEC.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        var next=FirstPost.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(b,next);
        return next;
    }
    static FirstPost edition(int n){
        var b=FirstPost.EMPTY;
        for(var h:PostHouse.ALL){
            var a=hand(h,true);
            var c=hand(h,false);
            int i=h.ordinal();
            assertSame(b,b.print(h));
            for(int k=0;k<4;k++)assertSame(b,b.set(h,k));
            assertEquals(a.id()-1,FirstPost.suggest(b.ink()));
            var f=(n&1<<i)==0?a:c;
            b=b.hear(f);
            assertSame(b,b.hear(f));
            assertTrue(b.heard(f));
            assertFalse(b.heard(f.other()));
            assertFalse(b.ready(h));
            assertEquals(f.other().id()-1,FirstPost.suggest(b.ink()));
            for(int k=0;k<4;k++)assertSame(b,b.set(h,k));
            b=save(b).hear(f.other());
            assertTrue(b.ready(h));
            assertSame(b,b.print(h));
            assertSame(b,b.set(h,3));
            assertSame(b,b.set(h,0));
            int lead=f.clerk()?1:2;
            b=b.set(h,3-lead);
            assertEquals(3-lead,b.proof(h));
            b=save(b).set(h,lead);
            assertFalse(b.printed(h));
            assertEquals(a.id()-1,FirstPost.suggest(b.ink()));
            assertSame(b,b.note(3,4,2));
            b=save(b.print(h));
            assertEquals(i+1,b.count());
            assertSame(b,b.print(h));
            assertSame(b,b.hear(a));
            assertSame(b,b.set(h,3-lead));
            assertEquals(lead,b.proof(h));
            for(var q:List.of(a,c)){
                var stop=MarinerRoute.POST.stop(q.id()-1,b.ink());
                assertTrue(stop.done());
                assertTrue(stop.hint().contains(of(f).headline()));
                assertTrue(stop.hint().length()<=165);
                var voice=RelayVoice.words(q,b,0);
                assertEquals(q==f?of(q).won():of(q).margin(),voice.words().getString());
            }
        }
        assertEquals(0,FirstPost.suggest(b.ink()));
        return b;
    }

    @Test void allEightIndividualAccountsAndSixteenPossibleEditions(){
        var texts=new HashSet<String>();
        var calls=new HashSet<String>();
        for(var f:RelayHand.ALL){
            var story=of(f);
            for(String line:List.of(story.headline(),story.before(),story.account(),story.question(),story.won(),
                    story.margin(),story.aside(),story.call(),story.later())){
                assertFalse(line.isBlank());
                assertTrue(texts.add(line),line);
            }
            assertTrue(calls.add(RelayVoice.call(f,FirstPost.EMPTY)));
            var initial=RelayVoice.words(f,FirstPost.EMPTY,0);
            assertEquals(1,initial.remember());
            assertEquals(RelayVoice.ACCOUNT,initial.menu().getFirst().next());
            var b=FirstPost.EMPTY.hear(f);
            assertEquals(story.account(),RelayVoice.words(f,b,RelayVoice.ACCOUNT).words().getString());
            assertEquals(2,RelayVoice.words(f,b,0).remember());
            for(int i=0;i<=RelayVoice.NEWS;i++)assertTrue(RelayVoice.words(f,b,i).menu().size()<=6);
        }
        var copies=new HashSet<Integer>();
        for(int n=0;n<16;n++){
            var b=edition(n);
            assertEquals(n+1,MorningEdition.number(b));
            assertTrue(copies.add(b.ink()));
        }
    }

    @Test void badStoredProofsDoNotGetAHeadlineOrFreeReaders(){
        for(int n=0;n<32;n++){
            var b=new FirstPost(n,List.of(1L,8L));
            assertEquals(0,b.notes());
            assertEquals(n==23 || n==27?1:0,b.count());
            assertEquals(n==23 || n==27 || n==7 || n==11?(n>>>2)&3:0,b.proof(PostHouse.SUN));
            assertEquals(n&3,b.ink()&3);
            assertSame(b,b.note(1,5,773));
            save(b);
        }
        assertEquals(0,new FirstPost(-1,List.of()).count());
    }
}
