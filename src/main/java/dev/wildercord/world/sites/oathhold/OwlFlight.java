package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.masters.MasterSites;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import static java.lang.Math.*;

final class OwlFlight {
    final GlassRoad road;
    final BlockPos start;
    private final SiteSearch trip;
    private OwlFlight(GlassRoad road,BlockPos from,SiteSearch trip){
        this.road=road;this.start=from;this.trip=trip;
    }
    static OwlFlight search(ServerLevel level,BlockPos from,GlassRoad path){
        var trip=SiteSearch.begin(level,from,MasterSites.IDS.get(path.slot));
        return trip==null?null:new OwlFlight(path,from,trip);
    }
    int percent(){return trip.percent();}
    boolean finished(){return trip.finished();}
    BlockPos next(ServerLevel level){return trip.next(level);}
    static String bearing(BlockPos at,BlockPos door){
        return bearing(at,door,"Look for the high court");
    }
    static String bearing(BlockPos at,BlockPos door,String close){
        double dx=door.getX()-at.getX(),dz=door.getZ()-at.getZ();
        long distance=round(hypot(dx,dz));
        if(distance<32)return close;
        var direction=dev.wildercord.spell.WayfarerRules.COMPASS[floorMod(round(atan2(dx,-dz)*4/PI),8)];
        return direction+"   ·   "+distance+" blocks";
    }
}
