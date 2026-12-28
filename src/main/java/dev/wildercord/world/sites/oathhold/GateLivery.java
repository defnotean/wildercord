package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Direction;

/** Coordinates for the fittings shared by masonry, cloth and foot traffic.
 * Positive v points out of town. The tall stair occupies the back of High Bell. */
public record GateLivery(Direction face,boolean outer){
    public static final List<GateLivery> ALL=Stream.of(GateRoad.values())
        .flatMap(r->Stream.of(new GateLivery(r.face,false),new GateLivery(r.face,true))).toList();
    public GateLivery{
        if(!face.getAxis().isHorizontal())throw new IllegalArgumentException("vertical gate");
    }
    static boolean approach(int x,int z){
        int u=Math.min(Math.abs(x),Math.abs(z)),v=Math.max(Math.abs(x),Math.abs(z))-GateRoad.OUTER;
        return v>0 && v<=142 && u<=142;
    }
    public boolean stair(){return face==Direction.NORTH && !outer;}
    public int radius(){return outer?GateRoad.OUTER:GateRoad.INNER;}
    public int x(int u,int v){return face.getStepX()*(radius()+v)+face.getStepZ()*u;}
    public int z(int u,int v){return face.getStepZ()*(radius()+v)-face.getStepX()*u;}
    public double angle(){return Math.atan2(face.getStepX(),face.getStepZ());}
    public boolean onSquare(){return face==Direction.SOUTH && !outer;}
    public boolean counters(){return outer?face!=Direction.EAST:onSquare();}
}
