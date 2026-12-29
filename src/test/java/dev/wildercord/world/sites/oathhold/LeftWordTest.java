package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class LeftWordTest {
    private static final UUID HELPER=new UUID(421,1),OWNER=new UUID(121,2),GUEST=new UUID(111,3),OTHER=new UUID(971,4);
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private LifeHistory.Memory note(String subject,LifeHistory.Event event,UUID witness,long when){
        return new LifeHistory.Memory(GUEST,witness,event,subject,BlockPos.ZERO,when,0);
    }
    @Test void twoVisitorsCannotReplaceOneAnothersMessage(){
        var call=new LeftWord();
        assertEquals(LeftWord.Result.ACCEPTED,call.take(GUEST));
        assertEquals(LeftWord.Result.ALREADY,call.take(GUEST));
        assertEquals(LeftWord.Result.FULL,call.take(OTHER));
        assertEquals(LeftWord.Result.ALREADY,call.take(GUEST));
        assertNull(LeftWord.waiting(LifeHistory.EMPTY,GUEST,232));
        assertFalse(LeftWord.close(12,true,true));
        assertFalse(LeftWord.close(1,false,true));
        assertFalse(LeftWord.close(3,true,false));
        assertTrue(LeftWord.close(2.4,true,true));
    }
    @Test void onlyThePersonWhoCalledGetsTheReplyAfterReopen(){
        var note=note(LeftWord.subject("Gideon Bram Nightingale",true),RUMOUR,HELPER,551);
        var h=LifeHistory.EMPTY.learn(OWNER,note);
        var encoded=LifeHistory.CODEC.encodeStart(JsonOps.INSTANCE,h).getOrThrow();
        var restored=LifeHistory.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow();
        assertNull(LeftWord.waiting(restored,OTHER,824));
        assertNull(LeftWord.waiting(restored,GUEST,523));
        assertNull(LeftWord.waiting(restored,GUEST,551+8*CityHours.DAY));
        var found=LeftWord.waiting(restored,GUEST,551+3*CityHours.DAY);
        assertEquals(note,found);
        assertTrue(LeftWord.greeting(found).contains("Gideon said"));
        assertTrue(LeftWord.answer(found).contains("lunch"));
        var met=restored.learn(OWNER,note("in the street",MET,LifeHistory.NONE,900));
        assertEquals(found,LeftWord.waiting(met,GUEST,933));
        var checked=met.learn(OWNER,note(LeftWord.CHECKED,SHARED,LifeHistory.NONE,1033));
        assertNull(LeftWord.waiting(checked,GUEST,1211));
    }
    @Test void aDifferentStoryOrAnUnknownSourceCannotTriggerTheReply(){
        var h=LifeHistory.EMPTY.learn(OWNER,note("at the shore",RUMOUR,HELPER,85));
        assertNull(LeftWord.waiting(h,GUEST,86));
        var label=LeftWord.subject("Clara",false);
        var anonymous=LifeHistory.EMPTY.learn(OWNER,note(label,RUMOUR,LifeHistory.NONE,129));
        assertNull(LeftWord.waiting(anonymous,GUEST,195));
        var received=h.learn(OWNER,note(label,RUMOUR,HELPER,221));
        assertTrue(LeftWord.answer(LeftWord.waiting(received,GUEST,258)).contains("rest"));
    }
}
