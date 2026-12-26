package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.Optional;

/** A cherry town remembers the original height of the road outside
 * its main gate. Sampling at locate time keeps both halves of a stair
 * identical regardless of chunk order or vegetation placed later. */
abstract class CherryTownPiece extends WildsPiece {
    private int road;

    CherryTownPiece(StructurePieceType type,int x,int z,int width,int height,int depth,Direction facing){
        super(type,x,z,width,height,depth,facing);
    }

    CherryTownPiece(StructurePieceType type,CompoundTag tag){
        super(type,tag);
        road=clampRoad(tag.getIntOr("RoadHeight",0));
    }

    private static int clampRoad(int delta){return Math.clamp(delta,-SINK,5);}

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        super.addAdditionalSaveData(context,tag);
        tag.putInt("RoadHeight",road);
    }

    final void meetRoad(int delta){road=clampRoad(delta);}

    static Optional<Structure.GenerationStub> town(Structure.GenerationContext c,CherryTownPiece piece,int gateX){
        return surface(c,piece,10).map(stub->{
            var point=piece.localPosition(gateX,0,-1);
            int y=c.chunkGenerator().getFirstOccupiedHeight(point.getX(),point.getZ(),Heightmap.Types.WORLD_SURFACE_WG,
                c.heightAccessor(),c.randomState());
            piece.meetRoad(y-point.getY());
            return stub;
        });
    }

    final Stonework banks(WorldGenLevel level, BoundingBox bb,CherryBanks.District district){
        Stonework p=craft(level,bb);
        CherryBanks.frame(p,district,road);
        return p;
    }
}
