package dev.wildercord.world.sites;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.StairBlock;

/** Check walks in the actual district after furnishing. Follow level
 * floors and stairs. Never dig, jump a gap, pass through liquids or
 * assume that a fixture occupying the feet or head can be ignored.
 * Points refer to the floor below a walker, relative to the city deck. */
final class CityFootpath {
    private static final Direction[] WAY={Direction.WEST,Direction.EAST,Direction.NORTH,Direction.SOUTH};
    private final int x0,z0,x1,z1,base;
    private final ServerLevel level;
    private final Map<BlockPos,Integer> distance=new HashMap<>();
    private final ArrayDeque<BlockPos> queue=new ArrayDeque<>();

    CityFootpath(ServerLevel level,int base,int x0,int z0,int x1,int z1){
        this.x0=x0;this.z0=z0;this.x1=x1;this.z1=z1;
        this.base=base;this.level=level;
    }

    private boolean empty(BlockPos p){
        var b=level.getBlockState(p);
        return b.isAir() || (b.getFluidState().isEmpty() && b.getCollisionShape(level,p).isEmpty());
    }

    private boolean floor(BlockPos p){
        var b=level.getBlockState(p);
        return b.getBlock() instanceof StairBlock || b.isFaceSturdy(level,p,Direction.UP);
    }

    private boolean stair(BlockPos p,Direction way){
        var b=level.getBlockState(p);
        return b.getBlock() instanceof StairBlock && b.getValue(StairBlock.FACING)==way
            && b.getValue(StairBlock.HALF)==net.minecraft.world.level.block.state.properties.Half.BOTTOM;
    }
    private boolean walkable(BlockPos floor){
        if(!empty(floor.above(2)))return false;
        var feet=floor.above();
        if(empty(feet))return true;
        // A wool rug raises the walker 1/16 block. Require a free
        // third block above the floor when crossing a covered tile.
        return level.getBlockState(feet).is(net.minecraft.tags.BlockTags.WOOL_CARPETS)
            && empty(floor.above(3));
    }

    private void visit(BlockPos foot,int steps){
        if(distance.containsKey(foot) || !floor(foot) || !walkable(foot))return;
        distance.put(foot,steps);
        queue.add(foot);
    }

    CityFootpath from(int x,int y,int z){
        distance.clear();
        visit(new BlockPos(x,y+base,z),0);
        if(queue.isEmpty())throw new AssertionError("No footing at "+x+","+y+","+z);
        while(!queue.isEmpty()){
            var a=queue.remove();
            int d=distance.get(a)+1;
            for(var way:WAY){
                var b=a.relative(way);
                if(b.getX()<x0||b.getX()>x1||b.getZ()<z0||b.getZ()>z1)continue;
                visit(b,d);
                if(stair(b.above(),way) && empty(a.above(3)))visit(b.above(),d);
                if(stair(a,way.getOpposite()) && empty(b.above(2)))visit(b.below(),d);
            }
        }
        return this;
    }

    int steps(int x,int y,int z){
        var p=new BlockPos(x,y+base,z);
        Integer n=distance.get(p);
        if(n==null)throw new AssertionError("No stair or floor route to "+x+","+y+","+z+
            " across "+distance.size()+" positions. Floor "+level.getBlockState(p)+
            ", feet "+level.getBlockState(p.above())+", head "+level.getBlockState(p.above(2)));
        return n;
    }

    int near(int x,int y,int z){
        var p=new BlockPos(x,y+base,z);
        int best=Integer.MAX_VALUE;
        for(var way:WAY)best=Math.min(best,distance.getOrDefault(p.relative(way),Integer.MAX_VALUE));
        if(best==Integer.MAX_VALUE){
            StringBuilder around=new StringBuilder();
            for(var way:WAY)around.append(" ").append(way).append("=").append(level.getBlockState(p.relative(way).above()));
            throw new AssertionError("No way up to "+x+","+y+","+z+" of "+distance.size()+around);
        }
        return best;
    }
}
