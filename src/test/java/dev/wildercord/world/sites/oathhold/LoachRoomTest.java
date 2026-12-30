package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

final class LoachRoomTest {
    @BeforeAll static void game(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void keepBothDoorwaysTheWholeStairAndTheOriginalSalvage(){
        var room=LoachRoom.PLAN;
        for(int z=-10;z<=10;z++)for(int y=1;y<=3;y++){
            var block=room.at(0,y,z);
            assertTrue(block==null || block.isAir(),"front aisle "+y+" "+z);
        }
        for(int x=-8;x<=-7;x++)for(int z=-2;z<=4;z++)for(int y=0;y<=8;y++)
            assertNull(room.at(x,y,z),"stair "+x+" "+y+" "+z);
        // Ledger, iron stand, market chest, bed, original neighbours,
        // kitchen, grindstone, stock shelves and doors stay in place.
        for(int[] xyz:new int[][]{{1,1,5},{7,1,4},{8,1,-9},{4,6,-3},{-3,1,2},
                {3,1,-10},{3,1,1},{9,1,1},{0,1,11},{0,1,-11}})
            for(int y=xyz[1];y<xyz[1]+2;y++)assertNull(room.at(xyz[0],y,xyz[2]));
    }
    @Test void bothTablesHaveLightAndEveryFixtureStaysDry(){
        var room=LoachRoom.PLAN;
        int lamps=0;
        for(int x=-10;x<=10;x++)for(int y=0;y<10;y++)for(int z=-11;z<=11;z++){
            var state=room.at(x,y,z);
            if(state==null)continue;
            assertTrue(state.getFluidState().isEmpty(),state.toString());
            if(state.is(LANTERN))lamps++;
        }
        assertEquals(9,lamps);
        assertTrue(room.at(-5,1,-5).is(LOOM));
        assertTrue(room.at(5,1,-5).is(SMITHING_TABLE));
        assertTrue(room.at(-5,1,6).is(CARTOGRAPHY_TABLE));
        assertTrue(room.at(3,9,3).is(WOOL.orange()));
        for(int x:new int[]{-5,5})assertTrue(room.at(x,4,-5).is(OCHRE_FROGLIGHT));
    }
}
