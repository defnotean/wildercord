package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MasterApproach;
import dev.wildercord.aura.world.MastersRules;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasterDrawTest {
    @Test void aLateObserverSeesTheSamePresentation(){
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var id=MastersRules.schoolId(i);
            var ticks=MasterApproach.drawTicks(id);
            assertEquals(0,MasterDraw.phase(Long.MAX_VALUE,1360,id));
            assertEquals(0,MasterDraw.phase(1370,1369.7,id));
            assertEquals(.5f,MasterDraw.phase(1370,1370+ticks*.5,id));
            assertEquals(1,MasterDraw.phase(-1,0,id));
            assertEquals(1,MasterDraw.phase(1370,1370+ticks,id));
        }
    }

    private static Vector3f at(Matrix4f m,float x,float y,float z){
        return m.transformPosition(x,y,z,new Vector3f());
    }

    @Test void aContinuousHandOverWithOneFullLengthSwordPerSchool() throws Exception {
        var rig=MasterRig.get();
        var faults=new ArrayList<String>();
        for(int i=0;i<MastersRules.SCHOOLS;i++){
            var id=MastersRules.schoolId(i);
            var suit=MasterDress.read(rig,id);
            var blade=MasterBlade.ARSENAL.get(id);
            var way=SchoolGuard.school(id);
            var walk=new MasterWalk();
            Vector3f last=null,previous=null;
            float floor=100,maxGrip=0,maxTip=0,maxSlip=0;
            int worst=0;
            for(int j=0;j<=100;j++){
                float t=j/100f,age=100+MasterApproach.drawTicks(id)*t;
                var pose=rig.sample(rig.clip("idle"),age/20,rig.newPose());
                var step=walk.sample(id,age,5,64,8,0,1,false,(x,y,z)->y);
                var hold=SchoolGuard.stance(rig,pose,id,way,age,0,0,0);
                SchoolGuard.wield(rig,pose,blade,hold,0);
                pose.scale(rig.sword,1);
                var draw=MasterDraw.begin(rig,blade,pose,step,age,t);
                if(j==0){
                    pose=rig.sample(rig.clip("idle"),age/20,rig.newPose());
                    MasterWalk.perform(rig,pose,step,age);
                    pose.scale(rig.sword,0);
                }
                var matrices=rig.matrices(pose);
                suit.dress(matrices,suit.figure,step,draw);
                Matrix4f sword=matrices[rig.sword];
                assertTrue(sword.isFinite(),id);
                assertEquals(1f,sword.determinant3x3(),.001f,id);
                assertEquals(0,matrices[rig.sheathHilt].determinant3x3(),.001f,id);
                floor=Math.min(floor,blade.lowest(sword));
                var center=at(sword,0,0,0);
                var tip=at(sword,0,0,-blade.reach());
                assertEquals(blade.reach(),center.distance(tip),.001f,id);
                if(previous!=null){
                    float delta=previous.distance(tip);
                    if(delta>maxTip){maxTip=delta;worst=j;}
                    maxGrip=Math.max(maxGrip,last.distance(center));
                }
                if(t>=.21f){
                    boolean primary=draw.hand(-1)>.9999f;
                    assertTrue(primary || draw.hand(1)>.9999f);
                    var joint=matrices[rig.index(primary?"hand_r":"hand_l")];
                    var palm=at(joint,0,-1,0);
                    maxSlip=Math.max(maxSlip,palm.distance(at(sword,0,0,primary?0:draw.wrap())));
                }
                if(j==100){
                    assertTrue(sword.equals(draw.guard(),.0001f),id+" guard changed");
                }
                previous=tip;last=center;
            }
            if(floor<-.001f || maxGrip>1.2f || maxTip>11 || maxSlip>.002f)
                faults.add(id+" floor "+floor+" grip "+maxGrip+" point "+maxTip+" at "+worst+" slip "+maxSlip);
        }
        assertEquals(List.of(),faults);
    }
}
