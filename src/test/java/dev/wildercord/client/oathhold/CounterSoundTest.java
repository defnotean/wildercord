package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SillFolk;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CounterSoundTest {
    @Test void eachVisibleWorkPassGetsOneChanceAndTheIdleGetsNone(){
        for(var role:dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.values()){
            for(int id:new int[]{1,192,5015}){
                double length=dev.wildercord.world.sites.oathhold.CityDress.seconds(role);
                int hits=0;
                for(int tick=0;tick<4800;tick++){
                    if(!CounterSound.working(role,tick,id,0))continue;
                    double t=(tick+Math.floorMod(id*71,239))/20.%(length+2.9F);
                    assertTrue(t>.25 && t<length-.25);
                    assertFalse(CounterSound.working(role,tick+1,id,0));
                    hits++;
                }
                assertEquals(240/(length+2.9F),hits,1,role.name());
            }
        }
        assertTrue(CounterSound.cooldown("house_file")>72);
    }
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
