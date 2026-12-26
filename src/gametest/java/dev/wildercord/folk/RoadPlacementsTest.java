package dev.wildercord.folk;

import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.dungeons.DungeonPiece;
import dev.wildercord.world.sites.farm.ApiaryPiece;
import dev.wildercord.world.sites.farm.HerbalistPiece;
import dev.wildercord.world.sites.farm.ShepherdPiece;
import dev.wildercord.world.sites.mine.CollapsedDelvePiece;
import dev.wildercord.world.sites.mine.ProspectorCampPiece;
import dev.wildercord.world.sites.travel.CaravanCampPiece;
import dev.wildercord.world.sites.travel.CartographerHutPiece;
import dev.wildercord.world.sites.travel.RuneLibraryPiece;
import dev.wildercord.world.sites.travel.WatchtowerPiece;
import dev.wildercord.world.sites.travel.WayfarerInnPiece;
import dev.wildercord.world.sites.water.LighthousePiece;
import dev.wildercord.world.sites.water.NetweaverVillagePiece;
import dev.wildercord.world.sites.water.WatermillPiece;
import dev.wildercord.world.sites.wilds.DawnPavilionPiece;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.folk.RoadHand.*;
import static net.minecraft.core.Direction.*;

/** Real pieces, all four orientations represented, one pass per owning chunk.
 * Check feet and head after the final piece of furniture goes down. */
public final class RoadPlacementsTest extends BuildingGallery {
    private List<RoadHand> expected;
    private final List<String> problems=new ArrayList<>();
    private int visited;

    @Override protected int spacing(){return 100;}

    @Override protected void record(){
        stop(new WatermillPiece(0,0,0,EAST),8,MILLER);
        stop(new NetweaverVillagePiece(0,0,0,SOUTH),6,NETWEAVER,BOATWRIGHT);
        stop(new CollapsedDelvePiece(0,0,0,WEST),14,DELVER);
        stop(new CaravanCampPiece(0,0,0,NORTH),0,FACTOR);
        stop(new DawnPavilionPiece(0,0,EAST),0,TUTOR);
        stop(new WayfarerInnPiece(0,0,0,SOUTH),0,COURIER);
        stop(new RuneLibraryPiece(0,0,0,WEST),0,PAPERMAKER);
        stop(new ApiaryPiece(0,0,NORTH),0,BEEKEEPER);
        stop(new ShepherdPiece(0,0,EAST),0,SHEPHERD);
        stop(new HerbalistPiece(0,0,SOUTH),0,HERBALIST);
        stop(new LighthousePiece(0,0,0,WEST),6,LIGHTKEEPER);
        stop(new ProspectorCampPiece(0,0,0,NORTH),0,ASSAYER);
        stop(new CartographerHutPiece(0,0,0,EAST),0,SURVEYOR);
        stop(new WatchtowerPiece(0,0,0,SOUTH),0,LOOKOUT);
        check(visited==15 && problems.isEmpty(),"workshops "+visited+" "+problems);
        System.out.println("ROAD WORKSHOPS "+visited+" at fourteen built sites");
    }

    private void stop(DungeonPiece site,int y,RoadHand... workers){
        expected=List.of(workers);
        mount(workers[0].id,site,y);
        // The observer has just teleported across several chunks. A loaded
        // block column can still be waiting for its entity section to become visible.
        client.waitTicks(16);
        server(this::inspect);
    }

    private void inspect(){
        var seen=new EnumMap<RoadHand,Integer>(RoadHand.class);
        var box=piece.getBoundingBox();
        for(var e:level.getEntitiesOfClass(Mob.class,new AABB(box.minX(),box.minY(),box.minZ(),
                box.maxX()+2,box.maxY()+1,box.maxZ()+2))){
            var who=RoadHand.look(e);
            if(who==null)continue;
            seen.merge(who,1,Integer::sum);
            visited++;
            var feet=e.blockPosition();
            var seat=e.getBoundingBox().deflate(.001);
            String fault=!level.noCollision(e,seat)?"obstructed":
                level.noCollision(e,seat.move(0,-.55,0))?"no floor":RoadVoice.find(e)==null?"mute":null;
            if(fault!=null)problems.add(who+" "+fault+" "+feet+" "+level.getBlockState(feet.below())
                +" / "+level.getBlockState(feet)+" / "+level.getBlockState(feet.above()));
            System.out.println("WORKSHOP "+who+" "+feet+" "+fault);
        }
        if(seen.size()!=expected.size() || !expected.stream().allMatch(r->seen.getOrDefault(r,0)==1))
            problems.add(piece.getClass().getSimpleName()+" "+seen+" expected "+expected);
    }
}
