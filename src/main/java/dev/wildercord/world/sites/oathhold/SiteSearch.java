package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import static java.lang.Math.*;

/** One confirmed structure start at a time. Both the school atlas and
 * the harbour pilots need to avoid ground hidden under a city overlay. */
final class SiteSearch {
    private record Candidate(ChunkPos at,RandomSpreadStructurePlacement rule,long distance){}
    private final Structure structure;
    private final List<Candidate> order;
    private int index;

    private SiteSearch(Structure structure,List<Candidate> order){
        this.structure=structure;this.order=order;
    }
    static SiteSearch begin(ServerLevel level,BlockPos from,String id){
        return begin(level,from,ResourceKey.create(Registries.STRUCTURE,Wildercord.id(id)));
    }

    long nextDistance(){return finished()?Long.MAX_VALUE:order.get(index).distance;}

    static SiteSearch begin(ServerLevel level,BlockPos from,ResourceKey<Structure> key){
        var entry=level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(key).orElse(null);
        if(entry==null || !level.structureManager().shouldGenerateStructures())return null;
        var state=level.getChunkSource().getGeneratorState();
        var order=new ArrayList<Candidate>();
        var center=ChunkPos.containing(from);
        for(var placement:state.getPlacementsForStructure(entry)){
            if(!(placement instanceof RandomSpreadStructurePlacement spread))continue;
            int w=spread.spacing(),cells=10;
            for(int x=-cells;x<=cells;x++)for(int z=-cells;z<=cells;z++){
                var at=spread.getPotentialStructureChunk(state.getLevelSeed(),center.x()+x*w,center.z()+z*w);
                if(!at.isValid() || !level.getWorldBorder().isWithinBounds(at.getMiddleBlockPosition(64)))continue;
                long u=at.x()-center.x(),v=at.z()-center.z();
                order.add(new Candidate(at,spread,u*u+v*v));
            }
        }
        order.sort(Comparator.comparingLong(Candidate::distance));
        return new SiteSearch(entry.value(),List.copyOf(order));
    }
    int percent(){return index*100/max(1,order.size());}
    boolean finished(){return index>=order.size();}
    BlockPos next(ServerLevel level){
        if(finished())return null;
        var pick=order.get(index++);
        var at=pick.at;
        if(!pick.rule.isStructureChunk(level.getChunkSource().getGeneratorState(),at.x(),at.z()))return null;
        // A structure start can be hidden under a later city overlay.
        // Keep the approach clear of known city walls.
        for(int dx=-128;dx<=128;dx+=256)for(int dz=-128;dz<=128;dz+=256)
            if(OathholdLaw.isInsideCityFootprint(level,at.getMiddleBlockPosition(64).offset(dx,0,dz)))return null;
        var result=level.structureManager().checkStructurePresence(at,structure,pick.rule,false);
        if(result==StructureCheckResult.START_NOT_PRESENT)return null;
        if(result==StructureCheckResult.CHUNK_LOAD_NEEDED){
            var chunk=level.getChunk(at.x(),at.z(),ChunkStatus.STRUCTURE_STARTS,true);
            var start=chunk==null?null:chunk.getStartForStructure(structure);
            if(start==null || !start.isValid())return null;
        }
        return at.getMiddleBlockPosition(0);
    }
}
