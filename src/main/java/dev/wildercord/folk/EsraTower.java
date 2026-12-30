package dev.wildercord.folk;

import dev.wildercord.world.sites.Sites;
import dev.wildercord.world.sites.water.LighthousePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.EsraLog.*;

/** Locate a particular keeper's gallery and test real, loaded sight
 * lines. The keeper's door, lamp, switch and roof rotate together. */
final class EsraTower {
    private EsraTower(){}
    private static final int HEIGHT=LighthousePiece.GALLERY-LighthousePiece.BASE;

    private static boolean lamp(ServerLevel l,BlockPos at){
        return l.isLoaded(at) && l.getBlockState(at).is(Blocks.REDSTONE_LAMP)
            && LighthousePiece.lampSeat(l.getBlockState(at.below()))
            && l.getBlockState(at.above(3)).is(Blocks.GLOWSTONE);
    }
    // Local z=2 on the porch, z=6 at the lamp, z=7 at the lever.
    // Continue across the gallery centre, whichever way the tower faces.
    static BlockPos switchAt(BlockPos at,Direction outward){
        return at.relative(outward.getOpposite());
    }
    private static boolean matches(ServerLevel l,BlockPos at,Direction outward){
        var switchAt=switchAt(at,outward);
        if(!l.isLoaded(switchAt) || !l.getBlockState(switchAt).is(Blocks.LEVER))return false;
        var porch=at.relative(outward,4).below(HEIGHT);
        for(var right:new Direction[]{outward.getClockWise(),outward.getCounterClockWise()}){
            var pier=porch.relative(right);
            if(!l.isLoaded(pier) || !l.getBlockState(pier).is(Blocks.POLISHED_DEEPSLATE))return false;
        }
        return true;
    }
    static boolean lit(ServerLevel level,BlockPos lamp){
        if(!lamp(level,lamp) || !level.getBlockState(lamp).getValue(RedstoneLampBlock.LIT))return false;
        for(var face:Direction.Plane.HORIZONTAL)if(matches(level,lamp,face)
            && level.getBlockState(switchAt(lamp,face)).getValue(LeverBlock.POWERED))return true;
        return false;
    }
    static @Nullable Watch find(Mob keeper,ServerLevel level){
        if(keeper.level()!=level || RoadHand.look(keeper)!=RoadHand.LIGHTKEEPER)return null;
        var id=Life.identity(keeper);
        if(keeper.hasHome()){
            var door=keeper.getHomePosition();
            if(!door.closerToCenterThan(keeper.position(),14))return null;
            for(var side:Direction.Plane.HORIZONTAL){
                var pos=door.relative(side,4).above(HEIGHT);
                if(lamp(level,pos) && matches(level,pos,side.getOpposite()))return new Watch(id,pos);
            }
        }
        // Older placements did not keep a home restriction. Use the
        // journal's existing structure index when the player asks.
        var at=keeper.blockPosition();
        if(!level.isLoaded(at))return null;
        var start=level.structureManager().getStructureWithPieceAt(at,Sites.ALL_SITES);
        if(start.isValid())for(var piece:start.getPieces())if(piece instanceof LighthousePiece tower){
            var pos=tower.lampPosition();
            if(!pos.below(HEIGHT).closerToCenterThan(keeper.position(),16) || !lamp(level,pos))continue;
            for(var face:Direction.Plane.HORIZONTAL)if(matches(level,pos,face))return new Watch(id,pos);
        }
        return null;
    }

