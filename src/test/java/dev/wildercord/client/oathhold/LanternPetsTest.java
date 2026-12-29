package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import net.minecraft.world.phys.Vec3;

class LanternPetsTest {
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

    @Test void fourMovingSilhouettesAndTheirCrownsAreIsolated(){
        var samples=new HashSet<Long>();
        int most=0,far=0;
        for(int r=0;r<4;r++){
            for(int k=0;k<3;k++)for(int t=0;t<160;t+=3){
                var out=new Count();
                var d=new FairPaint(new PoseStack().last(),out,true);
                d.preserveFaces();
                var at=d.pos(.7,.2,-.3);
                LanternPets.draw(d,r,t,k,.287*Math.sin(.117*t),.5+.5*Math.cos(.16*t),1+t%4);
                LanternFlight.flecks(d,t,r,k>0,k==0?0:.61);
                assertEquals(at,d.pos(.7,.2,-.3));
                assertEquals(0,out.vertices%4);
                assertTrue(out.maxY-out.minY>.94 && out.minY<-.21 && out.maxX-out.minX>.54,
                    "size "+r+" "+t+" y "+out.minY+" "+out.maxY+" x "+out.minX+" "+out.maxX);
                assertTrue(out.maxX<3.1 && out.minZ> -3.1 && out.maxZ<3.14 && out.maxY<2.2 && out.minY> -2.1,
                    "light "+r+" / "+out.maxX+" / "+out.minY+" "+out.maxY+" / "+out.minZ+" "+out.maxZ);
                assertTrue(samples.add(out.point),"repeated frame "+r+" at "+t);
                most=Math.max(out.vertices,most);
                if(k==0)far=Math.max(far,out.vertices);
            }
        }
        System.out.println("LIGHT closest "+most+" far "+far);
        assertTrue(most<12800 && far<1192 && far<most,"near "+most+" far "+far);
    }
    @Test void goldAndDarkStonesRememberTheActualShopOnBothSides(){
        var heard=new HashSet<Long>();
        for(int m=1;m<16;m++)for(int a=0;a<3;a++){
            var out=new Count();
            var d=new FairPaint(new PoseStack().last(),out,true);
            d.preserveFaces();
            var at=d.pos(.5,.3,.2);
            LanternPets.vow(d,m,a,47.4,2);
            assertEquals(at,d.pos(.5,.3,.2));
            assertTrue(out.minY>3.4 && out.maxY<5.2 && out.maxX<2.7 && out.minX> -2.7);
            assertTrue(heard.add(out.pigment));
        }
    }

    @Test void turningPastNorthUsesAShortArcAndPausingFreezesTheLamp(){
        var a=new LanternFlight.Travel();
        var b=new LanternFlight.Travel();
        assertEquals(.02,LanternFlight.Travel.arc(.02-2*Math.PI),.00001);
        a.follow(1,Vec3.ZERO,3.0,5.4);
        b.follow(1,Vec3.ZERO,3.0,5.4);
        var goal=new Vec3(3,1,1);
        for(int i=1;i<=12;i++)b.follow(1,goal,-3.,5.4+i*.25);
        a.follow(1,goal,-3.,8.4);
        assertEquals(0,a.point.distanceTo(b.point),1e-9);
        assertEquals(a.turn,b.turn,1e-9);
        var frozen=a.point;
        a.follow(1,Vec3.ZERO,1,8.4);
        assertSame(frozen,a.point);
        var arrival=goal.scale(70);
        a.follow(1,arrival,2,9.4);
        assertSame(arrival,a.point);
    }
}
