package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import net.minecraft.core.BlockPos;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.GlassCourts.*;

class GlassCourtsTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void stock(){
        for(var p:new CivicPlan[]{FIREHOUSE,ATLAS}){
            var a=p.bounds();
            boolean hot=p==FIREHOUSE;
            for(int i=0;i<4;i++){
                int x=(i%2==0?a[0]:a[2])+(hot?KILN_X:ATLAS_X);
                int z=(i<2?a[1]:a[3])+(hot?KILN_Z:ATLAS_Z);
                assertTrue(hot?kiln(x,z):atlas(x,z),x+" "+z);
            }
        }
        assertTrue(FIREHOUSE.at(3,CHIMNEY,2).is(SEA_LANTERN));
        assertTrue(ATLAS.at(0,DOME,0).is(SEA_LANTERN));
        assertTrue(ATLAS.at(-1,3,0).is(LODESTONE));
        for(int x:new int[]{-4,0,4}){
            assertTrue(FIREHOUSE.at(x,1,-9).is(x==0?LODESTONE:CHISELED_TUFF_BRICKS));
            assertNull(FIREHOUSE.at(x,1,-10));
            assertNull(FIREHOUSE.at(x,2,-10));
        }
    }
    @Test void aRoadForEveryGift(){
        long used=0;
        int matches=0;
        for(var route:GlassRoad.ROUTES){
            assertEquals(route.ordinal(),route.slot);
            for(var gift:route.tokens){
                assertEquals(0,used&gift.bit);
                used|=gift.bit;
                assertEquals(route.bit,GlassRoad.proof(gift.bit));
                if(gift.slot>=32){
                    assertSame(route,GlassRoad.school(gift.id));
                    matches++;
                }
            }
        }
        assertEquals(Keepsake.GIFTS,used);
        assertNull(GlassRoad.school("unknown"));
        assertEquals(16,matches);
        assertEquals(0,GlassRoad.repair(1,100));
        assertEquals(10,GlassRoad.repair(2,100));
        assertEquals(30,GlassRoad.repair(6,100));
        assertEquals(50,GlassRoad.repair(8,100));
    }
}
