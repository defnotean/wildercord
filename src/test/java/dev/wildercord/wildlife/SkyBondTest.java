package dev.wildercord.wildlife;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.FamiliarGround;
import dev.wildercord.folk.FoxFriend;
import dev.wildercord.folk.LifeHistory;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class SkyBondTest {
    private final UUID keeper=new UUID(72,815),original=new UUID(30,319),next=new UUID(29,78);
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private LifeHistory book(LifeHistory.Event kind){
        return LifeHistory.EMPTY.learn(original,new LifeHistory.Memory(keeper,LifeHistory.NONE,
                kind,"open_sky",new BlockPos(31,151,-75),415,0));
    }
    private SkyBond first(){return new SkyBond(keeper,original,original,book(MET),Optional.empty());}
    @Test void thePersonWhoCalledAndTheCurrentBodyMustBothMatch(){
        var before=first();
        var called=before.called(next);
        assertTrue(before.active(keeper,original));
        assertFalse(called.active(keeper,original));
        assertFalse(called.active(original,next));
        assertTrue(called.active(keeper,next));
        assertEquals(original,called.first());
        assertEquals(book(MET),called.history());
    }
    @Test void oldRoutesStayWithTheirRider(){
        var before=first();
        var route=new FamiliarGround(80,53,24,70,Optional.empty(),Optional.empty(),Optional.empty(),
                keeper,keeper,"",4,79,40,keeper);
        var nextTrip=before.landed(route).learn(book(TRIP)).called(next);
        var wire=SkyBond.CODEC.encodeStart(JsonOps.INSTANCE,nextTrip).getOrThrow();
        assertEquals(nextTrip,SkyBond.CODEC.parse(JsonOps.INSTANCE,wire).getOrThrow());
        assertEquals(0,before.attention());
        assertTrue(nextTrip.attention()>.4);
        for(long t=0;t<250;t++){
            assertEquals(before.hover(t,0),nextTrip.hover(t,0));
            assertTrue(Math.abs(nextTrip.hover(t,nextTrip.attention()))<=Math.abs(nextTrip.hover(t,0)));
            assertTrue(Math.abs(nextTrip.hover(t,0))<.0051);
        }
    }
    @Test void aSeatedFoxLooksUpForAWholeBeatThenRests(){
        long began=(1L<<36)+7;
        assertFalse(FoxFriend.tilt(original,began,-1));
        assertFalse(FoxFriend.tilt(original,began-1,began));
        for(int t=0;t<25;t++)assertTrue(FoxFriend.tilt(original,began+t,began));
        assertFalse(FoxFriend.tilt(original,began+36,began));
        assertFalse(FoxFriend.tilt(original,began+200,began));
    }
    @Test void foxRecognizesFishWithoutForgettingHarm(){
        var fed=book(FED);
        var after=fed.toward(original,keeper,600);
        assertTrue(FoxFriend.attentive(60,after,false));
        assertFalse(FoxFriend.attentive(6,after,false));
        assertTrue(FoxFriend.attentive(6,after,true));
        assertFalse(FoxFriend.attentive(96,book(HARM).toward(original,keeper,600),true));
        assertFalse(FoxFriend.attentive(96,fed.toward(original,next,600),true));
    }
}
