package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LanternLightTest {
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


    @Test void bothSidesOfEveryPictureAndTheAirborneCage(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var start=d.pos(1,2,3);
        LetterLights.counter(d,254,true);
        Swallow.fly(d,73);
        assertEquals(start,d.pos(1,2,3));
        for(int i=0;i<10;i++){
            for(int age:new int[]{-1,0,4,128,166,205,289,393,396}){
                var l=age<0?LetterLights.window(i,73):LetterLights.lift(i,age,73+age);
                assertTrue(l.k()>.02 && l.y()>1);
                var count=new int[1];
                LetterLights.paper(d,l,(p,u,v)->{
                    assertTrue(p.isFinite());
                    assertTrue(u>=18 && u<233 && v>=41 && v<201);
                    count[0]++;
                });
                assertEquals(64,count[0]);
                assertEquals(start,d.pos(1,2,3));
                n.vertices=0;
                l.locate(d);
                LetterLights.lantern(d,l,173+age,true);
                d.pop();
                assertEquals(start,d.pos(1,2,3));
                assertTrue(n.vertices>1000 && n.vertices<150000,"cost "+n.vertices);
                assertEquals(0,n.vertices%4);
            }
        }
    }
    @Test void approachBearingAndHeight(){
        assertEquals("Ahead 10",Swallow.cue(0,0,10,0));
        assertEquals("Behind 10",Swallow.cue(10,0,0,90));
        assertEquals("Right 10",Swallow.cue(-10,0,0,0));
        assertEquals("Left 10",Swallow.cue(0,0,-10,-90));
        assertEquals("Up 14",Swallow.cue(1,14,0,0));
        assertEquals("Down 22",Swallow.cue(1,-22,0,50));
        assertEquals("Here",Swallow.cue(1,2,1,90));
    }
}
