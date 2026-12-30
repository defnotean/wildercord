package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MastersRules;
import java.util.ArrayList;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Work on the visible triangles after the client's skeleton and
 * planted-foot solve. The cut and the camera both matter here. */
class DrapeClearanceTest {
    @Test void hemsAndSashesClearTheCourtyard() throws Exception {
        var rig=MasterRig.get();
        var faults=new ArrayList<String>();
        var vertex=new Vector3f();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var school=MastersRules.schoolId(i);
            var suit=MasterDress.read(rig,school);
            float low=Float.MAX_VALUE;
            String part="";
            for(int j=0;j<12;j++){
                var pose=rig.sample(rig.clip("idle"),j*.243f,rig.newPose());
                MasterCourtesy.rest(rig,pose,school);
                for(var panels:new float[][][]{suit.figure,suit.distant}){
                    var at=rig.matrices(pose);
                    var dress=suit.dress(at,panels);
                    for(int bone=0;bone<dress.length;bone++){
                        String name=rig.bones[bone].name();
                        if(name.startsWith("foot") || name.startsWith("shin"))continue;
                        var mesh=dress[bone];
                        for(int q=0;q<mesh.length;q+=MasterRig.QUAD){
                            for(int v=q;v<q+20;v+=5){
                                at[bone].transformPosition(mesh[v],mesh[v+1],mesh[v+2],vertex);
                                if(vertex.y<low){low=vertex.y;part=name;}
                            }
                        }
                    }
                }
            }
            if(low<-.04f)faults.add(school+" "+part+" "+low);
        }
        assertEquals(java.util.List.of(),faults);
    }

    /** Sample the upper and lower bulbs across the hanging stole.
     * Check for cloth in front of the embroidery through the idle
     * and rising guard, both at close range and in the distance. */
    @Test void bothBulbsRemainInFrontOfTheLining() throws Exception {
        var rig=MasterRig.get();
        var suit=MasterDress.read(rig,"hourglass");
        int sash=rig.index("ribbons");
        var blade=MasterBlade.ARSENAL.get("hourglass");
        for(var panels:new float[][][]{suit.figure,suit.distant}){
            for(int j=0;j<25;j++){
                var pose=rig.sample(rig.clip("idle"),j*.351f,rig.newPose());
                if(j<9){
                    MasterCourtesy.rest(rig,pose,"hourglass");
                }else{
                    float raise=(j-9)/15f;
                    var guard=SchoolGuard.stance(rig,pose,"hourglass",SchoolGuard.school("hourglass"),
                            j*3,j*.44F,raise,.2f,.45f,1-raise);
                    SchoolGuard.wield(rig,pose,blade,guard,0);
                    pose.scale(rig.sword,1);
                }
                var at=rig.matrices(pose);
                var dress=suit.dress(at,panels);
                var chart=face(dress[sash],0,at[sash]);
                for(float u:new float[]{.39f,.5f,.61f}){
                    for(float v:new float[]{.452f,.503f,.635f,.676f}){
                        var left=new Vector3f(chart[1]).lerp(chart[0],v);
                        var right=new Vector3f(chart[2]).lerp(chart[3],v);
                        var stitch=left.lerp(right,u);
                        for(String panel:new String[]{"hips","leg_l","leg_r","coat_l","coat_r"}){
                            int bone=rig.index(panel);
                            var cloth=dress[bone];
                            for(int k=0;k<cloth.length;k+=MasterRig.QUAD){
                                var f=face(cloth,k,at[bone]);
                                if(inFront(stitch,f[0],f[1],f[2]) || inFront(stitch,f[0],f[2],f[3]))
                                    fail("Hourglass hidden by "+panel+" at "+j+" "+u+" "+v);
                            }
                        }
                    }
                }
            }
        }
    }

    private static Vector3f[] face(float[] mesh,int offset,Matrix4f matrix){
        var result=new Vector3f[4];
        for(int i=0;i<4;i++){
            int k=offset+5*i;
            result[i]=matrix.transformPosition(mesh[k],mesh[k+1],mesh[k+2],new Vector3f());
        }
        return result;
    }

    private static boolean inFront(Vector3f p,Vector3f a,Vector3f b,Vector3f c){
        float abx=b.x-a.x,aby=b.y-a.y,acx=c.x-a.x,acy=c.y-a.y;
        float det=abx*acy-aby*acx;
        if(Math.abs(det)<.00001f)return false;
        float x=p.x-a.x,y=p.y-a.y;
        float u=(x*acy-y*acx)/det,v=(abx*y-aby*x)/det;
        return u>=0 && v>=0 && u+v<=1 && a.z+u*(b.z-a.z)+v*(c.z-a.z)<p.z-.01f;
    }
}
