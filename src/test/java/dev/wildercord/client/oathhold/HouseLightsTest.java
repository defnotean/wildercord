package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;

class HouseLightsTest {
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

    @Test void feetStayOnTheFloorAndTheRunnerReturnsHerBrush(){
        var ink=new Count();
        var d=new FairPaint(new PoseStack().last(),ink,true);
        d.preserveFaces();
        var first=d.pos(.352,.417,.981);
        for(var dog:PupTrot.values()){
            var seen=new HashSet<Long>();
            double low=10;
            for(int t=0;t<dog.period;t++){
                ink.vertices=0;ink.point=0;ink.maxY=-100;ink.minY=100;
                HarbourPups.at(d,dog,t,2);
                assertEquals(first,d.pos(.352,.417,.981));
                int y=dog==PupTrot.PECAN?2:1;
                assertTrue(ink.vertices>990 && ink.vertices<5400);
                low=Math.min(low,ink.minY-y);
                assertTrue(ink.minY>y-.019 && ink.maxY<y+1.43,dog+" at "+t+"  "+ink.minY+" "+ink.maxY);
                seen.add(ink.point);
            }
            assertTrue(low<.015);
            assertTrue(seen.size()>dog.period*.98);
        }
    }

    @Test void theKeyTheDolphinAndTheCastleStayInTheirFrames(){
        for(var window:GiltWindows.values()){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var first=d.pos(.352,.417,.981);
            int last=0;
            for(int detail=0;detail<=2;detail++){
                var seen=new HashSet<Long>();
                int peak=0;
                double low=32,high=0;
                for(int t=0;t<400;t+=3){
                    ink.vertices=0;ink.point=0;ink.maxY=-100;ink.minY=100;
                    window.show(d,t,detail);
                    assertEquals(first,d.pos(.352,.417,.981));
                    low=Math.min(low,ink.minY);
                    high=Math.max(high,ink.maxY);
                    peak=Math.max(peak,ink.vertices);
                    seen.add(ink.point);
                }
                System.out.println("TURNKEY "+window+" style "+detail+" peak "+peak+" vertical "+low+" "+high);
                assertTrue(low>(window==GiltWindows.KEY?.97:1.95) && high<(window==GiltWindows.DOLPHIN?16:13),window+" "+low+" "+high);
                assertTrue(peak>=last && peak<51000,window+" "+peak);
                assertTrue(seen.size()>=30,window+" motion "+seen.size());
                last=peak;
            }
        }
    }

    @Test void thePupilReachesWithEmptyHandsAndEatsTheSameRoll(){
        assertTrue(Double.isNaN(CrustHands.clock(0,1,0)));
        assertTrue(Double.isNaN(CrustHands.clock(903,901,0)));
        assertTrue(Double.isNaN(CrustHands.clock(-903,913,0)));
        assertTrue(Double.isNaN(CrustHands.clock(903,958,0)));
        assertEquals(-8,CrustHands.clock(-903,902,0));
        assertEquals(.5,CrustHands.clock(903,902,.5F));
        var site=new OathholdPopulation.PlannedSpawn(0,0,0,OathholdCitizenRules.Archetype.TOWNSFOLK,0,0);
        for(int seat=0;seat<21;seat++){
            var pupil=new CrustHands(seat,site);
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var initial=d.pos(.28,.462,.284);
            for(int t=-8;t<56;t++){
                var pose=LampHands.at(pupil,t,22,.931F,true,0,0);
                for(int s:new int[]{-1,1}){
                    var wrist=pose.hand(s);
                    var joint=pose.spine().transform(new org.joml.Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+pose.lift(),0);
                    assertTrue(wrist.distance(joint)<=8.691F && wrist.y>6 && wrist.z<0);
                }
                ink.vertices=0;
                pose.draw(d,2,15728880);
                assertEquals(initial,d.pos(.28,.462,.284));
                if(t<0 || t>=42)assertEquals(0,ink.vertices);
                if(t>=0 && t<=33)assertTrue(ink.vertices>500);
            }
        }
    }
    @Test void theGuestCanSleepAndTheStoryArrives(){
        for(int k:new int[]{0,2}){
            var shapes=new HashSet<Long>();
            int peak=0;
            for(int flags:new int[]{0,1,2,3,7,11,15,19,23,27,31}){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var at=d.pos(.36,.562,.768);
                ink.minY=31;
                ChimneyRooms.show(d,68,flags,k);
                assertEquals(at,d.pos(.36,.562,.768));
                assertTrue(shapes.add(ink.point));
                if(flags==0){assertEquals(0,ink.vertices);continue;}
                assertTrue(ink.minY>6.97 && ink.maxY<10.23,flags+" "+ink.minY+" "+ink.maxY);
                peak=Math.max(ink.vertices,peak);
            }
            System.out.println("TURNKEY bedrooms "+k+" vertices "+peak);
            assertTrue(peak<63000);
        }
    }
    @Test void rescuedThenRescuerRemainClearOfTheWharf(){
        for(int k=0;k<3;k++){
            var marks=new HashSet<Long>();
            for(int choice:new int[]{0,FiveCalls.BOY,FiveCalls.HOUND}){
                var ink=new Count();
                var d=new FairPaint(new PoseStack().last(),ink,true);
                d.preserveFaces();
                var before=d.pos(.352,.417,.981);
                ink.minY=30;
                FirstAboard.show(d,choice,k);
                assertEquals(before,d.pos(.352,.417,.981));
                if(choice==0)assertEquals(0,ink.vertices);
                else{
                    assertTrue(ink.vertices>1600 && ink.vertices<6300);
                    assertTrue(ink.minY>3.61 && ink.maxY<5.99);
                }
                assertTrue(marks.add(ink.point));
            }
        }
    }

    @Test void theHoundAndHoistKeepTheirPivots(){
        for(int i=0;i<2;i++){
            var ink=new Count();
            var d=new FairPaint(new PoseStack().last(),ink,true);
            d.preserveFaces();
            var first=d.pos(.352,.417,.981);
            int last=0;
            for(int detail=0;detail<=2;detail++){
                var seen=new HashSet<Long>();
                int peak=0;
                for(int t=0;t<320;t+=4){
                    ink.vertices=0;ink.point=0;ink.maxY=-100;ink.minY=100;
                    if(i==0)FirstBellSign.show(d,t,t,detail);
                    else BasketRope.show(d,t,detail);
                    assertEquals(first,d.pos(.352,.417,.981));
                    assertTrue(ink.minY>0 && ink.maxY<(i==0?16:10.5),i+" bounds "+ink.minY+" "+ink.maxY);
                    peak=Math.max(peak,ink.vertices);
                    seen.add(ink.point);
                }
                System.out.println("FIRST BELL geometry "+i+" style "+detail+" peak "+peak);
                assertTrue(peak>=last && peak<54000);
                assertTrue(seen.size()>=76);
                last=peak;
            }
        }
    }
}
