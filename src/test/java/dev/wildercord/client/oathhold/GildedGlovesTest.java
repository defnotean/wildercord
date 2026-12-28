package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class GildedGlovesTest {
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



    @Test void heavyDownstrokeAndTwoWeights(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        d.preserveFaces();
        var at=d.pos(.18,.31,.87);
        for(int detail=0;detail<=2;detail++){
            int peak=0;
            for(var f:RailLesson.values()){
                var set=new HashSet<Long>();
                for(int tick=0;tick<RailLesson.LENGTH;tick+=2){
                    ink.vertices=0;ink.point=0;ink.maxY=-99;ink.minY=99;
                    Counterweights.draw(d,f,tick,tick,null,SecondHand.NEW,detail,false);
                    peak=Math.max(peak,ink.vertices);
                    assertEquals(at,d.pos(.18,.31,.87));
                    assertTrue(ink.maxY<7 && ink.minY>-.059,f.name+" floor "+ink.minY);
                    assertTrue(set.add(ink.point));
                }
            }
            System.out.println("WEIGHT "+detail+" peak "+peak);
            assertTrue(peak<38900);
        }
    }
    @Test void windowsRememberYourWork(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        d.preserveFaces();
        var at=d.pos(.33,.12,.85);
        for(int k=0;k<3;k++){
            int peak=0;
            var effects=new HashSet<Long>();
            for(var p:new SecondHand[]{SecondHand.NEW,new SecondHand(3,3,1,false,false,false),
                    new SecondHand(3,4,2,false,true,true)}){
                var set=new HashSet<Long>();
                for(int tick=0;tick<=265;tick+=7){
                    ink.vertices=0;ink.point=0;ink.pigment=0;
                    CurioWindows.show(d,tick,p,k);
                    peak=Math.max(peak,ink.vertices);
                    assertTrue(set.add(ink.point));
                    if(tick==0)assertTrue(effects.add(ink.pigment));
                    assertEquals(at,d.pos(.33,.12,.85));
                    for(int h=0;h<2;h++){
                        GildedGloves.hitch(d,h+1,tick%44,1.08,h==0);
                        assertEquals(at,d.pos(.33,.12,.85));
                    }
                }
            }
            System.out.println("WINDOW "+k+" peak "+peak);
            assertTrue(peak<47500);
        }
    }

    @Test void everyTradeHasItsOwnTools(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(var f:CurioHands.ALL){
            var forms=new HashSet<Long>();
            for(int i=0;i<400;i+=17){
                var h=LampHands.at(f,i+.137,f.post().yaw(),.972F,true,.071*i,.08,false,i%4);
                ink.point=0;ink.vertices=0;
                h.draw(d,2,15728880);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(h.hand(-1).distance(h.hand(1))>1.36,f.name());
                assertTrue(forms.add(ink.point));
                largest=Math.max(largest,ink.vertices);
                assertTrue(ink.vertices>96);
            }
        }
        System.out.println("WINDOW TOOLS "+largest);
        assertTrue(largest<8600);
    }

}
