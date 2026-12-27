package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FourTidesMeshTest {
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

    @Test void motionAndCullingAtBothDistances(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        d.push(13,-7,39).yaw(-.46);
        var origin=d.pos(3,1,2);
        for(var gate:dev.wildercord.world.sites.oathhold.Season.PORTS){
            for(int i=0;i<9;i++)for(boolean fine:new boolean[]{true,false}){
                n.vertices=0;
                FourTides.draw(d,gate,i*15.776,fine,i%2==0,i/8.);
                assertEquals(origin,d.pos(3,1,2),gate.name);
                assertTrue(n.vertices>9000 && n.vertices<(fine?143000:84000),gate.name+" "+fine+" "+n.vertices);
                assertEquals(0,n.vertices%4);
            }
        }
        d.pop();
    }

    @Test void paperFiguresAndGateChanges(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        d.push(.81,1.87,-2).tip(.15).yaw(1.1);
        var origin=d.pos(3,1,2);
        for(int i=0;i<10;i++){
            n.vertices=0;
            RescuePaper.boat(d,i*16.389,0x931b33,i%2==0,i%5,i*1.611,i*.779,true);
            assertEquals(origin,d.pos(3,1,2));
            assertTrue(n.vertices>908 && n.vertices<48000,"skiff "+n.vertices);
            assertEquals(0,n.vertices%4);
        }
        for(var gate:dev.wildercord.world.sites.oathhold.Season.PORTS){
            var race=new dev.wildercord.world.sites.oathhold.FoldRace(net.minecraft.core.BlockPos.ZERO,gate.ordinal(),0,3,255);
            for(int k:new int[]{-1,0,78,122,race.cross(3),race.cross(4),race.finish()+29}){
                n.vertices=0;
                new PaddleLights(k<0?null:race,0,.063,3).draw(d,gate,k,true,0x8888);
                assertEquals(origin,d.pos(3,1,2));
                assertEquals(0,n.vertices%4);
                assertTrue(n.vertices>6000 && n.vertices<102000,"fleet "+n.vertices);
            }
        }
        d.pop();
    }
}
