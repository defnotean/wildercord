package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class GuildLettersTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void lettersTravelAndAnOldAnswerCannotBeOverwritten(){
        var b=GuildLetters.EMPTY;
        var names=new HashSet<String>();
        var replies=new HashSet<String>();
        var jobs=new HashSet<>();
        for(var a:GuildSquare.ALL){
            var apprentice=GuildHand.assigned(a,1);
            var lead=apprentice.peer(0);
            var story=TradeStory.at(a);
            assertTrue(names.add(story.greeting(lead)));
            var first=SquareVoice.words(apprentice,b,1,false);
            if(!jobs.add(a.trade())){
                assertSame(b,b.visit(apprentice,2));
                continue;
            }
            assertTrue(replies.add(story.problem()));
            assertTrue(replies.add(story.reply()));
            assertTrue(replies.add(story.other()));
            var partner=GuildSquare.ALL.stream().filter(q->q!=a && q.trade()==a.trade()).findFirst().orElseThrow();
            var other=GuildHand.assigned(partner,0);
            assertSame(b,b.visit(lead,4));
            assertSame(b,b.visit(lead,3));
            for(int i=0;i<2;i++){
                boolean flip=i==1;
                int route=first.menu().get(i).next();
                assertEquals(story.label(flip),first.menu().get(i).text().getString());
                var note=b.visit(apprentice,route);
                assertEquals(flip,note.second(partner));
                assertSame(a,note.origin(partner));
                assertFalse(note.sealed(partner));
                assertSame(note,note.visit(apprentice.peer(4),4));
                assertSame(note,note.visit(apprentice,flip?2:3));
                var done=note.visit(other,4);
                assertEquals(b.seals()+1,done.seals());
                assertTrue(done.sealed(a));
                assertSame(done,done.visit(lead,4));
                for(int k=0;k<6;k++){
                    var who=other.peer(k);
                    assertEquals(story.answer(flip),SquareVoice.words(who,done,4,false).words().getString());
                }
            }
            b=b.visit(apprentice,(a.number()&1)+2).visit(other,4);
        }
        assertEquals(32,b.seals());
        assertEquals(157,names.size());
        var saved=GuildLetters.CODEC.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        assertEquals(b,GuildLetters.CODEC.parse(JsonOps.INSTANCE,saved).getOrThrow());
        assertEquals(GuildLetters.EMPTY,new GuildLetters(List.of(-1,1024,GuildSquare.ALL.getFirst().number())));
    }

    @Test void neighboursTradeTurnsAndChangeTheSubject(){
        var news=new HashSet<String>();
        for(var f:GuildHand.ALL){
            int s=f.side()<0?1:0;
            var replies=new HashSet<String>();
            for(int r=12;r<46;r++){
                double t=(r+(f.bench()?.39:f.duty()%2==0?.333:.45))*f.period()-f.square().number()*97-s*143;
                var line=BenchVoices.line(f,t);
                assertNotNull(line);
                assertTrue(line.alpha()>.998 && line.words().length()<=30);
                assertNull(BenchVoices.line(f,t+.42*f.period()));
                for(int a=0;a<6;a++){
                    var k=f.peer(a);
                    if(k!=f && k.side()==f.side())assertNull(BenchVoices.line(k,t));
                    assertEquals(f.bench()!=k.bench() && f.side()==k.side(),BenchVoices.partners(f,k));
                }
                replies.add(line.words());
                news.add(line.words());
            }
            assertTrue(replies.size()>=16);
        }
        assertTrue(news.size()>=134);
        for(var f:GateCrew.ALL){
            double t=(12+(f.id()%2==1?.517:.589))*f.period()-139*((f.id()-1)/2);
            var line=BenchVoices.line(f,t);
            assertNotNull(line);
            assertNull(BenchVoices.line(f.mate(),t));
            assertTrue(BenchVoices.partners(f,f.mate()));
            assertNotEquals(line.words(),BenchVoices.line(f,t+f.period()).words());
            for(var a:GuildHand.ALL)assertFalse(BenchVoices.partners(f,a));
        }
    }

    @Test void everyOptionFitsOnTheCard(){
        for(var f:GuildHand.ALL){
            var a=GuildLetters.EMPTY.visit(f.peer(1),3);
            for(var b:List.of(GuildLetters.EMPTY,a,a.visit(f.peer(0),4))){
                for(int i=0;i<=8;i++){
                    var p=SquareVoice.words(f,b,i,true);
                    if(p.words().getString().length()>216 || p.menu().size()>5)fail(f+" "+p);
                    for(var c:p.menu())if(c.text().getString().length()>30)fail(c.toString());
                }
            }
        }
    }
}
