package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.StreetSeat.Place.*;
import static org.junit.jupiter.api.Assertions.*;

class StreetSeatTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void followActualBenchBackAtAnyCityOrigin(){
        for(var dir:Direction.Plane.HORIZONTAL){
            var s=Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,dir);
            assertEquals(dir.getOpposite(),facing(s));
            assertTrue(row(s,s));
            assertFalse(row(s,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,dir)));
            assertFalse(row(s,s.setValue(StairBlock.HALF,Half.TOP)));
            assertFalse(row(s,s.setValue(StairBlock.WATERLOGGED,true)));
            assertFalse(row(s,s.setValue(StairBlock.SHAPE,StairsShape.INNER_LEFT)));
            assertFalse(row(s,s.setValue(StairBlock.FACING,dir.getOpposite())));
            for(BlockPos origin:new BlockPos[]{BlockPos.ZERO,new BlockPos(-1341,91,8216)}){
                var delta=on(origin,facing(s)).subtract(Vec3.atBottomCenterOf(origin));
                assertEquals(.523,delta.y,1e-6);
                assertEquals(-.234,dir.getStepX()*delta.x+dir.getStepZ()*delta.z,1e-6);
            }
        }
        assertNull(facing(Blocks.OAK_SLAB.defaultBlockState()));
        assertNull(facing(Blocks.COBBLESTONE.defaultBlockState()));
    }
}
