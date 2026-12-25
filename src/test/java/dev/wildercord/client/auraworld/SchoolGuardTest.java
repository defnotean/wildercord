package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MastersRules;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class SchoolGuardTest {
    @Test
    void everySchoolHasAUniqueGuardAndKeepsBothHandsOnTheGripThroughItsGait() {
        var rig=MasterRig.get();
        assertNotNull(rig);
        var guards=new HashSet<Vector3f>();
        var legs=new HashSet<Vector3f>();
        int twoHanded=0;
        for(int i=0;i<MastersRules.SCHOOLS;i++) {
            String name=MastersRules.schoolId(i);
            var style=SchoolGuard.school(name);
            var blade=MasterBlade.ARSENAL.get(name);
            assertNotNull(style,name);
            assertNotNull(blade,name);
            if(style.joined()) twoHanded++;
            for(int time=0;time<240;time++) {
                var pose=rig.sample(rig.clip("idle"),time/40F,rig.newPose());
                float walking=time<80?0:time<160?.5F:1;
                var ready=SchoolGuard.stance(rig,pose,name,style,time/2F,time*.19F,walking,time%40<20?0:1);
                SchoolGuard.wield(rig,pose,blade,ready,0);
                var placed=rig.matrices(pose);
                var grip=placed[rig.sword];
                assertTrue(grip.isFinite(),name);
                var point=grip.transformPosition(new Vector3f(0,0,-blade.reach()));
                if(time==0) {
                    assertTrue(guards.add(point),name);
                    assertTrue(legs.add(placed[rig.index("foot_r")].getTranslation(new Vector3f())),name);
                }
                var palm=placed[rig.index("hand_r")].transformPosition(new Vector3f(0,-1,0));
                assertEquals(0,palm.distance(grip.getTranslation(new Vector3f())),.002F,name);
                if(style.joined()) {
                    var rear=placed[rig.index("hand_l")].transformPosition(new Vector3f(0,-1,0));
                    float error=rear.distance(grip.transformPosition(new Vector3f(0,0,4.47F)));
                    assertTrue(error<.07F,name+" rear hand gap "+error+" at "+time);
                }
                for(String foot : new String[]{"foot_r","foot_l"}) {
                    float y=placed[rig.index(foot)].m31();
                    assertTrue(y>=2.24F && y<6,name+" sole "+foot+" "+y);
                }
                assertTrue(blade.lowest(grip)>-.015F,name+" clipped the ground at "+time);
            }
        }
        assertEquals(16,guards.size());
        assertEquals(16,legs.size());
        assertTrue(twoHanded>=5 && twoHanded<10);
    }
}
