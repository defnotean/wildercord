package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import java.util.HashSet;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WildDanceTest {
    @Test void theDrillStillHasAnOpening() {
        for(int tempo:new int[]{SwordTombRules.WINDUP,SwordTombRules.ROUSED_WINDUP,SwordTombRules.CHAIN_WINDUP}) {
            var sweep=WildDance.tomb(SwordTombRules.SWEEP,tempo);
            var thrust=WildDance.tomb(SwordTombRules.THRUST,tempo);
            assertEquals(tempo,sweep.contact(0));
            assertEquals(tempo,thrust.contact(0));
            assertTrue(sweep.beats().getFirst().field().hits(0,4,0,false));
            for(var beat:thrust.beats())assertFalse(beat.field().hits(3,4,0,false));
            assertTrue(thrust.beats().getFirst().field().hits(0,4,0,false));
            assertFalse(thrust.beats().getLast().field().hits(0,4,0,false));
            for(double side:new double[]{-1.32,1.32}) {
                assertFalse(thrust.beats().getFirst().field().hits(side,4,0,false));
                assertTrue(thrust.beats().getLast().field().hits(side,4,0,false));
            }
        }
    }

    @Test void sevenPatternsAndFifteenBeats() {
        var names=new HashSet<String>();
        int count=0;
        for(int id=-1;id<26;id++){
            for(EncounterPattern form:new EncounterPattern[]{WildDance.tomb(id,0),WildDance.glade(id,false)}) {
                if(form==null)continue;
                assertTrue(names.add(form.clip()));
                int t=0;
                for(var beat:form.beats()){
                    assertTrue(beat.warning()>=12);
                    t+=beat.warning();
                    assertEquals(beat.pose(),form.clip(t));
                    assertEquals(1F,form.clipTime(t));
                    assertNotNull(beat.omen());
                    count++;
                }
            }
        }
        assertEquals(7,names.size());assertEquals(15,count);
        var pair=WildDance.tomb(SwordTombRules.HEEL,0).beats();
        assertTrue(pair.getFirst().field().hits(0,-3,0,false));
        assertFalse(pair.getFirst().field().hits(0,-3,1,false));
        assertTrue(pair.getLast().field().hits(0,3,0,false));
        assertFalse(pair.getLast().field().hits(0,3,0,true));
        var hot=WildDance.glade(AshenStagRules.BUCK,true);
        assertTrue(hot.contact(1)<WildDance.glade(AshenStagRules.BUCK,false).contact(1));
        assertTrue(hot.beats().getLast().field().hits(0,-6,0,false));
        assertFalse(hot.beats().getLast().field().hits(0,-6,1,false));
    }

    @Test void fiveThrowsCrossThePathAndWiden() {
        assertEquals(0,AshenStagRules.rakeOffset(0));
        assertEquals(-AshenStagRules.rakeOffset(1),AshenStagRules.rakeOffset(2));
        assertEquals(-AshenStagRules.rakeOffset(3),AshenStagRules.rakeOffset(4));
        assertTrue(AshenStagRules.rakeOffset(2)<AshenStagRules.CINDER_RADIUS);
        assertTrue(AshenStagRules.rakeOffset(4)>AshenStagRules.CINDER_RADIUS);
    }

    @Test void herdRunsBackThroughTheGapsAndNeverBeforeOrAfterItsPass(){
        var center=new Vec3(23560122.74,83,-19853646.30);
        for(int direction:new int[]{-2,2})for(float yaw:new float[]{0,17,90,-62,178}) {
            var tracks=EmberHerd.call(center,yaw,4,direction,180);
            int first=0,second=0;
            for(var deer:tracks.deer()){
                boolean reverse=deer.direction()!=Integer.signum(direction);
                if(reverse)second++;else first++;
                assertTrue(deer.start()>=180+AshenStagRules.HERD_TELL+(reverse?AshenStagRules.HERD_AGAIN:0));
                assertEquals(0,Math.IEEEremainder(deer.offset()-4-(reverse?2.5:0),5),.00001);
                assertFalse(deer.touches(deer.position(0),-1));
                for(int t=0;!AshenStagRules.through(t);t++){
                    assertTrue(deer.touches(deer.position(t),t));
                    assertTrue(deer.touches(deer.position(t-.75),t));
                    assertFalse(deer.touches(deer.position(t).add(deer.axis().scale(2.5)),t));
                    assertFalse(deer.touches(deer.position(t).add(0,2.7,0),t));
                }
                assertFalse(deer.touches(deer.position(36),36));
            }
            assertTrue(first>=12 && second>=12);
        }
    }
}
