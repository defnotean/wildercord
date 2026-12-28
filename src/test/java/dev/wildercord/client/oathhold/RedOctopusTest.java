package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.Teahouse;
import dev.wildercord.world.sites.oathhold.CityDress;
import java.util.HashSet;
import dev.wildercord.cooking.Fold;
import dev.wildercord.world.sites.oathhold.FoldBook;
import dev.wildercord.world.sites.oathhold.BootCat;

class RedOctopusTest {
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



    @Test void eachPressChangesTheMealAndTheCounterStaysInsideTheStall(){
        var finished=new HashSet<Long>();
        int max=0;
        for(var f:Fold.ALL){
            var b=FoldBook.BLANK.learn(f).lay(f);
            var dough=new HashSet<Long>();
            for(int i=0;i<=f.length();i++){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var initial=d.pos(.812,1.013,.111);
                JuneBoard.shape(d,f,i,0);
                assertEquals(initial,d.pos(.812,1.013,.111));
                assertTrue(dough.add(ink.point),"unchanged "+f+" at "+i);
                for(int mark=0;mark<=2;mark++){
                    ink.vertices=0;ink.point=0;
                    JuneBoard.shape(d,f,i,mark);
                    if(i==f.length())assertTrue(finished.add(ink.point));
                    assertEquals(initial,d.pos(.812,1.013,.111));
                }
                assertTrue(ink.maxX<.334 && ink.maxY<.462 && ink.minY>-.053);
                b=b.press(b.next(),1000,true);
            }
            assertTrue(b.basket() && b.readyAt()>0);
            for(double t=999;t<1077;t+=.75){
                var sink=new Count();
                var p=new FairPaint(new PoseStack().last(),sink,true);
                p.preserveFaces();
                JuneBoard.place(p,b,t);
                assertTrue(sink.maxX<2.87 && sink.minY>2.6 && sink.maxY<4.727 && sink.maxZ<.83 && sink.minZ>-.79);
                max=Math.max(max,sink.vertices);
            }
        }
        assertEquals(9,finished.size());
        assertTrue(max<6600,"serving "+max);
    }
    @Test void aCatCanReachBothEndsOfTheLane(){
        var old=BootCat.at(-.5);
        double gap=4,travel=0;
        for(double i=0;i<=BootCat.PERIOD;i+=.5){
            var q=BootCat.at(i);
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var at=d.pos(1,.78,.83);
            MackerelCat.pet(d,q,i,(int)i%2);
            assertEquals(at,d.pos(1,.78,.83));
            assertTrue(ink.minY>=0 && ink.minY<.033 && ink.maxY<=1.24 && ink.maxX<.81 &&
                ink.minZ>-.81 && ink.maxZ<.81,"cat "+q+" feet "+ink.minY+" high "+ink.maxY);
            assertTrue(ink.vertices>1120 && ink.vertices<4100,"cat "+ink.vertices);
            var step=Math.hypot(q.x()-old.x(),q.z()-old.z());
            assertTrue(step<.114 && Math.abs(q.yaw()-old.yaw())<.224,"jump "+old+" to "+q);
            travel+=step;
            for(var f:Teahouse.ALL){
                var a=f.step(i);
                double x=f.post().lx()+.5+a.dx(),z=f.post().lz()+.5+a.dz();
                gap=Math.min(gap,Math.hypot(q.x()-x,q.z()-z));
            }
            old=q;
        }
        System.out.println("LADLES cat travelled "+travel+" closest resident "+gap);
        assertTrue(gap>.604 && travel>41);
    }
    @Test void theMovingHarbourFitsTheFishMarketWall(){
        for(int k=0;k<=1;k++){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var at=d.pos(.41,2.17,.76);
            var seen=new HashSet<Long>();
            for(double t=0;t<354;t+=1.75){
                ink.vertices=0;ink.point=0;
                PaintedHarbour.paint(d,t,k);
                assertTrue(seen.add(ink.point));
                assertEquals(at,d.pos(.41,2.17,.76));
                assertTrue(ink.vertices>2800 && ink.vertices<9780,"quay "+ink.vertices);
            }
            System.out.printf("LADLES painting %d %d %.3f %.3f..%.3f %.3f..%.3f%n",k,ink.vertices,ink.maxX,ink.minY,
                ink.maxY,ink.minZ,ink.maxZ);
            assertTrue(ink.maxX<5.5 && ink.minY>=2 && ink.maxY<7 && ink.minZ>=0 && ink.maxZ<.49);
        }
    }
    @Test void visibleFacesAboveTheBenchAndClearanceAtTheHandoff(){
        for(int id:new int[]{1,2,5,6,11,12}){
            var f=Teahouse.get(id);
            double minEye=4,maxLean=-10;
            for(int n=0;n<8;n+=7)for(int tick=0;tick<368;tick++){
                float size=CityDress.height(f.post().archetype(),n<<10);
                var pose=LampHands.at(f,tick,0,size,true,0,0,false,1);
                var neck=pose.spine().transform(new org.joml.Vector3f(0,11.85F,0));
                neck.add(0,11.4F+pose.lift(),0);
                var eye=pose.gaze().transform(new org.joml.Vector3f(0,4,-4.3F)).add(neck);
                minEye=Math.min(minEye,eye.y*size/16);
                for(int s:new int[]{-1,1}){
                    var front=pose.gaze().transform(new org.joml.Vector3f(s*4.8F,8.3F,-5)).add(neck);
                    maxLean=Math.max(maxLean,-front.z*size/16);
                }
            }
            System.out.println("LADLES "+id+" lowest eye "+minEye+" forward "+maxLean);
            if(id<11)assertTrue(minEye>1.303);
            else assertTrue(maxLean<.669);
        }
    }
    @Test void bothPairsOfHandsMeetTheSameCup(){
        var runner=Teahouse.get(11);var guest=Teahouse.get(12);
        for(int t=1;t<=368;t++){
            if(runner.bowl(t,true)==runner.bowl(t-1,true))continue;
            for(int i=0;i<8;i++)for(int j=0;j<8;j++)for(int s:new int[]{-1,1}){
                float sa=CityDress.height(runner.post().archetype(),i<<10);
                float sb=CityDress.height(guest.post().archetype(),j<<10);
                var a=LampHands.at(runner,t,0,sa,true,0,0,false,1);
                var b=LampHands.at(guest,t,180,sb,true,0,0,false,1);
                var give=a.hand(s).mul(sa/16);
                var take=b.hand(-s).mul(sb/16);
                assertEquals(-give.x,take.x,.012);
                assertEquals(give.y,take.y,.012);
                assertEquals(-1.406,give.z+take.z-2*2.757/16,.012);
                // Knuckles stay a full third of a block apart. The
                // cup and both sets of handles coincide at the hand-off.
                assertEquals(-8.491/16,give.z,.005);
                assertEquals(-8.491/16,take.z,.005);
            }
        }
    }
    @Test void theCastKeepTheirPropsAcrossTheShift(){
        var seen=new HashSet<Long>();
        for(var f:Teahouse.ALL){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var at=d.pos(.763,2.117,3.454);
            for(int i=0;i<368;i+=5){
                var a=LampHands.at(f,i,0,.973F,true,0,0,false,1);
                ink.vertices=0;ink.point=0;
                assertTrue(a.joints().values().stream().allMatch(q->q.isFinite()));
                a.draw(d,2,15728880);
                assertEquals(at,d.pos(.763,2.117,3.454));
                assertTrue(seen.add(ink.point),f.name()+" repeats at "+i);
                assertTrue(ink.vertices>387 && ink.vertices<9100,"tools "+f.name()+" "+ink.vertices);
            }
        }
    }
    @Test void eachArmHasItsOwnReachAndSwing(){
        for(int k=0;k<=2;k++)for(int t=0;t<421;t++){
            var ends=new HashSet<String>();
            for(int arm=0;arm<4;arm++)for(int side:new int[]{-1,1}){
                var p=RedOctopus.limb(t,side,arm,k);
                var q=RedOctopus.limb(t+.5,side,arm,k);
                int z=p.length-4;
                assertEquals(0,p[z+3],.0001);
                assertEquals(0,q[z+3],.0001);
                assertTrue(ends.add(Math.round(p[z]*100)+"/"+Math.round(p[z+1]*100)));
                for(int j=0;j<=z;j+=4){
                    assertTrue(Math.abs(p[j]-q[j])<.009);
                    assertTrue(Math.abs(p[j+1]-q[j+1])<.012);
                    assertTrue(p[j]*side>0 && Math.abs(p[j])<2.49);
                    assertTrue(p[j+1]>-1.66 && p[j+1]<.81);
                    assertTrue(p[j+3]<=.311 && p[j+3]>=0);
                }
            }
            assertEquals(8,ends.size());
        }
    }

