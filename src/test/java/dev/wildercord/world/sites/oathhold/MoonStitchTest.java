package dev.wildercord.world.sites.oathhold;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.MoonStitch.*;
import static org.junit.jupiter.api.Assertions.*;

class MoonStitchTest {
    private static final UUID FINDER=new UUID(71,34), FRIEND=new UUID(71,42),
        REQUEST=new UUID(9,3), OTHER=new UUID(9,4);
    private static final MoonStitch SCALE=foundBy(FINDER,1900);
    private static MoonStitch kept(MoonStitch data){
        assertTrue(data.valid(),data::toString);
        var out=MoonStitch.CODEC.encodeStart(JsonOps.INSTANCE,data).getOrThrow();
        var copy=MoonStitch.CODEC.parse(JsonOps.INSTANCE,out).getOrThrow();
        assertEquals(data,copy);
        return copy;
    }
    @Test void permissionAndTheObjectStaySeparate(){
        var gift=kept(SCALE.toldBy(FRIEND).offer(REQUEST,PROMISE,2090));
        assertEquals(PROMISE,gift.plan());
        assertSame(gift,gift.offer(OTHER,SLEEVE,2101));
        assertSame(gift,gift.paid(OTHER,2102));
        assertSame(gift,gift.paid(REQUEST,2089));
        assertSame(gift,gift.paid(REQUEST,30000));
        assertSame(gift,gift.show(FINDER));
        var paid=kept(gift.paid(REQUEST,29999));
        assertEquals(PAID,paid.plan());
        assertSame(paid,paid.paid(REQUEST,29999));
        assertSame(paid,paid.settle(30598,80,60));
        var worn=kept(paid.settle(30599,80,60));
        assertEquals(BLUE,worn.wear());
        assertFalse(worn.shown());
        assertSame(worn,worn.show(FRIEND));
        var seen=kept(worn.show(FINDER));
        assertTrue(seen.shown());
        assertSame(seen,seen.show(FINDER));
        assertSame(seen,seen.settle(1400,20,90));
        assertSame(seen,seen.apologise(REQUEST));
    }
    @Test void afterDaysAwayOnlyOnePersonCanApologise(){
        var deal=kept(SCALE.offer(REQUEST,PROMISE,22389));
        assertSame(deal,deal.settle(-23950,0,0));
        assertSame(deal,deal.settle(29999,20,59));
        var missed=kept(deal.settle(6000000,20,59));
        assertEquals(MISSED,missed.plan());
        assertEquals(SLEEVE,missed.wear());
        assertSame(missed,missed.paid(REQUEST,25000));
        assertSame(missed,missed.settle(-24000,99,0));
        assertSame(missed,missed.apologise(OTHER));
        var repaired=kept(missed.show(FINDER).apologise(REQUEST));
        assertTrue(repaired.shown());
        assertEquals(SORRY,repaired.plan());
        assertSame(repaired,repaired.apologise(REQUEST));
        assertEquals(SLEEVE,repaired.wear());
    }
    @Test void elvaMayMakeHerOwnChoice(){
        assertEquals(BRAID,kept(SCALE.settle(24000,75,25)).wear());
        assertEquals(SLEEVE,kept(SCALE.settle(93000,25,75)).wear());
        assertSame(SCALE,SCALE.settle(23999,1,1));
        assertSame(SCALE,SCALE.offer(OTHER,SLEEVE,24000));
        for(int method:new int[]{SLEEVE,BRAID}){
            var input=kept(SCALE.offer(OTHER,method,23999));
            var decision=kept(input.settle(24000,64,45));
            assertEquals(method,decision.wear());
            assertTrue(decision.personal(OTHER));
            assertFalse(decision.personal(REQUEST));
        }
        assertEquals(6000,foundBy(FINDER,-19).noon());
    }
    @Test void rejectCorruptOrConflictingValues(){
        assertFalse(foundBy(LifeHistory.NONE,121).valid());
        assertFalse(foundBy(FINDER,Long.MAX_VALUE).valid());
        assertSame(SCALE,SCALE.offer(FINDER,PROMISE,2123));
        assertSame(SCALE,SCALE.offer(REQUEST,MISSED,2123));
        assertSame(SCALE,SCALE.offer(LifeHistory.NONE,BRAID,2123));
        assertSame(SCALE,SCALE.offer(REQUEST,BRAID,1723));
        JsonObject bad=MoonStitch.CODEC.encodeStart(JsonOps.INSTANCE,SCALE).getOrThrow().getAsJsonObject();
        bad.addProperty("wear",BLUE);
        assertFalse(MoonStitch.CODEC.parse(JsonOps.INSTANCE,bad).getOrThrow().valid());
        bad.addProperty("plan",42);
        assertTrue(MoonStitch.CODEC.parse(JsonOps.INSTANCE,bad).isError());
    }
}
