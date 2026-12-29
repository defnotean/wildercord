package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SecondLantern.*;
import static org.junit.jupiter.api.Assertions.*;

class SecondLanternTest {
    @Test void aCrossingIsMoreThanASingleJumpOrStandingAtTheLamp(){
        assertFalse(stride(null,Vec3.ZERO));
        assertFalse(stride(Vec3.ZERO,new Vec3(0,0,.066)));
        assertFalse(stride(Vec3.ZERO,new Vec3(4,0,0)));
        assertTrue(stride(Vec3.ZERO,new Vec3(0,0,.52)));
        var a=new Round(UUID.randomUUID(),990,150,150,WALK,BlockPos.ZERO,UUID.randomUUID(),QUIET,0);
        assertFalse(a.arrived(BlockPos.ZERO.north(9)));
        var b=a.walk(206,20);
        assertFalse(b.arrived(BlockPos.ZERO.east(4)));
        assertTrue(b.arrived(BlockPos.ZERO.north(5)));
        assertFalse(b.holds(207));
    }
    @Test void anInvitationHasTimeToBeReadButTheKnightDoesNotWaitForAnAbsentGuest(){
        var a=new Round(UUID.randomUUID(),500,110,110,OFFER,BlockPos.ZERO,UUID.randomUUID(),QUIET,0);
        assertTrue(a.awaitsAnswer(200,15,true));
        assertTrue(a.awaitsAnswer(242,25,true));
        assertFalse(a.awaitsAnswer(243,12,true));
        assertFalse(a.awaitsAnswer(204,26,true));
        assertFalse(a.awaitsAnswer(210,15,false));
        assertFalse(a.then(WALK,118,BlockPos.ZERO,a.witness(),QUIET).awaitsAnswer(130,9,true));
    }
    @Test void onlyThePromisedFollowUpCounts(){
        var k=UUID.randomUUID();
        var w=UUID.randomUUID();
        var event=dev.wildercord.folk.LifeHistory.Event.PROMISE;
        var p=new dev.wildercord.folk.LifeHistory.Memory(w,k,event,"watch_loaf",BlockPos.ZERO,160,0);
        var book=dev.wildercord.folk.LifeHistory.EMPTY.learn(k,p);
        assertFalse(Check.owed(book,p,355));
        assertTrue(Check.owed(book,p,356));
        var fulfilled=book.learn(k,new dev.wildercord.folk.LifeHistory.Memory(w,k,
            dev.wildercord.folk.LifeHistory.Event.KEPT,"watch_checked",BlockPos.ZERO,490,0));
        assertFalse(Check.owed(fulfilled,p,512));
    }
    @Test void aLateAnswerCannotHoldTheBeat(){
        var a=new Round(UUID.randomUUID(),590,114,320,ASK,BlockPos.ZERO,UUID.randomUUID(),INJURY,99);
        assertTrue(a.holds(353));
        assertFalse(a.holds(354));
        assertFalse(a.current(315));
        var b=a.then(RETURN_WORD,351,BlockPos.ZERO,a.witness(),HELPED);
        assertEquals(a.guest(),b.guest());
        assertEquals(0,b.paced());
        assertTrue(b.holds(381));
        assertFalse(b.holds(590));
        assertFalse(b.current(586));
        assertEquals(160,b.walk(354,200).paced());
    }
}
