package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GlassMeshTest {
    private static class Count implements VertexConsumer {
        int vertices;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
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

    @Test void wholeCutAtBothDistances(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        d.push(13,-7,39).yaw(-.46);
        var origin=d.pos(3,1,2);
        for(int i=0;i<12;i++)for(boolean fine:new boolean[]{true,false}){
            n.vertices=0;
            double t=i*19.927;
            BlowingHouse.draw(d,t,fine,i%2==0,i%5);
            assertEquals(origin,d.pos(3,1,2));
            assertTrue(n.vertices>11000 && n.vertices<(fine?135000:86000),"wyrm "+n.vertices);
            assertEquals(0,n.vertices%4);
            n.vertices=0;
            LamplightAtlas.draw(d,t,fine,i%2==1,(1<<i)-1);
            assertEquals(origin,d.pos(3,1,2));
            assertTrue(n.vertices>11000 && n.vertices<(fine?135000:86000),"atlas "+n.vertices);
            assertEquals(0,n.vertices%4);
        }
        d.pop();
    }
}
