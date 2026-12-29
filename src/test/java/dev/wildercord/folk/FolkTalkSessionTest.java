package dev.wildercord.folk;

import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import java.util.UUID;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.folk.FolkTalk.Release.*;
import static dev.wildercord.folk.FolkTalk.Response.*;

class FolkTalkSessionTest {
    @org.junit.jupiter.api.BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static final UUID A=new UUID(7,1),B=new UUID(7,2),C=new UUID(7,3);
    private FolkTalk.Audience turn(long ticket){
        return new FolkTalk.Audience(ticket,42,C,Level.OVERWORLD,3000,"window/33",99,List.of(4,8,20));
    }
    @Test void theSameEntityAndOfferDoNotAuthorizeADifferentDeskOrStory(){
        var page=turn(301);
        assertTrue(page.accepts(301,0));
        assertEquals(ANSWER,page.response("window/33",99));
        assertEquals(WITHDRAW,page.response("window/36",99));
        assertEquals(REFRESH,page.response("window/33",100));
        assertEquals(WITHDRAW,page.response("street/33",99));
        assertEquals(WITHDRAW,page.response("street/33",100));
    }
    private FolkTalk.Say deliver(boolean first,Component words,List<Component> answers){
        var registry=RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        var b=new RegistryFriendlyByteBuf(Unpooled.buffer(),registry);
        try{
            var page=new FolkTalk.Say(42,304L,first,Component.empty(),words,answers,0);
            FolkTalk.Say.CODEC.encode(b,page);
            var decoded=FolkTalk.Say.CODEC.decode(b);
            assertFalse(b.isReadable());
            return decoded;
        }finally{b.release();}
    }
    @Test void anExpiredChoiceIsNotAttributedToTheVisitorAcrossTheLiveCodec(){
        var revision=FolkTalk.Page.catchUp();
        assertEquals(0,revision.remember());
        assertEquals(List.of(FolkTalk.INTRO),revision.menu().stream().map(FolkTalk.Choice::next).toList());
        var prompt=deliver(false,revision.words(),revision.menu().stream().map(FolkTalk.Choice::text).toList());
        assertFalse(prompt.first());
        assertFalse(prompt.acknowledgesReply());
        assertEquals("Catch me up.",prompt.answers().getFirst().getString());
        assertEquals("Things have changed since you asked.",prompt.words().getString());
        var sameWords=Component.literal(prompt.words().getString());
        assertFalse(deliver(true,sameWords,List.of()).acknowledgesReply());
        assertTrue(deliver(false,sameWords,List.of()).acknowledgesReply());
        assertTrue(deliver(false,Component.translatableWithFallback("town.story","All done."),List.of()).acknowledgesReply());
    }
    @Test void anOldLeaveCannotRemoveAReplacementOrASecondListener(){
        var room=new FolkTalk.Listeners();
        var prior=turn(300);
        var next=turn(301);
        var guest=turn(302);
        room.join(A,prior);
        room.join(B,guest);
        assertEquals(REPLACED,room.leave(B,prior));
        assertEquals(MISSING,room.leave(C,guest));
        assertEquals(OWN,room.leave(A,prior));
        assertEquals(MISSING,room.leave(A,prior));
        assertTrue(room.current(B,guest));
        room.join(A,next);
        assertEquals(REPLACED,room.leave(A,prior));
        assertEquals(REPLACED,room.leave(A,turn(301)));
        assertTrue(room.current(A,next));
        assertEquals(OWN,room.leave(B,guest));
        assertFalse(room.empty());
        assertEquals(OWN,room.leave(A,next));
        assertTrue(room.empty());
    }
    @Test void replacementAndInvalidationArePerSpeaker(){
        var east=new FolkTalk.Listeners();
        var west=new FolkTalk.Listeners();
        var first=turn(400);
        var second=turn(401);
        var other=turn(402);
        east.join(A,first);
        east.join(B,other);
        assertEquals(OWN,east.leave(A,first));
        west.join(A,second);
        assertEquals(MISSING,east.leave(A,first));
        assertEquals(REPLACED,west.leave(A,first));
        assertTrue(east.current(B,other));
        assertTrue(west.current(A,second));
    }
    @Test void reconnectBeforeOldDisconnectDoesNotReleaseTheNewSeat(){
        var room=new FolkTalk.Listeners();
        var old=turn(500);
        var fresh=turn(501);
        room.join(A,old);
        room.join(A,fresh);
        assertEquals(REPLACED,room.leave(A,old));
        assertTrue(room.current(A,fresh));
        assertEquals(OWN,room.leave(A,fresh));
        assertTrue(room.empty());
    }
    @Test void withdrawalTravelsOnlyToTheOriginalOwnerActorAndOffer(){
        for(long number:new long[]{Long.MIN_VALUE,-1,0,1,Long.MAX_VALUE}){
            var packet=new ConversationEnd(A,C,42,number);
            var bytes=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),null);
            try{
                ConversationEnd.CODEC.encode(bytes,packet);
                assertEquals(41,bytes.readableBytes());
                var end=ConversationEnd.CODEC.decode(bytes);
                assertEquals(packet,end);
                assertFalse(bytes.isReadable());
                assertTrue(end.matches(A,C,42,number));
                assertFalse(end.matches(B,C,42,number));
                assertFalse(end.matches(A,B,42,number));
                assertFalse(end.matches(A,C,43,number));
                assertFalse(end.matches(A,C,42,number+1));
            }finally{bytes.release();}
        }
    }
    @Test void leavingIsDistinctFromEveryLiveAnswerAndForeignOffersCannotSpendEither(){
        var page=turn(510);
        for(int index=-8;index<=9;index++){
            assertEquals(index>=-1 && index<3,page.accepts(510,index));
            assertFalse(page.accepts(509,index));
        }
        var empty=new FolkTalk.Audience(503,42,C,Level.OVERWORLD,3000,"window/33",99,List.of());
        assertTrue(empty.accepts(503,FolkTalk.CLOSE));
        assertFalse(empty.accepts(503,0));
    }
}
