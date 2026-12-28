package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.RoadSalute;
import dev.wildercord.world.sites.oathhold.SunBearer;
import dev.wildercord.world.sites.oathhold.StreetCook;
import dev.wildercord.world.sites.oathhold.Procession;
import java.util.HashSet;

class StandardsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<7);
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


    @Test void aVisitorSeesTheCoatAndApronWithoutPropsInTheWay(){
        var sink=new Count();
        var d=new FairPaint(new PoseStack().last(),sink,true);
        var origin=d.pos(1,2,3);
        var coats=new HashSet<Long>();
        var aprons=new HashSet<Long>();
        for(int i=0;i<32+628;i++){
            Procession role=i<32?SunBearer.get(i+1):StreetCook.get(i-31);
            var face=LampHands.portrait(role,37,24,.96F);
            assertTrue(face.portrait());
            assertEquals(24,face.yaw());
            assertEquals(0,face.speed());
            assertNotEquals(face.joints().get("mouth"),LampHands.portrait(role,39,24,.96F).joints().get("mouth"));
            sink.point=sink.pigment=sink.vertices=0;
            face.draw(d,2,15728880);
            assertEquals(origin,d.pos(1,2,3));
            assertTrue(sink.vertices>128);
            int count=sink.vertices;
            if(role instanceof SunBearer f){
                coats.add(sink.pigment);
                var normal=LampHands.at(f,RoadSalute.pose(f,100,false),24,.96F,true,0,0);
                assertFalse(normal.portrait());
                sink.vertices=0;
                normal.draw(d,2,15728880);
                assertTrue(sink.vertices>count+300);
            }else{
                aprons.add(sink.pigment);
                assertEquals(10*24,count);
            }
        }
        assertEquals(32,coats.size());
        assertEquals(16,aprons.size());
    }

    @Test void dancersTakeFourStepsDuringTheVisitorsTurn(){
        for(var role:SunBearer.ALL){
            int lifts=0;
            boolean high=false;
            for(int age=0;age<142;age++){
                double t=RoadSalute.pose(role,age,true);
                var turn=LampHands.at(role,t,0,1,true,0,0,false,2);
                var still=LampHands.at(role,t,0,1,true,0,0,false,1);
                assertEquals(0,still.speed());
                if(age<=77 || age>=112)assertEquals(0,turn.speed());
                boolean next=Math.abs(Math.sin(turn.stride()))*turn.speed()>.44;
                if(!high && next)lifts++;
                high=next;
            }
            assertEquals(4,lifts);
        }
    }

    @Test void articulatedStandardsStayOnTheSameHandThroughTheTurn(){
        var near=new Count();
        var d=new FairPaint(new PoseStack().last(),near,true);
        var origin=d.pos(1,2,3);
        int peak=0;
        var colors=new HashSet<Long>();
        for(var f:SunBearer.ALL){
            var turns=new HashSet<Long>();
            for(int t:new int[]{-68,26,48,71,86,102,119,130}){
                var p=LampHands.at(f,RoadSalute.pose(f,t,false),31,1,true,t*.22,t<0?.74:0);
                var joints=p.joints();
                for(var q:joints.values())assertTrue(q.isFinite());
                for(int s:new int[]{-1,1}){
                    var shoulder=joints.get("body").transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    float r=p.hand(s).distance(shoulder);
                    assertTrue(r>=1.479 && r<=8.691);
                }
                for(int dist:new int[]{2,1,0}){
                    near.point=near.pigment=near.vertices=0;
                    p.draw(d,dist,15728880);
                    assertEquals(origin,d.pos(1,2,3));
                    int n=near.vertices;
                    assertEquals(0,n%4);
                    assertTrue(n>800 && n<20000,"vertices "+n);
                    peak=Math.max(peak,n);
                    if(dist==2)assertTrue(turns.add(near.point));
                    if(dist==2 && t==26)colors.add(near.pigment);
                }
            }
        }
        assertEquals(32,colors.size());
        System.out.println("SUN ROAD peak "+peak);
    }
}