    /** Check every traversed chunk before clipping, including the last
     * diagonal. Never trace into an unloaded coast or pull in a tower. */
    private static @Nullable BlockHitResult sight(ServerPlayer p,BlockPos lamp,boolean beside){
        var level=p.level();
        Vec3 eye=p.getEyePosition(),look=p.getViewVector(1);
        Vec3 delta=Vec3.atCenterOf(lamp).subtract(eye);
        double distance=delta.length();
        if(distance>(beside?5:78) || delta.dot(look)<distance*(beside?.55:.62))return null;
        Vec3 end=eye.add(look.scale(beside?5:distance+13));
        var from=BlockPos.containing(eye);
        var to=BlockPos.containing(end);
        for(int x=Math.min(from.getX(),to.getX())>>4;x<=Math.max(from.getX(),to.getX())>>4;x++)
            for(int z=Math.min(from.getZ(),to.getZ())>>4;z<=Math.max(from.getZ(),to.getZ())>>4;z++)
                if(!level.isLoaded(new BlockPos(x<<4,lamp.getY(),z<<4)))return null;
        var hit=level.clip(new ClipContext(eye,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
        if(hit.getType()!=HitResult.Type.BLOCK)return null;
        var point=hit.getBlockPos();
        if(beside)return point.equals(lamp)?hit:null;
        // The lantern is usually hidden behind the gallery lip from
        // sea level. Its railing, windows and crown share the bearing.
        int dx=point.getX()-lamp.getX(),dz=point.getZ()-lamp.getZ(),dy=point.getY()-lamp.getY();
        if(dy< -3 || dy>12 || dx*dx+dz*dz>36)return null;
        var s=level.getBlockState(point);
        return s.is(Blocks.GLASS) || s.is(Blocks.REDSTONE_LAMP) || s.is(Blocks.LANTERN)
            || s.is(Blocks.STONE_BRICKS) || s.is(Blocks.STONE_BRICK_STAIRS)
            || s.is(Blocks.IRON_BARS) || s.is(Blocks.POLISHED_BLACKSTONE_WALL)
            || s.is(Blocks.STAINED_GLASS.yellow()) || s.is(Blocks.GLOWSTONE)
            || s.is(Blocks.CHISELED_TUFF_BRICKS) || s.is(Blocks.STRIPPED_DARK_OAK_LOG)
            || s.is(Blocks.CUT_COPPER_SLAB.waxed().exposed()) || s.is(Blocks.DARK_PRISMARINE)
            || s.is(Blocks.CUT_COPPER_SLAB.waxed().oxidized()) || s.is(Blocks.CUT_COPPER.waxed().oxidized()) || s.is(Blocks.CUT_COPPER.waxed().exposed())
            || s.is(Blocks.LIGHTNING_ROD.waxed().unaffected())?hit:null;
    }
    static @Nullable Vec3 byLamp(ServerPlayer p,Watch watch){
        var hit=sight(p,watch.lamp(),true);
        return hit==null?null:hit.getLocation();
    }

    /** A sighting needs water deep enough to repeat the dive. A
     * surface swim and a seat in a real boat are both valid. */
    static @Nullable BlockPos afloat(ServerPlayer p,Watch watch){
        if(p.isEyeInFluid(FluidTags.WATER) || !(p.isInWater() || p.getVehicle() instanceof AbstractBoat))return null;
        var l=p.level();
        var eye=BlockPos.containing(p.getEyePosition());
        for(int y=0;y<=3;y++){
            var at=eye.below(y);
            if(!watch.water(at) || !water(l,at))continue;
            return l.getBlockState(at.above()).isAir() && water(l,at.below()) && water(l,at.below(2))?at:null;
        }
        return null;
    }
    static @Nullable Vec3 offshore(ServerPlayer p,Watch watch){
        var hit=sight(p,watch.lamp(),false);
        return hit==null?null:hit.getLocation().subtract(p.getViewVector(1).scale(.21));
    }
    static @Nullable BlockPos under(ServerPlayer p,EsraLog book){
        if(!p.isEyeInFluid(FluidTags.WATER) || p.getViewVector(1).y<.42 || p.isPassenger())return null;
        var l=p.level();
        var eye=BlockPos.containing(p.getEyePosition());
        var top=book.mark().water();
        int h=top.getY()-eye.getY();
        if(h<1 || h>12 || !top.closerToCenterThan(p.getEyePosition(),14))return null;
        int x=eye.getX()-top.getX(),z=eye.getZ()-top.getZ();
        if(x*x+z*z>9)return null;
        for(int y=0;y<=h;y++)if(!water(l,eye.above(y)))return null;
        return l.getBlockState(eye.above(h+1)).isAir()?eye:null;
    }
    static boolean water(ServerLevel level,BlockPos at){
        return level.isLoaded(at) && level.getFluidState(at).is(FluidTags.WATER)
            && level.getBlockState(at).getCollisionShape(level,at).isEmpty();
    }
}
