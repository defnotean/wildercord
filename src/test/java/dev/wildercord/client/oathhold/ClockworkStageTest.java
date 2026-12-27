package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClockworkStageTest {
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


    @Test void allTheRescuesAndBothEndingsMove(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        var scenes=new java.util.HashSet<Long>();
        for(int i=0;i<6;i++){
            long key=(83<<3)|(i+1);
            assertEquals(0,ToyTheatre.phase(i,83,key));
            assertEquals(120,ToyTheatre.phase(i,203,key));
            assertEquals(ToyTheatre.phase(i,329,0),ToyTheatre.phase(i,329,key));
            for(boolean fine:new boolean[]{false,true}){
                for(int end=0;end<=2;end++){
                    for(int k:new int[]{0,8,68,124,151,202,233}){
                        n.point=0;n.vertices=0;
                        ToyTheatre.show(d,i,k+83,key,end,fine,true,k%2==1);
                        assertEquals(origin,d.pos(1,2,3));
                        assertTrue(n.vertices>620 && n.vertices<(fine?26800:20800),"theatre "+n.vertices);
                        assertEquals(0,n.vertices%4);
                        if(k==202 && fine)assertTrue(scenes.add(n.point),"same scene "+i+"/"+end);
                    }
                }
            }
        }
        assertEquals(18,scenes.size());
    }
    @Test void distinctMovingHulls(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        var shapes=new java.util.HashSet<Long>();
        for(int i=0;i<6;i++)for(boolean fine:new boolean[]{false,true})for(int k=0;k<31;k++){
            n.vertices=0;n.point=0;
            LittleHull.ship(d,i,k,fine,true);
            assertEquals(origin,d.pos(1,2,3));
            assertTrue(n.vertices>540 && n.vertices<(fine?4100:2900),"hull "+i+" vertices "+n.vertices);
            assertEquals(0,n.vertices%4);
            if(k==1 && fine)assertTrue(shapes.add(n.point));
        }
        assertEquals(6,shapes.size());
    }
}
