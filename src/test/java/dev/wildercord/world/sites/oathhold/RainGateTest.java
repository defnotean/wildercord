package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.Season.*;

class RainGateTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void regionalBearings(){
        var home=new BlockPos(-2840,68,9000);
        var areas=new java.util.HashSet<BlockPos>();
        for(var g:PORTS){
            assertTrue(areas.add(g.at(home,0,0,0)));
            var a=g.at(home,3,0,24);
            assertSame(g,Season.near(a.getX()-home.getX(),a.getZ()-home.getZ()));
            assertEquals(3,g.u(a.getX()-home.getX()));
            assertEquals(24,g.v(a.getZ()-home.getZ()));
            assertEquals(g.at(home,0,0,0).relative(g.front(),24).relative(g.front().getCounterClockWise(),3),a);
        }
        assertNull(Season.near(0,630));
        assertNull(Season.near(-84,674));
    }

    @Test void sameChannelsAndSafeBanks(){
        for(var g:PORTS){
            var plan=RainGate.of(g);
            assertTrue(plan.at(0,CROWN,0).is(SEA_LANTERN));
            assertTrue(plan.at(0,0,g.face*LINE).is(GOLD_BLOCK));
            for(int u=-3;u<=3;u++)for(int v=-1;v<LINE;v++){
                int x=u*g.face,z=v*g.face;
                for(int y=-3;y<=-1;y++)assertTrue(plan.at(x,y,z).is(WATER));
                for(int y=0;y<=3;y++)assertTrue(plan.at(x,y,z).isAir());
            }
            for(int u=-3;u<=3;u++)for(int v=LINE;v<=28;v++){
                assertNotNull(plan.at(u,0,v*g.face));
                assertNull(plan.at(u,1,v*g.face));
                assertNull(plan.at(u,2,v*g.face));
            }
        }
    }

    @Test void allFourClubsAreStaffedAndRecognisableOnReload(){
        var posts=new java.util.HashSet<>(OathholdPopulation.sampleAllPlannedCitizens());
        var seen=new java.util.HashSet<String>();
        for(var f:BoatClub.ALL){
            var p=f.post();
            var a=f.gate();
            assertTrue(posts.contains(p),f.name());
            assertSame(f,BoatClub.find(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,BoatClub.read(f.id(),p.archetype()));
            assertSame(f,BoatClub.at(a,f.seat()));
            for(var word:java.util.List.of(f.name(),f.hello(),f.story(),f.again()))
                assertTrue(seen.add(word),word);
            var plan=RainGate.of(a);
            for(int i=0;i<2;i++){
                int x=(i==0?p.lx():f.toX())-a.x,z=(i==0?p.lz():f.toZ())-a.z;
                assertTrue(Math.abs(x)>3);
                assertNotNull(plan.at(x,0,z),f.name());
                assertNull(plan.at(x,1,z),f.name());
                assertNull(plan.at(x,2,z),f.name());
            }
        }
        assertEquals(256,seen.size());
    }
}
