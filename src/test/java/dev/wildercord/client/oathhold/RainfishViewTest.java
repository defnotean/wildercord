package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.world.sites.oathhold.FairDay;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RainfishViewTest {
    private static class Count implements VertexConsumer {
        int vertices;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite fin");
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

    @Test void everyGuestFinAndDialClosesItsOwnMatrices(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        for(int i=0;i<18;i++){
            var before=d.pos(1,2,3);
            double tick=i*27.361;
            for(var fair:new FairDay[]{FairDay.SHELL,FairDay.REEF,FairDay.BELL,FairDay.KOI}){
                RainSigns.draw(fair,d,tick,i%2==0?0x13ffff:4);
                assertEquals(before,d.pos(1,2,3));
            }
            RainGarden.draw(d,tick,0xfff,11*i,i%3==0);
            RainArches.ornament(d,tick,i%5,i*7,i%3==0,i%2==0);
            assertEquals(before,d.pos(1,2,3));
            n.vertices=0;
            Raindrop.swim(d,tick,(i-9)/9.,i%3==0,i%2==0,i%3==1,i%3==2);
            assertEquals(before,d.pos(1,2,3));
            assertEquals(0,n.vertices%4);
            assertTrue(n.vertices>6000 && n.vertices<89000,"mesh "+n.vertices);
        }
    }
}
