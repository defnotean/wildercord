package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class FogFlightTest {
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


    @Test void heavingFeedingWeavingAndSinging(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(var f:FogHand.ALL){
            var forms=new HashSet<Long>();
            for(int i=0;i<960;i+=17){
                var h=LampHands.at(f,i+.137,f.post().yaw(),.972F,true,.071*i,.08,false,i%4);
                ink.point=0;ink.vertices=0;
                h.draw(d,2,15728880);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(h.hand(-1).distance(h.hand(1))>1.394);
                assertTrue(forms.add(ink.point));
                largest=Math.max(largest,ink.vertices);
                assertTrue(ink.vertices>96);
            }
        }
        System.out.println("FOG riggers "+largest);
        assertTrue(largest<8600);
    }

    @Test void oneUnbrokenSweepAtTheTurnAndTheCentreOfTheRope(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        var motion=new HashSet<Long>();
        for(int s:new int[]{-1,1})for(int t:new int[]{2,21,92,121,175,236,385,460,479,486,504,714,956}){
            double u=FogHand.run(s,t);
            ink.vertices=0;
            ink.point=0;
            FogFlight.draw(d,s,t>=200?16383:0,t,t>=504,u,6,15);
            assertEquals(at,d.pos(.3,.2,.1));
            assertTrue(motion.add(ink.point));
            assertTrue(ink.vertices>6000);
            largest=Math.max(largest,ink.vertices);
        }
        System.out.println("FOG ropewalk "+largest+" height "+ink.maxY);
        assertTrue(largest<66000);
        assertTrue(ink.maxY<10.55 && ink.minY>=0);
        for(int t=0;t<FogHand.PERIOD;t+=7){
            ink.maxY=0;ink.minY=16;
            FogFlight.sling(d,1,t,FogHand.run(1,t),true,2);
            assertEquals(at,d.pos(.3,.2,.1));
            assertTrue(ink.minY>=3 && ink.maxY<10.53,ink.minY+" / "+ink.maxY);
        }
    }

    @Test void theGlassCarriesThirteenDifferentPeopleAndNoFourteenthPortrait(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        var faces=new HashSet<Long>();
        int largest=0;
        for(var f:ShoreFolk.ALL){
            for(int open:new int[]{0,65535,131071}){
                ink.vertices=0;ink.point=0;
                HighWaterMarks.glass(d,f.id(),111,open,2);
                assertEquals(at,d.pos(.3,.2,.1));
                if(f.id()==14 || open==0)assertTrue(faces.add(ink.point));
                largest=Math.max(largest,ink.vertices);
            }
            for(int t=0;t<480;t+=11){
                var h=LampHands.at(f,t,f.step(t).yaw(),1,true,.75*t,.11);
                ink.vertices=0;
                h.draw(d,2,15728880);
                assertTrue(h.hand(-1).distance(h.hand(1))>1.5);
                assertTrue(ink.vertices>100 && ink.vertices<4800);
                assertEquals(at,d.pos(.3,.2,.1));
            }
        }
        assertEquals(16,faces.size());
        assertTrue(largest<9000);
        System.out.println("TIDE GLASS "+largest+" vertices");
    }

    @Test void theSmallRayNegotiatesTwoRightAnglesAndVerticalClimbs(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        var knots=new java.util.ArrayList<net.minecraft.core.BlockPos>();
        var p=net.minecraft.core.BlockPos.ZERO;
        knots.add(p);
        for(int i=0;i<8;i++){
            p=i<3?p.below():i<6?p.east():p.south();
            knots.add(p);
            var path=new ReturnCord.Light(knots,true);
            for(int f=0;f<36;f++){
                ink.vertices=0;
                SlackWater.draw(d,path,12288,f);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(ink.vertices>550 && ink.vertices<10500);
            }
        }
    }
}
