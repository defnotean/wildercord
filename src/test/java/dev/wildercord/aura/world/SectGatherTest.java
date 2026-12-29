package dev.wildercord.aura.world;

import java.util.HashSet;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SectGatherTest {
    @Test void aFarCornerIsOutsideRodReachButAnOpenRunCanBringItIn(){
        var hook=new Vec3(29.5,174.5,-25.5);
        var rod=new Vec3(29.5,175,-23.5);
        var fish=new Vec3(25.21,173.25,-27.8);
        assertFalse(PondLine.close(rod.distanceToSqr(fish),fish.distanceToSqr(hook)));
        assertTrue(PondLine.wet(fish,hook,p->p.getY()==173 || p.getY()==174));
        assertFalse(PondLine.wet(fish,hook,p->p.getX()!=27));
        assertFalse(PondLine.wet(hook.add(6.26,0,0),hook,p->true));
        assertFalse(PondLine.close(38.01,.01));
        assertFalse(PondLine.close(12,2.26));
        for(int i=0;i<64;i++){
            var tug=PondLine.draw(fish,hook);
            assertTrue(tug.length()<=.118001);
            var next=fish.add(tug);
            assertTrue(next.distanceTo(hook)<fish.distanceTo(hook));
            fish=next;
        }
        assertTrue(PondLine.close(rod.distanceToSqr(fish),fish.distanceToSqr(hook)));
        assertEquals(Vec3.ZERO,PondLine.draw(hook,hook));
    }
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
