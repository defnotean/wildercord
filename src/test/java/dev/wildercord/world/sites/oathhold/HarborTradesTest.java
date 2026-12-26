package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class HarborTradesTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    @Test void shoreCrew(){
        ShipyardTest.together("sail loft",SailLoft.PLAN);
        ShipyardTest.together("baths",ShellBaths.PLAN);
        var seen=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(var station:ShoreTrades.ALL){
            var plan=station.lz()<0?ShellBaths.PLAN:SailLoft.PLAN;
            int x=station.lx(),y=station.ly(),z=station.lz();
            assertTrue(seen.add(new net.minecraft.core.BlockPos(x,y,z)));
            var below=plan.at(x,y-1,z);
            assertTrue(below!=null && !below.isAir());
            for(int j=0;j<3;j++){
                var b=plan.at(x,y+j,z);
                assertTrue(b==null || b.isAir(),"blocked "+station);
            }
        }
        assertEquals(56,seen.size());
        for(int s:new int[]{-1,1})for(int y=1;y<=11;y++)for(int d=3;d<=7;d++)
            assertTrue(SailLoft.PLAN.at(852+s*(42-d),y,232+y).is(SPRUCE_STAIRS));
    }

    @Test void plunge(){
        for(int x=490;x<577;x++)for(int z=-285;z<=-222;z++){
            var p=ShellBaths.PLAN.at(x,-1,z);
            boolean warm=p!=null && p.is(WATER) && z>=-246;
            assertEquals(warm,LongBreath.inside(x,z));
            if(warm){
                assertTrue(ShellBaths.PLAN.at(x,0,z).isAir());
                var bed=ShellBaths.PLAN.at(x,-2,z);
                assertTrue(bed.is(SEA_LANTERN) || bed.is(PRISMARINE_BRICKS));
            }
        }
        assertEquals(0,LongBreath.elapsed(100,-1,-1));
        assertEquals(99,LongBreath.elapsed(199,100,-1));
        assertEquals(100,LongBreath.elapsed(200,100,-1));
        assertEquals(-1,LongBreath.elapsed(24199,-1,200));
        assertEquals(0,LongBreath.elapsed(24200,-1,200));
    }
}
