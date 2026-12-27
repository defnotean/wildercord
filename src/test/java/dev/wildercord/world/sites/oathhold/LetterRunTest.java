package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.LetterRun.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LetterRunTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void everyMapPinMatchesTheLampAndAFreeStep(){
        var first=new BlockPos(-12000,69,197);
        for(var f:FairDay.values()){
            var lamp=lamp(first,f).subtract(first);
            var door=door(first,f).subtract(first);
            var lot=f.plan();
            assertTrue(lot.at(-8,lamp.getY()-1,15).is(LANTERN));
            assertTrue(lot.at(-7,door.getY()-2,16).is(SPRUCE_PLANKS));
            for(int y=1;y<=3;y++){
                var head=lot.at(-7,y,16);
                assertTrue(head==null || head.isAir(),f.name);
            }
            assertEquals(f.ordinal(),inside(lamp.getX(),lamp.getZ()));
            assertEquals(f.ordinal(),nearest(door.getX(),door.getZ()));
            for(var other:FairDay.values()){
                if(other!=f)assertTrue(Math.hypot(other.x-f.x,other.z-f.z)>22*960./86,"pin overlap");
            }
        }
    }
    @Test void twoDifferentStampsAndARealFare(){
        assertFalse(trip(-1,0,-1));
        assertFalse(trip(1,32,-1));
        assertFalse(trip(1,1,-1));
        assertFalse(trip(1,0,1));
        assertFalse(trip(0,1,1));
        assertTrue(trip(0,1,3));
        for(int i=0;i<4;i++){
            var map=new MapPage(BlockPos.ZERO,1,0,3,(i&1)!=0,(i&2)!=0);
            assertEquals(i!=0,map.canRide(1));
            assertFalse(map.canRide(2));
            assertFalse(map.canRide(0));
            assertFalse(map.canRide(-1));
        }
    }

    @Test void cartographyCannotMoveYouOnItsOwn(){
        var map=new MapPage(BlockPos.ZERO,3,-1,-1,true,true);
        for(var place:FairDay.values()){
            assertFalse(map.canRide(place.ordinal()));
            assertTrue(map.visited(place.ordinal()));
        }
        assertEquals(-1,inside(0,0));
    }
}
