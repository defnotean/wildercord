package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class FoundryViewTest {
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


    @Test void allFourBronzesAllThreeDetailLevelsBothEndsOfTheStair(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,false);
        var start=d.pos(3,4,5);
        int[] total=new int[3];
        var marks=new HashSet<Long>();
        for(var b:BellHouse.ALL){
            sink.point=0;
            BellBadge.face(d,b,1);
            assertTrue(marks.add(sink.point));
            for(int lod=0;lod<3;lod++){
                sink.vertices=0;
                for(int side:new int[]{-1,1})FoundryView.entry(d,b,side,lod,266);
                FoundryView.bench(d,b,lod,219);
                FoundryView.court(d,b,lod,256);
                FoundryView.walk(d,b,lod,178);
                assertEquals(start,d.pos(3,4,5));
                assertTrue(sink.vertices>300 && sink.vertices%4==0);
                total[lod]=Math.max(total[lod],sink.vertices);
            }
        }
        System.out.println("FOUNDRY VIEW "+java.util.Arrays.toString(total));
        assertTrue(total[0]<24000 && total[1]<48000 && total[2]<68500);
        assertTrue(total[0]<total[1] && total[1]<total[2]);
    }

    @Test void hammerArrivesAtTheSameCrownForEitherWristOnEveryRig(){
        int sides=0;
        for(var f:BellFoundry.ALL)if(f.job()==BellFoundry.Role.FOUNDER){
            int s=f.id()%3==1?-1:1;
            sides|=s>0?1:2;
            for(int i=0;i<8;i++){
                float size=CityDress.height(f.post().archetype(),i<<10);
                for(int frame:new int[]{198,216,218,381,395,396}){
                    double t=frame-f.offset()+f.period()*2;
                    var p=LampHands.at(f,t,0,size,true,0,0);
                    var hand=p.hand(s);
                    var v=FoundryHands.impact(p,f,hand,s);
                    boolean raised=frame==198 || frame==381;
                    if(raised)assertTrue((v.y-1.067)*size/16>1.8);
                    else{
                        assertEquals(-1.078,v.z*size/16,.001);
                        assertEquals(-.104,v.x*size/16,.001);
                        assertEquals(1.774,(v.y-1.067)*size/16,.001);
                    }
                    assertTrue(hand.distance(v)<16.9,f.name()+" "+hand.distance(v));
                }
            }
        }
        assertEquals(3,sides);
    }

    @Test void workAndConversationAreRiggedAtAllStations(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,true);
        int max=0;
        var start=d.pos(1,2,3);
        var clothes=new HashSet<Long>();
        for(var f:BellFoundry.ALL){
            var movement=new HashSet<Long>();
            for(int i:new int[]{0,109,188,208,216,253,299,351,384,395,433,506}){
                double t=i-f.offset()+f.period()*6;
                var p=LampHands.at(f,t,0,.967F,true,3.021+i*.062,.1);
                for(var q:p.joints().values())assertTrue(q.isFinite());
                sink.vertices=0;sink.pigment=0;sink.point=0;
                p.draw(d,2,15728880);
                assertTrue(sink.vertices%4==0 && sink.vertices>160);
                max=Math.max(max,sink.vertices);
                movement.add(sink.point);
                assertEquals(start,d.pos(1,2,3));
                sink.vertices=0;sink.pigment=0;
                LampHands.portrait(f,t,0,.96F).draw(d,2,15728880);
                assertTrue(sink.vertices>=138);
                assertEquals(start,d.pos(1,2,3));
                if(i==109)clothes.add(sink.pigment);
            }
            assertTrue(movement.size()>=9,f.name());
        }
        System.out.println("FOUNDRY HANDS "+max+" vertices, "+clothes.size()+" palettes");
        assertTrue(clothes.size()>=22);
        assertTrue(max<5100);
    }
}
