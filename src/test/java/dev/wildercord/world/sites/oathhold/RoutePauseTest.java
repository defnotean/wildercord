package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RoutePause.CLEAR;
import static org.junit.jupiter.api.Assertions.*;

class RoutePauseTest {
    @Test void anImpassablePantryDoesNotCancelTheNightOrTheMorning(){
        var first=CLEAR.blocked(3,false,false,100);
        assertTrue(first.waitHere(3,3,166));
        assertFalse(first.waitHere(3,3,167));
        assertFalse(first.waitHere(3,1,101));
        var twice=first.blocked(3,false,false,181);
        assertFalse(twice.turnBack(3));
        assertTrue(twice.waitHere(3,3,293));
        assertFalse(twice.waitHere(3,3,294));
        var third=twice.blocked(3,false,false,300);
        assertTrue(third.turnBack(3));
        assertFalse(third.waitHere(3,3,301));
        assertFalse(third.turnBack(1));
        var home=third.home(500);
        assertTrue(home.waitHere(0,3,501));
        assertFalse(home.waitHere(0,1,501));
        assertSame(CLEAR,home.depart(1,501));
        assertSame(CLEAR,home.depart(2,502));
        assertFalse(home.waitHere(0,3,1500));
        assertSame(CLEAR,home.depart(3,1500));
    }

    @Test void aBlockOnTheWayBackKeepsThePersonReturningUntilThePost(){
        var reverse=CLEAR.blocked(3,true,false,107);
        assertTrue(reverse.turnBack(3));
        assertTrue(reverse.waitHere(3,1,128));
        assertFalse(reverse.waitHere(3,1,176));
        for(int i=1;i<20;i++)reverse=reverse.blocked(3,true,false,107+i*500);
        assertEquals(10,reverse.misses());
        assertTrue(reverse.turnBack(3));
        assertSame(CLEAR,reverse.home(11000));
        assertFalse(reverse.home(11000).waitHere(0,3,11001));
    }

    @Test void unloadedChunksDoNotAccuseAStreetOfBeingBlocked(){
        var state=CLEAR;
        for(int i=0;i<28;i++){
            long t=i*190;
            state=state.blocked(5,false,true,t);
            assertFalse(state.turnBack(5));
            assertTrue(state.waitHere(5,5,t+183));
            assertFalse(state.waitHere(5,2,t+12));
            assertFalse(state.waitHere(5,5,t+184));
        }
        assertEquals(0,state.misses());
        assertEquals(1,state.blocked(5,false,false,6100).misses());
    }

    @Test void allFiveStreetsKeepIndependentAttempts(){
        for(int i=1;i<=5;i++){
            var stuck=CLEAR.blocked(i,false,false,100).blocked(i,false,false,200);
            for(int j=1;j<=5;j++){
                var next=stuck.blocked(j,false,false,400);
                assertEquals(i==j?3:1,next.misses());
                assertEquals(i==j,next.turnBack(j));
            }
            assertSame(CLEAR,stuck.depart(i,4600));
            assertSame(CLEAR,stuck.home(321));
        }
    }
}
