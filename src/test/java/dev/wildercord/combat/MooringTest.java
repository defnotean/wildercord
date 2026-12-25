package dev.wildercord.combat;

import dev.wildercord.world.cartographer.CartographerRules;
import dev.wildercord.world.cartographer.Survey;
import dev.wildercord.world.ferryman.FerrymanRules;
import dev.wildercord.world.ferryman.Passage;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MooringTest {
    @Test void theMarksMatchTheFirstContactAndTheSecondComesLater() {
        var names=new HashSet<String>();
        int count=0;
        for(int move=1;move<=3;move++)for(boolean hot:List.of(false,true)){
            for(var plan:List.of(Survey.animation(move,hot),Passage.animation(move,hot))){
                assertTrue(names.add(plan.clip()));
                assertEquals(hot?3:2,plan.beats().size());
                int at=0;
                for(var beat:plan.beats()){
                    at+=beat.warning();
                    assertTrue(beat.warning()>=14);
                    assertNotNull(beat.omen());
                    assertEquals(beat.pose(),plan.clip(at));
                    assertEquals(1F,plan.clipTime(at));
                    assertEquals(1F,plan.weight(at));
                    count++;
                }
            }
            float yaw=.56F;
            var a=Survey.trace(move,hot,yaw,6,-3,hot).beats().getFirst().field();
            var b=Passage.trace(move,hot,yaw,6,-3,-4,2,hot,hot).beats().getFirst().field();
            for(double x=-13.875;x<14;x+=.25)for(double z=-13.875;z<14;z+=.25){
                assertEquals(CartographerRules.hits(move,x,0,z,yaw,6,-3,hot),a.hits(-x,z,0,false));
                assertEquals(FerrymanRules.hits(move,x,0,z,yaw,6,-3,-4,2,hot,hot),b.hits(-x,z,0,false));
            }
        }
        assertEquals(30,count);
    }
    @Test void bearingsTurnAndTheReturnCanBeDucked(){
        var moves=Survey.trace(1,false,0,0,4,false).beats();
        assertTrue(moves.getFirst().field().hits(0,5,0,false));
        assertFalse(moves.getFirst().field().hits(4,2.35,0,false));
        assertTrue(moves.getLast().field().hits(4,2.35,0,false));
        assertFalse(moves.getLast().field().hits(4,2.35,0,true));
        assertFalse(moves.getLast().field().hits(0,5,0,false));
    }
    @Test void bothAnchorsHaulAndTheFerryWakeCanBeJumped() {
        var pair=Passage.trace(2,true,0,8,-4,-6,6,true,false).beats();
        var drag=pair.get(1).field();
        for(var xy:List.of(new double[]{-4,-2},new double[]{3,3})){
            assertTrue(drag.hits(xy[0],xy[1],0,false));
            assertFalse(drag.hits(xy[0],xy[1],.87,false));
        }
        var wake=Passage.animation(3,false).beats();
        assertFalse(wake.getFirst().field().hits(0,7,0,false));
        assertTrue(wake.getLast().field().hits(0,7,0,false));
        assertFalse(wake.getLast().field().hits(0,7,1,false));
    }
}
