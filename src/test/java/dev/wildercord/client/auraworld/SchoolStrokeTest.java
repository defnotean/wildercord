package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SwordGrip;
import dev.wildercord.aura.world.SchoolStroke;
import dev.wildercord.aura.world.MasterAnimationRules;
import dev.wildercord.aura.world.MasterTechniques;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SchoolCadence;
import dev.wildercord.aura.world.SchoolForms;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SchoolStrokeTest {
    private static final int TECH=MasterAnimationRules.TECHNIQUE;

    @Test
    void aSweepLoadsDifferentlyForAllSixteenSchools() {
        var starts=new HashSet<Vector3f>();
        var exits=new HashSet<Vector3f>();
        for(int i=0;i<MastersRules.SCHOOLS;i++) {
            String name=MastersRules.schoolId(i);
            var pace=SchoolCadence.of(name);
            for(var move : List.of(MastersRules.Move.SWEEP,MastersRules.Move.THRUST,
                    MastersRules.Move.BREAK_CAST,MastersRules.Move.CRESCENT)) {
                var cut=new Cut(name,move.ordinal()+1,0,pace.tell(move),pace.recovery(move));
                if(move==MastersRules.Move.SWEEP) {
                    var from=cut.at(cut.tell*.56F);
                    var contact=cut.at(cut.tell);
                    var to=cut.at(cut.tell+cut.rest*.36F);
                    assertTrue(starts.add(from),name);
                    assertTrue(exits.add(to),name);
                    assertTrue(from.distance(contact)>12,name+" weak chamber");
                    assertTrue(to.distance(contact)>9,name+" short follow");
                }
                for(int half=0;half<2*(cut.tell+cut.rest);half++) cut.at(half*.5F);
            }
        }
        assertEquals(16,starts.size());
        assertEquals(16,exits.size());
    }

    @Test
    void eachFormHasADistinctOpeningAndAPressureHoldBeforeTheCut() {
        var starts=new HashSet<Vector3f>();
        for(var form : SchoolForms.all()) {
            var combo=form.combo();
            var name=MastersRules.schoolId(combo.school());
            var cut=new Cut(name,TECH,combo.id(),combo.lastImpact(),combo.recovery());
            int warn=combo.impact(0);
            float held=warn-Math.min(.44F*warn,SchoolCadence.of(name).cut);
            assertTrue(starts.add(cut.at(held)),combo.key());
            assertEquals(1,cut.stroke(held).charge(),.001F,combo.key());
            var h=form.beats().getFirst().field().areas().getFirst().height();
            float pitch=cut.stroke(warn).hands().sword().elevation();
            switch(h) {
                case FLOOR -> assertTrue(pitch<=-18,combo.key());
                case HIGH -> assertTrue(pitch>0,combo.key());
                case FULL -> { }
            }
        }
        assertEquals(64,starts.size());
    }

    @Test
    void everySwingStaysFinitePlaysOnTheHitAndClearsTheFloor() {
        var all=new ArrayList<>(MasterTechniques.all());
        for(var f : SchoolForms.all()) all.add(f.combo());
        for(var combo : all) {
            var name=MastersRules.schoolId(combo.school());
            var cut=new Cut(name,TECH,combo.id(),combo.lastImpact(),combo.recovery());
            for(int half=0;half<2*combo.duration();half++) cut.at(half*.5F);
            for(int i=0;i<combo.strikes().size();i++) {
                float hit=combo.impact(i);
                var impact=cut.stroke(hit);
                assertEquals(i,impact.beat(),combo.key());
                assertEquals(0,impact.relative(),.001F,combo.key());
                assertTrue(impact.force()>=1);
                assertEquals(0,impact.body().rootYaw(),1E-4F,combo.key());
                assertTrue(cut.stroke(hit-2).charge()>.67F,combo.key());
                var on=cut.at(hit);
                var pause=cut.at(hit+.1F);
                assertEquals(0,on.distance(pause),.57F,combo.key()+" contact moved "+on+" to "+pause);
            }
            assertNull(cut.stroke(combo.duration()));
        }
    }

    private static final class Cut {
        final String school;
        final int code,id,tell,rest;
        final MasterRig rig=MasterRig.get();
        final MasterRig.Pose base=rig.sample(rig.clip("idle"),0,rig.newPose());
        final SwordGrip.Ready ready;
        final MasterBlade blade;

        Cut(String school,int code,int id,int tell,int rest) {
            this.school=school; this.code=code; this.id=id; this.tell=tell; this.rest=rest;
            blade=MasterBlade.ARSENAL.get(school);
            ready=SchoolGuard.stance(rig,base,school,SchoolGuard.school(school),12,0,0,0);
            SchoolGuard.wield(rig,base,blade,ready,0);
        }

        SchoolStroke.Action stroke(float time) {
            return SchoolStroke.sample(school,ready,code,id,time,tell,rest,4);
        }

        Vector3f at(float time) {
            var sample=stroke(time);
            assertNotNull(sample);
            var pose=SchoolFootwork.sample(rig,base,code,id,time,sample);
            if(pose==base) pose=base.copy();
            SchoolGuard.wield(rig,pose,blade,sample.hands(),sample.body().rootYaw());
            var placed=rig.matrices(pose);
            var grip=placed[rig.sword];
            if(sample.hands().free()==null) {
                float gap=placed[rig.index("hand_l")].transformPosition(new Vector3f(0,-1,0))
                        .distance(grip.transformPosition(new Vector3f(0,0,4.47F)));
                if(gap>.15F) fail(school+" "+code+"/"+id+" at "+time+" grip gap "+gap);
            }
            var point=grip.transformPosition(new Vector3f(0,0,-blade.reach()));
            if(!point.isFinite() || blade.lowest(blade.contact(grip))<-.01F)
                fail(school+" "+code+"/"+id+" at "+time+" clipped "+blade.lowest(grip)+" at height "+grip.m31()+" facing "+grip.m21());
            return point;
        }
    }
}
