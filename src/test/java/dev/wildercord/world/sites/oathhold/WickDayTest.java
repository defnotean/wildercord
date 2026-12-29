package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.WickDay.*;
import static org.junit.jupiter.api.Assertions.*;

class WickDayTest {
    static final UUID A=new UUID(1,7),L=new UUID(2,3),P=new UUID(9,18),Q=new UUID(9,19);
    static final BlockPos CITY=new BlockPos(918,81,-881);
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static WickDay discussion(boolean patient){
        return start(CITY,A,L,2146,81,patient).at(5,413);
    }
    private static WickDay reload(WickDay d){
        var json=CODEC.encodeStart(JsonOps.INSTANCE,d).getOrThrow();
        var result=CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
        assertEquals(d,result);
        return result;
    }
    @Test void onlyTheseNeighboursLeaveTheirWorkingRounds(){
        var pair=DockHand.ALL.stream().filter(SecondWick::actor).toList();
        assertEquals(2,pair.size());
        var diver=pair.getFirst();
        var lamp=pair.getLast();
        assertEquals("Leonid Grail",diver.name());
        assertEquals("Alix Cramm",lamp.name());
        assertEquals(DockHand.Job.DIVER,diver.job());
        assertEquals(DockHand.Job.LENS,lamp.job());
        assertEquals(-123,diver.post().lz());
        assertEquals(-123,lamp.post().lz());
        var d=discussion(true);
        assertEquals(CITY.offset(575,6,-124),SecondWick.lamp(d,575));
        assertEquals(CITY.offset(579,6,-124),SecondWick.lamp(d,579));
        for(var f:pair){
            var words=WharfVoice.words(f,0,0,0);
            assertEquals(List.of(1,2,3),words.menu().stream().map(c->c.next()).toList());
        }
    }

    @Test void oweTheListenerOnlyAndOnlyUntilTheTideTurns(){
        var first=start(CITY,A,L,2146,81,true);
        assertFalse(first.publicChoice(2146));
        assertSame(first,first.choose(PROMISE,P,2146,81));
        var d=discussion(true);
        assertTrue(d.publicChoice(2146));
        assertSame(d,d.choose(KEPT,P,2219,423));
        assertSame(d,d.choose(BLAME,LifeHistory.NONE,2219,423));
        assertSame(d,d.choose(99,P,2219,423));
        var one=reload(d.choose(PROMISE,P,2219,423));
        assertNotEquals(d.stamp(),one.stamp());
        assertSame(one,one.choose(GIFT,Q,2260,464));
        assertSame(one,one.choose(KEPT,Q,2261,465));
        assertTrue(one.owes(P,NOON+1199));
        assertFalse(one.owes(Q,NOON+1199));
        assertFalse(one.owes(P,NOON+1200));
        assertSame(one,one.choose(KEPT,P,NOON+1200,600));
        var done=reload(one.choose(KEPT,P,NOON+1199,599));
        assertSame(done,done.choose(KEPT,P,NOON+1199,599));
        assertEquals(CLEAN,done.settle(NOON+1200).result());
        assertSame(done,done.settle(100));
    }

    @Test void aSkippedWeekCanSettleWhoPaysButCannotMoveTheGoodsOrLightALamp(){
        for(int path:new int[]{OPEN,GIFT,PROMISE,UNPICK,BLAME}){
            for(boolean careful:new boolean[]{false,true}){
                var d=discussion(careful);
                if(path!=OPEN)d=d.choose(path,P,4120,585);
                var later=reload(d.settle(240000));
                assertEquals(switch(path){
                    case GIFT->CLEAN;
                    case UNPICK->HEM;
                    case PROMISE->MISSED;
                    case BLAME->TORN;
                    default->careful?HEM:TORN;
                },later.result());
                assertEquals(EMPTY,later.hand());
                assertEquals(0,later.light());
                assertEquals(SILENT,later.invitation());
                assertSame(later,later.flash(276000,601,true));
                assertSame(later,later.settle(600));
                assertSame(later,later.settle(540000));
                assertSame(later,later.choose(GIFT,Q,620,609));
            }
        }
    }

    @Test void aWitnessMustSeeEachFlashAndThePromiseCanBeMissed(){
        var d=discussion(true).choose(GIFT,P,2630,452).settle(27111).handling(PASSED,811).invite(INVITED);
        assertSame(d,d.answer(ACCEPT,Q));
        var promised=d.answer(ACCEPT,P);
        assertEquals(ACCEPT,promised.invitation());
        for(int mask=0;mask<4;mask++){
            var one=reload(promised.flash(35700,911,(mask&1)!=0));
            assertSame(one,one.flash(35699,932,true));
            assertSame(one,one.finish(951));
            var two=reload(one.flash(35800,1041,(mask&2)!=0));
            assertSame(two,two.finish(1040));
            var end=reload(two.finish(1041));
            assertEquals(mask,end.saw());
            assertEquals(mask==3?JOINED:ABSENT,end.invitation());
            assertSame(end,end.flash(58700,4600,true));
            assertSame(end,end.finish(4621));
        }
    }

    @Test void theLightCueHasPriorityOverTheHandoffAndAStalePose(){
        var closed=discussion(true).at(LAST,651);
        assertTrue(SecondWick.facingPartner(closed,560L<<6 | SecondWick.SPEAK,612));
        var d=closed.choose(GIFT,P,2489,711).settle(27440).handling(PASSED,918);
        long offer=876L<<6 | SecondWick.GIVE;
        long receipt=offer | SecondWick.RECEIVED;
        assertFalse(SecondWick.facingPartner(d,offer,900));
        assertTrue(SecondWick.facingPartner(d,receipt,900));
        assertFalse(SecondWick.facingPartner(d,receipt,918));
        var first=d.flash(35700,3425,true);
        var second=first.flash(35822,3568,true);
        for(var flash:List.of(first,second)){
            long action=(flash.next()-68)<<6 | SecondWick.RAISE;
            assertFalse(SecondWick.facingPartner(flash,action,flash.next()-41));
            assertFalse(SecondWick.facingPartner(flash,receipt,flash.next()-41));
        }
        var mended=second.finish(3571).handling(MENDED,3791);
        assertTrue(SecondWick.facingPartner(mended,3710L<<6 | SecondWick.SEW,3751));
        assertFalse(SecondWick.facingPartner(mended,3710L<<6 | SecondWick.SEW,3791));
    }

    @Test void oneApologyDoesNotMagicallyMendAPocket(){
        var d=discussion(false).choose(PROMISE,P,3788,577).settle(36000).handling(PASSED,812);
        assertTrue(d.broken());
        assertFalse(d.friends(P));
        assertSame(d,d.sorry(Q));
        var apology=reload(d.sorry(P));
        assertTrue(apology.apology());
        assertSame(apology,apology.sorry(P));
        assertFalse(apology.friends(P));
        assertFalse(apology.handling(MENDING,891).friends(P));
        var mended=reload(apology.handling(MENDED,1022));
        assertTrue(mended.friends(P));
        assertFalse(mended.friends(Q));
        assertEquals(MISSED,mended.result());
    }
}
