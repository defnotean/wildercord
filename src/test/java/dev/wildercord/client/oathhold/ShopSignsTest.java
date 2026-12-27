package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.ShopWindow;

class ShopSignsTest {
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


    @Test void sixteenTradesWithTheirOwnModelsAndAnimation(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var original=d.pos(1,2,3);
        var contours=new java.util.HashSet<Long>();
        for(int i=0;i<16;i++){
            count.point=0;
            HangingGoods.symbol(d,i,219,2);
            long stamp=count.point;
            assertTrue(contours.add(stamp),"duplicate "+i);
            count.point=0;
            HangingGoods.symbol(d,i,241,2);
            assertNotEquals(stamp,count.point,"static "+i);
        }
        for(var f:ShopWindow.ALL)for(int k=0;k<3;k++){
            count.vertices=0;
            ShopSigns.draw(d,f,142,k,k!=0,true);
            assertEquals(0,count.vertices%4);
            assertEquals(original,d.pos(1,2,3));
            assertTrue(count.vertices>300 && count.vertices<(k==0?3800:17000),
                "trade "+f.shop()+" at "+k+" cost "+count.vertices);
        }
    }
}
