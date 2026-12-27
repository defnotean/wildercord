package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import dev.wildercord.world.sites.oathhold.CrewSeat;
import dev.wildercord.world.sites.oathhold.ServingShift;
import static org.junit.jupiter.api.Assertions.*;

class LongTableMeshTest {
    private static class Count implements VertexConsumer {
        int vertices;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            return this;
        }
        @Override public VertexConsumer setColor(int n){return this;}
        @Override public VertexConsumer setColor(int a,int b,int c,int d){return this;}
        @Override public VertexConsumer setUv(float u,float v){return this;}
        @Override public VertexConsumer setUv1(int u,int v){return this;}
        @Override public VertexConsumer setUv2(int u,int v){return this;}
        @Override public VertexConsumer setUv3(float u,float v){return this;}
        @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
        @Override public VertexConsumer setLineWidth(float n){return this;}
    }


    @Test void movingCountersAndHinges(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        for(boolean fine:new boolean[]{false,true})for(int k=0;k<=4;k++){
            double t=69.163*k;
            for(boolean hall:new boolean[]{true,false}){
                n.vertices=0;
                SixKeelsView.street(d,t,hall,fine,k%2==0,k|63<<6);
                assertEquals(origin,d.pos(1,2,3));
                assertEquals(0,n.vertices%4);
                assertTrue(n.vertices>12000 && n.vertices<133000,"street "+n.vertices);
            }
            n.vertices=0;
            SixKeelsView.bakery(d,t,fine,k==1);
            assertEquals(origin,d.pos(1,2,3));
            assertTrue(n.vertices>2100 && n.vertices<21000,"loaf "+n.vertices);
        }
    }

    @Test void thePanAndHandsKeepFaith(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        for(var seat:CrewSeat.ALL){
            double length=0;
            var prev=new org.joml.Vector3f();
            for(int t=0;t<531;t+=3){
                var s=ServingShift.step(seat,t);
                var h=SixHands.at(seat,t,s.yaw(),.982F,
                    seat.job()==CrewSeat.Job.GUEST || seat.job()==CrewSeat.Job.MATE?210:-1,true);
                var arms=h.joints();
                var body=arms.get("body");
                for(var q:arms.values())assertEquals(1,q.lengthSquared(),.001);
                for(int sign:new int[]{-1,1}){
                    var at=body.transform(new org.joml.Vector3f(6.25F*sign,9.85F,.12F)).add(0,11.4F+h.lift(),0);
                    double dist=at.distance(h.palm(sign));
                    assertTrue(dist>=1.45 && dist<=8.76,seat.name()+" "+t+" arm "+sign+" from shoulder "+dist);
                }
                if(t!=0)length+=prev.distance(h.palm(1));
                prev=h.palm(1);
                if(t%42==0){
                    n.vertices=0;
                    h.trim(d,t%84==0);
                    assertEquals(origin,d.pos(1,2,3));
                    assertTrue(n.vertices>87 && n.vertices<4100,"props "+n.vertices);
                }
            }
            assertTrue(length>3,seat.name());
        }
    }
}
