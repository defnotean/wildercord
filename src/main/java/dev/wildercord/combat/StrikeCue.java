package dev.wildercord.combat;

import dev.wildercord.cast.Light;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** A committed position and bearing for a field. Warning and release cannot
 * drift apart when the caster or target moves, including multi-hit patterns. */
public record StrikeCue(Vec3 origin, Vec3 forward, StrikeField field) {
    public StrikeCue {
        forward=forward.multiply(1,0,1).normalize();
        if (forward.lengthSqr()<.99 || !Double.isFinite(origin.lengthSqr()+forward.lengthSqr()))
            throw new IllegalArgumentException("Invalid strike direction");
    }

    public Vec3 point(double across, double along, double height) {
        return origin.add(forward.x*along-forward.z*across,height,forward.z*along+forward.x*across);
    }

    public boolean hits(LivingEntity target) {
        var delta=target.position().subtract(origin);
        return field.hits(delta.z*forward.x-delta.x*forward.z,delta.dot(forward),delta.y,target.isCrouching());
    }

    public void warn(ServerLevel level, int color, int ticks) {
        show(level,color,Math.max(2,ticks+1),false);
    }

    public void release(ServerLevel level,int color) {
        show(level,color,5,true);
    }

    private void show(ServerLevel level,int color,int ticks,boolean hit) {
        double edge=hit?.128:.045;
        for (var area : field.areas()) {
            double height=area.height()==StrikeField.Height.HIGH?1.61:.12;
            if (area instanceof StrikeField.Band band) {
                var at=point(band.x(),band.z(),height-.08);
                if (band.inner()>0)
                    Light.groundRing(level,at,color,band.inner(),band.inner(),edge,ticks);
                Light.groundRing(level,at,color,hit?band.inner():band.outer(),band.outer(),edge,ticks);
                if (!hit && band.inner()==0)
                    Light.groundRing(level,at,color,band.outer()*.21,band.outer()*.9,.033,ticks);
            } else if (area instanceof StrikeField.Lane lane) {
                double dx=lane.endX()-lane.x(),dz=lane.endZ()-lane.z();
                double k=lane.width()/Math.hypot(dx,dz);
                var a=point(lane.x(),lane.z(),height);
                var b=point(lane.endX(),lane.endZ(),height);
                Vec3 offset=point(dz*k,-dx*k,0).subtract(origin);
                if (hit) {
                    Light.ray(level,a,b,color,Math.min(.46,lane.width()*.67),ticks);
                    Light.ray(level,a.add(offset),b.add(offset),color,edge,ticks);
                    Light.ray(level,a.subtract(offset),b.subtract(offset),color,edge,ticks);
                } else {
                    Light.ray(level,a.add(offset),b.add(offset),color,edge,ticks);
                    Light.ray(level,a.subtract(offset),b.subtract(offset),color,edge,ticks);
                    Light.ray(level,a.add(offset),a.subtract(offset),color,edge,ticks);
                    Light.ray(level,b.add(offset),b.subtract(offset),color,edge,ticks);
                }
            }
        }
    }
}