    @Test void enoughHeadroomAtAllThreeDistances(){
        for(int k=0;k<3;k++){
            int[] peaks=new int[19];int all=0;
            for(int i=0;i<peaks.length;i++){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var at=d.pos(1.292,4.1,2.62);
                var frames=new HashSet<Long>();
                for(int j=0;j<399;j+=i==0?3:33){
                    ink.vertices=0;ink.point=0;
                    SteamerLane.show(d,i,j,k);
                    peaks[i]=Math.max(peaks[i],ink.vertices);
                    assertEquals(at,d.pos(1.292,4.1,2.62));
                    if(i<5)assertTrue(frames.add(ink.point));
                }
                if(i==0)System.out.printf("LADLES lamp %d %.3f..%.3f reach %.3f..%.3f%n",k,
                    ink.minY,ink.maxY,ink.minZ,ink.maxZ);
                assertTrue(ink.maxY<13.501 && ink.minY>(i<5?4.66:1.86),"fixture "+i+" limit "+ink.minY+".."+ink.maxY);
                if(i==0)assertTrue(ink.maxZ<3.274 && ink.minZ> -3.199 && ink.maxX<1.831);
                if(i==5 || i==6)assertTrue(ink.maxZ<1.75,"counter "+ink.maxZ);
                assertTrue(peaks[i]>128);
                all+=peaks[i];
            }
            System.out.println("LADLES "+k+" total "+all+" parts "+java.util.Arrays.toString(peaks));
            assertTrue(peaks[0]<new int[]{17800,35100,48600}[k]);
            assertTrue(all<new int[]{62300,128000,181000}[k]);
        }
    }
}
