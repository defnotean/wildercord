package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class LanternStreetTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        double maxY,minY,maxZ,minZ,maxX,minVeil=20;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
            maxY=Math.max(maxY,y);minY=Math.min(minY,y);
            maxZ=Math.max(maxZ,z);minZ=Math.min(minZ,z);maxX=Math.max(maxX,Math.abs(x));
            if(z>-.82 && y>1.06)minVeil=Math.min(minVeil,y);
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

    @Test void puppetsMoveAndTheStallsStayOutOfTheRoad(){
        for(int i=0;i<SilkRiver.COUNT;i++){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var start=d.pos(1,.116,3);
            for(int t=0;t<237;t+=9){
                ink.vertices=0;
                PaperGoods.show(d,i,t,2);
                assertEquals(start,d.pos(1,.116,3));
                assertTrue(ink.vertices>1000 && ink.vertices<17800);
                assertTrue(ink.maxZ<1.26 && ink.maxX<1.966);
            }
        }
        var shapes=new HashSet<Long>();
        for(var f:WillowFolk.ALL){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var start=d.pos(2,3,4);
            for(int t=0;t<240;t+=2){
                ink.point=0;ink.vertices=0;
                var actor=LampHands.at(f,t,0,.981F,true,0,0);
                actor.draw(d,2,15728880);
                assertEquals(start,d.pos(2,3,4));
                assertTrue(shapes.add(ink.point),f.name()+" at "+t);
                assertTrue(ink.vertices>280 && ink.vertices<6500);
            }
        }
    }
    @Test void twoDifferentLastVersesAndOneMarkPerAct(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        d.preserveFaces();
        var at=d.pos(1,2,3);
        var shapes=new HashSet<Long>();
        ink.minY=Double.POSITIVE_INFINITY;
        for(int i=0;i<4;i++)for(int j=0;j<5;j++)for(int t=0;t<143;t+=8){
            ink.point=0;ink.vertices=0;
            double step=Math.sin(t*.114);
            var guest=new GuestShadow.Pose(3.115*step,j==0?1.25:0,j==1?.81:0,
                j==2?step:0,j==2?1-step:0,j==3,j==4);
            LanternStreet.show(d,i,t,2,guest);
            GuestShadow.cue(d,i,t,guest);
            assertTrue(ink.vertices<35100,ink.vertices+" "+i);
            assertEquals(at,d.pos(1,2,3));
            if(i==3)assertTrue(shapes.add(ink.point),"verse "+j+" frame "+t);
        }
        assertTrue(ink.minY>=1 && ink.maxY<8.28);
        assertTrue(ink.minZ> -1.821 && ink.maxZ<2.483 && ink.maxX<=6.501);
    }
    @Test void fourShowsWithAnOpenStreetBelow(){
        for(int k=0;k<=2;k++){
            var colors=new HashSet<Long>();
            for(int i=0;i<SilkRiver.COUNT;i++){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var at=d.pos(1,2,3);
                int peak=0;
                ink.minY=28;
                var frames=new HashSet<Long>();
                for(int tick=0;tick<720;tick+=13){
                    ink.vertices=0;ink.point=0;ink.pigment=0;
                    LanternStreet.show(d,i,tick+.785,k);
                    assertEquals(at,d.pos(1,2,3));
                    peak=Math.max(peak,ink.vertices);
                    assertTrue(frames.add(ink.point));
                    if(tick==0)assertTrue(colors.add(ink.pigment));
                }
                System.out.printf("SILK %d %d vertices %d z %.3f..%.3f y %.3f..%.3f clearance %.3f%n",
                    i,k,peak,ink.minZ,ink.maxZ,ink.minY,ink.maxY,ink.minVeil);
                assertTrue(peak<new int[]{10400,24500,32900}[k]);
                assertTrue(ink.minY>=1.0 && ink.maxY<8.28 && ink.minVeil>3.37);
                assertTrue(ink.minZ> -1.821 && ink.maxZ<2.483 && ink.maxX<=6.501);
            }
        }
    }
}
