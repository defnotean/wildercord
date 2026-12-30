package dev.wildercord.folk;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.folk.Utterance.*;

class UtteranceTest {
    private static final UUID ACTOR=new UUID(10,9),A=new UUID(8,3),B=new UUID(8,4);
    private static Utterance line(long time,int volume){return new Utterance(11,ACTOR,12,13,time,"hua/finger",volume);}
    @Test void briefAsidesCannotCurtailTheVisitorsLastLine(){
        assertEquals(119,through(0,112));
        assertEquals(119,through(119,103));
        assertEquals(133,through(119,126));
    }
    @Test void privateWordsStayWithTheIntendedListener(){
        var n=line(100,PRIVATE);
        assertTrue(n.audience(A,A,35,true));
        assertFalse(n.audience(B,A,1,true));
        assertFalse(n.audience(A,A,6,false));
        assertFalse(n.audience(A,A,37,true));
        assertFalse(line(90,QUIET).audience(A,null,1,false));
        assertFalse(line(90,STREET).audience(A,null,91,false));
        assertTrue(line(90,STREET).audience(A,null,91,true));
        assertFalse(line(90,94).audience(A,null,0,true));
    }
    @Test void changingModeWithdrawsOnlyPrivateSpeech(){
        var secret=line(100,PRIVATE);
        assertTrue(secret.permits(12,false));
        assertFalse(secret.permits(12,true));
        assertFalse(secret.permits(14,false));
        assertFalse(secret.permits(14,true));
        for(int volume:new int[]{QUIET,STREET,CALL,STOP}){
            assertTrue(line(200,volume).permits(12,true));
            assertTrue(line(200,volume).permits(14,false));
        }
    }
    @Test void neverRestartDuplicateCuesOrRemoveAnUnrelatedPerformer(){
        var take=line(100,STREET);
        assertTrue(take.matches(ACTOR,11));
        assertFalse(take.matches(ACTOR,9));
        assertFalse(take.matches(B,11));
        assertFalse(take.supersedes(take));
        assertTrue(line(100,STOP).supersedes(take));
        assertFalse(line(100,STOP).supersedes(line(101,STREET)));
        assertTrue(take.reacts(12));assertTrue(take.reacts(13));assertFalse(take.reacts(15));
        assertTrue(take.viable(90,31));assertFalse(take.viable(8,31));assertFalse(take.viable(144,31));
    }
}
