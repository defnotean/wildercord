package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.PennyPost.*;
import static org.junit.jupiter.api.Assertions.*;

class TwoTicketsTest {
    @Test void bothNotesHaveToBeHeard(){
        for(int i=0;i<5;i++)for(int j=0;j<5;j++){
            assertEquals(0,lesson(0,i,i));
            int first=lesson(VIEW|TICKET|LESSON,i,j);
            assertEquals(1,tapped(first));
            assertEquals(0,first&CRACK);
            assertEquals(first,lesson(first,i,j));
            assertEquals(first,lesson(first,5,j));
            for(int k=0;k<5;k++){
                int next=lesson(first,k,j);
                assertEquals(i!=k && (k==j || i==j),(next&CRACK)!=0);
                assertEquals(VIEW|TICKET|LESSON,next&7);
            }
        }
    }

    @Test void noFixedCupAndNoImpossibleBooth(){
        int a=0,b=0;
        for(int i=0;i<300;i++){
            var id=new UUID(-9125931L*i,0xa716a909ddde3102L-i);
            int k=cracked(id),seat=table(id);
            assertTrue(k>=0 && k<=4);
            assertTrue(seat>=0 && seat<=3);
            a|=1<<k;b|=1<<seat;
        }
        assertEquals(31,a);
        assertEquals(15,b);
    }

    @Test void reserveASeatOnlyForTheFirstVisitWithAri(){
        assertEquals(0,choose(0,true));
        for(boolean bell:new boolean[]{true,false}){
            int n=choose(RING,bell);
            assertTrue(invited(n));
            assertEquals(bell,(n&LOUD)!=0);
            assertEquals(n,choose(n,!bell));
            assertFalse(invited(n|HOUR));
        }
    }
}
