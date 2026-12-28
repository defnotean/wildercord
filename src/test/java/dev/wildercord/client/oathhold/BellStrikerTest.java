package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class BellStrikerTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<32);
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



    @Test void liftClearsTheCrewAndParksOverTheOriginalKeyhole(){
        assertEquals(0,BellStriker.lift(-1));
        assertEquals(0,BellStriker.advance(148));
        double last=0;
        for(int i=0;i<=148;i++){
            double rise=BellStriker.lift(i);
            assertEquals(rise,BellStriker.lift(148-i),.0001);
            assertTrue(Math.abs(rise-last)<.15);
            last=rise;
            if(i>=31 && i<=117){
                assertTrue(29.5-3.467+rise>28.3);
                assertTrue(29.5+rise+3.27<38);
                assertTrue(BellStriker.advance(i)>.69);
            }
        }
        assertEquals(0,last);
    }
    @Test void rollingBoatsSeparateCrewsAndNoLeakedTransforms(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,false);
        d.preserveFaces();
        var home=d.pos(4,7,3);
        int[] worst=new int[3];
        for(int lod=0;lod<=2;lod++){
            var poses=new HashSet<Long>();
            var actors=new HashSet<Long>();
            for(var b:BellMould.ALL){
                int score=b.cast(b.cut(),b.proof.bit,4);
                for(int tick:new int[]{-1,15,34,53,76,99,116,147,161}){
                    sink.vertices=0;
                    sink.point=0;
                    sink.pigment=0;
                    BellStriker.wheel(d,lod,200+tick,score,800+b.slot);
                    assertEquals(home,d.pos(4,7,3));
                    assertTrue(sink.vertices%4==0 && sink.vertices>1500);
                    worst[lod]=Math.max(worst[lod],sink.vertices);
                    if(tick>0 && tick<148)assertTrue(poses.add(sink.point),b+" "+tick);
                    if(tick==76)assertTrue(actors.add(sink.pigment));
                    BellStriker.wax(d,b.house,tick,score,-1L);
                    assertEquals(home,d.pos(4,7,3));
                }
                for(int mark:new int[]{65536,131072}){
                    sink.vertices=0;
                    BellStriker.wheel(d,lod,113,mark|255,-1L);
                    assertEquals(home,d.pos(4,7,3));
                    worst[lod]=Math.max(worst[lod],sink.vertices);
                }
            }
        }
        System.out.println("CLOCKWORK "+java.util.Arrays.toString(worst));
        assertTrue(worst[0]<24000 && worst[1]<39000 && worst[2]<53000);
    }
    @Test void everyCoinAndEveryHotWindow(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,false);
        for(var b:BellMould.ALL){
            var colours=new HashSet<Long>();
            for(int n:new int[]{0,b.cut(),b.cut()|b.voice()}){
                sink.point=0;sink.pigment=0;
                double t=226-b.founder().offset();
                BellStriker.wax(d,b.house,t,n,-1L);
                assertTrue(colours.add(sink.pigment));
                var key=sink.point;
                sink.point=0;
                BellStriker.wax(d,b.house,t+28,n,n>0?(long)(t+18+554)*4+b.slot:-1);
                if(n==0)assertNotEquals(key,sink.point);
            }
        }
    }
}
