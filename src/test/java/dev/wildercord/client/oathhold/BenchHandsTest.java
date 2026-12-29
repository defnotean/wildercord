package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import java.util.HashSet;
import dev.wildercord.world.sites.oathhold.BenchHand;
import dev.wildercord.world.sites.oathhold.CityDress;
class BenchHandsTest {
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



    @Test void aCaseWithAHandleOnEachSide(){
        int checks=0;
        double worst=0;
        for(var f:BenchHand.ALL){
            if(!f.runner())continue;
            for(int t=0;t<=383;t++){
                if(f.holding(t,true)==f.holding(t-1,true))continue;
                var g=f.colleague(t);
                for(int i=0;i<8;i++)for(int j=0;j<8;j++){
                    float a=CityDress.height(f.post().archetype(),i<<10);
                    float b=CityDress.height(g.post().archetype(),j<<10);
                    var give=LampHands.at(f,t,0,a,true,0,0,false,1);
                    var take=LampHands.at(g,t,180,b,true,0,0,false,1);
                    for(int s:new int[]{-1,1}){
                        var v=give.hand(s).mul(a/16);
                        var w=take.hand(-s).mul(b/16);
                        double error=Math.abs(-1.346-v.z-w.z+2*2.438/16);
                        worst=Math.max(worst,error);
                        assertEquals(-v.x,w.x,.015);
                        assertEquals(v.y,w.y,.015);
                        assertTrue(error<.019,"case slipped "+error);
                        checks++;
                    }
                }
            }
        }
        System.out.println("TRADES grips "+checks+" worst "+worst);
        assertEquals(96*4*64*2,checks);
    }
    @Test void theHotBladeIsHitOncePerBlow(){
        int impacts=0;
        for(var f:BenchHand.ALL){
            if(f.job()!=BenchHand.Craft.SMITH)continue;
            for(int t=0;t<384;t++){
                double beat=GuildLane.blow(f.phase(t));
                if(beat!=11)continue;
                for(int i=0;i<8;i++){
                    float scale=CityDress.height(f.post().archetype(),i<<10);
                    var h=LampHands.at(f,t,0,scale,true,0,0,false,0);
                    var head=BenchHands.hammerHead(h,BenchHands.lift(beat)).mul(scale/16);
                    var high=BenchHands.hammerHead(h,BenchHands.lift(6)).mul(scale/16);
                    assertEquals(-.134,head.x,.001);
                    assertEquals(.177+.244-.076,1.076+head.z,.03);
                    assertEquals(2.086+.612*.685,1+head.y-1.509/16,.009);
                    assertTrue(high.y-head.y>.49 && high.z-head.z>.55);
                    double reach=head.distance(h.hand(-1).mul(scale/16));
                    assertTrue(reach<.475 && reach>.217,"handle "+reach);
                    impacts++;
                }
            }
        }
        System.out.println("TRADES blows "+impacts);
        assertEquals(14*9*8,impacts);
    }
    @Test void sleevesAndToolsFollowBothWrists(){
        int most=0;
        var poses=new HashSet<Long>();
        for(int r=0;r<4;r++)for(int i=0;i<6;i++){
            var f=BenchHand.get(r*84+i+1);
            var seen=new HashSet<Long>();
            for(int t=0;t<384;t+=3){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                var origin=d.pos(.433,-.318,.197);
                d.preserveFaces();
                float size=CityDress.height(f.post().archetype(),(t%8)<<10);
                var pose=LampHands.at(f,t,0,size,true,.21,.23,false,1);
                for(int s:new int[]{-1,1}){
                    var shoulder=pose.spine().transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F));
                    shoulder.add(0,11.4F+pose.lift(),0);
                    assertTrue(shoulder.distance(pose.hand(s))<8.691);
                }
                pose.draw(d,2,15728880);
                assertEquals(origin,d.pos(.433,-.318,.197));
                assertTrue(ink.vertices>226 && ink.minY>.12 && ink.maxY<2.964 && ink.maxX<1.16 &&
                    ink.minZ> -1.311 && ink.maxZ<.997,"actor "+f.id()+" y "+ink.minY+" / "+ink.maxY);
                most=Math.max(most,ink.vertices);
                seen.add(ink.point);
                if(t==0)assertTrue(poses.add(ink.point));
            }
            assertTrue(seen.size()>112);
        }
        System.out.println("TRADES largest costume "+most);
        assertTrue(most<6400);
    }
}
