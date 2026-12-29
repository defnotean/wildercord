package dev.wildercord.aura.world;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A float in the water, a short pull and a real fish at the hook.
 * The cast stays inside the school's own two-block-deep pond. */
final class PondLine {
    private PondLine(){}
    static boolean wet(Vec3 at,Vec3 bait,Predicate<BlockPos> water){
        double length=at.distanceTo(bait);
        if(!(length<=6.25))return false;
        int steps=Math.max(1,(int)Math.ceil(length*4));
        for(int i=0;i<=steps;i++){
            if(!water.test(BlockPos.containing(at.lerp(bait,i/(double)steps))))return false;
        }
        return true;
    }
    static boolean clear(ServerLevel level,Mob fish,Vec3 bait){
        Vec3 at=fish.getBoundingBox().getCenter();
        return wet(at,bait,p->level.getFluidState(p).is(FluidTags.WATER)) &&
            level.clip(new ClipContext(at,bait,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,fish))
                .getType()==HitResult.Type.MISS;
    }
    static Vec3 draw(Vec3 from,Vec3 to){
        var v=to.subtract(from);
        return v.scale(.118/Math.max(.82,v.length()));
    }
    static boolean close(double toRod,double toBait){
        return toRod<=38 && toBait<=2.25;
    }
}
