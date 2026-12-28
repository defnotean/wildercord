package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class CraneFlightTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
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


    @Test void theCranesComeDownOverAbbeyRoadAndClearBothRoofs(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var marker=d.pos(1,2,3);
        int[] peak=new int[3],block=new int[3];
        for(int lod=0;lod<=2;lod++){
            var frames=new HashSet<Long>();
            for(int i=0;i<CraneFlight.PERIOD;i+=3){
                var a=CraneFlight.roam(1,i);
                var b=CraneFlight.roam(-1,i);
                assertTrue(Math.hypot(a.x()+82-b.x(),a.z()-b.z())>12);
                for(int s:new int[]{-1,1}){
                    var p=s==1?a:b;
                    double radius=Math.abs(41*s+p.x());
                    if(radius>=29)assertTrue(p.y()>18);
                    if(radius<3.2)assertTrue(p.y()<9);
                    v.point=0;v.vertices=0;
                    CraneFlight.pass(d,s,i,lod,p);
                    assertTrue(frames.add(v.point));
                    assertEquals(marker,d.pos(1,2,3));
                    assertEquals(0,v.vertices%4);
                    peak[lod]=Math.max(peak[lod],v.vertices);
                    if(i%12!=0)continue;
                    v.vertices=0;
                    CraneFlight.shop(d,s,i,lod,i<25);
                    CraneFlight.window(d,s,i,i,lod);
                    if(lod>0)CraneFlight.shelf(d,s,i,lod,true,-1,0x5543);
                    assertEquals(marker,d.pos(1,2,3));
                    assertEquals(0,v.vertices%4);
                    block[lod]=Math.max(block[lod],v.vertices);
                    CraneFlight.spiral(d,s==1,i);
                    assertEquals(marker,d.pos(1,2,3));
                }
            }
        }
        System.out.println("CRANE flight "+java.util.Arrays.toString(peak)+" workshop "+java.util.Arrays.toString(block));
        assertTrue(peak[0]<peak[1] && peak[1]<peak[2] && peak[2]<16000);
        assertTrue(block[0]<block[1] && block[1]<block[2] && block[2]<40000);
    }

    @Test void paperStaysBetweenPalmsUntilItIsLetGo(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var zero=d.pos(0,0,0);
        for(boolean blue:new boolean[]{false,true}){
            var friend=new LanternMakers.Friend(10,blue,LanternFamily.get(1).post());
            var frames=new HashSet<Long>();
            for(int i=0;i<153;i++){
                var hands=LampHands.at(friend,i+.375,20,1F,true,0,0);
                for(var p:hands.joints().values())assertTrue(p.isFinite());
                v.point=0;v.vertices=0;
                hands.draw(d,2,15728880);
                assertEquals(zero,d.pos(0,0,0));
                if(i<147)assertTrue(v.vertices>=160 && v.vertices%4==0 && frames.add(v.point));
                else assertEquals(0,v.vertices);
                double w=hands.hand(-1).distance(hands.hand(1));
                if(i>=16 && i<86)assertTrue(w>5 && w<8,"width "+w+" t "+i);
                if(i>=102)assertTrue(w>10);
            }
        }
    }
    @Test void allSixteenBodiesCanCarryTheirOwnToolsAndLeaveTheNextPoseClean(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var marker=d.pos(1,2,3);
        var colours=new HashSet<Long>();
        for(var f:LanternFamily.ALL){
            var motion=new HashSet<Long>();
            for(int i=0;i<LanternFamily.LOOP;i+=7){
                var hands=LampHands.at(f,i+.5,17,.966F,true,i*.12,.063);
                for(var p:hands.joints().values())assertTrue(p.isFinite());
                v.vertices=0;v.point=0;v.pigment=0;
                hands.draw(d,2,15728880);
                assertTrue(v.vertices>160 && v.vertices<16000 && v.vertices%4==0);
                motion.add(v.point);
                if(i==0)colours.add(v.pigment);
                assertEquals(marker,d.pos(1,2,3));
                LampHands.portrait(f,i,13,.983F).draw(d,2,15728880);
                assertEquals(marker,d.pos(1,2,3));
            }
            assertTrue(motion.size()>43);
        }
        assertEquals(16,colours.size());
    }
}
