package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.BladeMotion;
import dev.wildercord.aura.world.BladeSweep;
import dev.wildercord.aura.world.MasterAnimationRules;
import dev.wildercord.aura.world.MasterTechniques;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SchoolCadence;
import dev.wildercord.aura.world.SchoolForms;
import dev.wildercord.aura.world.SchoolStroke;
import dev.wildercord.aura.world.SwordMesh;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BladeSweepTest {
    private static final Vec3 FAR=new Vec3(27486774,64.125,-20665811);
    private static final Vec3 ZERO=Vec3.ZERO;

    @Test
    void openForksPommelAndEmptySpaceDoNotCut() {
        var mesh=SwordMesh.SCHOOL.get("echo");
        var flat=new Matrix4f().scale(1/16F);
        var hit=new BladeSweep(mesh,List.of(flat),1);
        // Between the two bevelled tines, and in the counterweight.
        assertFalse(hit.hits(FAR,AABB.ofSize(FAR.add(0,0,-1.5),.06,.06,.06)));
        assertFalse(hit.hits(FAR,AABB.ofSize(FAR.add(0,0,.47),.08,.11,.19)));
        for(int s:new int[]{-1,1})
            assertTrue(hit.hits(FAR,AABB.ofSize(FAR.add(0,s*.134,-1.5),.11,.11,.11)));
        assertFalse(hit.hits(FAR,AABB.ofSize(FAR.add(0,.13,-3.12),.17,.24,.17)));
        // A translating blade crosses this sliver between two samples.
        var pass=new BladeSweep(mesh,List.of(flat,new Matrix4f().translation(.7F,0,0).scale(1/16F)),1);
        var sliver=AABB.ofSize(FAR.add(.35,.134,-1.5),.005,.007,.02);
        assertFalse(hit.hits(FAR,sliver));
        assertTrue(pass.hits(FAR,sliver));
        assertFalse(pass.hits(FAR,sliver.move(0,-.134,0)));
    }

    @Test
    void rigAndCollisionAgreeAllTheWayOutToTheTip() {
        var rig=MasterRig.get();
        assertNotNull(rig);
        for(int school=0;school<16;school++) {
            var name=MastersRules.schoolId(school);
            var stance=SchoolGuard.school(name);
            var base=rig.sample(rig.clip("idle"),1.135F,rig.newPose());
            var ready=SchoolGuard.stance(rig,base,name,stance,123,23.5F,.91F,0);
            var blade=MasterBlade.ARSENAL.get(name);
            var motion=SchoolCadence.of(name);
            SchoolGuard.wield(rig,base,blade,ready,0);
            var swings=new ArrayList<BladeMotion>();
            for(var move:List.of(MastersRules.Move.SWEEP,MastersRules.Move.THRUST,MastersRules.Move.BREAK_CAST)) {
                int tell=motion.tell(move);
                swings.add(new BladeMotion(name,move.ordinal()+1,0,tell,motion.recovery(move),0,tell));
            }
            if(name.equals("hourglass") || name.equals("crimson")) {
                for(var swing:signatures(name)) {
                    swings.add(swing);
                    check(swing,name.equals("crimson")?switch(swing.impact()) {
                        case 13 -> "FLOOR";
                        case 25 -> "HIGH";
                        default -> "FULL";
                    }:"FULL");
                }
            }
            var all=new ArrayList<>(MasterTechniques.forSchool(school));
            for(var f:SchoolForms.all()) if(f.school()==school) all.add(f.combo());
            for(var combo:all) for(var tick:combo.impacts())
                swings.add(new BladeMotion(name,MasterAnimationRules.TECHNIQUE,combo.id(),combo.lastImpact(),combo.recovery(),0,tick));
            for(var swing:swings) for(int i=0;i<=4;i++) {
                float t=i/4F,age=swing.impact()-1+t;
                var cut=SchoolStroke.sample(name,ready,swing.code(),swing.id(),age,swing.tell(),swing.rest(),0);
                var pose=SchoolFootwork.sample(rig,base,swing.code(),swing.id(),age,cut);
                SchoolGuard.wield(rig,pose,blade,cut.hands(),cut.body().rootYaw());
                var shown=blade.contact(rig.matrices(pose)[rig.sword]);
                var exact=swing.grip(t);
                for(var marker:List.of(new Vector3f(),new Vector3f(1.5F,-3,-blade.reach()))) {
                    float gap=shown.transformPosition(new Vector3f(marker)).distance(exact.transformPosition(marker));
                    assertTrue(gap<.035F,()->swing+" drifted "+gap+" pixels in frame "+age);
                }
            }
        }
    }

    private static List<BladeMotion> signatures(String name) {
        boolean rewound=name.equals("hourglass");
        var move=rewound?MastersRules.Move.HOURGLASS_REWIND:MastersRules.Move.CRIMSON_FRENZY;
        int[] ticks=rewound?new int[]{13,27}:new int[]{13,25,37,49};
        var result=new ArrayList<BladeMotion>();
        for(int tick:ticks) result.add(new BladeMotion(name,move.ordinal()+1,0,move.tell,move.recovery,0,tick));
        if(rewound) for(int f=0;f<=12;f++) assertTrue(result.getFirst().grip(f/12F)
            .equals(result.getLast().grip(f/12F),.0001F),"The replay must trace the same steel");
        return result;
    }

    @Test
    void onlyTheCameraEndOfThePreviewFades() {
        var camera=new Vector3f(27,8,-41);
        assertEquals(0,MasterBlade.veil(new Vector3f(camera).add(5,0,0),camera));
        assertEquals(.5,MasterBlade.veil(new Vector3f(camera).add(0,0,17.5F),camera),.0001);
        assertEquals(1,MasterBlade.veil(new Vector3f(camera).add(0,28,0),camera));
    }

    private static AABB body(double x,double y,double z,double height) {
        return new AABB(x-.3,y,z-.3,x+.3,y+height,z+.3);
    }

    @Test
    void allCutsCanLandAndLeaveTheirAdvertisedDodgeOpen() {
        for(int school=0;school<16;school++) {
            var name=MastersRules.schoolId(school);
            var motion=SchoolCadence.of(name);
            for(var move:List.of(MastersRules.Move.SWEEP,MastersRules.Move.THRUST,MastersRules.Move.BREAK_CAST)) {
                int tell=motion.tell(move);
                check(new BladeMotion(name,move.ordinal()+1,0,tell,motion.recovery(move),0,tell),"FULL");
            }
            for(var form:SchoolForms.all()) if(form.school()==school) {
                var combo=form.combo();
                for(int i=0;i<form.beats().size();i++) {
                    var swing=new BladeMotion(name,MasterAnimationRules.TECHNIQUE,
                        combo.id(),combo.lastImpact(),combo.recovery(),0,combo.impact(i));
                    check(swing,form.beats().get(i).plane().name());
                }
            }
            for(var combo:MasterTechniques.forSchool(school)) {
                for(int i=0;i<combo.strikes().size();i++) {
                    var swing=new BladeMotion(name,MasterAnimationRules.TECHNIQUE,
                        combo.id(),combo.lastImpact(),combo.recovery(),0,combo.impact(i));
                    check(swing,switch(combo.strikes().get(i).primitive().shape()) {
                        case ARC_HIGH -> "HIGH";
                        case ARC_LOW -> "FLOOR";
                        default -> "FULL";
                    });
                }
            }
        }
    }

    private static void check(BladeMotion motion,String height) {
        var path=motion.sweep(0,1,false);
        for(double z:new double[]{1.65,1.85,2.05,2.25,2.45,2.65,2.85}) {
            assertTrue(path.hits(ZERO,body(0,0,z,1.8)),()->motion+" missed at "+z);
            if("HIGH".equals(height))
                assertFalse(path.hits(ZERO,body(0,0,z,1.5)),()->motion+" cannot duck at "+z);
            if("FLOOR".equals(height))
                assertFalse(path.hits(ZERO,body(0,1.1,z,1.8)),()->motion+" cannot jump at "+z);
        }
        assertFalse(path.hits(ZERO,body(0,0,4.5,1.8)),()->motion+" reached beyond the steel");
    }

    @Test
    void handednessYawAndScaleApplyToTheWholeSweep() {
        var motion=new BladeMotion("gale",MasterAnimationRules.SWEEP,0,9,7,0,9);
        var right=motion.sweep(0,1,false);
        var left=motion.sweep(0,1,true);
        var turn=motion.sweep(-90,1,false);
        var little=motion.sweep(0,.5F,false);
        int offCentre=0;
        for(double x=-3;x<=3;x+=.3) for(double z=-2;z<=3;z+=.3) {
            var a=body(x,0,z,1.8);
            boolean hit=right.hits(ZERO,a);
            assertEquals(hit,left.hits(ZERO,body(-x,0,z,1.8)));
            assertEquals(hit,turn.hits(ZERO,body(z,0,-x,1.8)));
            assertEquals(hit,little.hits(ZERO,new AABB(a.minX/2,0,a.minZ/2,a.maxX/2,.9,a.maxZ/2)));
            if(hit!=left.hits(ZERO,a)) offCentre++;
        }
        assertTrue(offCentre>0,"Switching hands must mirror an asymmetric arc");
    }
}
