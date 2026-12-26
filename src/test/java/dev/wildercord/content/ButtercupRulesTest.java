package dev.wildercord.content;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static dev.wildercord.content.Buttercup.*;
import static org.junit.jupiter.api.Assertions.*;

final class ButtercupRulesTest {
    @Test void repliesBelongToOneStageAndCannotRepeat(){
        assertSame(COLD,read(Set.of()));
        assertSame(AWAKE,COLD.next());
        assertSame(STANDING,AWAKE.next());
        assertSame(WELL,STANDING.next());
        assertSame(WELL,WELL.next());
        for(var step:values())for(var reply:values())
            assertEquals(step==reply && step!=WELL,step.matches(reply.offer()));
        assertSame(STANDING,read(Set.of(STANDING.mark(),AWAKE.mark())));
        assertSame(WELL,read(Set.of(STANDING.mark(),SacredPigQuest.DONE_TAG)));
        assertEquals(3,COLD.quantity);
    }

    @Test void promiseExpiresEvenAcrossNegativeTimeChanges(){
        UUID priest=new UUID(31,33),pig=new UUID(44,53);
        var vow=new Promise(priest,pig,AWAKE,700);
        assertTrue(vow.valid(priest,pig,AWAKE,1299));
        assertFalse(vow.valid(priest,pig,AWAKE,1300));
        assertFalse(vow.valid(priest,pig,AWAKE,699));
        assertFalse(vow.valid(pig,pig,AWAKE,701));
        assertFalse(vow.valid(priest,priest,AWAKE,701));
        assertFalse(vow.valid(priest,pig,STANDING,701));
        assertFalse(new Promise(priest,pig,WELL,701).valid(priest,pig,WELL,702));
    }
}
