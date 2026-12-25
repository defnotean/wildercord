package dev.wildercord.ocean;

import dev.wildercord.combat.Omen;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** World-space water volumes. A diver's centre can leave the danger area
 * vertically, including straight through the open holes in a net. */
public record DepthField(List<Volume> volumes) {
    public DepthField {
        volumes=List.copyOf(volumes);
        if(volumes.isEmpty() || volumes.size()>8) throw new IllegalArgumentException("Depth field count");
    }
    public DepthField(Volume... parts) { this(List.of(parts)); }

    public boolean hits(Vec3 point) {
        for(var p : volumes) if(p.hits(point)) return true;
        return false;
    }

    public void show(ServerLevel level,Omen omen,int tint,int ticks,boolean contact) {
        for(var p : volumes) {
            if(p instanceof Tube v) omen.tube(level,v.from,v.to,v.radius,tint,ticks,contact);
            if(p instanceof Shell v) omen.shell(level,v.center,v.inner,v.outer,tint,ticks,contact);
        }
    }

    public sealed interface Volume permits Shell,Tube {
        boolean hits(Vec3 point);
    }

    public record Shell(Vec3 center,double inner,double outer) implements Volume {
        public Shell {
            if(inner<0 || outer<=inner || !Double.isFinite(inner+outer+center.lengthSqr()))
                throw new IllegalArgumentException("Depth shell");
        }
        @Override public boolean hits(Vec3 point) {
            double q=point.distanceToSqr(center);
            return q>=inner*inner && q<=outer*outer;
        }
    }

    /** Flat caps. The outer radius is measured at right
     * angles to the beam, including for an entirely vertical strike. */
    public record Tube(Vec3 from,Vec3 to,double radius) implements Volume {
        public Tube {
            if(from.distanceToSqr(to)<.0001 || radius<=0 || !Double.isFinite(from.lengthSqr()+to.lengthSqr()+radius))
                throw new IllegalArgumentException("Depth tube");
        }
        @Override public boolean hits(Vec3 point) {
            var axis=to.subtract(from);
            var offset=point.subtract(from);
            double t=axis.dot(offset)/axis.lengthSqr();
            return t>=0 && t<=1 && point.distanceToSqr(from.add(axis.scale(t)))<=radius*radius;
        }
    }
}
