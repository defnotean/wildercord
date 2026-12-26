package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class SovereignHallTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void passableFlightAtEachGate(){
        var steps=SovereignSteps.plan();
        for(int gate:new int[]{-132,0,80,150})for(int dx=-3;dx<=3;dx++){
            int h=0;
            for(int t=gate==0?15:30;t<=52;t++){
                int x=gate+dx;
                var rise=steps.at(x,h+1,-t);
                if(rise!=null && rise.getBlock() instanceof StairBlock){
                    assertEquals(net.minecraft.core.Direction.NORTH,rise.getValue(StairBlock.FACING));
                    h++;
                }
                assertNotNull(steps.at(x,h,-t));
                assertFalse(steps.at(x,h,-t).isAir());
                for(int i=1;i<=3;i++)assertTrue(steps.at(x,h+i,-t).isAir(),"blocked at "+x+",-"+t);
            }
            assertEquals(16,h);
        }
        assertNotNull(steps.at(-32,17,-68));
    }

    @Test void passageToDaisAndBothGalleries(){
        var p=OathholdGreatHall.plan();
        assertTrue(p.at(0,30,-203).is(GLOWSTONE));
        assertTrue(p.at(0,30,-204).isAir());
        assertTrue(p.at(0,24,-86).is(OCHRE_FROGLIGHT));
        assertTrue(p.at(0,10,-191).is(WOOL.red()));
        for(int x=-2;x<=2;x++)for(int z=-85;z>=-188;z--){
            int height=Math.min(8,Math.max(0,-167-z));
            for(int j=1;j<=3;j++){
                var b=p.at(x,height+j,z);
                assertTrue(b==null || b.isAir(),"aisle "+x+","+z+" at "+b);
            }
        }
        for(int sign:new int[]{-1,1}){
            for(int i=0;i<14;i++)for(int k=20;k<=23;k++){
                assertTrue(p.at(k*sign,1+i,-100-i).is(QUARTZ_STAIRS));
                assertTrue(p.at(k*sign,2+i,-100-i).isAir());
                assertTrue(p.at(k*sign,3+i,-100-i).isAir());
            }
            assertFalse(p.at(sign*21,14,-114).isAir());
        }
        assertNull(p.at(-1024,17,1023));
    }
}
