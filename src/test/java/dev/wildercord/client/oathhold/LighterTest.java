package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;

class LighterTest {
    @org.junit.jupiter.api.BeforeAll static void init(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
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


    @Test void hullHookAndDockWorkers(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(3,4,5);
        var forms=new java.util.HashSet<Long>();
        for(var a:Manifest.ALL){
            long wake=621L<<3|a.ordinal();
            for(int j=0;j<=96;j++){
                double now=j+600.5,age=PilotBook.passed(a,wake,now);
                int mask=j<21?0:j<74?a.flag():0x7f7f;
                count.vertices=0;
                count.point=0;
                Lighter.lift(d,a,now,j%3,mask,wake);
                LoadingDay.station(d,a,now,j%3,mask,127,wake);
                assertEquals(home,d.pos(3,4,5));
                if(j==17)forms.add(count.point);
                assertTrue(count.vertices>2200 && count.vertices<24500,a+" "+count.vertices);
                if(age>=12 && age<=28)assertEquals(0,Lighter.drift(a,now,age),1e-8);
            }
        }
        assertEquals(7,forms.size());
        for(var f:DockHand.ALL)for(int j=0;j<7;j++){
            count.vertices=0;
            var h=LampHands.at(f,j*71.74,48,1,true,1.51,.192);
            for(var joint:h.joints().values())assertTrue(joint.isFinite());
            h.draw(d,j%3,138);
            assertEquals(home,d.pos(3,4,5));
            assertTrue(count.vertices>197 && count.vertices<8228,"tools "+count.vertices);
        }
    }
}
