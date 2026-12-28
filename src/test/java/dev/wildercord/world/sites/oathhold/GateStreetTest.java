package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static java.lang.Math.*;

class GateStreetTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    private static BlockState at(PostHouse a,int u,int y,int v){
        return GateStreet.plan(a).at(a.x(u,v)-a.x(0,0),y,a.z(u,v)-a.z(0,0));
    }
    @Test void eightUnambiguousAddressesFourStandingOrders(){
        var names=new HashSet<String>();
        var roster=OathholdPopulation.sampleAllPlannedCitizens().stream().collect(
            Collectors.groupingBy(p->p.lx()+" "+p.ly()+" "+p.lz(),Collectors.counting()));
        assertEquals(4,PostHouse.ALL.size());
        assertEquals(8,RelayHand.ALL.size());
        for(var a:PostHouse.ALL){
            assertTrue(names.add(a.horse));
            assertSame(a,PostHouse.find(a.gate));
            assertTrue(a.gate.counters());
            assertTrue(at(a,14,1,-2).is(CARTOGRAPHY_TABLE));
            assertTrue(at(a,-12,1,-2).is(WATER_CAULDRON));
            assertTrue(at(a,-15,1,0).is(WATER_CAULDRON));
            assertNull(at(a,-15,2,0));
            for(int s:new int[]{1,-1}){
                assertTrue(at(a,-15,1,s).is(STRIPPED_SPRUCE_WOOD));
                assertTrue(at(a,-15,2,s).is(SPRUCE_SLAB));
                assertEquals(net.minecraft.world.level.block.state.properties.SlabType.BOTTOM,
                    at(a,-15,2,s).getValue(net.minecraft.world.level.block.SlabBlock.TYPE));
            }
            assertEquals(a.local(-15,1,0),StableDrink.water(a.local(-12,1,0),a));
            assertEquals(a.local(-15,1,0),a.local(-18,1,0).relative(a.road.face.getCounterClockWise(),3));
            for(int x=-19;x<=-16;x++){
                for(int z:new int[]{-2,2})assertTrue(at(a,x,1,z).is(OAK_FENCE));
                for(int z=-1;z<=1;z++)for(int y=1;y<=3;y++)assertNull(at(a,x,y,z));
            }
            for(int u=-8;u<=8;u++)for(int v=-3;v<=3;v++)for(int y=1;y<=5;y++)assertNull(at(a,u,y,v));
        }
        for(var f:RelayHand.ALL){
            var p=f.post();
            assertTrue(names.add(f.name()));
            assertEquals(1L,roster.get(p.lx()+" "+p.ly()+" "+p.lz()).longValue());
            assertSame(f,RelayHand.get(f.id()));
            assertSame(f,RelayHand.read(f.id(),p.archetype()));
            assertNull(RelayHand.read(f.id(),null));
            assertSame(f,RelayHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertNull(RelayHand.at(p.lx(),p.ly()+1,p.lz(),p.archetype()));
            assertSame(f,f.other().other());
            assertSame(f.house(),f.other().house());
            assertNotEquals(f.clerk(),f.other().clerk());
        }
        assertNull(RelayHand.get(0));
        assertNull(RelayHand.get(9));
    }

    @Test void twoSealsTwoPumpsOneWaveAndAnUnobstructedReturn(){
        for(var f:RelayHand.ALL){
            var h=f.house();
            var p=f.post();
            int strokes=0,calls=0,trips=0;
            boolean stroke=false;
            long start=3_000_000_013L;
            for(long t=start;t<start+RelayHand.PERIOD;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(a.dx()-b.dx(),a.dz()-b.dz())<.11);
                assertTrue(abs(a.yaw()-b.yaw())<8.3);
                assertTrue(a.work()>=0 && a.work()<=1);
                boolean low=f.clerk()?f.seal(t)>.9:f.handle(t)<-.33;
                if(low && !stroke)strokes++;
                stroke=low;
                if(f.call(t)>.8)calls++;
                if(f.offer(t)>.8)trips++;
                assertEquals(0,f.call(t)*f.other().call(t));
                for(double x:new double[]{-.34,.34})for(double z:new double[]{-.34,.34}){
                    for(int y=1;y<=2;y++){
                        var tile=GateStreet.plan(h).at(p.lx()-h.x(0,0)+(int)round(a.dx()+x),y,
                            p.lz()-h.z(0,0)+(int)round(a.dz()+z));
                        if(tile!=null && !tile.isAir())fail(f.name()+" meets "+tile+" at "+a);
                    }
                }
            }
            assertEquals(2,strokes);
            assertTrue(calls>=27 && trips>=26);
            assertEquals(f.step(start),f.step(start+RelayHand.PERIOD));
        }
    }
}
