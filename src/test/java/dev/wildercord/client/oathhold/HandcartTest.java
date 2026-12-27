package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.BarrowFolk;

class HandcartTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    @Test void aStandstillAndAPivotDoNotRollTheWheels(){
        var w=new BarrowHands.Wheel();
        assertEquals(0,w.on(0,0,0));
        assertEquals(1,w.on(0,.441,0),1e-6);
        for(int n=0;n<108;n++)assertEquals(1,w.on(0,.441,0),1e-6);
        double r=BarrowFolk.REACH;
        for(int a=0;a<=180;a+=3)assertEquals(1,w.on(r*Math.sin(Math.toRadians(a)),
            .441+r*(1-Math.cos(Math.toRadians(a))),a),1e-6);
        assertEquals(2,w.on(0,2*r,180),1e-6);
        assertEquals(2,w.on(30,8,180),1e-6);
    }
    @Test void wheelsLoadsGripsAndParcels(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        var contours=new java.util.HashMap<Integer,Long>();
        for(var f:BarrowFolk.ALL){
            if(f.seller() && !contours.containsKey(f.cargo())){
                n.point=0;
                Goods.sell(d,f,181,true);
                assertFalse(contours.containsValue(n.point));
                contours.put(f.cargo(),n.point);
            }
            for(int k:new int[]{0,31,49,99,132,224,384,542}){
                long t=1601L*f.half()*2-f.offset()+k;
                var at=f.step(t);
                var pose=BarrowHands.at(f,t,(float)at.yaw(),f.id()%2==0?.89F:1.107F,t-k+27,true,k>=49);
                var joints=pose.joints();
                assertTrue(joints.size()>=12 && joints.values().stream().allMatch(q->q.isFinite()));
                for(int i=0;i<=2;i++){
                    n.vertices=0;
                    pose.draw(d,i,0);
                    assertEquals(0,n.vertices%4);
                    assertEquals(origin,d.pos(1,2,3));
                    int max=!f.seller()?1600:i==2?15800:i==1?10300:5300;
                    assertTrue(n.vertices>0 && n.vertices<max,"model "+f.cargo()+"/"+i+" "+n.vertices);
                }
            }
        }
        assertEquals(16,contours.size());
    }
}
