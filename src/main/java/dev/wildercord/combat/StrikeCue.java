package dev.wildercord.combat;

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

    public void show(ServerLevel level,Omen omen,int color,int ticks,boolean impact) {
        for(var area : field.areas()) {
            if(area instanceof StrikeField.Band band) {
                omen.field(level,point(band.x(),band.z(),0),band.inner(),band.outer(),
                    band.height(),color,ticks,impact);
            } else if(area instanceof StrikeField.Fan fan) {
                var aim=point(fan.across(),fan.along(),0).subtract(origin);
                omen.fan(level,point(fan.x(),fan.z(),0),aim,fan.inner(),fan.outer(),fan.halfDegrees(),
                    fan.height(),color,ticks,impact);
            } else if(area instanceof StrikeField.Lane lane) {
                omen.path(level,point(lane.x(),lane.z(),0),point(lane.endX(),lane.endZ(),0),
                    lane.width(),lane.height(),color,ticks,impact);
            }
        }
    }
}
