package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

import static dev.wildercord.aura.world.AshenStagRules.*;

/** Immutable tracks shared by the charging bodies on the client and
 * their swept intervals on the server. A second pass runs the opposite
 * way through the gaps in the first herd. */
public record EmberHerd(long called,List<Deer> deer) {
    public static final EmberHerd EMPTY=new EmberHerd(-1,List.of());

    public record Deer(Vec3 origin,Vec3 axis,Vec3 side,double offset,int direction,
                       float yaw,long start,boolean lead) {
        public Vec3 position(double ticks) {
            return origin.add(axis.scale(offset)).add(side.scale(lateral(direction,ticks)));
        }

        public boolean touches(Vec3 feet,long tick) {
            if(tick<0 || through(tick))return false;
            var distance=feet.subtract(origin);
            return trampled(distance.dot(side),lateral(direction,tick-1),lateral(direction,tick),
                distance.dot(axis),offset,distance.y);
        }
    }

    public static EmberHerd call(Vec3 origin,float yaw,float depth,int order,long now) {
        if(now<0 || order==0)return EMPTY;
        double angle=Math.toRadians(yaw);
        var forward=new Vec3(-Math.sin(angle),0,Math.cos(angle));
        var side=new Vec3(-forward.z,0,forward.x);
        List<Deer> paths=new ArrayList<>();
        for(int wave=0;wave<Math.min(2,Math.abs(order));wave++) {
            double[] rows=lanes(depth+wave*LANE_SPACING/2);
            int dir=wave==0?Integer.signum(order):-Integer.signum(order);
            for(int i=0;i<rows.length;i++)for(int k=0;k<2;k++) {
                long start=now+HERD_TELL+k*HERD_STAGGER+(i%2)*3+wave*HERD_AGAIN;
                paths.add(new Deer(origin,forward,side,rows[i],dir,yaw+dir*90,start,k==0));
            }
        }
        return new EmberHerd(now,List.copyOf(paths));
    }
}
