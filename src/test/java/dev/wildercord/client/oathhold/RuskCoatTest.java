package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.pet.RuskHound.*;
import static org.junit.jupiter.api.Assertions.*;

class RuskCoatTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final class Drawing implements VertexConsumer {
        int vertices;
        long shape,pigment;
        float left=10,right=-10,bottom=10,top=-10;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite coat");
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

    private static Drawing pose(int act,int trust,int age){
        var s=new RuskRenderer.State();
        s.act=act;
        s.beads=trust;
        s.ageInTicks=age;
        s.t=age;
        s.sit=act==WAIT || act==PAW?1:0;
        s.hunt=act==FOLLOW_NOSE?1:0;
        s.step=age*.34F;
        s.speed=act==WALK || act==FOLLOW_NOSE?1:0;
        var drawing=new Drawing();
        var d=drawing.paint();
        RuskRenderer.moving(d,s);
        assertEquals(0,d.pos(0,0,0).length(),1e-6,"unbalanced push");
        return drawing;
    }

    @Test void theTailCurlsOutBesideHisSeatedSilhouette(){
        Drawing sit=pose(WAIT,0,0);
        assertTrue(sit.left<-.34 && sit.right>.53);
        assertEquals(0,sit.bottom,.02);
        assertTrue(sit.top>1.5 && sit.top<1.8);
        Drawing ribbon=pose(WAIT,3,0);
        Drawing family=pose(WAIT,7,0);
        assertNotEquals(sit.pigment,ribbon.pigment);
        assertTrue(sit.vertices<ribbon.vertices && ribbon.vertices<family.vertices);
    }

    @Test void noDroppedMeshesDuringTheTenActivities(){
        for(int act:new int[]{WALK,FOLLOW_NOSE,WAIT,PAW,MEAL,SWIM,ALERT,SHAKE,CARRY,PRESENT}){
            for(int tick=0;tick<=104;tick+=4){
                var p=pose(act,7,tick);
                assertEquals(0,p.vertices%4);
                assertTrue(p.vertices>3000 && p.vertices<12000,act+" at "+tick);
                assertTrue(p.top<2 && p.bottom>-.29,act+" at "+tick+" bottom "+p.bottom);
            }
        }
    }

    @Test void onlyTheWaitingDogOffersTheBlanket(){
        Drawing before=new Drawing(),after=new Drawing(),away=new Drawing();
        Rusk.sit(before.paint(),7,67,false,true);
        Rusk.sit(after.paint(),7,67,true,true);
        Rusk.sit(away.paint(),7,67,true,false);
        assertNotEquals(before.shape,after.shape);
        assertTrue(away.vertices<after.vertices/4);
        assertTrue(away.top<3.3);
    }
}
