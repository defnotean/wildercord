package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.BENCH;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.OpenPage.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadingDeskTest {
    private static final UUID READER=new UUID(388,40),GUEST=new UUID(10,2),OTHER=new UUID(11,4);
    private static final BlockPos BASE=new BlockPos(-1172,68,4004);
    private static final BlockPos BOOK=BASE.offset(0,41,582),FRONT=BOOK.south();
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    private static boolean floor(BlockPos at){
        if(at.equals(BOOK))return false;
        var plan=KingsExchange.PLAN;
        var q=at.subtract(BASE);
        int x=q.getX(),y=q.getY(),z=q.getZ();
        var base=plan.at(x,y-1,z);
        var feet=plan.at(x,y,z);
        var head=plan.at(x,y+1,z);
        return base!=null && base.isSolidRender() && (feet==null || feet.isAir()) && (head==null || head.isAir());
    }
    private static ReadingDesk route(int side,int room,Predicate<BlockPos> pass){
        var post=BASE.offset(side*4,41,579);
        var seat=new MarketPath.Spot(BASE.offset(side*12,41,568),side>0?Direction.WEST:Direction.EAST);
        var way=MarketPath.across(BASE,post,seat.stop(),ReadingDeskTest::floor);
        var stop=new MarketStop(BENCH,READER,"",seat,way,302);
        return ReadingDesk.route(BASE,post,BOOK,FRONT,stop,room,150,pass);
    }
    @Test void realFrontApproachAndOnwardPathHaveToFitTheBreak(){
        var above=KingsExchange.PLAN.at(0,42,582);
        assertTrue(above==null || above.isAir());
        for(int side:new int[]{-1,1}){
            var desk=route(side,1210,ReadingDeskTest::floor);
            assertNotNull(desk);
            assertEquals(8,desk.visit().last());
            assertEquals(27,desk.onward().last());
            assertEquals(FRONT,CivicRoads.at(BASE,desk.visit().end()));
            assertEquals(FRONT,CivicRoads.at(BASE,desk.onward().step(0)));
            assertEquals(BASE.offset(side*12,41,568),CivicRoads.at(BASE,desk.onward().end()));
            assertNull(route(side,740,ReadingDeskTest::floor));
            assertNull(route(side,1210,p->!FRONT.equals(p)&&floor(p)));
            assertNull(route(side,1210,p->p.getZ()!=BASE.getZ()+575&&floor(p)));
        }
    }
    private static WrittenBookContent volume(String author,String second){
        var pages=List.of("The bells from the north made it tremble.",second).stream()
            .map(s->Filterable.<Component>passThrough(Component.literal(s))).toList();
        return new WrittenBookContent(Filterable.passThrough("Behind the Dial"),author,0,pages,true);
    }
    @Test void aPageTurnStartsANewReadingAndTakingTheBookEndsIt(){
        var book=volume("Apprentice","I laughed until the clerk said they meant to make her pay.");
        assertEquals(WEIGHT,OpenPage.from(book,0));
        assertEquals(CHARGE,OpenPage.from(book,1));
        assertNull(OpenPage.from(book,2));
        assertNull(OpenPage.from(null,0));
        assertNull(OpenPage.from(volume("Another writer",""),0));
        assertNull(OpenPage.from(volume("Apprentice","A note from the visitor."),1));
        var desk=route(1,1210,ReadingDeskTest::floor);
        for(int i=0;i<ReadingDesk.STUDY-1;i++)assertTrue(desk.study(WEIGHT));
        for(int i=0;i<ReadingDesk.STUDY-1;i++)assertTrue(desk.study(CHARGE));
        assertNull(desk.page());
        assertFalse(desk.study(CHARGE));
        assertSame(CHARGE,desk.page());
        var empty=route(-1,1210,ReadingDeskTest::floor);
        assertTrue(empty.study(WEIGHT));
        assertFalse(empty.study(null));
        assertFalse(empty.study(WEIGHT));
        assertNull(empty.page());
        var busy=route(-1,1210,ReadingDeskTest::floor);
        for(int t=0;t<ReadingDesk.LIMIT;t++)assertTrue(busy.study(t%2==0?WEIGHT:CHARGE));
        assertFalse(busy.study(CHARGE));
        assertNull(busy.page());
    }
    @Test void aSharedReadingIsPrivateAndTheOtherPageIsEarned(){
        var first=WEIGHT.share(LifeHistory.EMPTY,120,GUEST,FRONT,CARPENTER_MASON);
        assertTrue(first.greeting().contains("wood"));
        assertNotEquals(first.words().line(),WEIGHT.share(LifeHistory.EMPTY,120,GUEST,FRONT,SCHOLAR_SCRIBE).words().line());
        var note=new LifeHistory.Memory(GUEST,LifeHistory.NONE,SHARED,first.memory(1),FRONT,182,0);
        var book=LifeHistory.EMPTY.learn(READER,note);
        assertTrue(ReturnVisit.recall(book,211,null,null).bonus(BENCH,READER)>0);
        var second=CHARGE.share(book,220,GUEST,FRONT.west(),CARPENTER_MASON);
        assertTrue(second.greeting().contains("eyes shut") && second.greeting().contains("turned the page"));
        assertTrue(second.words().line().contains("clerk"));
        assertEquals(CHARGE.opening(),CHARGE.share(book,220,OTHER,FRONT,CARPENTER_MASON).greeting());
        assertEquals(CHARGE.opening(),CHARGE.share(book,182,GUEST,FRONT,CARPENTER_MASON).greeting());
        assertEquals(CHARGE.opening(),CHARGE.share(book,200000,GUEST,FRONT,CARPENTER_MASON).greeting());
        assertEquals(SOUP.opening(),SOUP.share(book,220,GUEST,FRONT,CARPENTER_MASON).greeting());
        var done=book.learn(READER,new LifeHistory.Memory(GUEST,LifeHistory.NONE,SHARED,second.memory(2),FRONT,244,0));
        assertEquals(0,ReturnVisit.recall(done,270,null,null).bonus(BENCH,READER));
        var subjects=new HashSet<String>();
        for(var page:OpenPage.values()){
            var visit=page.share(LifeHistory.EMPTY,50,GUEST,FRONT,CARPENTER_MASON);
            assertNotEquals(visit.words().one(),visit.words().two());
            assertNotEquals(visit.words().first(),visit.words().second());
            for(int i=1;i<=2;i++){
                assertTrue(subjects.add(visit.memory(i)) && visit.memory(i).length()<=96);
                assertNotNull(MarketTalk.later(visit.memory(i)));
            }
        }
    }
}
