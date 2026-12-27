package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class GardenPlansTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void clear(CivicPlan plan,int x,int y,int z){
        var b=plan.at(x,y,z);
        assertTrue(b!=null && !b.isAir(),"foot "+x+" "+y+" "+z);
        for(int h=1;h<=3;h++){
            var state=plan.at(x,y+h,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+" "+(y+h)+" "+z+" "+state);
        }
    }

    @Test void oneStreetForEachJourney(){
        var paths=new java.util.HashSet<GlassRoad>();
        var plots=new java.util.HashSet<Integer>();
        var names=new java.util.HashSet<String>();
        var points=new java.util.HashSet<net.minecraft.core.BlockPos>();
        assertEquals(72,SeedBed.ALL.size());
        for(var a:GardenStreet.ALL){
            var rooms=new java.util.HashSet<Integer>();
            assertTrue(paths.add(a.road));
            assertTrue(names.add(a.sun));
            assertTrue(names.add(a.rain));
            for(int i=0;i<a.length();i++){
                var f=a.bed(i);
                assertEquals(i,f.row());
                assertSame(a,f.street());
                assertTrue(plots.add(f.id()));
                rooms.add(f.cut());
                for(int x=f.start();x<=f.end();x++)for(int v=-9;v<=9;v++){
                    var p=f.at(net.minecraft.core.BlockPos.ZERO,x,0,v);
                    assertTrue(points.add(p));
                    assertSame(f,SeedBed.at(p.getX(),p.getZ()));
                }
            }
            assertEquals(Math.min(7,a.length()),rooms.size());
        }
        assertEquals(8,paths.size());
        assertEquals(72,plots.size());
        assertEquals(65_208,points.size());
    }

    @Test void throughRoutesBridgeHeadsAndStations(){
        for(var f:SeedBed.ALL){
            var p=ReturningGardens.plan(f);
            int x0=f.x(f.start(),-9)-f.cx(),x1=f.x(f.end(),9)-f.cx(),z0=f.z(f.start(),-9)-f.cz(),z1=f.z(f.end(),9)-f.cz();
            assertArrayEquals(new int[]{Math.min(x0,x1),Math.min(z0,z1),Math.max(x0,x1),Math.max(z0,z1)},p.bounds(),f.toString());
            for(int x=f.start();x<=f.end();x++)for(int v=-9;v<=9;v++){
                if(Math.abs(x)<=2 || Math.abs(v)<=3 || Math.abs(x)>=22)
                    clear(p,f.x(x,v)-f.cx(),0,f.z(x,v)-f.cz());
            }
            int u=SeedBed.POT,w=SeedBed.RIM;
            int x=f.x(u,w)-f.cx(),z=f.z(u,w)-f.cz();
            assertTrue(p.at(x,1,z).is(GOLD_BLOCK));
            assertTrue(p.at(x,2,z).is(FLOWER_POT));
            assertTrue(p.at(-x,1,-z).is(WATER_CAULDRON));
            for(int i=3;i<=5;i++)assertNull(p.at(x,i,z));
        }
    }
}
