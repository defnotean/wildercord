package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.VisitorBook;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.MusterBook.*;
import static dev.wildercord.world.sites.oathhold.Outfit.*;
import static org.junit.jupiter.api.Assertions.*;

final class MusterBookTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void separateCrewsSeparateSettlementsAndNoSuppliesForSigning(){
        for(var g:ALL)for(var type:OathholdQuestRules.JobCategory.values()){
            int n=0;
            assertEquals(0,earn(n,g,type.id));
            for(var a:ALL){
                n=name(n,a.member(5));
                if(a!=g)n=earn(n,a,a.first.id);
            }
            int m=earn(n,g,type.id);
            if(!g.knows(type.id)){
                assertEquals(n,m);
                continue;
            }
            assertNotEquals(n,m);
            for(int j=1;j<=4;j++){
                int rank=Math.min(j,3);
                assertEquals(rank,knots(m,g));
                assertEquals(g==WAKE?0:rank,charges(m,g));
                int saved=m;
                for(int i=0;i<5;i++)m=spend(m,g);
                assertEquals(0,charges(m,g));
                assertEquals(rank,knots(m,g));
                assertSame(g.member(5),partner(m,g));
                for(var a:ALL)if(a!=g){
                    assertEquals(1,knots(m,a));
                    assertEquals(a==WAKE?0:1,charges(m,a));
                }
                for(int i=0;i<6;i++){
                    assertEquals(0,charges(name(m,g.member(i)),g));
                    assertSame(g.member(i),partner(name(m,g.member(i)),g));
                }
                m=earn(m,g,type.id);
                assertEquals(m,earn(saved,g,type.id));
            }
        }
    }
    @Test void aPersonalQuestionUnlocksTheInvitationAndTheJobChangesYourNextVisit(){
        var lines=new HashSet<String>();
        var book=VisitorBook.EMPTY;
        for(var f:Outrider.ALL){
            var story=UnderCanvas.of(f);
            for(String s:new String[]{story.opening(),story.call(),story.ask(),story.story(),story.later(),story.thanks()}){
                assertTrue(lines.add(s),s);
                assertTrue(s.length()<220);
            }
            var job=OutriderVoice.work(f.team());
            assertNotNull(job);
            assertTrue(f.team().knows(job.category().id));
            int n=name(0,f);
            assertTrue(OutriderVoice.words(f,0,book,0,false).menu().stream()
                .noneMatch(q->q.next()==OutriderVoice.SIGN));
            var heard=OutriderVoice.words(f,OutriderVoice.STORY,book,0,false);
            assertEquals(story.story(),heard.words().getString());
            book=book.with(OutriderVoice.key(f),heard.remember());
            var intro=OutriderVoice.words(f,0,book,0,false);
            assertTrue(intro.menu().stream().anyMatch(q->q.next()==OutriderVoice.SIGN));
            var signed=OutriderVoice.words(f,0,book,n,false);
            assertEquals(f.road(),signed.menu().stream().anyMatch(q->q.next()==OutriderVoice.INVITE));
            int done=earn(n,f.team(),job.category().id);
            var after=OutriderVoice.words(f,0,book,done,false);
            assertEquals(story.thanks(),after.words().getString());
            assertTrue(after.menu().size()<=6);
            var later=OutriderVoice.words(f,OutriderVoice.RETURN,book,done,false);
            assertEquals(story.later(),later.words().getString());
            assertEquals(2,later.remember());
            assertEquals(0,VisitorBook.EMPTY.find(OutriderVoice.key(f)));
        }
        assertEquals(108,lines.size());
    }
    @Test void printTheRemainingSupplies(){
        for(var g:new Outfit[]{DANDELION,ROSE}){
            int n=earn(name(0,g.member(2)),g,g.first.id);
            assertTrue(benefit(g,n).contains(g==ROSE?"1 dressing.":"1 call."));
            assertTrue(benefit(g,earn(n,g,g.second.id)).contains(g==ROSE?"2 dressings.":"2 calls."));
        }
    }
    @Test void returnIsTheSamePierAndTheSameCityAfterSerialization(){
        var a=new ReedPassage.Ticket(new BlockPos(-2840,68,9000),new BlockPos(-960,64,-15729),
            new BlockPos(-960,64,-15734));
        var json=ReedPassage.Ticket.CODEC.encodeStart(JsonOps.INSTANCE,a).getOrThrow();
        assertEquals(a,ReedPassage.Ticket.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
    }
}
