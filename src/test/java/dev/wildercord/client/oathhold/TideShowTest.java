package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.world.sites.oathhold.FairDay;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TideShowTest {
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

    @Test void everyLayerClosesItsStackOnBothJourneys(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n);
        for(int i=0;i<14;i++){
            var show=new TideShow(i,0x7f,0,0,12,i&1);
            double tick=i*36.31;
            for(var f:new FairDay[]{FairDay.ORRERY,FairDay.STACKS,FairDay.LILY,FairDay.ORGAN}){
                var before=d.pos(1,2,3);
                show.draw(f,d,tick,true);
                assertEquals(before,d.pos(1,2,3),f.name);
            }
            LastLight.swim(d,tick,1.,i%2==0,true,true);
            assertEquals(0,n.vertices%4);
            assertTrue(n.vertices>11000);
            n.vertices=0;
        }
    }
}
