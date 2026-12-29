package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.IdaIndex.*;
import static dev.wildercord.folk.IdaIndex.Job.*;
import static org.junit.jupiter.api.Assertions.*;

final class IdaIndexTest {
    private static final BlockPos ROOM=new BlockPos(-88,91,-213);
    private static final Maker PAPER=new Maker(new UUID(6,91),"Lina","Leo");
    private static final Maker WHEAT=new Maker(new UUID(6,92),"Ivo","Leo");

    @BeforeAll static void boot(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static IdaIndex commissioned(){
        return ask(ROOM,false,1,10).grant(false,1,50)
            .plan(new Order(SHEET,PAPER.id(),60)).finish(PAPER,SHEET,60)
            .plan(new Order(BREAD,WHEAT.id(),70)).finish(WHEAT,BREAD,70);
    }

    @Test void sheCanDeclineTheNameAndTheTwoQuiltSidesNeverConferPermission(){
        for(boolean drops:List.of(true,false)){
            var draft=ask(ROOM,drops,12,999);
            assertFalse(draft.signed());
            assertTrue(draft.thinking());
            assertFalse(draft.home(ROOM.south()));
            assertSame(draft,draft.plan(new Order(SHEET,PAPER.id(),2010)));
            assertSame(draft,draft.grant(true,12,8050));
            assertSame(draft,draft.grant(true,13,2198));
            var separate=draft.grant(false,12,999);
            assertEquals(Consent.FOLDED,separate.consent());
            assertSame(separate,separate.grant(true,14,9400));
            var signed=draft.grant(true,13,2199);
            assertTrue(signed.signed());
            assertSame(signed,signed.grant(false,15,4200));
            assertFalse(draft.signed());
        }
    }
    @Test void aReplacementTripRequiresItsOwnStartTimeJobAndMaker(){
        var hand=ask(ROOM,true,2,50).grant(false,2,50);
        var order=hand.plan(new Order(SHEET,PAPER.id(),60));
        assertSame(order,order.finish(WHEAT,SHEET,60));
        assertSame(order,order.finish(PAPER,BREAD,60));
        var next=order.plan(new Order(SHEET,PAPER.id(),80));
        assertSame(next,next.finish(PAPER,SHEET,60));
        var half=next.finish(PAPER,SHEET,80);
        assertSame(half,half.finish(PAPER,SHEET,80));
        assertSame(half,half.bake(3,91L));
        var other=half.plan(new Order(BREAD,PAPER.id(),101));
        assertSame(other,other.finish(PAPER,BREAD,101));
        var full=other.plan(new Order(BREAD,WHEAT.id(),105)).finish(WHEAT,BREAD,105);
        assertTrue(full.supplied());
        assertSame(full,full.bake(3,0));
        var book=full.bake(3,777L);
        assertSame(book,book.bake(3,778L));
        assertSame(book,book.plan(new Order(SHEET,WHEAT.id(),205)));
        assertSame(book,book.thank(BREAD,WHEAT.id()));
        var supper=book.update(book.week().orElseThrow().water(3).sit(3,319,0,true));
        assertSame(supper,supper.thank(BREAD,PAPER.id()));
        var news=supper.thank(BREAD,WHEAT.id());
        assertSame(news,news.thank(BREAD,WHEAT.id()));
        assertEquals(3,news.thank(SHEET,PAPER.id()).thanked());
    }

    @Test void rainNeverStartsBeforeNextDawnAndAFullWeekOfAbsenceDoesNotInventCompany(){
        var data=IdaWeek.Rain.EMPTY.wet(8).wet(10).wet(13);
        var invite=IdaWeek.plan(10);
        assertSame(data,data.wet(12));
        assertSame(data,data.wet(13));
        assertSame(invite,invite.rain(data,12));
        var week=invite.rain(data,16);
        assertEquals(13,week.start());
        assertFalse(week.poured());
        assertEquals(3,week.today(16));
        assertSame(week,week.water(16));
        assertFalse(week.missed(19));
        assertTrue(week.missed(20));
        assertSame(week,week.renew(19));
        assertEquals(IdaWeek.plan(20),week.renew(20));
        for(int i=14;i<200;i++)data=data.wet(i);
        assertEquals(8,data.dates().size());
        var late=invite.rain(data,199);
        assertTrue(late.missed(199));
        assertEquals(0,late.visits());
        assertEquals(0,late.candles());
        var json=IdaWeek.Rain.CODEC.encodeStart(JsonOps.INSTANCE,data).getOrThrow();
        assertEquals(data,IdaWeek.Rain.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        for(String dates:List.of("[1,1]","[-1]","[5,2]","[1,2,3,4,5,6,7,8,9]"))
            assertTrue(IdaWeek.Rain.CODEC.parse(JsonOps.INSTANCE,JsonParser.parseString(dates)).error().isPresent());
    }

    @Test void wateringAndSevenInterruptibleVisitsCreditOnlyTheirActualDays(){
        var plan=IdaWeek.plan(24);
        assertSame(plan,plan.water(23));
        var week=plan.water(24);
        assertTrue(week.poured());
        assertFalse(week.due(24,400));
        assertSame(week,week.rain(IdaWeek.Rain.EMPTY.wet(25),25));
        assertSame(week,week.sit(24,501,1,false));
        for(int day=0;day<7;day++){
            long date=24+day,tick=500+day*240;
            if(day>0)assertSame(week,week.sit(date,tick-1,day,false));
            week=week.sit(date,tick,day,day%2==0);
            assertSame(week,week.sit(date,tick+551,day,false));
            assertSame(week,week.sit(date-1,tick+730,day-1,true));
            assertEquals(day+1,week.candles());
        }
        assertEquals(0b1010101,week.answers());
        assertEquals(127,week.visits());
        assertEquals(-1,week.today(31));
        assertSame(week,week.sit(31,4600,7,true));
        assertSame(week,week.renew(37));
    }
    @Test void oneRealVisitIsEnoughForStudyAndSkippingAWeekStillAllowsOnlyOnePage(){
        var last=IdaWeek.plan(13).water(14).sit(18,250,4,false);
        assertFalse(last.due(17,253));
        assertFalse(last.due(18,249));
        var study=last.study(18,260);
        assertSame(study,study.study(24,9999));
        assertSame(study,study.study(25,1459));
        var again=study.study(25,1460);
        assertEquals(2,again.studies());
        var returned=again.study(77,5301);
        assertEquals(3,returned.studies());
        assertSame(returned,returned.study(77,9700));
        assertEquals(1,returned.candles());
        assertEquals(16,returned.visits());
    }
    @Test void reloadKeepsTheExactChoiceAndRejectsDatesForUnattendedSlices(){
        var paper=commissioned();
        var book=paper.bake(8,123L);
        var visit=book.update(IdaWeek.plan(8).water(10).sit(13,930,3,true).study(18,1910));
        for(var record:List.of(ask(ROOM,true,2,10),paper,book,visit,visit.thank(SHEET,PAPER.id()))){
            var data=CODEC.encodeStart(JsonOps.INSTANCE,record).getOrThrow();
            assertEquals(record,CODEC.parse(JsonOps.INSTANCE,data).getOrThrow());
        }
        var broken=CODEC.encodeStart(JsonOps.INSTANCE,visit).getOrThrow().getAsJsonObject();
        broken.getAsJsonObject("week").addProperty("answers",0b1010);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,broken).error().isPresent());
        var forged=CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow().getAsJsonObject();
        forged.addProperty("binding",0);
        assertTrue(CODEC.parse(JsonOps.INSTANCE,forged).error().isPresent());
    }
    @Test void sevenQuestionsAndFourteenMemoriesRemainSpecificAndAnonymousWhenFolded()throws Exception{
        var lang=JsonParser.parseString(Files.readString(
            Path.of("src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        String path="company.wildercord.ida.";
        var distinct=new HashSet<String>();
        for(int i=0;i<7;i++)for(String part:List.of("call.","day.","choice.a.","choice.b.",
                "slice.a.","slice.b.","remember.a.","remember.b.")){
            String key=path+part+i;
            assertTrue(lang.has(key),key);
            String words=lang.get(key).getAsString();
            assertFalse(words.isBlank());
            assertTrue(distinct.add(words),key);
        }
        for(String part:List.of("plain","cake","weather")){
            var line=lang.get(path+"book."+part).getAsString();
            for(String word:List.of("Ida","Fenn","tooth","silver","Archivist"))assertFalse(line.contains(word));
        }
    }
}
