package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.ArrayDeque;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RainLog.*;
import static dev.wildercord.world.sites.oathhold.RainCourse.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static org.junit.jupiter.api.Assertions.*;

class FirstRainTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void stoneAndHubReachTheSameControls(){
        for(int x:new int[]{-4,0,4})for(int y:new int[]{8,9})assertTrue(FirstRain.control(BELL.plan().at(x,y,-8)));
        assertTrue(FirstRain.control(KOI.plan().at(10,19,-3)));
        assertTrue(FirstRain.control(KOI.plan().at(11,20,-3)));
        assertFalse(FirstRain.control(net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState()));
    }

    @Test void readWindFromTheSameClockWithOnlyAShortGrace(){
        int idle=0,normal=0,wide=0;
        for(int t=0;t<PERIOD;t++){
            assertEquals(0,point(0,t));
            if(fairWind(0,t)){
                normal++;
                assertTrue(fairWind(WIDE,t));
                for(int dt=0;dt<6;dt++)assertEquals(MAP|NORTH,point(MAP,t+dt));
            }
            if(fairWind(WIDE,t))wide++;
            if(point(MAP,t)==MAP)idle++;
        }
        assertTrue(idle>95 && normal>30 && wide>normal+15);
    }

    @Test void twoTurnsAndACrossingInEitherOrder(){
        int a=FEED|DIVER,b=a|SHIMMER,catches=0,grace=0;
        for(int i=0;i<400;i++){
            assertEquals(0,ring(0,-1,i));
            assertEquals(a,ring(a,0,i));
            if(lit(a,-3,i))catches++;
            if(lit(b,-3,i))grace++;
            if(lit(a,3,i))assertTrue(lit(b,3,i));
        }
        assertTrue(grace>catches+15);
        for(int s:new int[]{-1,1}){
            int bits=a;
            for(int t=0;t<200;t++)bits=ring(bits,s,t);
            assertEquals(s==-1?WEST:EAST,bits&BOTH);
            for(int t=200;t<400;t++)bits=ring(bits,-s,t);
            assertEquals(a|BOTH,bits);
            for(int t=400;t<600;t++)bits=ring(bits,0,t);
            assertEquals(a|BOTH|GLASS,bits);
        }
    }

    @Test void everyReachableValvePositionHasAWayOutAndKeepsTheJournal(){
        int profile=DIVER|MASTER|MAP|BOTH|SHIMMER|NORTH|GLASS|FEED;
        var work=new ArrayDeque<Integer>();
        var seen=new HashSet<Integer>();
        work.add(profile);
        while(!work.isEmpty()){
            int s=work.removeFirst();
            if(!seen.add(s))continue;
            int a=blue(s),b=red(s);
            assertTrue(a<=5 && b<=3);
            assertEquals(profile,s&profile);
            for(int side:new int[]{-1,1}){
                int change=pump(s,side,true);
                assertEquals(a+b,blue(change)+red(change));
                work.add(change);work.add(pump(s,side,false));
            }
            assertEquals(a==4,(pump(s,0,false)&CLOUD)!=0);
            int prev=s;
            for(int j=0;j<14 && (prev&CLOUD)==0;j++){
                String hint=hint(prev);
                int wheel=hint.contains("brass")?0:hint.contains("Open the red")?1:-1;
                prev=pump(prev,wheel,hint.startsWith("Crouch"));
            }
            assertTrue((prev&CLOUD)!=0,"no escape from "+pressure(s));
        }
        assertEquals(16,seen.size());
        assertEquals(0,pump(0,1,false));
    }

    @Test void crewAndBonusesStayPersonal(){
        int start=MASTER|DIVER|FEED|WEST|CAN;
        assertEquals(0,docking(0,5,false));
        assertEquals(start,docking(start,5,true));
        assertEquals(start,choose(start,true));
        int a=docking(start,2,false);
        assertEquals(start|LANDED,a);
        int b=docking(a,3,false);
        assertEquals(start|LANDED|SILVER,b);
        int c=docking(b,5,false);
        assertEquals(b|GOLD,docking(c,1,false));
        int first=choose(c|BLOOM,true),second=choose(c|BLOOM,false);
        assertEquals(first,choose(first,false));
        assertEquals(second,choose(second,true));
        assertEquals(first|RETURN,docking(first,0,true));
        assertEquals(second|HOME,first);
    }

    @Test void allMachineryIsRealAndTheDeckIsClear(){
        assertTrue(SHELL.plan().at(9,13,2).is(LODESTONE));
        assertTrue(REEF.plan().at(0,23,0).is(LODESTONE));
        assertTrue(REEF.plan().at(-3,23,0).is(DARK_PRISMARINE));
        assertTrue(REEF.plan().at(6,23,0).is(PRISMARINE_BRICKS));
        assertTrue(FairDay.BELL.plan().at(0,8,-8).is(LODESTONE));
        assertTrue(FairDay.BELL.plan().at(4,8,-8).is(CHISELED_TUFF_BRICKS));
        assertTrue(KOI.plan().at(10,19,-3).is(LODESTONE));
        assertEquals(new BlockPos(FigIsland.MOOR_X,FigIsland.DECK+1,FigIsland.MOOR_Z),
            BlockPos.containing(course(BlockPos.ZERO,LENGTH,0)));
        for(int i=0;i<42;i++){
            var hull=space(course(BlockPos.ZERO,i,0));
            for(var q:BlockPos.betweenClosed(BlockPos.containing(hull.minX,hull.minY,hull.minZ),
                    BlockPos.containing(hull.maxX,hull.maxY,hull.maxZ))){
                int x=q.getX()-KOI.x,y=q.getY()-1,z=q.getZ()-KOI.z;
                if(x>23)continue;
                var state=KOI.plan().at(x,y,z);
                assertTrue(state==null || state.isAir(),q+" "+state);
            }
        }
    }

    @Test void flyAllFiveByLookingAtEachInTurn(){
        double slide=0;
        var home=new BlockPos(-217,169,1721);
        var pos=course(home,0,0);
        int next=0;
        for(int t=1;t<=LENGTH;t++){
            float yaw=bearing(t);
            if(next<GATES){
                var diff=gate(home,next).subtract(pos);
                yaw=(float)Math.toDegrees(Math.atan2(-diff.x,diff.z));
            }
            slide=drift(t,slide,yaw,false,false);
            Vec3 end=course(home,t,slide);
            assertTrue(end.distanceTo(pos)<1.74,"jump "+t);
            assertTrue(end.y<292);
            if(next<GATES && t==gate(next)){
                assertTrue(hit(next,slide),next+" "+slide);
                assertFalse(hit(next,0));
                next++;
            }
            pos=end;
        }
        assertEquals(GATES,next);
        assertEquals(0,slide);
        assertTrue(drift(130,0,bearing(130),true,false)>0);
        assertTrue(drift(130,0,bearing(130),false,true)<0);
    }

    @Test void divingAndBrakingTradeSpeedForHeight(){
        double speed=.617,fast=speed;
        for(int j=0;j<90;j++){
            speed=pace(speed,64,false,false);fast=pace(fast,64,false,true);
        }
        assertTrue(speed>=1.12 && fast>speed && range(true)>range(false));
        assertTrue(glide(42,-52,speed,false).y>.75);
        for(int i=0;i<68;i++)speed=pace(speed,-52,false,false);
        assertTrue(glide(42,-52,speed,false).y<0);
        assertEquals(0,glide(44,-18,.9,true).horizontalDistanceSqr());
    }
}
