package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class PuppetStageTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        double maxY,minY;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
            maxY=Math.max(maxY,y);minY=Math.min(minY,y);
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){pigment=31*pigment+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){pigment=31*pigment+a+17*b+41*c+73*d;return this;}
        @Override public VertexConsumer setUv(float u,float v){
            if(!(u>=0 && u<=1 && v>=0 && v<=1))fail("texture outside sheet");
            uv=31*uv+Float.floatToIntBits(u)-27*Float.floatToIntBits(v);return this;
        }
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    @Test void allEightHaveMotionAndTheTwoEndingsHaveDifferentCarvings(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(0,0,0);
        var plates=new HashSet<Long>();
        int peak=0;
        for(int i=0;i<8;i++){
            var poses=new HashSet<Long>();
            for(int t=0;t<88;t+=3){
                ink.point=0;
                ClockworkCast.act(d,i,t+.1,2);
                assertTrue(poses.add(ink.point));
                assertEquals(at,d.pos(0,0,0));
            }
            for(int end=1;end<3;end++){
                ink.point=0;ink.pigment=0;
                PuppetStage.chapter(d,i,end,36,2);
                assertTrue(plates.add(ink.point+ink.pigment),"ending "+i+" "+end);
                assertEquals(at,d.pos(0,0,0));
            }
            ink.minY=ink.maxY=0;
            var f=PennyPlayer.get(4*i+1);
            for(int lod=0;lod<3;lod++)for(int u=0;u<880;u+=19){
                ink.point=0;ink.pigment=0;ink.vertices=0;
                PuppetStage.play(d,f,u+.41,(u/19)%3,lod,15430000);
                peak=Math.max(peak,ink.vertices);
                assertTrue(ink.minY>-.05 && ink.maxY<3.981,"booth clearance "+f+" "+ink.minY+" to "+ink.maxY);
                assertTrue(ink.vertices>3000 && ink.vertices%4==0);
                assertEquals(at,d.pos(0,0,0));
            }
        }
        System.out.println("PENNY peak "+peak+" height "+ink.maxY+" foot "+ink.minY);
        assertTrue(peak<31000);
    }

    @Test void theTwoPalmsAndAllFourJobsWorkOnBothSidesOfTheStreet(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(1,2,3);
        for(var f:PennyPlayer.ALL){
            var changes=new HashSet<Long>();
            for(int t:new int[]{0,66,153,215,288,411,627,817}){
                var h=LampHands.at(f,t+.51,f.post().yaw(),1.01F,true,.17*t,.054,false,t%3);
                ink.point=0;
                h.draw(d,2,15728880);
                assertEquals(at,d.pos(1,2,3));
                assertTrue(changes.add(ink.point));
                assertTrue(h.hand(-1).distance(h.hand(1))>2.6);
            }
        }
    }
}
