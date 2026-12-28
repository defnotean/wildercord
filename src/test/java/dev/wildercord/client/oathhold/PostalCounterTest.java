package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class PostalCounterTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<21);
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            return this;
        }
        @Override public VertexConsumer setColor(int n){pigment=31*pigment+n;return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){pigment=31*pigment+a+17*b+41*c+73*d;return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    @Test void movingLettersAndWaterKeepTheirTransformAndLoseDetailAtDistance(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,true);
        var origin=d.pos(1,2,3);
        var costumes=new HashSet<Long>();
        int[] maximum=new int[3];
        for(var f:RelayHand.ALL){
            var views=new HashSet<Long>();
            for(int beat:new int[]{0,19,150,224,276}){
                double t=beat-f.offset();
                for(int lod=0;lod<=2;lod++){
                    sink.vertices=0;sink.pigment=sink.point=0;
                    PostalCounter.draw(d,f.house(),f.clerk(),t,lod,beat==276);
                    assertEquals(origin,d.pos(1,2,3));
                    assertTrue(sink.vertices>320 && sink.vertices%4==0);
                    maximum[lod]=Math.max(maximum[lod],sink.vertices);
                    if(lod==2)views.add(sink.point);
                    var p=LampHands.at(f,t,0,1,true,0,0);
                    for(var q:p.joints().values())assertTrue(q.isFinite());
                    sink.vertices=0;sink.pigment=0;
                    p.draw(d,lod,15728880);
                    assertEquals(origin,d.pos(1,2,3));
                    assertTrue(sink.vertices>200 && sink.vertices<4000);
                    if(beat==19 && lod==2)costumes.add(sink.pigment);
                }
            }
            assertEquals(5,views.size());
        }
        assertEquals(8,costumes.size());
        System.out.println("POST COUNTERS "+java.util.Arrays.toString(maximum));
        assertTrue(maximum[0]<11000 && maximum[1]<18000 && maximum[2]<22000);
    }

    @Test void bothStrokesMeetTheWaxOnEitherHand(){
        for(var f:RelayHand.ALL)if(f.clerk()){
            int s=f.id()%3==1?-1:1;
            for(int beat=0;beat<65;beat++){
                double t=beat-f.offset();
                var p=LampHands.at(f,t,0,.94F,true,0,0);
                var seal=RelayClerk.wax(p.hand(-s),s);
                double gap=p.hand(s).add(0,-2.085F,0).distance(seal);
                if(f.seal(t)==1)assertTrue(gap<.432,f.name()+" contact "+gap);
                if(f.seal(t)==0)assertTrue(gap>1.6,f.name()+" raised "+gap);
            }
        }
    }
}
