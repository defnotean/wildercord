package dev.wildercord.folk;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.AnimalDay.Action.*;

/** Choose a reachable place, not a biome centre. Sampling is local,
 * staggered by individual. It never asks a level to open a chunk. */
final class Pasture {
    private Pasture(){}
    static boolean dry(ServerLevel l,BlockPos at,Mob m){
        if(!l.hasChunkAt(at) || !l.isInWorldBounds(at) || !l.getWorldBorder().isWithinBounds(at))return false;
        var floor=l.getBlockState(at.below());
        if(!floor.isFaceSturdy(l,at.below(),Direction.UP) || floor.is(Blocks.MAGMA_BLOCK) ||
                floor.is(Blocks.CAMPFIRE) || floor.is(Blocks.SOUL_CAMPFIRE) || floor.is(Blocks.CACTUS))return false;
        for(int y=0;y<Math.ceil(m.getBbHeight());y++){
            var p=at.above(y);
            var s=l.getBlockState(p);
            if(!s.getCollisionShape(l,p).isEmpty() || !s.getFluidState().isEmpty() || s.is(BlockTags.FIRE)
                    || s.is(Blocks.POWDER_SNOW) || s.is(Blocks.SWEET_BERRY_BUSH))return false;
        }
        return true;
    }
    private static boolean local(ServerLevel l,BlockPos p){
        return l.hasChunkAt(p) && l.isInWorldBounds(p);
    }
    static boolean water(ServerLevel l,BlockPos p){
        return local(l,p) && l.getFluidState(p).is(FluidTags.WATER);
    }
    static boolean warm(ServerLevel l,BlockPos p){
        if(!local(l,p))return false;
        var s=l.getBlockState(p);
        return (s.is(Blocks.CAMPFIRE) || s.is(Blocks.FURNACE) || s.is(Blocks.SMOKER) || s.is(Blocks.BLAST_FURNACE))
            && s.getValue(BlockStateProperties.LIT);
    }
    static boolean allowed(ServerLevel l,Mob m,BlockPos at,AnimalDay.Action task){
        if(!dry(l,at,m))return false;
        var below=l.getBlockState(at.below());
        if(task==FORAGE)return below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.MOSS_BLOCK)
            || below.is(Blocks.HAY_BLOCK) || l.getBlockState(at).is(Blocks.SHORT_GRASS);
        if(task==SUNNING)return l.canSeeSky(at) && !l.isRainingAt(at);
        if(task==SHELTER)return !l.canSeeSky(at);
        if(task==PERCH)return below.is(Blocks.BOOKSHELF) || below.is(Blocks.CHISELED_BOOKSHELF) ||
                below.is(Blocks.BARREL) || below.is(BlockTags.LOGS);
        if(task==DRINK || task==HEARTH || task==BEDSIDE){
            for(Direction d:Direction.Plane.HORIZONTAL){
                var side=at.relative(d);
                if(!local(l,side))continue;
                if(task==BEDSIDE && l.getBlockState(side).is(BlockTags.BEDS))return true;
                if(task==DRINK && (water(l,side.below()) || water(l,side)))return true;
                if(task==HEARTH && warm(l,side))return true;
            }
            return false;
        }
        return true;
    }
    static Vec3 near(ServerLevel l,Mob m,BlockPos centre,AnimalDay.Action task,long seed){
        BlockPos best=null;
        double score=Double.MAX_VALUE;
        // Look around the animal or its keeper, never the whole pasture.
        // The four positions immediately next to a bed have first refusal.
        int samples=task==BEDSIDE?9:task==DRINK?48:30;
        for(int i=0;i<samples;i++){
            int x=0,z=0;
            if(i>0 && i<=8){
                var dir=Direction.from2DDataValue(i&3);
                x=dir.getStepX()*(i<=4?1:2);z=dir.getStepZ()*(i<=4?1:2);
            }else if(i>8){
                seed=Temperament.mix(seed+0x9E3779B97F4A7C15L);
                x=Math.floorMod(seed,11)-5;z=Math.floorMod(seed>>20,11)-5;
            }
            int shift=task==PERCH?1:0;
            BlockPos a=centre.offset(x,shift,z);
            for(int d=0;d<3;d++){
                var p=d==0?a:d==1?a.above():a.below();
                double dist=m.distanceToSqr(Vec3.atBottomCenterOf(p));
                if(dist>score || dist>72 || !allowed(l,m,p,task))continue;
                if(task==BEDSIDE && centre.distSqr(p)>5)continue;
                best=p;score=dist;
                if(score<=.45)return Vec3.atBottomCenterOf(best);
                break;
            }
        }
        return best==null?null:Vec3.atBottomCenterOf(best);
    }
    static Vec3 remembered(ServerLevel l,Mob m,Optional<GlobalPos> place,AnimalDay.Action task){
        if(place.isEmpty())return null;
        var g=place.get();
        if(!g.dimension().equals(l.dimension()) || g.pos().distSqr(m.blockPosition())>11*11
                || !allowed(l,m,g.pos(),task))return null;
        return Vec3.atBottomCenterOf(g.pos());
    }
    static Vec3 away(Mob m,Vec3 danger){
        if(!(m instanceof PathfinderMob animal))return null;
        var to=LandRandomPos.getPosAway(animal,7,3,danger);
        return to!=null && m.level().hasChunkAt(BlockPos.containing(to)) &&
            to.distanceToSqr(danger)>m.distanceToSqr(danger)+4?to:null;
    }
}
