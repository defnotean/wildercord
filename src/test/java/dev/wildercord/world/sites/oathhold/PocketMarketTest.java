package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.PocketMarket.*;
import static org.junit.jupiter.api.Assertions.*;

class PocketMarketTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void realDeliveryAndSettledStoryBothRequired(){
        PocketMarket book=CLOSED;
        for(var r:BarrowFolk.ALL)if(r.seller()){
            var f=source(r);
            assertEquals(r.cargo(),f.shop());
            assertSame(r,f.cart());
            assertSame(book,book.accept(f,0,true));
            assertSame(book,book.accept(f,3,true));
            assertSame(book,book.accept(f,1,false));
            assertSame(book,book.accept(f.runner(),2,true));
            var old=book;
            book=book.accept(f,1,true);
            assertEquals(old.count()+1,book.count());
            assertSame(f,book.maker());
            for(int i=0;i<4;i++){
                var other=YardHand.get(r.block()*8+i*2+1);
                assertNotNull(book.byTrade(other.shop()));
                assertSame(other,book.accept(other,2,false).maker());
                assertEquals(book.count(),book.accept(other,2,false).count());
            }
        }
        assertEquals(31,book.count());
        assertNull(book.byTrade(16));assertNull(book.byTrade(-1));
        for(int n=0;n<16;n++){
            assertEquals(3,book.rank(n/4));
            assertEquals(n,book.byTrade(n).shop());
        }
        var value=CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        assertEquals(book,CODEC.parse(JsonOps.INSTANCE,value).getOrThrow());
    }
    @Test void guestsShareOneClockAcrossTablesAndSaves(){
        var used=CLOSED.served(900);
        assertEquals(24000,used.waitTicks(900));
        assertSame(used,used.served(24899));
        var q=used.accept(YardHand.get(1),1,true);
        assertEquals(1,q.waitTicks(24899));
        assertEquals(48900,q.served(24900).next());
        assertNull(new PocketMarket(4,7,-14).maker());
        assertNull(new PocketMarket(1,-2,-14).maker());
        assertNull(new PocketMarket(1,125,0).maker());
        assertNull(CLOSED.display(BlockPos.ZERO,1,3,1));
    }
    @Test void bothOutcomesShowAtTheSameTable(){
        var at=new BlockPos(-19741,70,-25215);
        var goods=new HashSet<>();
        for(var f:YardHand.ALL)if(f.maker()){
            var q=CLOSED.accept(f,1,true);
            // ItemStack needs bound registry components. The native trip
            // selects the sixteen actual stacks, including the mana crystal.
            goods.add(java.util.Objects.requireNonNull(sample(f.shop())));
            assertTrue(amount(f.shop(),1)>0 && amount(f.shop(),3)<=5);
            assertNull(q.display(at,11,2,0));
            for(int side=1;side<=2;side++){
                var s=q.display(at,11,2,side);
                assertEquals(f.shop(),s.shop());
                assertEquals(f.lot()%4,s.trim());
                assertEquals(side-1,s.colour());
                assertEquals(1,s.rank());
                assertEquals(2,s.face());
                assertTrue(s.open(11));
                assertFalse(s.open(10));
                assertFalse(s.open(1211));
                assertEquals(at,s.at());
            }
        }
        assertEquals(16,goods.size());
    }
    @Test void bothEndsOfTheWalkKnowWhoTookTheGift(){
        for(var f:YardHand.ALL)for(int side=0;side<=3;side++){
            var page=YardVoice.words(f,0,side,false,true,false);
            assertTrue(page.menu().size()<=4);
            boolean gift=BarrowBook.delivered(side);
            assertEquals(gift && f.maker(),page.menu().stream().anyMatch(q->q.next()==4));
            if(gift)assertEquals(YardTales.order(f.block(),side),YardVoice.words(f,3,side,false,true,false).words().getString());
        }
    }
}
