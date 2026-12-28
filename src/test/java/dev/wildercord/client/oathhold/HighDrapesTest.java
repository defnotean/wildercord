package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.GateLivery;
import java.util.HashSet;

class HighDrapesTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        boolean stair;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)<18 && Math.abs(z)<14 && y>2 && y<24);
            // The flat inlay never intrudes on the equipment or people above it.
            if(y>2.06F && Math.abs(x)<7.6 && y<=5.2)fail("low fitting "+x+" "+y+" "+z);
            if(stair && z<-1 && y<4-z)fail("stair headroom");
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


    @Test void silkMovesAboveTheCrowdAndEachDeviceReadsAtADistance(){
        var q=new Count();
        var d=new FairPaint(new PoseStack().last(),q);
        var at=d.pos(0,0,1);
        for(int lod=0;lod<=2;lod++){
            var distinct=new HashSet<Long>();
            int peak=0;
            for(var g:GateLivery.ALL){
                var phase=new HashSet<Long>();
                q.stair=g.stair();
                for(int t:new int[]{0,17,78,107,379}){
                    q.vertices=0;
                    q.point=q.pigment=0;
                    HighDrapes.draw(d,g,t,t>60,lod);
                    assertEquals(at,d.pos(0,0,1));
                    assertEquals(0,q.vertices%4);
                    peak=Math.max(peak,q.vertices);
                    assertTrue(phase.add(q.point));
                    if(t==0)assertTrue(distinct.add(q.pigment));
                }
            }
            System.out.println("VAULT quality "+lod+" peak "+peak);
            assertTrue(peak<new int[]{35000,59000,98000}[lod]);
        }
    }
}
