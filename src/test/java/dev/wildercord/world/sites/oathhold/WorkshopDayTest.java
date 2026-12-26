package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static dev.wildercord.world.sites.oathhold.WorkshopDay.*;

class WorkshopDayTest {
    @Test void oneHonestCombination(){
        int wins=0;
        for(int g=0;g<5;g++)for(int i=0;i<5;i++){
            int n=g+5*i;
            assertEquals(g,gold(n));
            assertEquals(i,iron(n));
            assertEquals(3*g-5*i-1,difference(n));
            if(difference(n)==0){
                assertEquals(7,n);
                wins++;
            }
        }
        assertEquals(1,wins);
    }

    @Test void bothPansHaveAnIndependentReturn(){
        var d=idle(new BlockPos(2007,107,-1088));
        long now=12800284L;
        for(int j=0;j<=10;j++){
            assertEquals(j%5,gold(d.load()));
            var next=d.place(true,now);
            assertNotSame(next,d);
            assertSame(next,next.place(false,now+5));
            assertEquals(d.load(),next.before());
            assertEquals(0,iron(next.load()));
            now+=6;
            d=next;
        }
        for(int j=0;j<=5;j++){
            var next=d.place(false,now);
            assertEquals(1,gold(next.load()));
            assertEquals((j+1)%5,iron(next.load()));
            d=next;
            now+=6;
        }
    }

    @Test void aVisitorCanReadTheVerdictBeforeTheNextWeighing(){
        var o=new BlockPos(-43693,90,18419);
        long t=999930L;
        var a=idle(o);
        var verdict=a.place(false,t-19).place(true,t-6).place(true,t);
        assertEquals(7,verdict.load());
        assertEquals(6,verdict.before());
        assertEquals(o,verdict.origin());
        assertSame(verdict,verdict.place(true,t+79));
        assertEquals(5,verdict.place(false,t+80).load());
        assertEquals(7,verdict.display(t+599));
        assertEquals(0,verdict.display(t+600));
        assertEquals(0,verdict.place(true,t+600).before());
        assertTrue(verdict.expired(t+600));
        assertFalse(verdict.expired(t+599));
        assertEquals(0,a.display(t+14));
        assertEquals(0,verdict.display(t-1));
    }
}
