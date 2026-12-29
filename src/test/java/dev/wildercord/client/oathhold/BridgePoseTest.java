package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.world.sites.oathhold.BridgeTurn;
import dev.wildercord.world.sites.oathhold.GateHours;
import java.util.HashSet;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BridgePoseTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<21);
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){pigment=31*pigment+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){pigment=31*pigment+a+17*b+41*c+73*d;return this;}
        @Override public VertexConsumer setUv(float u,float v){
            if(!(u>=0 && u<=1 && v>=0 && v<=1))fail("texture outside sheet");
            uv=31*uv+Float.floatToIntBits(u)-27*Float.floatToIntBits(v);return this;
        }
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    private static Vector3f wrist(LampHands h,int side){
        var joints=h.joints();
        var tag=side==1?"right":"left";
        var spine=joints.get("body");
        var arm=new Quaternionf(spine).mul(joints.get("arm_"+tag));
        var fore=new Quaternionf(arm).mul(joints.get("fore_"+tag));
        return new Vector3f(6.25F*side,9.85F,.12F).rotate(spine)
            .add(0,11.4F+h.lift(),0)
            .add(new Vector3f(0,-4.73F,-.12F).rotate(arm))
            .add(new Vector3f(0,-4.05F,-.24F).rotate(fore));
    }
    @Test void threadWeightAndStaffFollowTheirOwnWristsAtAllEightBridges(){
        long start=15180;
        var ink=new Count();
        var pen=new FairPaint(new PoseStack().last(),ink,true);
        var origin=pen.pos(2,3,4);
        int samples=0;
        for(var f:GateHours.ALL)if(f.atDrum()){
            var shapes=new HashSet<Long>();
            for(int method=1;method<=3;method++){
                boolean show=method==3 || f.job()==GateHours.Job.DRUM || (method==1)==(f.job()==GateHours.Job.ROPE);
                long cue=BridgeTurn.cue(start,69,method,true,true,show);
                for(int i=0;i<69;i+=4){
                    var frame=BridgeTurn.frame(cue,start+i);
                    var p=LampHands.at(f,start+i,0,1,true,0,0,false,frame);
                    assertTrue(p.joints().get("mouth").equals(new Quaternionf(),.001F),"invented speech");
                    for(int side:new int[]{1,-1}){
                        var target=p.hand(side);
                        assertTrue(wrist(p,side).distance(target)<.012,f.name());
                        samples++;
                    }
                    if(i!=32)continue;
                    ink.vertices=0;ink.point=0;
                    p.draw(pen,2,15728880);
                    assertEquals(origin,pen.pos(2,3,4));
                    assertTrue(ink.vertices>=120 && ink.vertices<7200);
                    shapes.add(ink.point);
                }
            }
            assertEquals(3,shapes.size(),f.name());
        }
        assertEquals(2592,samples);
    }
}
