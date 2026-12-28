package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class StandardsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<7);
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){pigment=31*pigment+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){pigment=31*pigment+a+17*b+41*c+73*d;return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    @Test void articulatedStandardsStayOnTheSameHandThroughTheTurn(){
        var near=new Count();
        var d=new FairPaint(new PoseStack().last(),near,true);
        var origin=d.pos(1,2,3);
        int peak=0;
        var colors=new HashSet<Long>();
        for(var f:SunBearer.ALL){
            var turns=new HashSet<Long>();
            for(int t:new int[]{-68,26,48,71,86,102,119,130}){
                var p=LampHands.at(f,RoadSalute.pose(f,t,false),31,1,true,t*.22,t<0?.74:0);
                var joints=p.joints();
                for(var q:joints.values())assertTrue(q.isFinite());
                for(int s:new int[]{-1,1}){
                    var shoulder=joints.get("body").transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    float r=p.hand(s).distance(shoulder);
                    assertTrue(r>=1.479 && r<=8.691);
                }
                for(int dist:new int[]{2,1,0}){
                    near.point=near.pigment=near.vertices=0;
                    p.draw(d,dist,15728880);
                    assertEquals(origin,d.pos(1,2,3));
                    int n=near.vertices;
                    assertEquals(0,n%4);
                    assertTrue(n>800 && n<20000,"vertices "+n);
                    peak=Math.max(peak,n);
                    if(dist==2)assertTrue(turns.add(near.point));
                    if(dist==2 && t==26)colors.add(near.pigment);
                }
            }
        }
        assertEquals(32,colors.size());
        System.out.println("SUN ROAD peak "+peak);
    }
}
