package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DancingSilkTest {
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


    @Test void dancersPoleBodyAndHeadAcrossTheTurn(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        for(int s:new int[]{1,-1})for(boolean fine:new boolean[]{true,false}){
            for(int k=0;k<6;k++){
                double t=k*173.17;
                var points=new org.joml.Vector3f[12];
                for(int i=0;i<12;i++){
                    var q=dev.wildercord.world.sites.oathhold.Mummer.of(s,i);
                    var w=q.step(t);
                    var actor=MasquePose.at(q,t,w.yaw(),.95F);
                    for(var j:actor.joints().values())assertEquals(1,j.lengthSquared(),.001);
                    points[i]=actor.top().add((float)(q.home().lx()+w.x()),1,(float)w.z());
                    actor.trim(d,fine);
                }
                if(k==2)points[7]=null;
                n.vertices=0;
                new MasqueTrain(MasqueHead.of(s),points).march(d,t,fine);
                assertEquals(0,n.vertices%4);
                assertTrue(n.vertices>5560 && n.vertices<107000,"silk "+n.vertices);
                n.vertices=0;
                ClockChoir.play(d,t,k*4174,256,fine,k%2==0);
                assertEquals(0,n.vertices%4);
                assertTrue(n.vertices>9160 && n.vertices<164000,"abbey "+n.vertices);
                ShoulderDragon.pet(d,t,s,k*.199,fine);
                MasqueStreetView.street(d,s,t,64|128,fine,k%2==0);
                assertEquals(origin,d.pos(1,2,3));
            }
        }
    }

    @Test void paperWingAndGarlands(){
        var n=new Count();
        var d=new FairPaint(new PoseStack().last(),n,true);
        var origin=d.pos(1,2,3);
        for(boolean fine:new boolean[]{false,true})for(int t:new int[]{0,72,149,187,205}){
            n.vertices=0;
            MessengerLoft.draw(d,t,java.util.List.of(2L,24L),fine,t%2==1);
            assertEquals(origin,d.pos(1,2,3));
            assertEquals(0,n.vertices%4);
            assertTrue(n.vertices>3200 && n.vertices<95000,"loft "+n.vertices);
        }
    }
}
