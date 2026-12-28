package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class HearthAnimalTest {
    @org.junit.jupiter.api.BeforeAll static void start(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point,pigment,uv;
        double maxY,minY;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            assertTrue(Math.abs(x)+Math.abs(y)+Math.abs(z)<118);
            maxY=Math.max(maxY,y);minY=Math.min(minY,y);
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


    @Test void everyAnimalHasABodyInMotionEvenAtTheEdgeOfTown(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        d.preserveFaces();
        var at=d.pos(.371,.51,.273);
        for(int k=0;k<=2;k++){
            int peak=0;
            var colors=new HashSet<Long>();
            for(var c:WildCamp.ALL){
                var motion=new HashSet<Long>();
                for(int j=0;j<97;j++){
                    double t=c.period*j/95.3;
                    var a=c.act(t,(j&1)==0);
                    ink.vertices=0;ink.point=0;ink.pigment=0;
                    ink.maxY=-100;ink.minY=100;
                    HearthAnimal.draw(d,c,t,a,k);
                    assertTrue(ink.vertices>700,c.name());
                    peak=Math.max(peak,ink.vertices);
                    assertTrue(ink.maxY-ink.minY>.84,c.name());
                    assertTrue(ink.minY>1.78 && ink.maxY<9,()->c.name()+" "+ink.minY+".."+ink.maxY);
                    assertTrue(motion.add(ink.point));
                    assertEquals(at,d.pos(.371,.51,.273));
                    if(j==0)assertTrue(colors.add(ink.pigment));
                }
            }
            System.out.println("Under the Stars detail "+k+" peak "+peak);
            assertTrue(peak<32000);
        }
    }

    @Test void sixMovingPlatesAndOneSharedFire(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        d.preserveFaces();
        var at=d.pos(.371,.51,.273);
        var printed=new HashSet<Long>();
        for(var c:WildCamp.ALL){
            ink.uv=0;
            WildEvening.print(d,c,100);
            assertTrue(printed.add(ink.uv));
            for(int k=0;k<3;k++){
                long prior=0;
                for(boolean done:new boolean[]{false,true}){
                    ink.point=0;ink.vertices=0;
                    WildEvening.booth(d,c,151,done,c.raised(),k);
                    assertTrue(ink.vertices<61000);
                    assertNotEquals(prior,ink.point);
                    prior=ink.point;
                    assertEquals(at,d.pos(.371,.51,.273));
                }
            }
            var fire=new SixPrints.Fire(net.minecraft.core.BlockPos.ZERO,63,c.slot(),0);
            for(double scale:new double[]{1,.362})for(int i:new int[]{0,26,221,550,595,608}){
                ink.vertices=0;
                Brushfire.circle(d,fire,i,scale,1);
                assertEquals(at,d.pos(.371,.51,.273));
                assertTrue(ink.vertices<88000);
                assertEquals(i==0 || i==608,ink.vertices==0);
            }
        }
    }
    @Test void favouriteTakesThePlaceBesideTheStudent(){
        var centre=net.minecraft.core.BlockPos.ZERO;
        var p=net.minecraft.world.phys.Vec3.atCenterOf(centre);
        for(int j=0;j<48;j++){
            double a=j*Math.PI/24;
            var one=p.add(Math.sin(a),0,Math.cos(a));
            var two=p.add(Math.sin(a-1.13),0,Math.cos(a-1.13));
            var f=new SixPrints.Fire(centre,63,2,0,SixPrints.Fire.pair(centre,one,two));
            double seat=Brushfire.seat(f,0,6);
            assertEquals(1,Math.cos(seat-(a-.886)),.0002);
            for(int i=1;i<6;i++){
                double q=Brushfire.seat(f,i,6);
                assertTrue(Math.cos(q-seat)<.4);
            }
            var d=new FairPaint(new PoseStack().last(),new Count(),true);
            Brushfire.circle(d,f,j*5,.83,1);
        }
    }
    @Test void firelight(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var start=d.pos(.23,.16,.782);
        var tell=new HashSet<Long>();
        for(int i=0;i<21;i++){
            long profile=0;
            var guest=new FirelightHands(i,true,true,FieldHand.get(i+1).post());
            for(int j=0;j<=168;j+=3){
                var set=LampHands.at(guest,j,0,1,true,0,0);
                var l=set.hand(-1);var r=set.hand(1);
                assertTrue(l.distance(r)>1.87);
                assertTrue(l.isFinite() && r.isFinite() && Float.isFinite(set.lift()));
                if(j>=124 && j<=154)profile=profile*31+l.hashCode()+17L*r.hashCode();
                ink.vertices=0;
                set.draw(d,2,15728880);
                assertTrue(ink.vertices<=2400);
                assertEquals(start,d.pos(.23,.16,.782));
                if(j==87)assertTrue(ink.vertices>=60);
                if(j==123 || j==75)assertFalse(set.joints().isEmpty());
            }
            assertTrue(tell.add(profile),"duplicate closing gesture "+i);
        }
        var full=new FirelightHands(2,false,false,FieldHand.get(3).post());
        ink.vertices=0;
        LampHands.at(full,84,0,1,true,0,0).draw(d,1,15728880);
        assertEquals(0,ink.vertices);
    }
    @Test void sixTradesWithTheirOwnTools(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        var at=d.pos(.3,.2,.1);
        int largest=0;
        for(var f:FieldHand.ALL){
            var forms=new HashSet<Long>();
            for(int i=0;i<400;i+=17){
                var h=LampHands.at(f,i+.137,f.post().yaw(),.972F,true,.071*i,.08,false,i%4);
                ink.point=0;ink.vertices=0;
                h.draw(d,2,15728880);
                assertEquals(at,d.pos(.3,.2,.1));
                assertTrue(h.hand(-1).distance(h.hand(1))>1.394);
                assertTrue(forms.add(ink.point));
                largest=Math.max(largest,ink.vertices);
                assertTrue(ink.vertices>96);
            }
        }
        System.out.println("Field notes "+largest);
        assertTrue(largest<8600);
    }

}
