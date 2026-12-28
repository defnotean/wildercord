package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class YardToolsTest {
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


    @Test void handsAndTradeGoodsFollowRealJobs(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(var f:YardHand.ALL){
            var forms=new HashSet<Long>();
            for(int i=0;i<640;i+=17){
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
        System.out.println("PENNY yard tools "+largest);
        assertTrue(largest<8600);
    }

    @Test void everyStallFoldsIntoABlockAndLeavesThePaintingTransformAlone(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(int i=0;i<16;i++)for(int side=0;side<=1;side++){
            var f=new PocketMarket.Stall(0,0,i | side<<6 | 3<<7 | (i&3)<<4 | (i&3)<<9);
            var hinges=new HashSet<Long>();
            for(int t:new int[]{0,4,8,11,15,17,24,54,681,1196}){
                ink.vertices=0;ink.point=0;
                PocketStalls.stand(d,f,t,2);
                hinges.add(ink.point);
                assertEquals(at,d.pos(.3,.2,.1));
                largest=Math.max(largest,ink.vertices);
            }
            assertTrue(hinges.size()>=8);
        }
        assertTrue(ink.maxY<1.0 && ink.minY>=-.001,ink.maxY+" and "+ink.minY);
        System.out.println("PENNY paper market "+largest);
        assertTrue(largest<17500);
    }
    @Test void eachGateHasLinenAndRoomBelow(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(var f:ShopWindow.ALL){
            for(int i=0;i<10;i++){
                ink.vertices=0;
                DryingLines.draw(d,f,i*14,i%3,i%3,i%3!=0,true,i%2==0);
                largest=Math.max(largest,ink.vertices);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(ink.vertices>=404);
            }
        }
        System.out.println("PENNY lines "+largest+" height "+ink.maxY);
        assertTrue(largest<15000);
        // The finials reach the first-floor cornice.
        assertTrue(ink.maxY<10.95);
    }
}
