package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SectGatherTest {
    @Test void allStudentsTakeAllFourWatchesExactlyOnce(){
        for(int home:new int[]{0,12817,9248372,-5142137,Integer.MAX_VALUE,Integer.MIN_VALUE}){
            var cycle=new HashSet<String>();
            for(int day=-1;day<15;day++){
                var jobs=new HashSet<SectErrand>();
                for(var person:SectCast.ROLL){
                    var job=SectErrand.duty(person,day,home);
                    if(job==SectErrand.NONE)continue;
                    assertTrue(person.rank.sword());
                    assertTrue(jobs.add(job));
                    assertTrue(cycle.add(person.name()+"/"+job));
                    assertEquals(job,SectErrand.duty(person,day+16,home));
                    assertNotEquals(job,SectErrand.duty(person,day+1,home));
                }
                assertEquals(4,jobs.size());
            }
            assertEquals(64,cycle.size());
        }
    }
}
