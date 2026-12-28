package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SecondHand.*;
import static org.junit.jupiter.api.Assertions.*;

class SecondHandTest {
    @Test void bothCrewsBeforeEitherKnot(){
        for(int a=0;a<=4;a++)for(int b=0;b<=4;b++){
            var n=NEW.record(-1,a).record(1,b);
            assertEquals(n,NEW.record(1,b).record(-1,a));
            assertEquals(a,n.north());assertEquals(b,n.south());
            assertEquals(a>=3 && b>=3,n.both());
            assertEquals(n,n.record(1,b-1).record(-1,a-1));
            assertEquals(n,n.record(0,4).record(-1,5));
            assertEquals(n,n.knot(3));
            for(int tie:new int[]{RED,BRASS}){
                var x=n.knot(tie);
                assertEquals(n.both(),x.worn());
                assertEquals(n.both(),x.answer().answered());
                assertFalse(x.rest(true).worn());
                assertEquals(x,x.rest(true).rest(false));
                assertEquals(x,x.knot(tie));
                assertEquals(x,read(x.ink()));
                assertEquals(0,x.award(x));
            }
        }
    }
    @Test void aBetterScoreAndOneMessageHome(){
        var n=NEW.record(-1,3).record(1,4);
        assertEquals(175,n.award(NEW));
        var perfect=n.record(-1,4);
        assertEquals(25,perfect.award(n));
        var red=perfect.knot(RED);
        assertEquals(150,red.award(perfect));
        var gold=red.knot(BRASS);
        assertEquals(0,gold.award(red));
        for(int i=1;i<=12;i++)for(int j=0;j<6;j++){
            int book=WatchLights.write(1<<j,i);
            var q=gold.answer().rest(true).deliver(book);
            boolean story=(i==4 || i==10) && j==3;
            assertEquals(story,q.letter());
            assertEquals(story?90:0,q.award(gold));
            assertEquals(story?200:240,q.rest());
            assertEquals(q,q.deliver(book));
            assertTrue(q.loose() && q.answered());
            assertEquals(q,read(q.ink()));
            assertEquals(NEW,NEW.deliver(book));
        }
    }
}