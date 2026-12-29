package dev.wildercord.folk;

import dev.wildercord.wildlife.ThistleHedgehog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.wildlife.HedgehogRules.*;

/** Approach the edge of the real plant, leaving the crop and soil
 * untouched. Ask on a direct look, or revisit one known location. */
public record ThistleField(GlobalPos spot,int plant,Vec3 edge){
    private static int kind(ServerLevel l,BlockPos pos){
        if(!l.hasChunkAt(pos) || !l.getWorldBorder().isWithinBounds(pos))return -1;
        var state=l.getBlockState(pos);
        if(state.is(Blocks.DANDELION))return DANDELION;
        if(state.is(Blocks.BROWN_MUSHROOM))return BROWN_MUSHROOM;
        if(state.is(Blocks.RED_MUSHROOM))return RED_MUSHROOM;
        if(state.is(Blocks.SWEET_BERRY_BUSH) && state.getValue(SweetBerryBushBlock.AGE)>=2)return BERRIES;
        if(state.is(Blocks.BEETROOTS) && ((CropBlock)state.getBlock()).isMaxAge(state))return SEEDS;
        return -1;
    }
    public static ThistleField nearby(ServerLevel l,ThistleHedgehog pet,ServerPlayer p,GlobalPos previous,int plant){
        BlockPos pos;
        if(p.isShiftKeyDown()){
            if(!(p.pick(4,1,false) instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK)return null;
            pos=hit.getBlockPos();
            plant=kind(l,pos);
        }else{
            if(previous==null || !l.dimension().equals(previous.dimension()))return null;
            pos=previous.pos();
        }
        if(plant<0 || pos.distSqr(pet.blockPosition())>16 || pos.distSqr(p.blockPosition())>18
                || kind(l,pos)!=plant)return null;
        Vec3 best=null;
        double near=3.5*3.5;
        for(var side:Direction.Plane.HORIZONTAL){
            var edge=Vec3.atBottomCenterOf(pos.relative(side));
            double d=pet.distanceToSqr(edge);
            if(d>=near || p.distanceToSqr(edge)<.84 || p.distanceToSqr(edge)>14 || !Pasture.lane(l,pet,edge))continue;
            best=edge;near=d;
        }
        if(best==null)return null;
        var field=new ThistleField(GlobalPos.of(l.dimension(),pos.immutable()),plant,best);
        return field.present(l,pet,p)?field:null;
    }
    public boolean present(ServerLevel l,ThistleHedgehog pet,ServerPlayer p){
        if(!spot.dimension().equals(l.dimension()) || spot.pos().distSqr(p.blockPosition())>18
                || !l.hasChunkAt(spot.pos()) || kind(l,spot.pos())!=plant || pet.distanceToSqr(edge)>14)return false;
        var centre=Vec3.atBottomCenterOf(spot.pos()).add(0,.27,0);
        return l.clip(new ClipContext(p.getEyePosition(),centre,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p))
                .getType()==HitResult.Type.MISS
            && l.clip(new ClipContext(pet.getEyePosition(),centre,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,pet))
                .getType()==HitResult.Type.MISS;
    }
    public boolean safe(ServerLevel l,ThistleHedgehog pet){return Pasture.lane(l,pet,edge);}
}
