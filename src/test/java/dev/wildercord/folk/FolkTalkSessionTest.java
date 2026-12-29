package dev.wildercord.folk;

import java.util.List;
import java.util.UUID;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.folk.FolkTalk.Release.*;

class FolkTalkSessionTest {
    @org.junit.jupiter.api.BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static final UUID A=new UUID(7,1),B=new UUID(7,2),C=new UUID(7,3);
    private FolkTalk.Audience turn(long ticket){
        return new FolkTalk.Audience(ticket,42,C,Level.OVERWORLD,3000,99,List.of(4,8,20));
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
    @Test void leavingIsDistinctFromEveryLiveAnswerAndForeignOffersCannotSpendEither(){
        var page=turn(510);
        for(int index=-8;index<=9;index++){
            assertEquals(index>=-1 && index<3,page.accepts(510,index));
            assertFalse(page.accepts(509,index));
        }
        var empty=new FolkTalk.Audience(503,42,C,Level.OVERWORLD,3000,99,List.of());
        assertTrue(empty.accepts(503,FolkTalk.CLOSE));
        assertFalse(empty.accepts(503,0));
    }
}
