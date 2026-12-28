package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class FeatherPlayersTest {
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


    @Test void theHeadAndClothStayLinkedAcrossTheTurn(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var marker=d.pos(1,2,3);
        int[] peak=new int[3];
        for(int level=0;level<3;level++){
            var frames=new HashSet<Long>();
            for(int i=0;i<SunTroupe.LOOP;i+=4){
                v.point=0;v.vertices=0;
                NewYearLion.paint(d,i+.471,23+5*Math.cos(.227*i),level);
                assertEquals(marker,d.pos(1,2,3));
                assertEquals(0,v.vertices%4);
                assertTrue(frames.add(v.point));
                peak[level]=Math.max(peak[level],v.vertices);
            }
        }
        System.out.println("TROUPE lion "+java.util.Arrays.toString(peak));
        assertTrue(peak[0]<peak[1] && peak[1]<peak[2] && peak[2]<21000);
    }
    @Test void allTwelveBodiesCanCarryTheirOwnToolsAndLeaveTheNextPoseClean(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var marker=d.pos(1,2,3);
        var colours=new HashSet<Long>();
        for(var f:SunTroupe.ALL){
            var motion=new HashSet<Long>();
            for(int i=0;i<SunTroupe.LOOP;i+=7){
                var hands=LampHands.at(f,i+.5,17,.966F,true,i*.12,.063);
                for(var p:hands.joints().values())assertTrue(p.isFinite());
                v.vertices=0;v.point=0;v.pigment=0;
                hands.draw(d,2,15728880);
                assertTrue(v.vertices>160 && v.vertices<6500 && v.vertices%4==0);
                motion.add(v.point);
                if(i==0)colours.add(v.pigment);
                assertEquals(marker,d.pos(1,2,3));
                LampHands.portrait(f,i,13,.983F).draw(d,2,15728880);
                assertEquals(marker,d.pos(1,2,3));
            }
            assertTrue(motion.size()>43);
        }
        assertEquals(12,colours.size());
    }
    @Test void bannersFlightAndBoardSignals(){
        var v=new Count();
        var d=new FairPaint(new PoseStack().last(),v,false);
        var marker=d.pos(1,2,3);
        for(int lod=0;lod<=2;lod++)for(int i=0;i<FeatherPass.LENGTH;i+=13){
            for(boolean west:new boolean[]{true,false}){
                v.vertices=0;
                FeatherShow.banners(d,west,i,lod);
                assertEquals(marker,d.pos(1,2,3));
                assertTrue(v.vertices%4==0 && v.vertices>128 && v.vertices<18000,"banners "+v.vertices);
            }
            v.vertices=0;
            FeatherShow.flight(d,i,lod);
            assertEquals(marker,d.pos(1,2,3));
            assertTrue(v.vertices>100 && v.vertices%4==0);
        }
    }
}
