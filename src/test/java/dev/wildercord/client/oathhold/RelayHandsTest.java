package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import dev.wildercord.world.sites.oathhold.BowlRoad;
import org.joml.Vector3f;
import static org.junit.jupiter.api.Assertions.*;

class RelayHandsTest {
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


    @Test void onePotTravelsBetweenRealHandsAroundCorners(){
        for(int i=1;i<25;i++){
            var r=BowlRoad.link(i);
            var s=BowlRoad.link(i+1);
            int t=BowlRoad.HALF*i;
            long start=t+16;
            Vector3f last=null;
            double highest=0;
            for(int k=12;k<=46;k++){
                float a=(float)r.beat(t+k).angle(),b=(float)s.beat(t+k).angle();
                var send=RelayHands.at(r,t+k,a,.93F,start);
                var take=RelayHands.at(s,t+k,b,1.07F,start);
                var delta=new Vector3f((float)(take.beat().x()-send.beat().x()),.012F,
                    (float)(take.beat().z()-send.beat().z()));
                var target=send.transform(take,new Vector3f(delta));
                var real=new RelayHands(r,send.beat(),send.t(),send.size(),a,send.lift(),
                    send.stride(),send.speed(),send.stretch(),target);
                var hot=real.pot();
                assertNotEquals(hot==null,take.pot()==null,"lid count "+i+"/"+k);
                var world=hot!=null?hot.rotateY((float)Math.toRadians(180-a)):
                    take.pot().rotateY((float)Math.toRadians(180-b)).add(delta);
                if(last!=null)assertTrue(last.distance(world)<.116,"jump "+i+" "+k+" "+last.distance(world));
                highest=Math.max(highest,world.y);
                last=world;
            }
            assertTrue(highest>1.31);
        }
    }
    @Test void noDriftingTableOrUnreachableHandles(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        for(var leg:BowlRoad.ROW){
            int t=BowlRoad.HALF*leg.number();
            for(int k=0;k<416;k+=3){
                var h=RelayHands.at(leg,t+k,(float)leg.beat(t+k).angle(),.98F,t+16);
                var arms=h.joints();
                var body=arms.get("body");
                for(var q:arms.values())assertEquals(1,q.lengthSquared(),.001);
                for(int sign:new int[]{-1,1}){
                    var at=body.transform(new Vector3f(6.25F*sign,9.85F,.12F)).add(0,11.4F+h.lift(),0);
                    double dist=at.distance(h.grip(sign));
                    assertTrue(dist>=1.45 && dist<=8.76,leg.name()+" "+k+" to handle "+dist);
                }
                if(k%18!=0)continue;
                n.vertices=0;
                h.trim(d,k%36==0);
                assertEquals(origin,d.pos(1,2,3));
                assertTrue(n.vertices>87 && n.vertices<5300,"props "+n.vertices);
            }
        }
    }
}
