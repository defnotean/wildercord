package dev.wildercord.world.dungeons;
import dev.wildercord.content.dungeons.*;
import dev.wildercord.spell.Runes;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import java.util.*;

/** Glass conservatory with a broken garden path and a one-time cleanse-versus-harvest choice. */
public final class LivingGreenhousePiece extends DungeonPiece {
 public LivingGreenhousePiece(int x,int y,int z,Direction f){super(DungeonWorldgen.GREENHOUSE_PIECE,x,y,z,29,24,37,f);}
 public LivingGreenhousePiece(CompoundTag tag){super(DungeonWorldgen.GREENHOUSE_PIECE,tag);}
 static Optional<Structure.GenerationStub> locate(Structure.GenerationContext c) {
  var chunk=c.chunkPos();var piece=new LivingGreenhousePiece(chunk.getMinBlockX(),0,chunk.getMinBlockZ(),Direction.Plane.HORIZONTAL.getRandomDirection(c.random()));var entrance=piece.getWorldPos(14,0,0);
  int y=c.chunkGenerator().getFirstOccupiedHeight(entrance.getX(),entrance.getZ(),Heightmap.Types.WORLD_SURFACE_WG,c.heightAccessor(),c.randomState());piece.move(0,Math.min(c.heightAccessor().getMaxY()-24,y-1),0);
  return Optional.of(new Structure.GenerationStub(piece.localPosition(14,1,0),b->b.addPiece(piece)));
 }
 @Override public void postProcess(WorldGenLevel level,StructureManager structures,ChunkGenerator generator,RandomSource random,BoundingBox bb,ChunkPos chunk,BlockPos reference) {
  DungeonWards.remember(level,this);var brick=Blocks.MOSSY_STONE_BRICKS.defaultBlockState();var moss=Blocks.MOSS_BLOCK.defaultBlockState();
  room(level,bb,1,0,1,27,10,35,Blocks.GLASS.defaultBlockState());
  fill(level,bb,2,10,2,26,10,34,AIR);
  fill(level,bb,1,0,1,27,0,35,moss);
  if(getBoundingBox().getYSpan()>=24)fill(level,bb,0,11,0,28,23,36,AIR);
  GlassConservatory.build(craft(level,bb));
  fill(level,bb,12,1,1,16,4,1,AIR);
  if(variant()!=0){fill(level,bb,12,1,35,16,4,35,AIR);fill(level,bb,11,0,30,17,0,35,brick);}
  // Raised beds along the side walls, a paved walk down the middle, a flush stone rim round the pool.
  for(int[] r:new int[][]{{2,3},{25,26}})for(int[] zz:new int[][]{{3,10},{26,33}}){
   fill(level,bb,r[0],1,zz[0],r[1],1,zz[1],Blocks.ROOTED_DIRT.defaultBlockState());
   for(int x=r[0];x<=r[1];x++)for(int z=zz[0];z<=zz[1];z++){int n=noise(x,z);
    set(level,bb,n<30?Blocks.FERN.defaultBlockState():n<50?Blocks.AZALEA.defaultBlockState():n<65?Blocks.ALLIUM.defaultBlockState():n<80?Blocks.LILY_OF_THE_VALLEY.defaultBlockState():Blocks.SHORT_GRASS.defaultBlockState(),x,2,z);}
   fill(level,bb,r[0],1,zz[0]-1,r[1],1,zz[0]-1,Blocks.MOSSY_COBBLESTONE.defaultBlockState());fill(level,bb,r[0],1,zz[1]+1,r[1],1,zz[1]+1,Blocks.MOSSY_COBBLESTONE.defaultBlockState());}
  var walk=Palette.of(Blocks.STONE_BRICKS,5,Blocks.MOSSY_STONE_BRICKS,3,Blocks.CRACKED_STONE_BRICKS,2);
  fill(level,bb,13,0,2,15,0,12,walk);fill(level,bb,13,0,24,15,0,29,walk);
  for(int x=9;x<=19;x++)for(int z=13;z<=23;z++)if(x==9||x==19||z==13||z==23)set(level,bb,walk.at(x,0,z),x,0,z);
  if(variant()==2){fill(level,bb,3,2,5,7,2,5,Blocks.SPRUCE_SLAB.defaultBlockState());fill(level,bb,21,2,29,25,2,29,Blocks.SPRUCE_SLAB.defaultBlockState());}
  // Safe water under the gap; a physical rim route permits harvesting without life magic.
  fill(level,bb,10,0,14,18,0,22,Blocks.WATER.defaultBlockState());fill(level,bb,10,-1,14,18,-1,22,brick);
  for(int x:new int[]{5,23})for(int z:new int[]{6,12,26,32}) {
   set(level,bb,Blocks.ROOTED_DIRT.defaultBlockState(),x,0,z);set(level,bb,Blocks.FLOWERING_AZALEA.defaultBlockState(),x,1,z);
   set(level,bb,Blocks.SHROOMLIGHT.defaultBlockState(),x,6,z);
  }
  // The lamps hang on chains from the glass vault; lily pads on the pool, moss creeping over the floor.
  for(int x:new int[]{5,23})for(int z:new int[]{6,12,26,32})fill(level,bb,x,7,z,x,13,z,Blocks.IRON_CHAIN.defaultBlockState());
  hangingLantern(level,bb,14,15,7,4,false);hangingLantern(level,bb,14,15,29,4,false);hangingLantern(level,bb,14,15,18,5,false);
  for(int x=10;x<=18;x++)for(int z=14;z<=22;z++)if(x!=14&&noise(x,z)<14)set(level,bb,Blocks.LILY_PAD.defaultBlockState(),x,1,z);
  scatter(level,bb,2,1,2,26,1,34,Blocks.MOSS_CARPET.defaultBlockState(),12);
  mechanism(level,bb,DungeonBlocks.GARDEN,14,1,13);
  chest(level,bb,4,1,17,DungeonWorldgen.GARDEN_HALL,Direction.EAST,401);chest(level,bb,24,1,17,DungeonWorldgen.GARDEN_HALL,Direction.WEST,402);
  chest(level,bb,14,1,32,DungeonWorldgen.GARDEN_VAULT,Direction.NORTH,403);
  guard(level,bb,EntityTypes.BOGGED,7,1,10,List.of(Runes.BOLT,Runes.VENOM),false);
  guard(level,bb,EntityTypes.WITCH,21,1,27,List.of(Runes.ZONE,Runes.MIRE),true);
 }
 @Override public List<BoundingBox> wardedBoxes(){return List.of(worldBox(1,0,24,27,10,35));}
}
