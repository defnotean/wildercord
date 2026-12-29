package dev.wildercord.cast;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.cast.EncounterHearing.Path.*;
import static org.junit.jupiter.api.Assertions.*;

final class EncounterHearingTest {
    @BeforeAll static void bootstrap(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final class Nave implements BlockGetter {
        final Map<BlockPos,BlockState> blocks=new HashMap<>();
        void put(int x,int y,int z,BlockState state){blocks.put(new BlockPos(x,y,z),state);}
        @Override public BlockState getBlockState(BlockPos at){return blocks.getOrDefault(at,Blocks.AIR.defaultBlockState());}
        @Override public FluidState getFluidState(BlockPos at){return getBlockState(at).getFluidState();}
        @Override public BlockEntity getBlockEntity(BlockPos at){return null;}
        @Override public int getHeight(){return 256;}
        @Override public int getMinY(){return 0;}
    }

    @Test void closeWarningsCarryButASecondPartitionChangesTheSound(){
        var room=new Nave();
        var ear=new Vec3(.54,1.58,-3.5);
        var source=new Vec3(.47,1.65,3.5);
        var panel=Blocks.OAK_TRAPDOOR.defaultBlockState()
            .setValue(TrapDoorBlock.FACING,Direction.NORTH).setValue(TrapDoorBlock.OPEN,true);
        room.put(0,1,0,panel);
        assertEquals(PANEL,EncounterHearing.path(room,ear,source));
        room.put(0,1,0,panel.setValue(TrapDoorBlock.OPEN,false));
        assertEquals(DIRECT,EncounterHearing.path(room,ear,source));
        room.put(0,1,0,Blocks.GLASS.defaultBlockState());
        assertEquals(WALL,EncounterHearing.path(room,ear,source));
        room.put(0,1,1,Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        assertEquals(SEPARATE,EncounterHearing.path(room,ear,source));
        assertEquals(SEPARATE,EncounterHearing.path(room,source,ear));
        assertTrue(DIRECT.gain>PANEL.gain && PANEL.gain>WALL.gain && WALL.gain>SOFT.gain);
        assertTrue(SOFT.gain>FLOOR.gain && FLOOR.gain>SEPARATE.gain && SEPARATE.gain>0);
    }

    @Test void lowerCryptAndOpenStairAreDifferentEvenWithThinFloorboards(){
        var room=new Nave();
        var source=new Vec3(.5,1.5,.5);
        var ear=new Vec3(.49,4.1,.48);
        room.put(0,2,0,Blocks.OAK_SLAB.defaultBlockState());
        assertEquals(FLOOR,EncounterHearing.path(room,ear,source));
        var hatch=Blocks.OAK_TRAPDOOR.defaultBlockState();
        room.put(0,2,0,hatch);
        assertEquals(FLOOR,EncounterHearing.path(room,source,ear));
        room.put(0,2,0,hatch.setValue(TrapDoorBlock.OPEN,true));
        assertEquals(DIRECT,EncounterHearing.path(room,ear,source));
    }
}
