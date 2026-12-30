package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** First-generation inns ran the carpet right up to the sill. A 1.95
 * block adult has 0.05 headroom at the lintel. A 1/16 step while
 * straddling the sill needs 0.0625. Give a companion a brief stoop on
 * that step, leaving both the house and their base attributes intact. */
final class RoadSill {
    private RoadSill(){}
    private static final AttributeModifier STOOP=new AttributeModifier(
        Wildercord.id("inn_sill"),-1./64,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    static boolean needsRoom(double tall,double rise){
        return rise>0 && tall<=2 && tall+rise>2 && tall*63/64+rise<2;
    }
    private static boolean runner(ServerLevel level,BlockPos door){
        if(!level.getChunkSource().hasChunk(door.getX()>>4,door.getZ()>>4))return false;
        var state=level.getBlockState(door);
        if(!state.is(Blocks.SPRUCE_DOOR) || state.getValue(DoorBlock.HALF)!=DoubleBlockHalf.LOWER
            || !state.getValue(DoorBlock.OPEN) || !level.getBlockState(door.above(2)).isCollisionShapeFullBlock(level,door.above(2)))
            return false;
        var side=state.getValue(DoorBlock.FACING);
        for(int n:new int[]{-1,1}){
            var step=door.relative(side,n);
            if(level.getChunkSource().hasChunk(step.getX()>>4,step.getZ()>>4)
                && level.getBlockState(step).is(Blocks.CARPET.pick(DyeColor.RED)))return true;
        }
        return false;
    }
    static boolean lowered(Villager guest){
        var scale=guest.getAttribute(Attributes.SCALE);
        return scale!=null && scale.hasModifier(STOOP.id());
    }
    static void clear(Mob m){
        if(m instanceof Villager v && lowered(v))v.getAttribute(Attributes.SCALE).removeModifier(STOOP.id());
    }
    static void step(Villager v,ServerLevel l,RoadTrip a){
        if(a.trail().isEmpty() || a.trail().get().stop()!=RoadTrail.Stop.INN)return;
        boolean low=lowered(v);
        if(!low && !needsRoom(v.getBbHeight(),1./16))return;
        var feet=v.blockPosition();
        boolean crossing=runner(l,feet);
        if(!crossing)for(var side:Direction.Plane.HORIZONTAL){
            if(runner(l,feet.relative(side))){crossing=true;break;}
        }
        if(crossing && !low){
            var scale=v.getAttribute(Attributes.SCALE);
            if(scale!=null)scale.addTransientModifier(STOOP);
        }else if(!crossing && low)clear(v);
    }
}
