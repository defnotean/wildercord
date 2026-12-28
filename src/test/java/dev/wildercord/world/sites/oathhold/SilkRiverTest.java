package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.SilkRiver.*;
import static net.minecraft.world.level.block.Blocks.*;

class SilkRiverTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void betweenTheRetainingWallAndTheShopDoors(){
        assertArrayEquals(new int[]{-71,-39,-27,-34},STREET.bounds());
        for(int x=-71;x<=-27;x++){
            for(int z=-37;z<=-35;z++){
                assertNotNull(STREET.at(x,0,z));
                for(int y=1;y<7;y++){
                    var block=STREET.at(x,y,z);
                    if(x==-27 && y==4 && z==-37)assertTrue(block.isAir());
                    else assertNull(block);
                }
            }
        }
        for(int y=1;y<7;y++)assertTrue(STREET.at(-27,y,-38).isAir());
        for(int y=4;y<7;y++)assertTrue(STREET.at(-28,y,-38).isAir());
        assertTrue(STREET.at(-27,7,-38).is(RoyalMasonry.BRASS));
        for(int i=0;i<COUNT;i++){
            int x=WEST+i*PITCH;
            assertTrue(STREET.at(shop(i),1,-34).is(LOCK));
            assertTrue(STREET.at(shop(i),4,-34).is(OCHRE_FROGLIGHT));
            assertTrue(STREET.at(x,8,Z).is(LOCK));
            assertTrue(STREET.at(x-3,1,Z-2).is(LOCK));
            assertTrue(STREET.at(x,3,Z-2).is(OCHRE_FROGLIGHT));
            assertTrue(STREET.at(x,7,Z+2).getLightEmission()>=14);
        }
    }
}
