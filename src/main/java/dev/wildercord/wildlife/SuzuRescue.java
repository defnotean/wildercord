package dev.wildercord.wildlife;

import dev.wildercord.aura.world.DuelistDuels;
import dev.wildercord.cast.Casters;
import dev.wildercord.cast.Effects;
import dev.wildercord.duel.Duels;
import dev.wildercord.world.dungeons.DungeonWards;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A bell may recall an owned body but cannot create a safe floor, move
 * a rider or passenger, load a destination, cross a ward, or drag a cat
 * out of a lead. Leave the order and journal untouched if no room. */
final class SuzuRescue {
    private SuzuRescue(){}
    static boolean caller(ServerLevel l,ServerPlayer p){
        return p.level()==l && p.isAlive() && !p.isRemoved() && !p.isSpectator() &&
            !p.isPassenger() && !p.isSleeping() && !Duels.inDuel(p) && !DuelistDuels.inDuel(p)
            && l.getServer().getPlayerList().getPlayer(p.getUUID())==p &&
            !DungeonWards.warded(l,p.blockPosition());
    }
    private static boolean hazard(net.minecraft.world.level.block.state.BlockState state){
        return !state.getFluidState().isEmpty() || state.hasBlockEntity() || state.is(Blocks.MAGMA_BLOCK) ||
            state.is(Blocks.CACTUS) || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE) ||
            state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) ||
            state.is(Blocks.POWDER_SNOW) || state.is(Blocks.END_PORTAL) || state.is(Blocks.NETHER_PORTAL);
    }
    private static boolean room(ServerLevel l,ServerPlayer p,ShrineCat cat,BlockPos at){
        if(!l.hasChunksAt(at.offset(-1,-1,-1),at.offset(1,2,1)) ||
            l.isOutsideBuildHeight(at.below()) || l.isOutsideBuildHeight(at.above()))return false;
        var feet=Vec3.atBottomCenterOf(at);
        var box=cat.getBoundingBox().move(feet.subtract(cat.position()));
        if(box.getXsize()>1 || box.getYsize()>2 || box.getZsize()>1 ||
            !l.getWorldBorder().isWithinBounds(box) || p.distanceToSqr(feet)>16)return false;
        var floor=l.getBlockState(at.below());
        if(hazard(floor) || !floor.isFaceSturdy(l,at.below(),Direction.UP) ||
            !l.getBlockState(at).isAir() || !l.getBlockState(at.above()).isAir() ||
            !l.noCollision(cat,box) || !l.getEntities(cat,box.inflate(.06),e->e.isAlive() && !e.isSpectator()).isEmpty())
            return false;
        for(int y=-1;y<=1;y++){
            var cell=at.above(y);
            if(Effects.isTemporary(l,cell) || DungeonWards.warded(l,cell) || !l.mayInteract(p,cell))return false;
        }
        var eye=p.getEyePosition();
        var to=feet.add(0,box.getYsize()*.6,0);
        for(int step=0;step<=12;step++)
            if(!l.hasChunkAt(BlockPos.containing(eye.lerp(to,step/12.0))))return false;
        return l.clip(new ClipContext(eye,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p))
            .getType()==HitResult.Type.MISS;
    }
    static boolean free(ShrineCat cat){return cat.isAlive() && !cat.isRemoved() && !cat.isLeashed()
        && !cat.isPassenger() && !cat.isVehicle();}
    static @Nullable Vec3 landing(ServerLevel l,ServerPlayer p,ShrineCat cat,boolean recalled){
        if(!caller(l,p) || cat.level()!=l || !free(cat))return null;
        var origin=p.position();
        var before=cat.position();
        var start=p.blockPosition();
        if(recalled && (!cat.isOwnedBy(p) || !l.hasChunkAt(cat.blockPosition()) ||
            !l.mayInteract(p,cat.blockPosition()) || DungeonWards.warded(l,cat.blockPosition())))return null;
        // Bound protection callbacks even in a completely denied claim.
        int attempts=0;
        for(int r=1;r<=3;r++)for(int dy:new int[]{0,1,-1})
            for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
                if(Math.max(Math.abs(x),Math.abs(z))!=r)continue;
                var at=start.offset(x,dy,z);
                if(!room(l,p,cat,at))continue;
                if(++attempts>10)return null;
                var floor=l.getBlockState(at.below());
                if(!Casters.probeBreak(l,p,at.below(),floor,null) ||
                    !Casters.probeBreak(l,p,at,l.getBlockState(at),null))continue;
                if(!caller(l,p) || !origin.equals(p.position()) || !before.equals(cat.position()) ||
                    cat.level()!=l || !free(cat) || recalled && (!cat.isOwnedBy(p) ||
                    !l.mayInteract(p,cat.blockPosition()) || DungeonWards.warded(l,cat.blockPosition())))return null;
                if(floor==l.getBlockState(at.below()) && room(l,p,cat,at))return Vec3.atBottomCenterOf(at);
            }
        return null;
    }
}
