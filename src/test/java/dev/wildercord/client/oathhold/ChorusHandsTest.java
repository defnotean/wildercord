package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.StreetChorus;

class ChorusHandsTest {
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


    @Test void eachOfTheTenCrownsHasASilhouetteAndMovingParts(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        var emblems=new java.util.HashSet<Long>();
        for(var f:StreetChorus.ALL){
            if(f.part()==StreetChorus.Part.CROWN){
                n.point=0;
                ChorusBadge.standard(d,f,89,0,2);
                long still=n.point;
                assertTrue(emblems.add(still));
                n.point=0;
                ChorusBadge.standard(d,f,93,0,2);
                assertNotEquals(still,n.point,f.banner());
                n.vertices=0;
                SongSilk.garland(d,f,123,2,false);
                assertTrue(n.vertices<18000 && n.vertices>3000,"silk "+n.vertices);
                assertEquals(origin,d.pos(1,2,3));
            }
            for(int t:new int[]{0,37,60,91,154,198,229}){
                var move=ChorusHands.at(f,t,181,.93F,0,true,.413*t,.29,t>155);
                var joints=move.joints();
                assertTrue(joints.size()>=12 && joints.values().stream().allMatch(q->q.isFinite()));
                for(int i=0;i<=2;i++){
                    n.vertices=0;
                    move.draw(d,i,0);
                    assertEquals(0,n.vertices%4);
                    assertEquals(origin,d.pos(1,2,3));
                    int max=i==0?9350:20500;
                    assertTrue(n.vertices>0 && n.vertices<max,"cost "+f.name()+" "+n.vertices);
                }
            }
        }
        assertEquals(10,emblems.size());
    }
}
