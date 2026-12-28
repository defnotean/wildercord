package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class GuardRoomsTest {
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


    @Test void oneWatchFacePerGateAndBothHandsAgreeWithSunrise(){
        assertEquals(-Math.PI,WatchOffice.time(0,false),.0001);
        assertEquals(0,WatchOffice.time(0,true),.0001);
        assertEquals(-Math.PI,WatchOffice.time(500,true),.0001);
        assertEquals(0,WatchOffice.time(6000,false),.0001);
        assertEquals(WatchOffice.time(23999.5,false),WatchOffice.time(47999.5,false),.0001);
        assertEquals(0,WatchGlass.dial(24000),.0001);
        assertEquals(Math.PI,WatchGlass.dial(12000),.0001);
        assertEquals(16,GateQuarters.ALL.stream().filter(q->q.floor()==1)
            .map(WatchKitchen::special).distinct().count());
    }

    @Test void allRoomsHaveWorkingFittingsThatStayInsideTheTower(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink);
        var origin=d.pos(1,2,3);
        var types=new HashSet<Long>();
        int[] maximum=new int[3];
        for(var q:GateQuarters.ALL){
            var seen=new HashSet<Long>();
            int prev=0;
            for(int lod=0;lod<=2;lod++){
                for(int t:new int[]{0,17295}){
                    sink.vertices=0;sink.point=sink.pigment=0;
                    GuardRooms.draw(d,q,t,t,t>0,lod);
                    assertEquals(origin,d.pos(1,2,3));
                    assertTrue(sink.vertices>1000 && sink.vertices%4==0);
                    if(t==0){
                        assertTrue(sink.vertices>=prev,q.title());
                        prev=sink.vertices;
                        if(lod==2)types.add(sink.point+sink.pigment);
                    }
                    maximum[lod]=Math.max(maximum[lod],sink.vertices);
                    if(lod==2)seen.add(sink.point);
                }
            }
            assertEquals(2,seen.size(),q.title());
        }
        System.out.println("TOWER VERTICES "+java.util.Arrays.toString(maximum)+" variants "+types.size());
        assertTrue(maximum[2]<60000);
        assertTrue(maximum[0]<maximum[1] && maximum[1]<maximum[2]);
        assertTrue(types.size()>=40);
    }
}
