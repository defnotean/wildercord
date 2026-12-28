package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class WatchHandsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<21);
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


    @Test void workStaysWithItsWristWhenTheBellRingsAndTheVisitorOpensAPortrait(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,true);
        int max=0;
        var start=d.pos(1,2,3);
        var people=new HashSet<Long>();
        for(var f:GateHours.ALL){
            var motion=new HashSet<Long>();
            for(int i:new int[]{0,12,23,29,80,171,258,318,390,451,536,650}){
                double time=i-f.offset()+f.period();
                var p=LampHands.at(f,time,0,1,true,i*.117,.59);
                for(var q:p.joints().values())assertTrue(q.isFinite());
                sink.vertices=0;sink.pigment=0;sink.point=0;
                p.draw(d,2,15728880);
                assertTrue(sink.vertices%4==0 && sink.vertices>100);
                max=Math.max(max,sink.vertices);
                motion.add(sink.point);
                if(i==12)people.add(sink.pigment);
                assertEquals(start,d.pos(1,2,3));
                sink.vertices=0;
                LampHands.portrait(f,time,0,.942F).draw(d,2,15728880);
                assertTrue(sink.vertices>=120);
                assertEquals(start,d.pos(1,2,3));
            }
            assertTrue(motion.size()>=9,f.name());
        }
        System.out.println("WATCH HANDS "+max+" vertices, "+people.size()+" palettes");
        assertTrue(people.size()>=48);
        assertTrue(max<6100);
    }
}
