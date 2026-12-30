package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.LowBank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A hanging rail and open water. The nearest exposed lip carries the
 * sound over the bank. A building on a filled-in canal stays quiet. */
final class BerthSound {
    private BerthSound(){}
    private static final Direction[] SPOKES={Direction.WEST,Direction.NORTH,Direction.EAST,Direction.SOUTH};
    private static boolean ready(BlockGetter world,BlockPos p){
        return !(world instanceof Level level) || level.hasChunkAt(p);
    }
    private static boolean water(BlockGetter world,BlockPos p){
        return ready(world,p) && world.getBlockState(p).is(Blocks.WATER) &&
            world.getBlockState(p.above()).isAir();
    }
    static @Nullable Vec3 rail(BlockGetter world,BlockPos observer,int wind){
        // One short cross at most once per environmental opportunity.
        // Check the water and adjacent columns only on finding a rail.
        for(int i=0;i<4;i++){
            var out=SPOKES[(wind+i)&3];
            for(int j=1;j<=11;j++){
                var p=observer.relative(out,j);
                if(!ready(world,p))break;
                var rail=world.getBlockState(p);
                if(!rail.is(Blocks.IRON_CHAIN) && !rail.is(Blocks.STRIPPED_DARK_OAK_LOG))continue;
                if(world.getBlockState(p.below()).isAir())continue;
                var edge=p.relative(out).below(2);
                if(!water(world,edge) || !water(world,edge.relative(out.getClockWise()))
                    || !water(world,edge.relative(out.getCounterClockWise())))continue;
                // Locate the sound at the head of the actual retaining
                // wall, on the near side of the chain and its collision.
                return Vec3.atBottomCenterOf(p).add(-out.getStepX()*.54,.24,-out.getStepZ()*.54);
            }
        }
        return null;
    }
    static @Nullable String paper(int mark,long now){
        int age=LowBank.elapsed(mark,now);
        // The wrist makes two passes. Leave silence while the maker
        // lifts the point, then let the sheet settle in the left hand.
        if(age>=3 && age<=7 || age>=43 && age<=47)return "graphite";
        return age>=78 && age<=81?"crease":null;
    }
}
