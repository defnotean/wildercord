package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.MarketHand;
import org.joml.Vector3f;
import java.util.HashSet;

class BasketHandsTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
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


    @Test void eachHouseHasItsOwnEnsignAndAReadableTwoSidedLot(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n);
        var origin=d.pos(5,4,2);
        var lots=new HashSet<String>();
        var stalls=new HashSet<String>();
        for(int i=0;i<12;i++){
            var f=MarketHand.by(i,MarketHand.Role.SCALES);
            n.point=n.pigment=0;
            MarketCarving.goods(d,i,1);
            assertTrue(lots.add(n.point+" "+n.pigment),"duplicate merchandise "+i);
            for(int j=0;j<2;j++){
                n.vertices=0;
                HerringLight.bracket(d,f,70+j*20,j+1);
                assertEquals(origin,d.pos(5,4,2));
                assertTrue(n.vertices>=300 && n.vertices<2600,"sign "+i+" "+n.vertices);
            }
            n.point=n.pigment=0;
            HerringLight.draw(d,f,0,7,0,false);
            assertTrue(stalls.add(n.point+" "+n.pigment),"house "+i);
            assertEquals(origin,d.pos(5,4,2));
        }
    }

    @Test void theBeamFollowsThePaddleUntilTheVisitorRings(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n);
        var origin=d.pos(1,3,2);
        int[] max={0,0,0};
        for(int i=0;i<12;i++){
            var f=MarketHand.by(i,MarketHand.Role.SCALES);
            for(int j=0;j<3;j++)for(int choice=0;choice<4;choice++){
                n.vertices=0;
                HerringLight.draw(d,f,choice,117.074+i*37,j,choice%2==0);
                assertEquals(origin,d.pos(1,3,2));
                assertEquals(0,n.vertices%4);
                assertTrue(n.vertices<(j==0?6600:j==1?17400:29400),"stall "+i+" "+j+" "+n.vertices);
                max[j]=Math.max(max[j],n.vertices);
            }
            boolean red=false,blue=false;
            for(int t=0;t<=f.period();t++){
                double q=HerringLight.tip(f,0,t)*f.side();
                red|=q<-.158;blue|=q>.158;
                assertTrue(HerringLight.tip(f,1,t)*f.side()<0);
                assertTrue(HerringLight.tip(f,2,t)*f.side()>0);
                assertEquals(0,HerringLight.tip(f,3,t));
            }
            assertTrue(red && blue);
        }
        System.out.println("AUCTION STALLS peak "+java.util.Arrays.toString(max));
    }
    @Test void everyPoseAndDisplayedPurchaseFollowsTheWrist(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        var cargo=new HashSet<Long>();
        int[] max={0,0,0};
        for(var f:MarketHand.ALL){
            for(int i=0;i<26;i++){
                double t=7008.7+i*f.period()/26.;
                var step=f.step(t);
                var p=LampHands.at(f,t,step.yaw(),f.id()%2==0?.91F:1.091F,true,t*.572,i%3==0?.859:0,false,i%4);
                var pose=p.joints();
                assertTrue(pose.size()>=12 && pose.values().stream().allMatch(q->q.isFinite()));
                for(int side:new int[]{-1,1}){
                    var hand=p.hand(side);
                    var a=pose.get("body").transform(new Vector3f(side*6.25F,9.85F,.12F)).add(0,11.4F+p.lift(),0);
                    double r=hand.distance(a);
                    if(!(r>1.44 && r<8.75))fail(f+" "+r);
                }
                if(f.buyer() && f.call(t)>.96){
                    var arm=p.hand(f.id()%3==1?-1:1);
                    assertTrue(arm.y>22.2,"paddle too low "+arm);
                }
                if(i%2==0 && i!=0)continue;
                for(int detail=0;detail<=2;detail++){
                    n.vertices=0;
                    n.point=0;
                    p.draw(d,detail,0);
                    assertEquals(origin,d.pos(1,2,3));
                    assertEquals(0,n.vertices%4);
                    assertTrue(n.vertices>=72 && n.vertices<(detail==0?3300:detail==1?5000:7500),f+" "+detail+" "+n.vertices);
                    max[detail]=Math.max(max[detail],n.vertices);
                }
            }
        }
        for(int i=0;i<12;i++){
            n.vertices=0;n.point=0;
            MarketCarving.goods(d,i,2);
            assertEquals(origin,d.pos(1,2,3));
            // Silver and red fish share a carving. Their colour differentiates them.
            cargo.add(n.point);
        }
        assertEquals(10,cargo.size());
        System.out.println("AUCTION WORKERS peak "+java.util.Arrays.toString(max));
    }
}
