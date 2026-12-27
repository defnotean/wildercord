package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.world.sites.oathhold.SwanLine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SwanMeshTest {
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

    @Test void noLeakBetweenTheCarriagesAndTheStreet(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        d.push(97,13,-54).yaw(-.46);
        var first=d.pos(1,2,3);
        for(int i=0;i<12;i++){
            var ride=SwanLine.carAt(i,112);
            for(boolean fine:new boolean[]{true,false}){
                n.vertices=0;
                SwanCoach.draw(d,i%6,ride,i*20.1,fine,(i%2+1)*2048);
                assertEquals(first,d.pos(1,2,3));
                assertTrue(n.vertices>4000 && n.vertices<(fine?48000:17400),"cabin "+n.vertices);
                n.vertices=0;
                SwanIron.upper(d,i,i*15,989.5,fine);
                SwanIron.booth(d,22.44,i,i*12,fine);
                SwanIron.lamp(d,77,true);
                SwanIron.rib(d,fine,SwanLine.side(i),true);
                assertEquals(first,d.pos(1,2,3));
                SwanLanding.tree(d,i,fine);
                SwanLanding.cart(d,i-6,fine);
                SwanLanding.ship(d,i%4,884.417,fine);
                SwanLanding.pavement(d,2.13,fine);
                assertEquals(first,d.pos(1,2,3));
                assertTrue(n.vertices>5000 && n.vertices<64000,"road "+n.vertices);
                assertEquals(0,n.vertices%4);
            }
        }
        d.pop();
    }
}
