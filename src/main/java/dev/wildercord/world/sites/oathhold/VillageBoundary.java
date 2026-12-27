package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.SiteStructure;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import static net.minecraft.world.level.levelgen.structure.BuiltinStructures.*;
import static dev.wildercord.world.sites.oathhold.OathholdOrigin.*;

public final class VillageBoundary {
    private VillageBoundary(){}
    static final Set<ResourceKey<Structure>> VILLAGES=Set.of(
        VILLAGE_DESERT,VILLAGE_PLAINS,VILLAGE_SAVANNA,VILLAGE_SNOWY,VILLAGE_TAIGA);

    public static boolean village(Holder<Structure> holder){
        return holder.unwrapKey().filter(VILLAGES::contains).isPresent();
    }
    static boolean touches(Origin city,BoundingBox piece){
        return piece.maxX()>=city.originX()-HALF_SIZE && piece.minX()<city.originX()+HALF_SIZE &&
            piece.maxZ()>=city.originZ()-HALF_SIZE && piece.minZ()<city.originZ()+HALF_SIZE;
    }
    public static boolean crosses(Structure.GenerationContext ctx,StructureStart start){
        var sectors=ctx.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET)
            .get(Wildercord.id(OathholdSites.SECTOR_ID));
        if(sectors.isEmpty() || sectors.get().value().structures().stream().noneMatch(e->
                e.structure().value() instanceof SiteStructure site && site.site().equals(OathholdSites.SECTOR_ID)
                && site.biomes().size()>0))return false;
        var at=ctx.chunkPos();
        var b=start.getBoundingBox();
        var origin=overlapping(ctx,at.x(),at.z(),b.minX(),b.minZ(),b.maxX(),b.maxZ());
        if(origin.isEmpty())return false;
        // The start bounds also include terrain adaptation and the empty
        // corners between houses. Only actual construction counts.
        for(var piece:start.getPieces())if(touches(origin.get(),piece.getBoundingBox()))return true;
        return false;
    }
}
