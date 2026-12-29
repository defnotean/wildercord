package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SillFolk;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CounterSoundTest {
    @Test void sharedCycleReachesEveryTradeAndStopsForCustomers(){
        var seen=EnumSet.noneOf(SillFolk.Job.class);
        for(var f:SillFolk.ALL){
            int n=0,wait=0;
            long start=4065687123L, last=start-1000;
            for(long t=start;t<start+2400;t++){
                String cue=CounterSound.at(f,t);
                if(f.attention(t)>.26){
                    wait++;
                    assertNull(cue);
                }
                if(cue==null)continue;
                n++;
                seen.add(f.job());
                assertTrue(t-last>=f.workPeriod());
                last=t;
                double c=f.workTime(t);
                switch(f.job()){
                    case TEA->assertTrue(Math.cos(4*c)<-.95);
                    case IRON,INK->assertTrue(Math.cos(3*c)<-.95);
                    case HORSE,DANCER->assertTrue(Math.sin(2*c)>.98);
                    case CASH->assertTrue(Math.cos(c)<-.999);
                    case FISH,CLOTH->assertTrue(Math.cos(c)>.999);
                    case MUSIC->assertTrue(Math.sin(3*c)<-.999);
                    default->assertFalse(cue.isBlank());
                }
            }
            assertTrue(wait>0 && n>5,f.name()+" missed work or greetings "+wait+" "+n);
        }
        assertEquals(EnumSet.allOf(SillFolk.Job.class),seen);
    }
}
