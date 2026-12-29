package dev.wildercord.aura.world;

import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.aura.world.RoadForm.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;

class RoadFormTest {
    @Test void theKneelAndTheStandingBowBothHaveTime(){
        for(int i=-2;i<=60;i++){
            assertEquals(i>=0 && i<23,AuraWorldRules.kneels(314L+i,314L+AuraWorldRules.BOW_TICKS));
        }
    }

    private static EnumSet<Cut> moves(Figure f){
        var cuts=EnumSet.noneOf(Cut.class);
        for(int n=0;n<8;n++){
            cuts.add(f.decide(n,false,false,false));
            cuts.add(f.decide(n,true,false,false));
            cuts.add(f.decide(n,false,true,false));
            cuts.add(f.decide(n,false,false,true));
        }
        return cuts;
    }
    @Test void schoolsHaveDistinctStancesSequencesAndCoats()throws Exception{
        var coats=new HashSet<String>();
        var orders=new HashSet<String>();
        var guards=new HashSet<GuardPose>();
        for(int i=0;i<16;i++){
            var f=new Figure(Kind.TEACHER,i);
            assertEquals(i,RoadForm.school(f.method()));
            assertTrue(guards.add(f.waiting()));
            var order="";
            for(int n=0;n<4;n++)order+=f.decide(n,false,false,false).name();
            assertTrue(orders.add(order));
            assertEquals(Cut.RIPOSTE,f.decide(0,false,true,false));
            var geo=Files.readString(Path.of("src/main/resources/assets/wildercord/models/entity/folk",f.rig()+".geo.json"));
            assertTrue(coats.add(geo.replace(f.rig(),"")));
            assertTrue(geo.contains("shin_left") && geo.contains("kit_case"));
        }
    }

    @Test void allAttacksAreFiniteGroundedAndDangerousOnlyOnThePrintedStroke(){
        int hits=0;
        for(var kind:Kind.values())for(int i=0;i<(kind==Kind.HUNTER?1:16);i++){
            var f=new Figure(kind,kind==Kind.HUNTER?6:i);
            var moves=moves(f);
            if(kind!=Kind.HUNTER)moves.add(Cut.WAVE);
            for(Cut c:moves)for(boolean near:new boolean[]{false,true}){
                var a=new RoadForm(f,c,4,near,11);
                assertTrue(a.launch>=7);
                var blade=f.weapon();
                assertNotNull(blade);
                for(float t=0;t<=a.length;t+=.5F){
                    var p=a.frame(t,true);
                    assertTrue(p.weapon().isFinite());
                    assertTrue(blade.lowest(p.weapon())>=-.01F,f+" "+c+" t "+t);
                    for(var r:p.joints().values())assertTrue(r.isFinite());
                }
                boolean hit=false;
                for(int t=0;t<=a.length;t++){
                    assertEquals(c!=Cut.WAVE && t>a.launch && t<=a.finish,a.dangerous(t));
                    if(!a.dangerous(t))continue;
                    var now=a.sample(t);
                    var last=a.sample(t-1);
                    var delta=new Vec3(-now.x(true)/16,0,-now.z(true)/16);
                    var sweep=a.sweep(t,0,(last.x(true)-now.x(true))/16,(last.z(true)-now.z(true))/16);
                    double range=near?1.34:2.45;
                    hit|=sweep.hits(delta,new AABB(-.3,0,range-.3,.3,1.8,range+.3));
                    assertFalse(sweep.hits(delta,new AABB(-.3,0,-4,.3,1.8,-3.7)));
                    assertFalse(sweep.hits(delta,new AABB(5,0,-3,7,2,3)));
                }
                assertEquals(c!=Cut.WAVE,hit,f+" "+c+" close "+near);
                if(hit)hits++;
            }
        }
        assertTrue(hits>300);
    }

    @Test void everyIntentTintAddressesAnAtlasColumn(){
        var columns=new HashSet<Integer>();
        for(int id=0;id<16;id++){
            var samples=new java.util.ArrayList<SwordMesh>();
            samples.add(SwordMesh.SCHOOL.get(MastersRules.schoolId(id)));
            for(int grade=0;grade<4;grade++)samples.add(SwordMesh.practice(id,grade));
            for(var role:Kind.values())samples.add(new Figure(role,id).weapon());
            for(var blade:samples)for(int i=0;i<blade.faceCount();i++){
                int material=blade.material(i);
                columns.add(material);
                int index=(int)(((material*32+1.5F)/512)*SwordMesh.MATERIALS);
                assertEquals(material,index);
                assertTrue(index>=0 && index<SwordMesh.MATERIALS);
            }
        }
        assertTrue(columns.contains(14) && columns.contains(15));
    }

    @Test void hookHasASolidHandleAndARealGapUnderTheBeard(){
        var blade=new Figure(Kind.HUNTER,6).weapon();
        var prism=new BladeSweep(blade,java.util.List.of(new Matrix4f().scaling(1/16F)),1);
        assertTrue(prism.hits(Vec3.ZERO,new AABB(-.13,-.1,-.68,.13,.1,-.62)));
        assertFalse(prism.hits(Vec3.ZERO,new AABB(.29,-.1,-.68,.34,.1,-.62)));
        assertFalse(prism.hits(Vec3.ZERO,new AABB(-.01,-.26,-1.13,.01,-.21,-1)));
        assertTrue(prism.hits(Vec3.ZERO,new AABB(-.09,-.62,-1.26,.09,-.49,-1.12)));
    }
}
