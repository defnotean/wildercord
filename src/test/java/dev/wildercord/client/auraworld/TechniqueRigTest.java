package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MasterAnimationRules;
import dev.wildercord.aura.world.MasterTechniques;
import dev.wildercord.aura.world.SchoolForms;
import java.util.ArrayList;
import java.util.HashSet;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TechniqueRigTest {
    @Test
    void sixteenForgePatternsHaveARealBladeAndLuminousInlays() {
        assertEquals(16,MasterBlade.ARSENAL.size());
        for(var weapon : MasterBlade.ARSENAL.values()) {
            assertTrue(weapon.weapon().length>=23*400);
            assertTrue(weapon.edge().length>0 && weapon.edge().length<weapon.weapon().length);
            assertTrue(weapon.reach()>40 && weapon.reach()<48);
            float balance=0;
            for(int i=2;i<weapon.points().length;i+=3) balance=Math.max(balance,weapon.points()[i]);
            assertTrue(balance>9.5F);
        }
    }

    @Test
    void allBladeAndFieldTechniquesProduceFinitePosesAndDistinctOpeningCuts() {
        var rig=MasterRig.get();
        assertNotNull(rig);
        var idle=rig.sample(rig.clip("idle"),0,rig.newPose());
        var original=idle.copy();
        var combos=new ArrayList<>(MasterTechniques.all());
        for(var form : SchoolForms.all()) combos.add(form.combo());
        var openers=new HashSet<Vector3f>();
        for(var combo : combos) {
            for(int half=0;half<=combo.duration()*2;half++) {
                var pose=TechniqueRig.sample(rig,idle,MasterAnimationRules.TECHNIQUE,combo.id(),half*.5F,
                    combo.lastImpact(),1,combo.recovery()-1);
                for(int k=0;k<pose.q.length;k+=4) {
                    float norm=0;
                    for(int i=k;i<k+4;i++) norm+=pose.q[i]*pose.q[i];
                    assertEquals(1,norm,.001F,combo.key());
                }
                for(float v : pose.p) assertTrue(Float.isFinite(v),combo.key());
                var blade=MasterBlade.ARSENAL.get(dev.wildercord.aura.world.MastersRules.schoolId(combo.school()));
                var hilt=rig.matrices(pose)[rig.sword];
                var adjusted=blade.contact(hilt);
                assertEquals(hilt.m31(),adjusted.m31());
                if(blade.lowest(adjusted)<-.001F)
                    fail(combo.key()+" age "+half*.5F+" below by "+blade.lowest(adjusted));
                if(half==2*combo.impact(0) && combo.id()>=SchoolForms.FIRST && combo.id()%4==0) {
                    var tip=rig.matrices(pose)[rig.sword].transformPosition(new Vector3f(0,0,-blade.reach()));
                    assertTrue(tip.isFinite());
                    assertTrue(openers.add(tip),combo.key());
                }
                if(half==2*combo.duration()) assertSame(idle,pose);
            }
        }
        assertEquals(16,openers.size());
        assertArrayEquals(original.q,idle.q);
        assertArrayEquals(original.p,idle.p);
    }
}
