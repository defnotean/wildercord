package dev.wildercord.folk;

import dev.wildercord.aura.world.AshenStag;
import dev.wildercord.aura.world.AshenStagRules;
import dev.wildercord.aura.world.CinderAntler;
import dev.wildercord.world.dungeons.AshenGladePiece;
import dev.wildercord.world.dungeons.DungeonWards;
import dev.wildercord.world.sites.farm.HerbalistPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.JoryDiary.*;

/** All four orientations. Old pieces and /place fixtures may lack
 * a structure start. No searching for loot or loading distant chunks. */
final class JorySite {
    private JorySite(){}
    private static boolean block(ServerLevel level,BlockPos at,Block expected){
        return level.isLoaded(at) && level.getBlockState(at).is(expected);
    }
    // The first press had a spruce floor. Harvest's timber sill now runs
    // underneath it. Keep the rest of the mechanism and garden mandatory.
    static boolean pressFloor(Block board){
        return board==Blocks.SPRUCE_PLANKS || board==Blocks.DARK_OAK_PLANKS;
    }
    private static boolean canPress(ServerLevel level,BlockPos at){
        return block(level,at,Blocks.CAULDRON) && pressFloor(level.getBlockState(at.below()).getBlock())
            && block(level,at.above(),Blocks.OAK_FENCE) && block(level,at.above(2),Blocks.PISTON)
            && level.getBlockState(at.above(2)).getValue(BlockStateProperties.FACING)==Direction.DOWN;
    }
    static @Nullable Press orchard(ServerLevel level,BlockPos at){
        if(!block(level,at,Blocks.CHISELED_STONE_BRICKS) || !block(level,at.below(),Blocks.MOSS_BLOCK)
                || !block(level,at.above(),Blocks.POTTED_FLOWERING_AZALEA))return null;
        for(var side:Direction.Plane.HORIZONTAL){
            var cross=side.getClockWise();
            // Harvest.orchard grows the west buttress through the old
            // garden wall. The intact corner is on the press side.
            if(!block(level,at.relative(side,3),Blocks.MOSSY_STONE_BRICKS))continue;
            for(int hand:new int[]{-1,1}){
                if(!block(level,at.relative(cross,3*hand),Blocks.MOSSY_STONE_BRICKS))continue;
                var mill=at.relative(side,10).relative(cross,6*hand);
                if(canPress(level,mill) && block(level,mill.relative(cross,hand),Blocks.BARREL)
                    && block(level,mill.relative(side,-3),Blocks.CRAFTING_TABLE))return new Press(at,mill);
            }
        }
        return null;
    }
    private static boolean bench(ServerLevel level,BlockPos home){
        for(var side:Direction.Plane.HORIZONTAL)for(int sign:new int[]{1,-1}){
            var lateral=side.getClockWise();
            var table=home.relative(side,9).relative(lateral,sign*3);
            var vat=table.relative(lateral,sign);
            if(block(level,table,Blocks.BREWING_STAND)
                    && (block(level,vat,Blocks.WATER_CAULDRON) || block(level,vat,Blocks.CAULDRON)))return true;
        }
        return false;
    }
    static @Nullable Setter cottage(ServerLevel level,Mob teacher){
        if(teacher.level()!=level || RoadHand.look(teacher)!=RoadHand.HERBALIST)return null;
        if(teacher.hasHome()){
            var home=teacher.getHomePosition();
            if(home.closerToCenterThan(teacher.position(),16) && bench(level,home))
                return new Setter(Life.identity(teacher),home);
        }
        // Older villagers may have lost their home restriction. Consult
        // only starts that are already in memory.
        var pos=teacher.blockPosition();
        var world=level.getChunkSource();
        var chunk=world.getChunkNow(pos.getX()>>4,pos.getZ()>>4);
        if(chunk==null)return null;
        int count=0;
        for(var refs:chunk.getAllReferences().entrySet())for(long packed:refs.getValue()){
            if(++count>64)return null;
            var where=net.minecraft.world.level.ChunkPos.unpack(packed);
            var start=world.getChunkNow(where.x(),where.z());
            if(start==null)continue;
            var structure=start.getStartForStructure(refs.getKey());
            if(structure==null || !structure.isValid())continue;
            for(var piece:structure.getPieces())if(piece instanceof HerbalistPiece house && house.getBoundingBox().isInside(pos)){
                var home=house.localPosition(8,1,3);
                if(bench(level,home))return new Setter(Life.identity(teacher),home);
            }
        }
        return null;
    }
    static boolean guarded(ServerLevel level,BlockPos at){
        return !level.getEntitiesOfClass(AshenStag.class,new AABB(at).inflate(AshenStagRules.ANTLER_GUARD),
            AshenStag::isAlive).isEmpty();
    }
    static boolean horn(ServerLevel level,BlockPos at){
        if(!block(level,at,CinderAntler.BLOCK))return false;
        var ward=DungeonWards.movementWard(level,at);
        if(!ward.known())return false;
        for(var room:ward.rooms()){
            if(at.getY()-room.minY()!=AshenGladePiece.F+1)continue;
            int w=room.maxX()-room.minX()+1,d=room.maxZ()-room.minZ()+1;
            int x=at.getX()-room.minX(),z=at.getZ()-room.minZ();
            if(w==AshenGladePiece.WIDTH && d==AshenGladePiece.DEPTH && x==24 && (z==26 || z==28)
                || d==AshenGladePiece.WIDTH && w==AshenGladePiece.DEPTH && z==24 && (x==26 || x==28))return true;
        }
        return false;
    }
    static boolean plantable(ServerLevel level,BlockPos pos){
        if(!level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos))return false;
        var ward=DungeonWards.movementWard(level,pos);
        return ward.known() && !ward.warded();
    }
    static Block log(JoryRing.Species kind){
        return switch(kind){case OAK->Blocks.OAK_LOG;case BIRCH->Blocks.BIRCH_LOG;case CHERRY->Blocks.CHERRY_LOG;};
    }
    static Block sapling(JoryRing.Species kind){
        return switch(kind){case OAK->Blocks.OAK_SAPLING;case BIRCH->Blocks.BIRCH_SAPLING;case CHERRY->Blocks.CHERRY_SAPLING;};
    }
    /** Look only above this planting. A pillar of logs and leaves
     * placed by hand does not have a live, decaying canopy. */
    static boolean live(ServerLevel level,JoryRing.Shoot tree){
        BlockPos root=tree.at();
        var trunk=log(tree.kind());
        if(!block(level,root,trunk) || !block(level,root.above(),trunk) || !block(level,root.above(2),trunk))return false;
        var leaves=switch(tree.kind()){
            case OAK->Blocks.OAK_LEAVES;
            case BIRCH->Blocks.BIRCH_LEAVES;
            case CHERRY->Blocks.CHERRY_LEAVES;
        };
        int found=0;
        for(var tile:BlockPos.betweenClosed(root.offset(-2,2,-2),root.offset(2,13,2))){
            if(!level.isLoaded(tile))continue;
            var state=level.getBlockState(tile);
            if(state.is(leaves) && !state.getValue(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.DISTANCE)<=4
                && ++found>=6)return true;
        }
        return false;
    }
}
