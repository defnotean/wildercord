package dev.wildercord.aura.world;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class CounterweightTest {
    @Test void wristOnlyRisesWhenTheActualHeelOrTrainWouldBrushTheFloor(){
        for(var entry:SwordMesh.SCHOOL.entrySet()){
            var mesh=entry.getValue();
            float[] points=mesh.positions();
            for(int pitch=-90; pitch<=90; pitch+=5){
                for(int roll=0;roll<360;roll+=22){
                    var q=new Quaternionf().rotationYXZ(.43F,(float)Math.toRadians(pitch),(float)Math.toRadians(roll));
                    var up=q.transformInverse(0,1,0,new Vector3f());
                    float height=mesh.wristFloor(up);
                    var grip=new Matrix4f().translationRotate(0, height, 0, q);
                    float bottom=Float.POSITIVE_INFINITY;
                    var tmp=new Vector3f();
                    for(int i=0;i<points.length;i+=3){
                        if(points[i+2]<0)continue;
                        bottom=Math.min(bottom,grip.transformPosition(points[i],points[i+1],points[i+2],tmp).y);
                    }
                    assertTrue(bottom>=.219F,entry.getKey());
                    if(height>10.72F)assertEquals(.22F,bottom,.001F,entry.getKey());
                    if(pitch==90)assertTrue(height>12,entry.getKey());
                    if(pitch==-90)assertEquals(10.72F,height,.001F,entry.getKey());
                }
            }
        }
    }
}
