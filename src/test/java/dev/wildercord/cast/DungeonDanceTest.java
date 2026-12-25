package dev.wildercord.cast;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DungeonDanceTest {
    @Test void bothSpeedsKeepTheContactPoseAndTheLastOpenFrame() {
        Set<String> seen=new HashSet<>();
        int beats=0;
        for(boolean chain:List.of(false,true)) for(boolean forge:List.of(false,true)) for(int i=1;i<=8;i++) {
            int tell=forge?CinderWardenRules.tell(i,chain):ArchivistRules.tell(i,chain);
            EncounterPattern pattern=forge?DungeonDance.warden(i,tell):DungeonDance.library(i,tell);
            if(forge?i>4:i==1 || i>5) {
                assertNull(pattern);
                continue;
            }
            assertNotNull(pattern);
            if(!chain) assertTrue(seen.add(pattern.clip()));
            assertEquals(tell,pattern.contact(0));
            int time=0;
            for(int j=0;j<pattern.beats().size();j++) {
                var b=pattern.beats().get(j);
                time+=b.warning();
                assertNotNull(b.omen());
                assertFalse(b.pose().isEmpty());
                assertEquals(b.pose(),pattern.clip(time));
                assertEquals(1F,pattern.clipTime(time));
                assertEquals(1F,pattern.weight(time));
                assertEquals(time,pattern.contact(j));
                assertTrue(b.warning()>=9);
                assertTrue(canReach(b.field()),pattern.clip()+" beat "+j);
                beats++;
            }
            assertEquals(time+pattern.recovery(),pattern.duration());
            assertEquals(0F,pattern.weight(pattern.duration()));
        }
        assertEquals(8,seen.size());
        assertEquals(42,beats);
        assertNull(DungeonDance.warden(-1,12));
        assertNull(DungeonDance.library(ArchivistRules.SHUT,1));
    }

    static boolean canReach(StrikeField field) {
        for(double x=-14;x<=14;x+=.33) for(double z=-14;z<=14;z+=.33)
            if(field.hits(x,z,0,false)) return true;
        return false;
    }

    @Test void theIronChainsReallyPassBelowAJumpAndAboveACrouch() {
        var arms=DungeonDance.warden(CinderWardenRules.SWEEP,CinderWardenRules.SWEEP_TELL).beats();
        var low=arms.getFirst().field();
        var high=arms.getLast().field();
        assertFalse(low.hits(0,1,0,false));
        assertTrue(low.hits(0,4,0,false));
        assertFalse(low.hits(0,4,.87,false));
        assertFalse(high.hits(0,4,0,true));
        assertTrue(high.hits(0,4,0,false));
        assertTrue(low.hits(-4,0,0,false));
        assertFalse(low.hits(4,0,0,false));
        assertFalse(high.hits(-4,0,0,false));
        assertTrue(high.hits(4,0,0,false));
    }

    @Test void aRotatedFanKeepsItsFlanksAndItsEmptyCore() {
        Vec3 origin=new Vec3(-5,3,17);
        var field=StrikeField.draw().fan(1,-1,93,.8,4,40).build();
        var area=(StrikeField.Fan)field.areas().getFirst();
        for(int theta=0;theta<360;theta+=7) {
            double yaw=Math.toRadians(theta);
            var cue=new StrikeCue(origin,new Vec3(Math.sin(yaw),0,Math.cos(yaw)),field);
            Vec3 aim=cue.point(area.across(),area.along(),0).subtract(origin);
            var at=cue.point(area.x(),area.z(),0);
            for(int a=0;a<360;a+=3) {
                double dx=Math.sin(Math.toRadians(a)), dz=Math.cos(Math.toRadians(a));
                Vec3 v=cue.point(dx+1,dz-1,0).subtract(at);
                assertEquals(v.dot(aim)+1e-9>=Math.cos(Math.toRadians(40)),field.hits(dx+1,dz-1,0,false));
            }
        }
        assertFalse(field.hits(1,-1,0,false));
        assertFalse(field.hits(6,-1,0,false));
        assertThrows(IllegalArgumentException.class,()->StrikeField.draw().fan(0,0,0,1,2,0));
        assertThrows(IllegalArgumentException.class,()->StrikeField.draw().fan(0,0,0,1,2,181));
        assertThrows(IllegalArgumentException.class,()->StrikeField.draw().fan(0,0,Double.NaN,1,2,22));
    }

    @Test void aBackdraftLeavesAnEscapeInFront() {
        var jets=DungeonDance.warden(CinderWardenRules.VENT,14).beats();
        assertTrue(jets.getFirst().field().hits(0,-3,0,false));
        assertTrue(jets.getLast().field().hits(3,0,0,false));
        assertTrue(jets.getLast().field().hits(-3,0,0,false));
        for(var jet:jets) assertFalse(jet.field().hits(0,4,0,false));
    }
}
