package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class BookPeacockTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        double maxY,minY=90,maxZ,minZ,maxX,minX,minVeil=20;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
            minX=Math.min(minX,x);maxY=Math.max(maxY,y);minY=Math.min(minY,y);
            maxZ=Math.max(maxZ,z);minZ=Math.min(minZ,z);maxX=Math.max(maxX,Math.abs(x));
            if(z>-.82 && y>1.06)minVeil=Math.min(minVeil,y);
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


    @Test void overTheStreetAndAtItsEdges(){
        for(int k=0;k<3;k++){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var at=d.pos(1,2,3);
            int cart=0,canopy=0,chain=0;
            for(int i=0;i<4;i++)for(int tick=0;tick<198;tick+=41){
                ink.vertices=0;
                MeridianRoad.hanging(d,i,tick,k);
                chain=Math.max(chain,ink.vertices);
                assertEquals(at,d.pos(1,2,3));
                assertTrue(ink.minY>=5 && ink.maxY<10.24 && ink.maxX<7.18);
            }
            for(int i=0;i<3;i++){
                ink.vertices=0;
                FairBindings.booth(d,i,3,k);
                canopy=Math.max(canopy,ink.vertices);
                assertEquals(at,d.pos(1,2,3));
            }
            assertTrue(ink.maxZ<2.1 && ink.minY>1.);
            for(int t=1;t<331;t+=17){
                ink.vertices=0;
                GreenCaravan.show(d,t,k);
                cart=Math.max(cart,ink.vertices);
                assertEquals(at,d.pos(1,2,3));
            }
            assertTrue(ink.maxZ<5.19 && ink.minY>1 && ink.maxY<13);
            for(boolean a:new boolean[]{true,false})MeridianRoad.carpet(d,a,k==0);
            assertEquals(at,d.pos(1,2,3));
            System.out.printf("BOOKFAIR %d carriage %d shops %d banner %d%n",k,cart,canopy,chain);
            assertTrue(cart<new int[]{29300,53800,64900}[k] && canopy<7700 && chain<12800);
        }
    }
    @Test void readingPosesAreDistinctAndKeepTheirHands(){
        var shapes=new HashSet<Long>();
        for(var f:FeatherFolk.ALL){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var at=d.pos(2,3,4);
            for(int t=0;t<332;t+=4){
                ink.point=0;ink.vertices=0;
                var actor=LampHands.at(f,t,0,.976F,true,0,0);
                assertTrue(actor.joints().values().stream().allMatch(q->q.isFinite()));
                actor.draw(d,2,15728880);
                assertEquals(at,d.pos(2,3,4));
                assertTrue(shapes.add(ink.point),f.name()+" at "+t);
                assertTrue(ink.vertices>203 && ink.vertices<7100);
            }
        }
    }
    @Test void aFavouriteChangesOnlyTheirOwnCopy(){
        for(int id:new int[]{1,11,13,15}){
            var f=FeatherFolk.get(id);
            var marks=new HashSet<Long>();
            for(int n:new int[]{0,1,0}){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var pose=LampHands.at(f,33.51,0,.954F,true,0,0,false,n);
                pose.draw(d,2,15728880);
                if(marks.size()==2)assertFalse(marks.add(ink.point));
                else assertTrue(marks.add(ink.point));
                assertTrue(ink.vertices<7100);
            }
        }
    }
    @Test void noHingeOvertakesAnother(){
        assertEquals(17,BookPeacock.COUNT);
        for(int f=0;f<662;f++){
            double last=-2;
            for(int j=-8;j<=8;j++){
                double angle=BookPeacock.angle(f,j);
                assertTrue(angle>last+.019 && angle<1.621);
                last=angle;
            }
        }
        assertTrue(BookPeacock.angle(165,8)>1.42);
        assertTrue(BookPeacock.angle(6,8)<.254);
    }
    @Test void aCrownAtEveryDistanceAndFeetOnTheCarriage(){
        for(int k=0;k<=2;k++){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var at=d.pos(.73,1.467,2.074);
            var poses=new HashSet<Long>();
            int peak=0;
            for(int t=0;t<335;t+=5){
                ink.point=0;ink.vertices=0;
                BookPeacock.show(d,t,k);
                peak=Math.max(peak,ink.vertices);
                assertTrue(poses.add(ink.point));
                assertEquals(at,d.pos(.73,1.467,2.074));
            }
            System.out.printf("BOOKFAIR %d bird %d height %.2f..%.2f span %.2f..%.2f length %.2f..%.2f%n",
                k,peak,ink.minY,ink.maxY,ink.minX,ink.maxX,ink.minZ,ink.maxZ);
            assertTrue(ink.maxY>6.12 && ink.maxY<7.441);
            assertTrue(ink.minY>-.2 && ink.minX> -4.33 && ink.maxX<5.1);
            assertTrue(ink.minZ> -6.73 && ink.maxZ<5.424);
            assertTrue(peak<new int[]{18000,31500,39800}[k],"cost "+k+" "+peak);
        }
    }
}
