package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** The next footfall needs dry level ground and two clear blocks.
 * Do not load a neighbour chunk just to move through a crossing. */
final class StreetStep {
    private StreetStep(){}
    static boolean paved(Level level,double x,double y,double z){
        int a=Mth.floor(x),b=Mth.floor(z);
        if(!level.getChunkSource().hasChunk(a>>4,b>>4))return false;
        var tile=new BlockPos(a,Mth.floor(y-1),b);
        var road=level.getBlockState(tile);
        if(!road.getFluidState().isEmpty() || !road.isCollisionShapeFullBlock(level,tile))return false;
        for(int i=1;i<=2;i++){
            var above=tile.above(i);
            var state=level.getBlockState(above);
            if(!state.getFluidState().isEmpty() || !state.getCollisionShape(level,above).isEmpty())return false;
        }
        return true;
    }
}
