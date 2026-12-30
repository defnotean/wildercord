package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.MasterApproach;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasterWalkTest {
    private static final MasterWalk.Ground PAVING=(x,y,z)->y;

    @Test void aBootBearsWeightAtOnePlaceUntilItLifts(){
        var visits=new HashSet<MasterApproach>();
        var strides=new HashSet<Float>();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var school=MastersRules.schoolId(i);
            var way=MasterApproach.of(school);
            assertTrue(visits.add(way));
            assertTrue(strides.add(way.stride()));
            for(boolean left:new boolean[]{false,true}){
                var walk=new MasterWalk();
                var ankle=new Matrix4f();
                int[] probes={0};
                MasterWalk.Ground paving=(x,y,z)->{probes[0]++;return y+.125;};
                var fixed=new Vector3f[2];
                int pairs=0,plants=0;
                float scale=left?.91f:1.12f;
                for(int frame=0;frame<240;frame++){
                    float tick=frame*.25f;
                    // Round a corner mid-plant, the head and trunk
                    // turning over three ticks after the route bends.
                    float yaw=73+9*(float)Math.sin(tick*.2)-72*Math.clamp((tick-21)/3,0,1);
                    double co=Math.cos(Math.toRadians(yaw)),si=Math.sin(Math.toRadians(yaw));
                    double x=14-Math.min(21,tick)*.107;
                    double z=10+Math.min(21,tick)*.035+Math.max(0,tick-21)*.11;
                    var step=walk.sample(school,tick,x,15,z,yaw,scale,left,paving);
                    assertSame(step,walk.sample(school,tick,x,15,z,yaw,scale,left,paving));
                    if(tick>=5)assertTrue(step.left().planted() || step.right().planted());
                    for(int side:new int[]{-1,1}){
                        var foot=side<0?step.right():step.left();
                        int k=side<0?0:1;
                        if(foot.planted()){
                            step.place(ankle,side,-.7f,.8f);
                            var toe=ankle.transformPosition(0,-2,-2.13f,new Vector3f());
                            double sideways=toe.x*(left?-1:1),forward=-toe.z;
                            var point=new Vector3f((float)(x+(co*sideways-si*forward)*scale/16),
                                    toe.y*scale/16,(float)(z+(si*sideways+co*forward)*scale/16));
                            assertEquals(.125f,point.y,.0001f);
                            if(fixed[k]!=null){
                                assertTrue(fixed[k].distance(point)<.0001f,school+" at "+tick);
                                pairs++;
                            }else plants++;
                            fixed[k]=point;
                        }else fixed[k]=null;
                    }
                }
                assertTrue(pairs>185);
                assertTrue(plants>=6 && plants<=15);
                assertEquals(plants,probes[0]);
                // An observer returning after an unload sees a fresh stance.
                var returned=walk.sample(school,64,31,12,38,145,scale,left,paving);
                assertEquals(0,returned.travel());
                assertEquals(0,returned.greeting());
                assertEquals(plants,probes[0]);
            }
        }
    }

    @Test void stopBeforeGreetingAndYieldToTheNextAction(){
        var walk=new MasterWalk();
        for(int n=0;n<=75;n++){
            var step=walk.sample("echo",n,.5,65,.5+.1*Math.min(n,20),0,1,false,PAVING);
            if(n>=5 && n<=20)assertEquals(1,step.travel());
            if(n>=26)assertEquals(0,step.travel());
            if(n<34 || n>68)assertEquals(0,step.greeting());
            if(n==45)assertEquals(1,step.greeting());
        }
        walk.leave();
        assertEquals(0,walk.sample("echo",76,.5,65,2.5,0,1,false,PAVING).travel());
        assertEquals(0,walk.sample("stone",77,.5,65,2.6,0,1,false,PAVING).travel());
    }

    @Test void everyCutClearsThePavingDuringStrideAndSalute() throws Exception {
        var faults=new ArrayList<String>();
        var rig=MasterRig.get();
        var vertex=new Vector3f();
        var greetings=new HashSet<List<Integer>>();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var school=MastersRules.schoolId(i);
            var walk=new MasterWalk();
            var suit=MasterDress.read(rig,school);
            float low=Float.MAX_VALUE;
            String part="";
            for(int j=0;j<=90;j++){
                float tick=j;
                var step=walk.sample(school,tick,1,18,Math.min(tick,35)*.103,0,1,false,PAVING);
                var pose=rig.sample(rig.clip("idle"),tick/20,rig.newPose());
                MasterWalk.perform(rig,pose,step,tick);
                pose.scale(rig.sword,0);
                var at=rig.matrices(pose);
                var clothes=suit.dress(at,j%2==0?suit.figure:suit.distant,step);
                if(j==60){
                    var signature=new ArrayList<Integer>();
                    for(String bone:List.of("arm_r","arm_l","forearm_r","forearm_l","head")){
                        var b=at[rig.index(bone)];
                        signature.add(Math.round(100*b.m12()));
                        signature.add(Math.round(100*b.m10()));
                    }
                    assertTrue(greetings.add(signature),school);
                }
                for(int bone=0;bone<clothes.length;bone++){
                    String name=rig.bones[bone].name();
                    assertTrue(at[bone].isFinite(),school+" "+name);
                    if(name.startsWith("foot") || name.startsWith("shin"))continue;
                    var mesh=clothes[bone];
                    for(int q=0;q<mesh.length;q+=MasterRig.QUAD){
                        for(int v=q;v<q+20;v+=5){
                            at[bone].transformPosition(mesh[v],mesh[v+1],mesh[v+2],vertex);
                            if(vertex.y<low){low=vertex.y;part=name+" at "+j;}
                        }
                    }
                }
            }
            if(low<-.04f)faults.add(school+" "+part+" "+low);
        }
        assertEquals(List.of(),faults);
    }
}
