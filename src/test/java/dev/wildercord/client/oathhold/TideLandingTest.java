package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import static java.lang.Math.*;

class TideLandingTest {
    @org.junit.jupiter.api.BeforeAll static void init(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static class Count implements VertexConsumer {
        int vertices;
        long point;
        double left=Double.POSITIVE_INFINITY,right=Double.NEGATIVE_INFINITY;
        double low=left,high=right,aft=left,bow=right;
        @Override public VertexConsumer addVertex(float x,float y,float z){
            if(!Float.isFinite(x+y+z))fail("non-finite detail");
            vertices++;
            left=min(left,x);right=max(right,x);low=min(low,y);high=max(high,y);
            aft=min(aft,z);bow=max(bow,z);
            point=31*point+Float.floatToIntBits(x)+43*Float.floatToIntBits(y)+97*Float.floatToIntBits(z);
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


    @Test void sailClearOfBothLandingsAndTheFerry(){
        for(int s:new int[]{-1,1}){
            for(int j=0;j<=2704;j++){
                double t=j*.25;
                var a=LanternCutter.course(s,t);
                var b=LanternCutter.course(s,t+.001);
                double x=b.x()-a.x(),z=b.z()-a.z();
                assertEquals(x/hypot(x,z),sin(a.yaw()),.00005);
                assertEquals(z/hypot(x,z),cos(a.yaw()),.00005);
                for(double u:new double[]{-2.21,2.21})for(double v=-8.25;v<=8;v+=.25){
                    double px=a.x()+cos(a.yaw())*u+sin(a.yaw())*v;
                    double pz=a.z()-sin(a.yaw())*u+cos(a.yaw())*v;
                    // The ferry never passes x=893. The first underwater
                    // steps lie at x=919. Allow for swing plus bell radius.
                    assertTrue(px>=895.8 && px<=914.5 && abs(pz)>18);
                    assertTrue(hypot(px-911,pz-84)>6);
                }
            }
        }
    }
    @Test void hoistStopsAtBothEndsAndDoesNotClipTheBed(){
        assertEquals(11.85,DivingBell.floor(0),1e-5);
        assertEquals(DivingBell.floor(0),DivingBell.floor(456),1e-5);
        assertTrue(DivingBell.floor(210)<-5);
        for(int j=0;j<456;j+=3){
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count);
            DivingBell.lift(d,j,false,false);
            assertTrue(count.low>-7.4 && count.high<25 && count.left>=-6 && count.right<=6);
        }
        // Slew below a ferry's keel each time the ray crosses.
        for(int j=0;j<720;j++){
            double a=PI*j/360;
            if(cos(a)<-.442)assertTrue(TideFlight.height(a)<-3.1);
        }
    }
    @Test void fullFramesHaveFiniteVerticesAndBalancedTransforms(){
        var points=new java.util.HashSet<Long>();
        for(int i=0;i<40;i++){
            boolean near=i%3==0,night=i%2==0;
            double t=1000000+i*31.754;
            int side=i%2==0?-1:1;
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count);
            var origin=d.pos(1,2,3);
            LanternCutter.wake(d,t,near);
            LanternCutter.boat(d,side,t,near,night);
            assertTrue(count.low> -2.5 && count.high<18 && count.left>-4 && count.right<4,count.left+".."+count.right+" y="+count.low+".."+count.high);
            assertEquals(origin,d.pos(1,2,3));
            assertTrue(points.add(count.point));
            GlassSignal.rotate(d,t,near,night);
            DivingBell.call(d,side,1008,i,near,night);
            TideFlight.birds(d,t,side);
            TideFlight.play(d,t,side,near,night);
            TideFlight.pearl(d,t,side,i%5==0,night);
            assertEquals(origin,d.pos(1,2,3));
            assertTrue(count.vertices>16000 && count.vertices<(near?54000:35000),"vertices "+count.vertices);
        }
    }
    @Test void launchTurnsContinuouslyStayingBetweenFerryAndCork(){
        var path=RescueLaunch.course(0);
        assertEquals(path,RescueLaunch.course(RescueLaunch.PERIOD));
        for(int j=0;j<RescueLaunch.PERIOD*4;j++){
            double t=j*.25;
            var a=RescueLaunch.course(t);
            var b=RescueLaunch.course(t+.001);
            double x=b.x()-a.x(),z=b.z()-a.z();
            assertEquals(x/hypot(x,z),sin(a.heading()),.00004);
            assertEquals(z/hypot(x,z),cos(a.heading()),.00004);
            assertEquals(a.turn(),b.turn(),.0001);
            if((j&15)!=0)continue;
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count);
            d.push(a.x()+.5,0,a.z()+.5).yaw(a.heading());
            RescueLaunch.boat(d,t,true,false);
            d.pop();
            assertTrue(count.left>894 && count.right<910.9,"x "+count.left+" to "+count.right);
            assertTrue(count.aft>140 && count.bow<189,"z "+count.aft+" to "+count.bow);
            assertTrue(count.low>-1.3 && count.high<4.1);
        }
    }

    @Test void fullRescueWatchMovesAndReturnsEachBeltToTheRightPost(){
        var frames=new java.util.HashSet<Long>();
        for(int j=0;j<96;j++){
            boolean near=j%4!=0,night=j%3==0;
            var count=new Count();
            var d=new FairPaint(new PoseStack().last(),count);
            var p=d.pos(1,2,3);
            double t=13773192.548+j*13.69;
            Kingfisher.flight(d,t,near,night);
            assertTrue(count.right>7 && count.left< -7 && count.right<23 && count.left> -23);
            assertTrue(count.high<27 && count.low> -6);
            assertTrue(frames.add(count.point));
            RescueLaunch.boat(d,t,near,night);
            for(int k=0;k<3;k++){
                var q=CorkBelt.position(k,t,1);
                assertEquals(920.116,q.x,.001);
                assertEquals(Lifeline.station(k)+4.501,q.z,.001);
                assertEquals(Lifeline.cork(k,t),CorkBelt.position(k,t,0));
                double f=CorkBelt.phase(400+k,k,100+j);
                assertEquals(min(1,j/28.),f,.001);
                assertEquals(1,CorkBelt.phase(400+k,(k+1)%3,100+j));
                CorkBelt.show(d,k,t,f,k==1,near,night);
            }
            assertEquals(p,d.pos(1,2,3));
            assertTrue(count.vertices>11000 && count.vertices<(near?43000:31000),"vertices "+count.vertices);
        }
    }

    @Test void peopleHoldTheirToolsWhileWalkingAndAtWork(){
        var count=new Count();
        var d=new FairPaint(new PoseStack().last(),count,true);
        var home=d.pos(2,3,4);
        for(var f:BellCrew.ALL)for(int k=0;k<10;k++){
            count.vertices=0;
            var h=LampHands.at(f,91.91*k,10,1,k!=0,2.61,.3);
            for(var joint:h.joints().values())assertTrue(joint.isFinite());
            h.draw(d,k%3,138);
            assertEquals(home,d.pos(2,3,4));
            assertTrue(count.vertices>192 && count.vertices<6500,f.name()+" "+count.vertices);
        }
    }
}
