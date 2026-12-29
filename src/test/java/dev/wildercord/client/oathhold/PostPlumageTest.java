package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import dev.wildercord.world.sites.oathhold.PostFlight;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class PostPlumageTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final class Drawing implements VertexConsumer {
        int vertices;
        long shape,pigment;
        float left=Float.POSITIVE_INFINITY,right=Float.NEGATIVE_INFINITY;
        float bottom=Float.POSITIVE_INFINITY,top=Float.NEGATIVE_INFINITY;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite plumage");
            left=Math.min(left,x);right=Math.max(right,x);
            bottom=Math.min(bottom,y);top=Math.max(top,y);
            shape=31*shape+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
            vertices++;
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
        FairPaint paint(){return new FairPaint(new PoseStack().last(),this);}
    }

    private static Drawing pose(int bird,double age,double flight,boolean seen,boolean solved){
        var drawing=new Drawing();
        var d=drawing.paint();
        Pigeon.perch(d,bird,age,.55,.37,flight,seen,solved);
        assertEquals(0,d.pos(0,0,0).length(),1e-6,"unbalanced stack");
        assertEquals(0,drawing.vertices%4);
        assertTrue(drawing.vertices>10000 && drawing.vertices<19500);
        return drawing;
    }

    @Test void sixteenBirdsStayOnTheirPerchesDuringCallsPreeningAndBows(){
        var portraits=new HashSet<Long>();
        for(int i=0;i<16;i++){
            for(int t=0;t<240;t+=19){
                var bird=pose(i,t,-1,false,false);
                if(t==0)assertTrue(portraits.add(bird.shape));
                assertEquals(0,bird.bottom,.012,"foot height of "+i+" at "+t);
                assertTrue(bird.top>.72 && bird.top<1.36);
                assertTrue(bird.left>-1 && bird.right<1,"wing beyond the loft's bounds");
            }
        }
    }

    @Test void openingAndCopyingTheLetterChangeOnlyItsSeal(){
        for(int i=0;i<16;i++){
            var before=pose(i,43,-1,false,false);
            var opened=pose(i,43,-1,true,false);
            var copied=pose(i,43,-1,true,true);
            assertEquals(before.shape,opened.shape);
            assertEquals(opened.shape,copied.shape);
            assertNotEquals(before.pigment,opened.pigment);
            assertNotEquals(opened.pigment,copied.pigment);
        }
    }

    @Test void everyWingOpensInFreeAirAndFollowsThePostalCircuit(){
        for(int i=0;i<16;i+=4){
            float reach=0;
            for(int t=0;t<PostFlight.END;t+=2){
                var bird=pose(i,t,t,true,true);
                var arc=PostFlight.at(t);
                assertTrue(bird.bottom>arc.height()-.49 && bird.top<arc.height()+1.62);
                assertTrue(bird.left<-arc.out() && bird.right>-arc.out());
                assertTrue(bird.left>-arc.out()-1.5 && bird.right<-arc.out()+1.5);
                if(t>=22 && t<=76)reach=Math.max(reach,bird.right-bird.left);
            }
            assertTrue(reach>1.75,"flight span of "+i);
        }
    }
}
