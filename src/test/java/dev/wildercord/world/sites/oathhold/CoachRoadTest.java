package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CoachRoad.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class CoachRoadTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void noLineCrossesAGateOrTheMoorings(){
        var markers=new HashSet<BlockPos>();
        var people=new HashSet<RingRunner>();
        int platforms=0;
        for(var a:ALL){
            assertSame(a,ALL.get(a.id()));
            assertEquals(a.count()*2*BEAT,a.cars()*a.gap());
            for(int i=0;i<a.count();i++){
                var f=a.stations().get(i);
                assertTrue(people.add(f));
                if(i>0)assertSame(f,a.stations().get(i-1).ahead(1));
                var yard=f.yard();
                var plan=Garrison.plan(yard);
                for(int way:new int[]{-1,1}){
                    var at=a.platform(i,way);
                    assertTrue(markers.add(at));
                    int x=at.getX()-yard.x(0,0),z=at.getZ()-yard.z(0,0);
                    assertTrue(plan.at(x,0,z).is(LODESTONE));
                    assertEquals(way>0?939:931,max(abs(at.getX()),abs(at.getZ())));
                    int phase=a.stage(i,way)*BEAT;
                    assertEquals(way,a.way(phase));
                    assertEquals(i,a.index(phase));
                    var cab=a.sample(a.length(phase,0));
                    assertEquals(2,hypot(cab.x()-at.getX(),cab.z()-at.getZ()),1e-7);
                    for(int h=1;h<=2;h++)for(int j=0;j<=3;j++){
                        var b=plan.at(x-a.dx()*j,h,z-a.dz()*j);
                        assertTrue(b==null || b.isAir(),yard+" waiting space "+way+" at "+j);
                    }
                    assertEquals(a.dx()*way,cab.fx(),1e-7);
                    assertEquals(a.dz()*way,cab.fz(),1e-7);
                    if(a.serves(i,way)){
                        platforms++;
                        assertNotNull(f.ahead(way));
                        assertEquals(f.ahead(way),a.stations().get(a.index(phase+BEAT)));
                    }else assertNull(f.ahead(way));
                }
                for(int u=-24;u<=23;u++)for(int v=22;v<=28;v++){
                    int x=yard.x(u,v)-yard.x(0,0),z=yard.z(u,v)-yard.z(0,0);
                    for(int y=1;y<=4;y++){
                        var b=plan.at(x,y,z);
                        if(b!=null && !b.isAir())fail(yard+" closed at "+u+" "+v+" "+y);
                    }
                }
            }
        }
        assertEquals(8,ALL.size());
        assertEquals(134,people.size());
        assertEquals(268,markers.size());
        assertEquals(252,platforms);
    }

    @Test void aFreeWindowAtTheTimeOnEveryDial(){
        long start=9040634378L;
        for(var a:ALL)for(int i=0;i<a.count();i++)for(int way:new int[]{-1,1}){
            if(!a.serves(i,way))continue;
            for(long t=start;t<start+a.gap();t++){
                int wait=a.waitTicks(t,i,way);
                assertTrue(wait>=0 && wait<=a.gap());
                int k=a.present(t+wait,i,way);
                assertTrue(k>=0 && k<a.cars());
                int phase=a.phase(t+wait,k);
                assertEquals(i,a.index(phase));
                assertEquals(way,a.way(phase));
                assertTrue(phase%BEAT<STOP-3);
                if(wait>0){
                    assertEquals(-1,a.present(t,i,way));
                    assertEquals(0,phase%BEAT);
                }
            }
        }
    }

    @Test void bendAndLaunchStayContinuousThroughEachWheelRevolution(){
        for(var a:ALL){
            int cycle=a.count()*2*BEAT;
            for(int i=0;i<cycle;i++){
                double length=a.length(i,0);
                var cab=a.sample(length);
                var team=a.sample(length+TEAM);
                var next=a.sample(a.length((i+1)%cycle,0));
                double reach=hypot(cab.x()-team.x(),cab.z()-team.z());
                assertTrue(reach>3 && reach<3.51);
                assertEquals(1,hypot(cab.fx(),cab.fz()),1e-7);
                double advance=hypot(next.x()-cab.x(),next.z()-cab.z());
                assertTrue(advance<.72);
                if(i%BEAT<STOP)assertEquals(0,advance,1e-7);
                else assertTrue(advance>0);
                assertTrue(max(abs(cab.x()),abs(cab.z()))<=937.001);
                var here=a.sample(a.length(i,1));
                assertEquals(here.x(),next.x(),1e-7);
                assertEquals(here.z(),next.z(),1e-7);
            }
        }
    }
}
