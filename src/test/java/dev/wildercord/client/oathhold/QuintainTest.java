package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class QuintainTest {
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
        for(var f:TiltFolk.ALL){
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
        System.out.println("TILT crew "+largest);
        assertTrue(largest<8600);
    }

    @Test void twoHorsesSixDropsAndAReturnToTheSameMount(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        var paints=new HashSet<Long>();
        int peak=0;
        for(int n=0;n<6;n++){
            long t=LanceClock.next(n,300);
            int s=LanceClock.side(n);
            var forms=new HashSet<Long>();
            for(int dt=-111;dt<=71;dt+=3){
                ink.point=0;ink.pigment=0;ink.vertices=0;
                Quintain.show(d,n,t+dt,dt,dt< -19?0:dt<0?1:3,63,n%3);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(forms.add(ink.point));
                peak=Math.max(peak,ink.vertices);
                if(dt==0)paints.add(ink.pigment);
                assertTrue(ink.vertices>1200);
            }
            long arrival=0;
            for(int j=-22;j<1;j++){
                ink.vertices=0;ink.point=0;
                Quintain.intent(d,n,t+j,j);
                assertEquals(at,d.pos(.3,.2,.1));
                if(j>=-19 && j< -5){
                    if(arrival==0)arrival=ink.point;
                    assertEquals(arrival,ink.point);
                    assertTrue(ink.vertices>1024);
                }
                if(j>=-3 || j<=-22)assertEquals(0,ink.vertices);
            }
            for(int i=0;i<29;i++){
                ink.vertices=0;
                GuardLight.flash(d,s,i);
                assertTrue(ink.vertices>500 && ink.vertices<20000,"seven lions "+ink.vertices);
                assertEquals(at,d.pos(.3,.2,.1));
            }
        }
        assertEquals(6,paints.size());
        System.out.println("TILT peak "+peak);
        assertTrue(peak<65000,"vertices "+peak);
    }
}
