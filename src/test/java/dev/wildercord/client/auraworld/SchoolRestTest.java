package dev.wildercord.client.auraworld;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SchoolRestTest {
    @Test void entryHandsOffAtTheFirstBreathingFrame(){
        for(String rest:new String[]{"doze","vigil"}){
            var seat=new SchoolRest.Seat();
            var start=seat.pose(rest,0,400);
            assertEquals("doze".equals(rest)?"sit":"fold",start.clip());
            assertEquals(0,start.blend());
            assertEquals(.5F,seat.pose(rest,.5F,400.5).blend());
            assertEquals(.55F,seat.pose(rest,11,411).seconds());
            assertEquals(new SchoolRest.Frame(rest,0,1),seat.pose(rest,12,412));
            assertEquals(new SchoolRest.Frame(rest,2,1),seat.pose(rest,52,452));
            var late=new SchoolRest.Seat();
            assertEquals(seat.pose(rest,57,457),late.pose(rest,57,457));
        }
    }

    @Test void aPartialBendReversesOnlyAsFarAsItWent(){
        var seat=new SchoolRest.Seat();
        var half=seat.pose("doze",6,300);
        assertEquals(half,seat.pose("watch",0,300));
        assertEquals(.25F,seat.pose("watch",1,301).seconds());
        assertEquals(.2F,seat.pose("doze",0,302).seconds());
        assertEquals(half,seat.pose("doze",2,304));
        assertEquals(half,seat.pose("listen",0,304));
        assertEquals(.1F,seat.pose("listen",4,308).seconds());
        assertNull(seat.pose("listen",6,310));
    }

    @Test void aQuietExitCanBeInterruptedAndNeverFollowsAnUnseenActor(){
        var seat=new SchoolRest.Seat();
        seat.pose("vigil",36,300);
        assertEquals(new SchoolRest.Frame("fold",.6F,1),seat.pose("at_ease",0,301));
        assertNull(seat.pose("talk",1,302));
        assertNull(seat.pose("watch",0,399));
        var fresh=new SchoolRest.Seat();
        assertNull(fresh.pose(null,0,10));
        fresh.pose("vigil",25,100);
        assertNull(fresh.pose("idle",0,95));
        for(String clip:new String[]{"stalk","walk","form_ember","sleep","greet","draw"}){
            var other=new SchoolRest.Seat();
            other.pose("doze",23,11);
            assertNull(other.pose(clip,1,12));
        }
    }
}
