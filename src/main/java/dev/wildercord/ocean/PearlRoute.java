package dev.wildercord.ocean;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** The same amphibious navigation for a nearby find and a distant
 * keeper. A blocked segment is a real stop, never a position write. */
final class PearlRoute {
    private PearlRoute(){}
    static Vec3 waypoint(Vec3 from,Vec3 to){
        double length=from.distanceTo(to);
        return length<=11?to:from.lerp(to,11/length);
    }
    static boolean safe(ServerLevel level,PearlPup pup,BlockPos at){
        if(!level.isInWorldBounds(at) || !level.getWorldBorder().isWithinBounds(at)
                || !level.hasChunkAt(at))return false;
        var floor=level.getBlockState(at.below());
        var feet=level.getBlockState(at);
        if(floor.is(Blocks.MAGMA_BLOCK) || floor.is(Blocks.CAMPFIRE) || floor.is(Blocks.SOUL_CAMPFIRE)
                || floor.is(Blocks.CACTUS) || feet.is(BlockTags.FIRE) || feet.is(Blocks.SWEET_BERRY_BUSH)
                || feet.is(Blocks.WITHER_ROSE) || feet.is(Blocks.POWDER_SNOW) || feet.is(Blocks.BUBBLE_COLUMN))return false;
        var fluid=level.getFluidState(at);
        boolean supported=floor.isFaceSturdy(level,at.below(),Direction.UP)
                || floor.is(BlockTags.STAIRS) || floor.is(BlockTags.SLABS);
        if(!fluid.is(FluidTags.WATER) && (!fluid.isEmpty() || !supported))return false;
        var body=pup.getBoundingBox().move(Vec3.atBottomCenterOf(at).subtract(pup.position())).deflate(.001);
        return level.noBlockCollision(pup,body);
    }
    static boolean next(ServerLevel level,PearlPup pup){
        var path=pup.getNavigation().getPath();
        if(path==null || path.isDone())return true;
        var node=path.getNextNodePos();
        return pup.getY()-node.getY()<=1.5 && safe(level,pup,node);
    }
    private static boolean safePath(ServerLevel level,PearlPup pup,Path path){
        if(path==null || path.isDone())return false;
        int previous=pup.getBlockY();
        for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++){
            var step=path.getNodePos(i);
            if(previous-step.getY()>1 || !safe(level,pup,step))return false;
            previous=step.getY();
        }
        return true;
    }
    static boolean travel(ServerLevel level,PearlPup pup,Vec3 to,double speed){
        Vec3 from=pup.position();
        BlockPos dest=BlockPos.containing(waypoint(from,to));
        if(!level.isInWorldBounds(dest) || !level.getWorldBorder().isWithinBounds(dest)
                || !level.hasChunksAt(Math.min(dest.getX(),pup.getBlockX())-1,Math.min(dest.getZ(),pup.getBlockZ())-1,
                    Math.max(dest.getX(),pup.getBlockX())+1,Math.max(dest.getZ(),pup.getBlockZ())+1))return false;
        var nav=pup.getNavigation();
        var path=nav.createPath(dest,1);
        if(!safePath(level,pup,path))return false;
        var end=path.getEntityPosAtNode(pup,path.getNodeCount()-1);
        if(!path.canReach() && end.distanceToSqr(to)+.25>=from.distanceToSqr(to))return false;
        return nav.moveTo(path,speed);
    }
}
