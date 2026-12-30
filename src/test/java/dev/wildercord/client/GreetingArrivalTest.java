package dev.wildercord.client;

import org.junit.jupiter.api.Test;
import static dev.wildercord.client.GreetingArrival.*;
import static org.junit.jupiter.api.Assertions.*;

class GreetingArrivalTest {
    @Test void onlyARealNearbySpeakerCanOpen(){
        for(int tick=0;tick<10;tick++){
            assertEquals(WAIT,step(tick,true,true,false,false));
            assertEquals(SHOW,step(tick,true,true,true,true));
            assertEquals(DROP,step(tick,true,true,true,false));
            assertEquals(DROP,step(tick,false,true,true,true));
            assertEquals(DROP,step(tick,true,false,true,true));
        }
        assertEquals(DROP,step(10,true,true,false,false));
        assertEquals(SHOW,step(10,true,true,true,true));
        assertEquals(DROP,step(11,true,true,true,true));
        assertEquals(DROP,step(-1,true,true,true,true));
    }
}
