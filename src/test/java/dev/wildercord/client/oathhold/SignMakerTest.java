package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import dev.wildercord.world.sites.oathhold.OpenHouses;

class SignMakerTest {
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        double maxY,minY=90,maxZ=-90,minZ=90,maxX,minX=90;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
            minX=Math.min(minX,x);maxY=Math.max(maxY,y);minY=Math.min(minY,y);
            maxZ=Math.max(maxZ,z);minZ=Math.min(minZ,z);maxX=Math.max(maxX,Math.abs(x));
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

    @Test void brassProjectsOverTheLanesButNothingClipsAPasserBy(){
        int most=0,busy=0,distant=0;
        double high=0,low=10,tip=0,back=5;
        for(var h:OpenHouses.ALL){
            for(int i=0;i<10;i++){
                double t=h.clock(i*34.531);
                int k=i%3;
                var out=new Count();
                var d=new FairPaint(new PoseStack().last(),out,true);
                d.preserveFaces();
                var at=d.pos(.516,.246,.667);
                SignMaker.hang(d,h,t,k);
                assertEquals(at,d.pos(.516,.246,.667));
                assertTrue(out.minX>1.769 && out.maxX<4.28 && out.maxZ<3.124 && out.minY>3.026,
                    h+" "+out.minX+".."+out.maxX+" low "+out.minY+" reach "+out.maxZ);
                if(k==2)most=Math.max(most,out.vertices);
                if(k==0)distant=Math.max(distant,out.vertices);
                high=Math.max(high,out.maxY);low=Math.min(low,out.minY);
                tip=Math.max(tip,out.maxZ);back=Math.min(back,out.minZ);
                out=new Count();
                d=new FairPaint(new PoseStack().last(),out,true);
                d.preserveFaces();
                WindowStreet.counter(d,h,t,k);
                assertEquals(at,d.pos(.516,.246,.667));
                assertTrue(out.minX> -5.43 && out.maxX<=5.43 && out.maxZ<2.61 && out.minY>.91 &&
                    out.maxY<6.219 && out.minZ>-.79,h+" "+out.minX+" to "+out.maxX+" z "+out.minZ+" to "+
                    out.maxZ+" y "+out.minY+" to "+out.maxY);
                busy=Math.max(busy,out.vertices);
            }
        }
        System.out.println("WINDOWS shop "+busy+" sign "+most+" far "+distant+" y "+low+".."+high+" z "+back+".."+tip);
        assertTrue(most<16100 && busy<22300 && distant<7800,"shop "+busy+" sign "+most+" far "+distant);
    }

    @Test void distinctSilhouettesFromBothEndsOfTheStreet(){
        for(int side:new int[]{1,-1}){
            var trades=new HashSet<Long>();
            var windows=new HashSet<Long>();
            for(int i=0;i<9;i++){
                final int job=i;
                var h=OpenHouses.ALL.stream().filter(p->p.job()==job).findFirst().orElseThrow();
                for(int t=0;t<50;t+=5){
                    var s=new Count();
                    var mark=new FairPaint(new PoseStack().last(),s,true);
                    mark.preserveFaces();
                    mark.push(0,0,0).yaw(side*2.91);
                    SignMaker.emblem(mark,i,t,2);
                    assertTrue(trades.add(s.point));
                    assertEquals(0,s.vertices%4);
                    var w=new Count();
                    var goods=new FairPaint(new PoseStack().last(),w,true);
                    goods.preserveFaces();
                    goods.push(0,0,0).yaw(side*2.91);
                    WindowStreet.counter(goods,h,t,2);
                    assertTrue(windows.add(w.point));
                    assertEquals(0,w.vertices%4);
                }
            }
        }
    }
}
