package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SupperBookTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyoneHasALocalSupplier(){
        var stock=new HashSet<Lane.Use>();
        int n=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            var duty=LaneTrip.at(p.lx(),p.ly(),p.lz(),p.archetype());
            if(duty==null)continue;
            n++;
            var trade=SupperBook.work(duty);
            var tale=TableStory.of(trade);
            stock.add(trade);
            var shop=Whereabouts.closest(duty.x(),duty.z(),tale.need());
            assertNotEquals(trade,tale.need());
            assertEquals(trade.ward(),tale.need().ward());
            assertEquals(tale.need(),shop.trade());
            assertEquals(shop,Lane.counter(shop.x(1),shop.z()));
        }
        assertEquals(2996,n);
        assertEquals(16,stock.size());
    }
    @Test void twoPersonalAnswersAndAnHonestSeat(){
        var list=SupperBook.EMPTY;
        var words=new HashSet<String>();
        for(var trade:Lane.Use.values()){
            var id=UUID.randomUUID();
            var here=BlockPos.ZERO;
            var name=trade.name();
            var seat=new SupperBook.Seat(trade.ordinal(),id,name,here,here,here,trade.ordinal()%2==0);
            var tale=seat.tale();
            assertTrue(words.add(tale.question()));
            for(boolean b:new boolean[]{true,false}){
                var end=tale.ending(b);
                assertTrue(words.add(end.answer()));
                assertTrue(words.add(end.news()));
                assertTrue(words.add(end.later()));
                assertNotEquals(net.minecraft.world.item.Items.AIR,end.present());
                assertTrue(end.count()>0);
            }
            assertSame(list,list.eat(trade,202));
            var plan=list.accept(seat);
            assertEquals(list,plan.decline());
            assertSame(plan,plan.accept(seat));
            assertSame(plan,plan.returnTo(UUID.randomUUID(),trade));
            var seated=plan.returnTo(id,trade);
            assertTrue(seated.knows(id));
            assertSame(seated,seated.returnTo(id,trade));
            assertSame(seated,seated.accept(seat));
            var ate=seated.eat(trade,202);
            assertEquals(trade.ordinal()%4==0,ate!=seated);
            assertSame(ate,ate.eat(trade,202));
            assertSame(ate,ate.eat(trade,0));
            assertNotSame(ate,ate.eat(trade,203));
            list=ate;
        }
        assertEquals(4,list.wards());
        assertEquals(0,SupperBook.EMPTY.wards());
        var codec=SupperBook.CODEC;
        var data=codec.encodeStart(JsonOps.INSTANCE,list).getOrThrow();
        assertEquals(list,codec.parse(JsonOps.INSTANCE,data).getOrThrow());
    }
}
