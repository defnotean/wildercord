package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MastersRules;
import java.util.HashSet;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasterDressTest {
    @Test void allSixteenShareTheArmatureButNotTheirShapes() throws Exception {
        var shapes=new HashSet<Integer>();
        var faces=new HashSet<Integer>();
        var rig=MasterRig.get();
        assertNotNull(rig);
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var id=MastersRules.schoolId(i);
            var suit=MasterDress.read(rig,id);
            assertTrue(shapes.add(java.util.Arrays.deepHashCode(suit.figure)),id);
            assertTrue(faces.add(java.util.Arrays.hashCode(suit.figure[rig.head])),id);
            assertEquals(0,suit.figure[rig.sword].length);
            for(String part:new String[]{"arm_r","forearm_r","hand_r","chest","head","leg_l","shin_l","foot_l",
                    "arm_l","forearm_l","hand_l","torso","leg_r","shin_r","foot_r","coat_l","coat_r","scabbard","sheath_hilt"})
                assertTrue(suit.figure[rig.index(part)].length>=6*23,id+" "+part);
            // A box has six panels. A chamfered body has eight flanks
            // and three strips across each cap. Check every bone against
            // the source counts, including omission of eyelids and fists.
            try(var stream=getClass().getResourceAsStream("/assets/wildercord/rigs/dress/"+id+".json")){
                var doc=com.google.gson.JsonParser.parseString(new String(stream.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                for(int bone=0;bone<rig.bones.length;bone++){
                    int panels=0;
                    String name=rig.bones[bone].name();
                    if(doc.has(name))for(var data:doc.getAsJsonArray(name)){
                        var arr=data.getAsJsonArray();
                        if((arr.get(0).getAsInt()&(2|32))!=0)continue;
                        assertTrue(arr.size()==34 || arr.size()==48);
                        panels+=arr.size()==48?14:6;
                    }
                    assertEquals(panels*23,suit.figure[bone].length,id+" "+name);
                }
            }
            for(float[] f:suit.figure){
                assertEquals(0,f.length%23);
                for(int q=0;q<f.length;q+=23){
                    Vector3f p=new Vector3f(f[q],f[q+1],f[q+2]);
                    Vector3f s=new Vector3f(f[q+5],f[q+6],f[q+7]).sub(p);
                    Vector3f t=new Vector3f(f[q+10],f[q+11],f[q+12]).sub(p);
                    assertTrue(s.cross(t).normalize().dot(f[q+20],f[q+21],f[q+22])>.999F,id);
                    for(int j=0;j<20;j+=5){
                        assertTrue(f[q+j+3]>=0 && f[q+j+3]<=1 && f[q+j+4]>=0 && f[q+j+4]<=1);
                    }
                }
            }
            assertNotNull(getClass().getResource("/assets/wildercord/"+suit.skin.getPath()));
            assertNotNull(getClass().getResource("/assets/wildercord/"+suit.light.getPath()));
            for(int j=0;j<200;j++)assertFalse(MasterDress.closing(id,j,.72f));
            if(!id.equals("iron"))assertFalse(java.util.Arrays.equals(suit.figure[rig.head],suit.blink[rig.head]),id);
        }
    }

    @Test void fittedTeacherMeetsTheExistingMovingHiltAndBothFeet() throws Exception {
        var rig=MasterRig.get();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            String id=MastersRules.schoolId(i);
            var suit=MasterDress.read(rig,id);
            if(!id.equals("ember") && suit.cut==null)continue;
            var fit=suit.cut;
            assertNotNull(fit,id);
            var blade=MasterBlade.ARSENAL.get(id);
            for(int j=0;j<49;j++){
                var pose=rig.sample(rig.clip("idle"),j/20F,rig.newPose());
                if(j==0){
                    MasterCourtesy.rest(rig,pose,id);
                    pose.scale(rig.sword,0);
                    var rest=rig.matrices(pose);
                    assertSame(suit.figure,suit.dress(rest,suit.figure));
                    for(String end:new String[]{"_r","_l"}){
                        var sole=rest[rig.index("foot"+end)].transformPosition(0,-2,0,new Vector3f());
                        assertEquals(0,sole.y,.01,id+" planted foot");
                    }
                    assertTrue(rest[rig.head].m31()>rest[rig.index("arm_l")].m31()+.45F,id+" neck");
                    continue;
                }
                var guard=SchoolGuard.stance(rig,pose,id,SchoolGuard.school(id),j*3,j*.44F,
                        (j%4)/3F,(j%7)/6F,(j%3)/2F,(j%6)/5F);
                SchoolGuard.wield(rig,pose,blade,guard,0);
                pose.scale(rig.sword,1);
                var a=rig.matrices(pose);
                var original=new org.joml.Matrix4f(a[rig.sword]);
                var closed=suit.dress(a,suit.figure);
                assertEquals(original,a[rig.sword],id);
                assertNotSame(suit.figure[fit.right],closed[fit.right],id);
                var hold=a[fit.right].transformPosition(0,-1,0,new Vector3f());
                assertEquals(0,hold.distance(original.getTranslation(new Vector3f())),.0002,id);
                for(var joint:a)assertTrue(joint.isFinite(),id);
                for(String end:new String[]{"_r","_l"}){
                    var elbow=a[rig.index("arm"+end)].transformPosition(0,-fit.upper,0,new Vector3f());
                    var b=a[rig.index("forearm"+end)];
                    assertEquals(0,elbow.distance(b.getTranslation(new Vector3f())),.001,id);
                    var hand=b.transformPosition(0,-fit.lower,0,new Vector3f());
                    var fingers=a[rig.index("hand"+end)].transformPosition(0,-1,0,new Vector3f());
                    assertEquals(0,hand.distance(fingers),.001,id);
                }
            }
        }
    }

    @Test void atEaseBothFeetAreOnThePavementAndTheMaskFacesTheGuest(){
        var rig=MasterRig.get();
        var attitudes=new HashSet<MasterCourtesy.Rest>();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var id=MastersRules.schoolId(i);
            assertTrue(attitudes.add(MasterCourtesy.ease(id)));
            for(float t=0;t<3.2;t+=.1f) {
                var pose=rig.sample(rig.clip("idle"),t,rig.newPose());
                MasterCourtesy.rest(rig,pose,id);
                var at=rig.matrices(pose);
                for(String foot:new String[]{"foot_r","foot_l"}){
                    var sole=at[rig.index(foot)].transformPosition(0,-2,0,new Vector3f());
                    assertEquals(0,sole.y,.01,id);
                }
                var face=at[rig.head].transformDirection(0,0,-1,new Vector3f());
                assertTrue(face.z<-.97f,id);
            }
        }
    }

    @Test void theCeremonyKeepsTheSameHandAtTheGuard(){
        var rig=MasterRig.get();
        var distinct=new HashSet<MasterCourtesy.Salute>();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            String id=MastersRules.schoolId(i);
            var blade=MasterBlade.ARSENAL.get(id);
            assertTrue(distinct.add(MasterCourtesy.of(id)));
            for(int j=0;j<=24;j++){
                var pose=rig.sample(rig.clip("idle"),j/20f,rig.newPose());
                var stance=SchoolGuard.stance(rig,pose,id,SchoolGuard.school(id),j,0,0,0);
                var salute=MasterCourtesy.bend(rig,pose,id,stance,j/24f);
                SchoolGuard.wield(rig,pose,blade,salute,0);
                var at=rig.matrices(pose);
                var grip=at[rig.index("hand_r")].transformPosition(0,-1,0,new Vector3f());
                var held=at[rig.sword].getTranslation(new Vector3f());
                assertEquals(0,grip.distance(held),.0001f,id);
                var joint=blade.contact(at[rig.sword]);
                float low=Float.MAX_VALUE;
                var v=new Vector3f();
                var a=blade.mesh().positions();
                for(int n=0;n<a.length;n+=3){
                    joint.transformPosition(a[n],a[n+1],a[n+2],v);
                    low=Math.min(low,v.y);
                }
                assertTrue(low>=-.05f,id+" "+j+" blade dips to "+low);
            }
        }
    }
}
