package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class MoonCarpTest {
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


    @Test void stirringFromTheShoulder(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(var f:Fishmonger.ALL){
            var forms=new HashSet<Long>();
            for(int i=0;i<400;i+=17){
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
        System.out.println("KOI sellers "+largest);
        assertTrue(largest<8600);
    }

    @Test void everyFishKeepsItsOwnColourAndTheWorldTransform(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var at=d.pos(.3,.2,.1);
        var pigments=new HashSet<Long>();
        int largest=0;
        for(int s:new int[]{-1,1}){
            var patterns=new HashSet<Long>();
            for(int i=0;i<MoonScale.size(s);i++){
                count.vertices=0;count.pigment=0;
                MoonCarp.model(d,s,i,8.47,2,0,false);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(patterns.add(count.pigment));
                assertTrue(count.vertices>300 && count.vertices<4200);
            }
            for(int k=0;k<=2;k++)for(int t:new int[]{0,9,17,45,63,91,128,174,196}){
                count.vertices=0;count.pigment=0;
                KoiPool.pool(d,s,t,t>45,t>63,k);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(count.vertices>1000);
                largest=Math.max(largest,count.vertices);
                pigments.add(count.pigment);
            }
        }
        System.out.println("KOI most detailed pool "+largest);
        assertTrue(largest<46000);
        assertTrue(pigments.size()>=12);
        for(int n=0;n<5;n++){
            count.vertices=0;count.point=0;
            MoonCarp.model(d,1,0,132.2,2,n,n==4);
            assertTrue(count.vertices>500);
            assertEquals(at,d.pos(.3,.2,.1));
        }
    }
}
