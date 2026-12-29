package dev.wildercord.client.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Short, directional paths for a single sound. The listener can hear
 * through one partition. A stair opening carries sound, a solid tread
 * over the source does not. No resident, block or room caches. */
final class RoomSound {
    private RoomSound(){}
    enum Path {
        OPEN(1F), PANEL(.59F), WALL(.47F), WOOL(.24F), SEALED(0);
        final float gain;
        Path(float gain){this.gain=gain;}
    }

    private static BlockHitResult trace(BlockGetter room,Vec3 from,Vec3 to,boolean rustle){
        return room.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()){
            @Override public VoxelShape getBlockShape(BlockState state,BlockGetter level,BlockPos pos){
                if(rustle && leaves(state))return Shapes.empty();
                return super.getBlockShape(state,level,pos);
            }
        });
    }
    private static boolean missed(BlockHitResult hit){
        return hit.getType()==HitResult.Type.MISS;
    }
    static Path between(Entity eye,Vec3 at){
        return between(eye,at,false);
    }
    static Path between(Entity eye,Vec3 at,boolean rustle){
        if(!eye.level().hasChunkAt(BlockPos.containing(at)))return Path.SEALED;
        return between(eye.level(),eye.getEyePosition(),at,rustle);
    }
    static Path between(BlockGetter room,Vec3 ear,Vec3 at,boolean rustle){
        var front=trace(room,ear,at,rustle);
        if(missed(front))return Path.OPEN;
        double height=Math.abs(ear.y-at.y);
        if(height>2.95 || ear.distanceToSqr(at)>81)return Path.SEALED;
        // Looking from both sides disambiguates a single pane crossed
        // obliquely at a block boundary from a second row of masonry.
        var back=trace(room,at,ear,rustle);
        if(missed(back))back=front;
        var a=front.getBlockPos();
        var b=back.getBlockPos();
        var axis=front.getDirection().getAxis();
        boolean crossing=axis==Direction.Axis.Y || back.getDirection().getAxis()==Direction.Axis.Y;
        boolean layer=a.equals(b) || axis==back.getDirection().getAxis() && a.get(axis)==b.get(axis);
        if(!layer || crossing && height>.65)return Path.SEALED;
        BlockState state=room.getBlockState(a);
        if(soft(state) || soft(room.getBlockState(b)))return Path.WOOL;
        var shape=state.getCollisionShape(room,a);
        if(!shape.isEmpty() && shape.max(axis)-shape.min(axis)<.32)return Path.PANEL;
        return Path.WALL;
    }

    private static boolean leaves(BlockState state){
        return state.getBlock() instanceof LeavesBlock || state.is(BlockTags.LEAVES);
    }
    private static boolean soft(BlockState state){
        return state.is(BlockTags.WOOL) || state.is(BlockTags.WOOL_SLABS)
            || state.is(BlockTags.WOOL_STAIRS) || leaves(state);
    }
    private static boolean face(BlockGetter room,Vec3 from,double dx,double dy,double dz){
        var hit=trace(room,from,from.add(dx,dy,dz),false);
        if(missed(hit))return false;
        var pos=hit.getBlockPos();
        var state=room.getBlockState(pos);
        if(soft(state))return false;
        var shape=state.getCollisionShape(room,pos);
        if(shape.isEmpty())return false;
        // Poles, candle holders and hanging lanterns are not walls.
        var box=shape.bounds();
        return (dx!=0 || box.getXsize()>=.85) && (dy!=0 || box.getYsize()>=.85)
            && (dz!=0 || box.getZsize()>=.85);
    }

    /** Only evaluate room reflections for an unblocked sound with a
     * recorded hall take. Two shaded endpoints alone include tree
     * canopies, open-sided awnings and stalls on opposite streets. */
    static boolean hall(BlockGetter room,Vec3 ear,Vec3 source){
        if(!face(room,ear,0,7.5,0) || !face(room,source,0,7.5,0))return false;
        Vec3 middle=source.lerp(ear,.5);
        return face(room,middle,0,0,9) && face(room,middle,0,0,-9)
            || face(room,middle,9,0,0) && face(room,middle,-9,0,0);
    }
    static boolean outside(Level room,BlockPos source){
        if(!room.canSeeSky(source.above()))return false;
        // Skylight can pass through glazing and half-height blocks.
        var above=Vec3.atCenterOf(source).add(0,.501,0);
        return missed(trace(room,above,above.add(0,7.5,0),false));
    }
}
