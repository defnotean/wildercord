package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.SecondHelping;
import java.util.HashSet;

class PaintedSwallowsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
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


    @Test void sixteenIndependentLightsEvenWhenTheBirdsAreFarAway(){
        assertEquals(0,PaintedSwallows.lamps(SecondHelping.EMPTY));
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n);
        var origin=d.pos(1,2,3);
        for(boolean fine:new boolean[]{true,false}){
            var marks=new HashSet<Long>();
            int limit=0;
            for(int mask=-1;mask<=16;mask++){
                n.vertices=0;
                n.point=n.pigment=0;
                PaintedSwallows.draw(d,mask<0?0:mask==16?65535:1<<mask,68.37,mask%2==0,fine,true);
                assertEquals(origin,d.pos(1,2,3));
                assertEquals(0,n.vertices%4);
                assertTrue(n.vertices>4200 && n.vertices<50000,"stone and brass "+n.vertices);
                assertTrue(marks.add(n.pigment));
                limit=Math.max(limit,n.vertices);
            }
            System.out.println("SWALLOW relief near="+fine+" peak "+limit);
        }
    }
}
