package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.Roundsman;
import org.joml.Vector3f;
import java.util.HashSet;

class ShoulderLoadsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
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


    @Test void loadedAndRestingHandsAndAllFarSilhouettes(){
        var chosen=new HashSet<Roundsman.Load>();
        var shapes=new HashSet<Long>();
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        int[] max={0,0,0};
        for(var f:Roundsman.ALL){
            boolean first=chosen.add(f.load());
            for(int i=0;i<24;i++){
                double t=6001.16+i*.04166667*f.period();
                var step=f.step(t);
                var p=LampHands.at(f,t,step.yaw(),f.id()%2==0?.937F:1.052F,true,t*.576,i%5==0?0:.81,i%4==3);
                var pose=p.joints();
                assertTrue(pose.size()>=12 && pose.values().stream().allMatch(q->q.isFinite()));
                for(int side:new int[]{-1,1}){
                    var hand=p.hand(side);
                    var a=pose.get("body").transform(new Vector3f(side*6.25F,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    double r=hand.distance(a);
                    if(!(r>1.44 && r<8.75))fail(f+" "+r);
                }
                if(!first)continue;
                for(int detail=0;detail<=2;detail++){
                    n.vertices=0;
                    n.point=0;
                    p.draw(d,detail,0);
                    if(i==0 && detail==0)shapes.add(n.point);
                    assertEquals(origin,d.pos(1,2,3));
                    assertEquals(0,n.vertices%4);
                    assertTrue(n.vertices>=72 && n.vertices<(detail==0?3400:detail==1?6700:11500),f.load()+" "+detail+" "+n.vertices);
                    max[detail]=Math.max(max[detail],n.vertices);
                }
            }
        }
        assertEquals(16,chosen.size());
        assertEquals(16,shapes.size());
        System.out.println("STREET LOADS vertices "+java.util.Arrays.toString(max));
    }
}
