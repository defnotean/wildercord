package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.FolkTalk;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.LandingNote.*;
import static dev.wildercord.world.sites.oathhold.LandingTurn.*;
import static org.junit.jupiter.api.Assertions.*;

class LandingNoteTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static UUID person(int n){return new UUID(930,n);}
    private final UUID friend=person(68),other=person(69),pear=person(PEAR),sorrel=person(SORREL);
    static LandingNote save(LandingNote note){
        assertTrue(note.valid(),note.toString());
        var json=CODEC.encodeStart(JsonOps.INSTANCE,note).getOrThrow();
        var after=CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(note,after);
        return after;
    }
    private LandingNote open(){
        var first=save(LandingNote.ask(pear,sorrel));
        assertSame(first,first.offer(friend,TAP,100));
        var second=save(first.answer(1950));
        assertEquals(SECOND,second.stage());
        var open=save(second.answer(2450));
        assertTrue(open.hearing(2450));
        return open;
    }

    @Test void noLateReplyWrongNeighbourOrUnearnedReturn(){
        for(int plan:new int[]{SUGAR,TAP,SHARE}){
            var start=open();
            var runners=new LandingNote[LADY+1];
            runners[PEAR]=save(plan==SHARE?start.local(start.due(),false):start.offer(friend,plan,3000));
            assertEquals(plan,runners[PEAR].way());
            assertNull(runners[PEAR].climb(pear,other,3901));
            for(int i=PEAR;i<LADY;i++){
                var source=runners[i];
                assertEquals(HELD,source.stage());
                assertEquals(plan==TAP?0:BUNDLE,stitch(source));
                assertNull(source.climb(person(i),person(i),4200));
                var pair=source.climb(person(i),person(i+1),4200);
                assertNotNull(pair);
                runners[i]=save(pair.down());
                runners[i+1]=save(pair.up());
                assertEquals(NONE,runners[i+1].visitor());
                assertEquals(UNASKED,runners[i+1].promise());
                assertNull(runners[i].climb(person(i),person(i+1),5000));
                assertNull(runners[i].reply(person(i),person(i+1),runners[i+1],10000));
                assertEquals(SENT,runners[PEAR].stage());
            }
            assertEquals(TABLE,runners[LADY].stage());
            assertEquals(CLOTH,stitch(runners[LADY]));
            long supper=DAY+11000;
            assertNull(runners[MINA].reply(person(MINA),person(LADY),runners[LADY],supper-1));
            for(int i=MINA;i>=PEAR;i--){
                var a=runners[i];
                var b=runners[i+1];
                assertNull(a.reply(person(i),other,b,supper));
                assertNull(a.reply(other,person(i+1),b,supper));
                var pair=a.reply(person(i),person(i+1),b,supper);
                assertNotNull(pair);
                runners[i]=save(pair.down());
                runners[i+1]=save(pair.up());
                assertEquals(plan==TAP?WOOD:MINT,stitch(pair.down()));
                assertEquals(stitch(pair.down()),stitch(pair.up()));
                assertEquals(i==PEAR?BACK:SENT,runners[PEAR].stage());
                assertNull(a.reply(person(i),person(i+1),pair.up(),supper));
            }
            var settled=save(runners[PEAR].reply(pear,sorrel,runners[SORREL],supper+LAP).down());
            assertEquals(SEWN,settled.stage());
            long due=supper+LAP+7*DAY;
            assertNull(settled.reply(pear,sorrel,runners[SORREL],due-1));
            var week=save(settled.reply(pear,sorrel,runners[SORREL],due).down());
            assertEquals(WEEK,week.stage());
            assertNull(week.reply(pear,sorrel,runners[SORREL],due+DAY));
        }
    }

    @Test void aSugarDebtAndAnApologyStayWithPear(){
        var offer=open();
        assertSame(offer,offer.offer(friend,TAP,offer.due()));
        var word=save(offer.offer(friend,PLEDGE,3001));
        assertTrue(word.waiting(3001));
        assertEquals(3001+DAY,word.due());
        assertSame(word,word.offer(other,SUGAR,3012));
        assertSame(word,word.offer(friend,TAP,3012));
        assertSame(word,word.offer(friend,SUGAR,word.due()));
        assertSame(word,word.local(word.due()-1,true));
        var kept=save(word.offer(friend,SUGAR,word.due()-1));
        assertEquals(KEPT_WORD,kept.promise());
        assertSame(kept,kept.offer(friend,SUGAR,word.due()-1));
        var missed=save(word.local(word.due(),false));
        assertEquals(TAP,missed.way());
        assertEquals(LATE,missed.promise());
        assertSame(missed,missed.reconcile(friend));
        var pair=missed.climb(pear,sorrel,word.due());
        assertEquals(NONE,pair.up().visitor());
        assertEquals(UNASKED,pair.up().promise());
        var news=save(new LandingNote(PEAR,pear,NONE,sorrel,BACK,TAP,0,friend,LATE));
        assertSame(news,news.reconcile(other));
        var amended=save(news.reconcile(friend));
        assertEquals(MENDED,amended.promise());
        assertSame(amended,amended.reconcile(friend));
        assertFalse(new LandingNote(SORREL,pear,pear,NONE,HELD,TAP,0,other,LATE).valid());
        assertFalse(new LandingNote(PEAR,pear,NONE,sorrel,BACK,TAP,0,NONE,LATE).valid());
    }

    @Test void noInterventionDependsOnTrustAndDisposition(){
        var n=open();
        assertSame(n,n.local(n.due()-1,true));
        assertFalse(LandingRun.saveMint(19,23,80,16));
        assertTrue(LandingRun.saveMint(93,82,13,-5));
        assertNotEquals(LandingRun.saveMint(55,50,50,18),LandingRun.saveMint(55,50,50,-18));
        for(boolean thrift:new boolean[]{true,false}){
            var result=save(n.local(n.due(),thrift));
            assertEquals(thrift?TAP:SHARE,result.way());
            assertFalse(result.belongs(friend));
            assertSame(result,result.offer(other,SUGAR,5000));
        }
    }

    @Test void thereIsOnlyOneGuestAndASeparateConfirmation(){
        var empty=GuestTurn.free(4);
        var g=empty.ask(friend,pear,108,305);
        assertSame(g,g.ask(other,pear,109,304));
        assertFalse(g.accepts(friend,pear,SUGAR,5,112));
        var priced=g.quote(friend,pear,SUGAR,113);
        assertFalse(priced.accepts(friend,pear,TAP,priced.version(),114));
        assertFalse(priced.accepts(friend,sorrel,SUGAR,priced.version(),114));
        assertFalse(priced.accepts(other,pear,SUGAR,priced.version(),114));
        assertFalse(priced.accepts(friend,pear,SUGAR,g.version(),114));
        assertTrue(priced.accepts(friend,pear,SUGAR,priced.version(),304));
        assertFalse(priced.accepts(friend,pear,SUGAR,priced.version(),305));
        assertFalse(priced.release().accepts(friend,pear,SUGAR,priced.version(),114));
    }

    @Test void existingConversationChoicesStayInOrder(){
        for(int seat=PEAR;seat<=LADY;seat++)for(int source=0;source<=25;source++){
            int before=BreadRun.move(0,source,2);
            var normal=TrayVoice.menu(BowlRoad.link(seat),FolkTalk.INTRO,before,3,false);
            var extra=LandingInvite.append(normal,"The stair?");
            assertEquals(normal.words(),extra.words());
            assertEquals(normal.remember(),extra.remember());
            assertEquals(normal.menu(),extra.menu().subList(0,normal.menu().size()));
            assertEquals(LandingInvite.HEAR,extra.menu().getLast().next());
            assertEquals(before,BreadRun.move(before,seat,LandingInvite.HEAR));
        }
    }
    @Test void everyCallerHasOneSeatAndThirdKnockIsDelayed(){
        var seen=new HashSet<String>();
        for(var line:LandingLine.values()){
            assertTrue(seen.add(line.key()));
            assertEquals(BowlRoad.link(line.seat).name(),line.speaker());
            if(line.personal)assertEquals(PEAR,line.seat);
            else assertTrue(line.words.length()<=40,line.words);
            if(dev.wildercord.folk.Speech.get(line.key())!=null)assertTrue(line.recorded(),line.key());
        }
        for(int w=1;w<=3;w++)for(int seat=PEAR;seat<LADY;seat++){
            assertEquals(seat==PEAR && w==SHARE?SORREL:seat,LandingLine.out(seat,w).seat);
            assertEquals(seat+1,LandingLine.back(seat+1,w).seat);
        }
        long start=5130001221L;
        for(int role=1;role<=5;role++){
            long x=cue(start,role,role==SPEAK);
            assertEquals(start,at(x));assertEquals(role,role(x));assertEquals(role==SPEAK,knock(x));
        }
        int count=0;
        for(int age=0;age<130;age++){
            assertEquals(hit(age),tap(age)==1);
            if(hit(age))count++;
        }
        assertEquals(3,count);
    }
}
