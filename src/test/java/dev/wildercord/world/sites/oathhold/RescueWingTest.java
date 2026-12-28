package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.SkiffCourse.*;

class RescueWingTest {
    @Test void flaringSpendsSpeedAndDivingSpendsHeight(){
        var cruise=begin(0,0);
        for(int j=0;j<40;j++)cruise=cruise.step(0,0,false,true,false);
        assertEquals(1,cruise.spread());
        var dive=cruise;
        var flare=cruise;
        var brake=cruise;
        var folded=cruise;
        for(int j=0;j<9;j++){
            dive=dive.step(0,70,false,true,false);
            flare=flare.step(0,-75,false,true,false);
            brake=brake.step(0,0,true,true,false);
            folded=folded.step(0,0,false,false,false);
        }
        assertTrue(dive.speed()>cruise.speed() && flare.speed()<cruise.speed() && brake.speed()<flare.speed());
        assertTrue(dive.drift(false).y<cruise.drift(false).y && flare.drift(false).y>cruise.drift(false).y);
        assertEquals(0,folded.spread());
        assertTrue(folded.speed()<cruise.speed() && folded.drift(false).y<cruise.drift(false).y);
        for(int i=0;i<BEACH;i++)dive=dive.step(0,0,false,false,true);
        assertEquals(0,dive.spread());
        assertEquals(Vec3.ZERO.length(),dive.drift(true).length(),.0001);
    }
    @Test void noSequenceCanGainAltitudeOrThrowAPassengerOutsideTheCheckedSpace(){
        var r=new java.util.Random(595);
        var a=begin(177,27);
        var pos=new Vec3(-817.8,182,310.59);
        var b=a.step(-170,55,false,true,false);
        assertTrue(b.heading()>a.heading() && b.roll()>0);
        var box=room(pos);
        for(int j=0;j<1260;j++){
            var next=a.step(360*r.nextFloat()-180,180*r.nextFloat()-90,j%17==0,j%64<41,false);
            var step=next.drift(false);
            assertTrue(step.y<0 && step.y>-.77);
            assertTrue(step.horizontalDistance()<.94);
            assertTrue(Math.abs(next.heading()-a.heading())<9.1);
            assertTrue(Math.abs(next.roll()-a.roll())<3);
            var first=seat(pos,next.heading(),next.pitch(),true);
            var last=seat(pos,next.heading(),next.pitch(),false);
            assertTrue(first.distanceTo(last)>1.12);
            for(var p:new Vec3[]{first,last})for(int s:new int[]{-1,1}){
                assertTrue(box.contains(p.add(.49*s,1.83,-.49*s)));
                assertTrue(box.contains(p.add(.49*s,0,.49*s)));
            }
            a=next;
        }
    }
    @Test void aDescentFromTheHighestSeatCanReachTheWorldFloor(){
        for(int y=-60;y<=320;y++){
            double height=y,fall=0;
            for(int i=0;i<canopy(y,-64);i++){
                height-=fall;
                fall=(fall+.01)*.98;
            }
            assertTrue(height<=-64,"released at "+y);
        }
        assertEquals(490,canopy(112,-64));
        assertEquals(1000,canopy(90000,-64));
    }
    @Test void stoppingTheClockPausesBothFlightAndDrying(){
        long start=566451L;
        for(int elapsed=0;elapsed<1140;elapsed++){
            long now=start+elapsed;
            for(int tick=0;tick<8;tick++)
                assertEquals(REST,duration(start,now)+remaining(start+REST,now));
        }
        assertEquals(0,duration(start,start-7));
        assertTrue(duration(start,start+600)>=span(16));
    }
    @Test void helpingWorkersGivesThreeMoreSecondsForEveryFourDifferentTrades(){
        for(int j=0;j<=16;j++)assertEquals(360+(j/4)*60,span(j));
        assertEquals(600,span(123));
        assertEquals(360,span(-9));
        assertEquals(0,remaining(10,37));
        assertEquals(44,remaining(1200,1156));
        assertEquals(REST,remaining(9999,300));
        assertTrue(REST>span(16)+BEACH);
    }
}
