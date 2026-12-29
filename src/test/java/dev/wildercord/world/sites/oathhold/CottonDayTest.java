package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.CottonDay.*;

class CottonDayTest {
    private static final UUID A=new UUID(10,500),B=new UUID(375,4);
    private static CottonDay start(){return CottonDay.start(new BlockPos(-384,65,5231),8300,333).advance(WAIT,371,212);}
    private static CottonDay save(CottonDay d){
        return CODEC.parse(JsonOps.INSTANCE,CODEC.encodeStart(JsonOps.INSTANCE,d).getOrThrow()).getOrThrow();
    }
    @Test void firstPromiseOwnsTheOfferAndOnlyActualDeliveryFulfilsIt(){
        var d=start().choose(PROMISE,A,8401,411);
        assertSame(d,d.choose(STRING,B,8402,412));
        assertSame(d,d.choose(DELIVERED,B,24000,413));
        assertTrue(d.owe(A,25000));assertFalse(d.owe(B,25000));
        assertTrue(d.timeOff(24300));assertFalse(d.timeOff(35500));
        var delivered=save(d).choose(DELIVERED,A,25300,815);
        assertSame(delivered,delivered.choose(DELIVERED,A,25400,915));
        assertEquals(GRANTED,save(delivered).resolve(30001,1001).outcome());
        assertEquals(BROKEN,d.resolve(30001,1001).outcome());
    }
    @Test void everyRouteIncludingSilenceIsResumableAndRollbackNeverPaysTwice(){
        for(int i=NONE;i<=ADVICE;i++){
            var x=start().choose(i,A,8500,411);
            var y=save(x.resolve(11*24000,10414));
            assertEquals(new int[]{UNPICKED,GRANTED,BROKEN,BROKEN,CLOSED,PRIVATE,CORRECTED}[i],y.outcome());
            assertSame(y,y.resolve(1188,10844));
            assertEquals(y,y.choose(STRING,B,17353,10847));
            assertEquals(y,y.resolve(94*24000,11551));
            assertFalse(y.onStage(11551));
        }
    }
    @Test void theDayCanOnlyBeHeardFromTheRightPerformer(){
        for(var s:SCRIPT){
            var voice=dev.wildercord.folk.Speech.get(s);
            assertNotNull(voice);
            assertEquals(voice.speaker(),SillFolk.get(role(s)).name());
        }
        var a=save(start().tell(11));
        assertTrue(a.knows(11));assertFalse(a.knows(10));assertFalse(a.knows(12));
    }
}
