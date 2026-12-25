package dev.wildercord.ocean;

import dev.wildercord.cast.Light;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** World-space water volumes. A diver's centre can leave the danger area
 * vertically, including straight through the open holes in a net. */
public record DepthField(List<Volume> volumes) {
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final Vec3 EAST=new Vec3(1,0,0);
    private static final Vec3 SOUTH=new Vec3(0,0,1);
    public DepthField {
        volumes=List.copyOf(volumes);
        if(volumes.isEmpty() || volumes.size()>8) throw new IllegalArgumentException("Depth field count");
    }
    public DepthField(Volume... parts) { this(List.of(parts)); }

    public boolean hits(Vec3 point) {
        for(var p : volumes) if(p.hits(point)) return true;
        return false;
    }

    public void show(ServerLevel level,int tint,int ticks,boolean contact) {
        for(var p : volumes) p.show(level,tint,ticks,contact);
    }

    public sealed interface Volume permits Shell,Tube {
        boolean hits(Vec3 point);
        void show(ServerLevel level,int color,int ticks,boolean contact);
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

        @Override public void show(ServerLevel level,int color,int ticks,boolean contact) {
            for(var axis:List.of(UP,EAST,SOUTH)) {
                if(inner>0) Light.ring(level,center,axis,color,inner,inner,contact?.18:.071,ticks);
                Light.ring(level,center,axis,color,contact?inner:outer,outer,contact?.26:.099,ticks);
            }
            if(!contact) Light.orb(level,center,color,.23,ticks);
        }
    }

    /** Flat caps and visible rails. The outer radius is measured at right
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
        @Override public void show(ServerLevel level,int color,int ticks,boolean contact) {
            var along=to.subtract(from).normalize();
            var right=along.cross(Math.abs(along.y)>.94?EAST:UP).normalize();
            var down=along.cross(right);
            Light.ring(level,from,along,color,radius,radius,.083,ticks);
            Light.ring(level,to,along,color,radius,radius,.083,ticks);
            if(contact) {
                Light.ray(level,from,to,color,Math.min(.85,radius*.67),ticks);
                Light.ring(level,from.lerp(to,.5),along,color,.21,radius,.21,ticks);
            } else {
                for(var axis:List.of(right,down)) for(double sign:new double[]{-1,1}) {
                    var shift=axis.scale(radius*sign);
                    Light.ray(level,from.add(shift),to.add(shift),color,.058,ticks);
                }
            }
        }
    }
}
