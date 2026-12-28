package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class TravellingKitTest {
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


    @Test void theBoatDoesNotLeakPoseOrStopDeadOnALongLoad(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var start=d.pos(.7,2,3);
        var positions=new HashSet<Long>();
        for(boolean out:new boolean[]{true,false})for(double t:new double[]{.1,18,39,84,102,526}){
            v.vertices=0;v.point=0;
            MusterStalls.passage(d,t,.873,out,.472,1.39,3.587);
            assertEquals(start,d.pos(.7,2,3));
            if(t<84 || out)assertTrue(positions.add(v.point));
            assertTrue(v.vertices>480 && v.vertices<5800 && v.vertices%4==0);
        }
    }
    @Test void threeMovingSignsAndThreeDifferentWorkbenches(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var start=d.pos(.7,2,3);
        var marks=new HashSet<Long>();
        int[] costs=new int[3];
        for(var g:Outfit.ALL)for(int lod=0;lod<3;lod++){
            var poses=new HashSet<Long>();
            for(double t:new double[]{7.707,27.86,73.6,115.131}){
                v.point=0;v.pigment=0;v.vertices=0;
                MusterStalls.pitch(d,g,t,lod,false);
                assertEquals(start,d.pos(.7,2,3));
                assertEquals(0,v.vertices%4);
                assertTrue(poses.add(v.point));
                costs[lod]=Math.max(costs[lod],v.vertices);
                if(t==7.707 && lod==2)assertTrue(marks.add(v.pigment));
            }
        }
        System.out.println("PITCHES "+java.util.Arrays.toString(costs));
        assertTrue(costs[0]<7600 && costs[1]<14000 && costs[2]<19000);
    }
    @Test void teamsAndPortraitsHoldTheirOwnEquipment(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,true);
        int max=0;
        var start=d.pos(1,2,3);
        var clothes=new HashSet<Long>();
        for(var f:Outrider.ALL){
            var movement=new HashSet<Long>();
            for(int i:new int[]{0,109,206,310,361,392,420,461,488,529,621,753}){
                double t=i-f.offset()+Outrider.CYCLE*6;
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
        System.out.println("TRAVELLING KIT "+max+" vertices, "+clothes.size()+" palettes");
        assertEquals(18,clothes.size());
        assertTrue(max<5400);
    }
}
