package dev.wildercord.wildlife;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LanternVisitTest {
    @Test void endsOnEitherClock(){
        var moth=new LanternVisit(UUID.randomUUID(),7901,12);
        for(int i=12000;i<=24000;i+=50){
            long day=12L*24000+i;
            assertEquals(i>=13000 && i<23000,moth.active(7900,day));
            assertFalse(moth.active(7901,day));
            assertFalse(moth.active(5209,day+24000L));
            assertFalse(moth.active(6100,day-24000L));
        }
    }
}
