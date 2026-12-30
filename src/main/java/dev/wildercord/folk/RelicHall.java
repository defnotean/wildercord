package dev.wildercord.folk;

import dev.wildercord.trials.CoopTrialContent;
import dev.wildercord.trials.TrialGateBlockEntity;
import dev.wildercord.trials.TrialTreasuryBlockEntity;
import dev.wildercord.world.sites.trials.TrialArenaPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.RelicBook.Family;

/** Read the registered arena, its actual gate and its treasury.
 * The search never asks a distant structure start to load. */
record RelicHall(Family family,BlockPos center,BlockPos gate,BlockPos chest,boolean apex) {
    static Block post(Family part){
        return switch(part){
            case HANA->CoopTrialContent.CRUCIBLE_VENT;
            case NIKO->CoopTrialContent.ASTRAL_PRISM;
            case MARA->CoopTrialContent.LEYLINE_CONDUIT;
        };
    }
    private static @Nullable TrialArenaPiece match(StructureStart start,Family part,BlockPos at){
        if(start==null || !start.isValid())return null;
        for(var piece:start.getPieces())if(piece instanceof TrialArenaPiece arena
                && arena.trialKind().equals(part.trial) && RelicStudy.corner(arena.arenaCenter(),at)>=0)return arena;
        return null;
    }
    private static @Nullable TrialArenaPiece arena(ServerLevel level,Family part,BlockPos at){
        var source=level.getChunkSource();
        var chunk=source.getChunkNow(at.getX()>>4,at.getZ()>>4);
        if(chunk==null)return null;
        for(var start:chunk.getAllStarts().values()){
            var room=match(start,part,at);
            if(room!=null)return room;
        }
        int count=0;
        for(var entries:chunk.getAllReferences().entrySet())for(long key:entries.getValue()){
            if(++count>64)return null;
            var pos=ChunkPos.unpack(key);
            var origin=source.getChunkNow(pos.x(),pos.z());
            if(origin==null)continue;
            var room=match(origin.getStartForStructure(entries.getKey()),part,at);
            if(room!=null)return room;
        }
        return null;
    }
    static @Nullable RelicHall find(ServerLevel level,Family part,BlockPos at){
        if(!level.isLoaded(at) || !level.getBlockState(at).is(post(part)))return null;
        var hall=arena(level,part,at);
        if(hall==null || !level.isLoaded(hall.treasuryPosition())
            || !(level.getBlockEntity(hall.treasuryPosition()) instanceof TrialTreasuryBlockEntity money))return null;
        var room=new RelicHall(part,hall.arenaCenter().immutable(),hall.gatePosition().immutable(),
            hall.treasuryPosition().immutable(),money.isApex());
        return room.cleared(level)?room:null;
    }
    boolean cleared(ServerLevel level){
        return level.isLoaded(gate) && level.isLoaded(chest)
            && level.getBlockEntity(gate) instanceof TrialGateBlockEntity entry && entry.guardian()==null
            && entry.slain() && entry.trialKind().equals(family.trial)
            && level.getBlockEntity(chest) instanceof TrialTreasuryBlockEntity treasury && treasury.isUnlocked()
            && treasury.isApex()==apex && treasury.trialKind().equals(family.trial);
    }
}
