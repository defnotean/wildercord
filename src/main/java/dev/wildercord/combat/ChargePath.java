package dev.wildercord.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A committed charge advertises the patch of earth it can actually reach.
 * Probe low enough to catch a one-block wall as well as a closed gate. */
public final class ChargePath {
    private ChargePath() {}

    public static Vec3 stop(ServerLevel level,Mob mob,Vec3 from,Vec3 to) {
        var way=to.subtract(from);
        if(way.lengthSqr()<1.e-6) return from;
        var edge=new Vec3(-way.z,0,way.x).normalize().scale(mob.getBbWidth()*.43);
        double length=way.length(),limit=length;
        for(int side=-1;side<=1;side++) {
            var foot=from.add(edge.scale(side));
            for(int sample=0;sample<2;sample++) {
                var start=foot.add(0,sample==0?.78:mob.getBbHeight()*.82,0);
                var result=level.clip(new ClipContext(start,start.add(way),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
                if(result.getType()!=HitResult.Type.MISS)
                    limit=Math.min(limit,result.getLocation().distanceTo(start));
            }
        }
        return from.add(way.scale(limit/length));
    }

    public static void warn(ServerLevel level,Mob mob,Vec3 direction,double first,double last,double half,
                            Omen surface,int color,int ticks) {
        var from=mob.position();
        var to=stop(level,mob,from,from.add(direction.scale(last)));
        surface.path(level,from.add(direction.scale(Math.min(first,to.distanceTo(from)))),
            to,half,StrikeField.Height.FULL,color,ticks,false);
    }
}
