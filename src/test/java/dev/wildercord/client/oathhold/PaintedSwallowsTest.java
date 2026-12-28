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
        double startX,midX,startY,midY,winding;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            switch(vertices%4){
                case 0 -> {startX=x;startY=y;}
                case 1 -> {midX=x;midY=y;}
                case 2 -> winding+=(midX-startX)*(y-startY)-(midY-startY)*(x-startX);
            }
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


    @Test void bothWingsShowTheirEnamelSideToTheLight(){
        var n=new Count();
        // Fine gold threads cross in view space. Draw both sides of
        // each thread to cancel their contribution to the signed area.
        var d=new FairPaint(new PoseStack().last(),n,true);
        d.preserveFaces();
        double area=0;
        for(int sign:new int[]{1,-1}){
            n.winding=0;
            d.push(0,0,0).scale(sign,1,1);
            d.panel(d.pos(0,0,0),d.pos(2,0,0),d.pos(2,2,0),d.pos(0,2,0),0xffffff);
            assertEquals(4,n.winding,1.e-6);
            d.push(0,0,0).scale(-1,1,1);
            d.panel(d.pos(0,0,0),d.pos(2,0,0),d.pos(2,2,0),d.pos(0,2,0),0xffffff);
            assertEquals(8,n.winding,1.e-6);
            d.pop();
            SwallowCarving.courier(d,true);
            SwallowCarving.breakers(d,true);
            d.pop();
            if(sign>0)area=n.winding;
            else assertEquals(area,n.winding,2.e-4);
        }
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
