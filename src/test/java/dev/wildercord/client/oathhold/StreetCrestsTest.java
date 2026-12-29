package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import java.util.HashSet;
class StreetCrestsTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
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



    @Test void everyDisplayFitsItsVisibleBox(){
        var all=new HashSet<Long>();
        for(int k=0;k<3;k++){
            int peak=0;
            for(int r=0;r<4;r++){
                int total=0;
                int[] count=new int[21];
                for(int i=0;i<21;i++){
                    var l=GuildLane.ALL.get(14*r);
                    var ink=new Count();
                    var d=new FairPaint(new PoseStack().last(),ink,true);
                    d.preserveFaces();
                    var at=d.pos(.819,.152,.236);
                    for(int j=0;j<8;j++){
                        ink.vertices=0;
                        StreetCrests.show(d,l,i,29.06+j*19.73,k,i==20?1:4);
                        count[i]=Math.max(count[i],ink.vertices);
                        assertEquals(at,d.pos(.819,.152,.236));
                        if(i>=4 && i<8 && k==2 && j==0)assertTrue(all.add(ink.pigment));
                    }
                    double reach=Math.max(ink.maxZ,-ink.minZ);
                    boolean inside=i<4?ink.minY>3.1 && ink.maxY<12.5 && ink.maxX<3.63 && reach<3.51:
                        i<12?ink.minY>.96 && ink.maxY<6.19 && ink.maxX<(i<8?1.788:1.51) && reach<(i<8?2.661:1.51):
                        ink.minY>1 && ink.maxY<1.12 && ink.maxX<2.54 && reach<3.54;
                    assertTrue(inside,r+"/"+i+" x "+ink.maxX+" y "+ink.minY+" to "+ink.maxY+" z "+reach);
                    total+=count[i];
                }
                System.out.println("GUILD level "+k+" road "+r+" vertices "+total+" parts "+java.util.Arrays.toString(count));
                peak=Math.max(peak,total);
            }
            assertTrue(peak<new int[]{67000,159000,194000}[k]);
        }
        assertEquals(16,all.size());
    }

    @Test void fourDifferentHangingFigures(){
        var shapes=new HashSet<Long>();
        for(int road=0;road<4;road++){
            int near=0,far=0;
            double w=0,y=10,top=0,z=0;
            var motion=new HashSet<Long>();
            for(int k=0;k<3;k++)for(int i=0;i<20;i++){
                var l=GuildLane.ALL.get(14*road+i%6);
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var initial=d.pos(.812,1.013,.111);
                CrownWorkshop.hang(d,l,7.17*i,k);
                assertEquals(initial,d.pos(.812,1.013,.111));
                if(k==2){
                    assertTrue(ink.vertices>3600);
                    near=Math.max(near,ink.vertices);
                    motion.add(ink.point);
                    if(i==0)assertTrue(shapes.add(ink.pigment));
                }
                if(k==0)far=Math.max(far,ink.vertices);
                w=Math.max(w,ink.maxX);y=Math.min(y,ink.minY);top=Math.max(top,ink.maxY);
                z=Math.max(z,Math.max(ink.maxZ,-ink.minZ));
            }
            System.out.println("CREST "+road+" radius "+w+" z "+z+" y "+y+" to "+top+" drawn "+near+" / "+far);
            assertTrue(w<3.61 && y>3.96 && z<3.51 && top<12.49);
            assertEquals(20,motion.size());
            assertTrue(near<44000 && far<19200 && far<near*.84);
        }
    }
}
