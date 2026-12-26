package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.DungeonPiece;
import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.content.CourtGlazes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.List;

import static dev.wildercord.world.sites.masters.SchoolPlan.*;

/** The great outer precinct of a Master school. This piece is placed
 * first. The existing inner training hall retains its own loot, ward,
 * challenge, and independent serialized piece. All coordinates are
 * relative to the court in front of the master's seat. */
public final class SchoolCourtPiece extends DungeonPiece {
    @Override
    protected void placeBlock(WorldGenLevel level, BlockState state, int x, int y, int z, BoundingBox bb) {
        super.placeBlock(level, CourtGlazes.masonry(state), x, y, z, bb);
    }

    private final String school;
    private final int road;
    private final boolean lower;

    public SchoolCourtPiece(BlockPos center,Direction facing,String school,int approach){
        this(center,facing,school,approach,PLATEAU);
    }

    /** The foot of the grand stair sits one block behind the lower
     * courtyard. Retain the exact frame even for west and south starts. */
    public static SchoolCourtPiece campus(SchoolCourtPiece court,int outside){
        if(court.lower)throw new IllegalArgumentException("Expected an upper court");
        var center=court.localPosition(0,court.road,-96);
        return new SchoolCourtPiece(center,court.getOrientation(),court.school,outside,CAMPUS);
    }

    private SchoolCourtPiece(BlockPos center,Direction facing,String school,int approach,Extent shape){
        super(MasterSites.COURT,0,0,0,shape.width(),BELOW+ABOVE,shape.depth(),facing);
        this.lower=shape==CAMPUS;
        this.school=school;
        this.road=lower?Math.clamp(approach,-11,6):roadLimit(approach);
        BlockPos old=localPosition(0,0,0);
        move(center.getX()-old.getX(),center.getY()-old.getY(),center.getZ()-old.getZ());
    }

    public SchoolCourtPiece(CompoundTag tag){
        super(MasterSites.COURT,tag);
        school=tag.getStringOr("School","ember");
        lower=tag.getBooleanOr("Campus",false);
        int approach=tag.getIntOr("Approach",-12);
        road=lower?Math.clamp(approach,-11,6):roadLimit(approach);
    }

    private static int roadLimit(int y){return Math.clamp(y,-32,6);}

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        super.addAdditionalSaveData(context,tag);
        tag.putString("School",school);
        tag.putInt("Approach",road);
        tag.putBoolean("Campus",lower);
    }

    private Extent extent(){
        if(!lower)return PLATEAU;
        var box=getBoundingBox();
        int width=Math.max(box.getXSpan(),box.getZSpan());
        return width==OLD_CAMPUS.width()?OLD_CAMPUS:CAMPUS;
    }
    boolean hasGrounds(){return lower && extent()==CAMPUS;}
    @Override protected int getWorldX(int x,int z){
        return super.getWorldX(x+extent().across(),z+extent().inward());
    }
    @Override protected int getWorldZ(int x,int z){
        return super.getWorldZ(x+extent().across(),z+extent().inward());
    }
    @Override protected int getWorldY(int y){return super.getWorldY(y+BELOW);}
    @Override public List<BoundingBox> wardedBoxes(){return List.of();}

    public String school(){return school;}
    public int approach(){return road;}

    @Override public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
            RandomSource random, BoundingBox clip, ChunkPos chunk, BlockPos reference){
        if(!getBoundingBox().intersects(clip))return;
        var plan=lower?SchoolPlan.campus(school):SchoolPlan.of(school);
        int rx=extent().across(),rz=extent().inward();
        var p=craft(level,clip);
        // Convert the two opposing clip corners back to local coordinates.
        // A structure frame is always a signed permutation of horizontal axes.
        BlockPos o=localPosition(0,0,0);
        BlockPos xStep=localPosition(1,0,0).subtract(o);
        BlockPos zStep=localPosition(0,0,1).subtract(o);
        int x0=dot(clip.minX()-o.getX(),clip.minZ()-o.getZ(),xStep);
        int x1=dot(clip.maxX()-o.getX(),clip.maxZ()-o.getZ(),xStep);
        int z0=dot(clip.minX()-o.getX(),clip.minZ()-o.getZ(),zStep);
        int z1=dot(clip.maxX()-o.getX(),clip.maxZ()-o.getZ(),zStep);
        for(int z=Math.max(-rz,Math.min(z0,z1));z<=Math.min(rz,Math.max(z0,z1));z++)
            for(int x=Math.max(-rx,Math.min(x0,x1));x<=Math.min(rx,Math.max(x0,x1));x++){
                var col=plan.column(x,z);
                if((lower?z< -21:z< -36) && Math.abs(x)<=7){
                    approach(p,level,plan.stone,x,z);
                }else if(col!=null && col.grade!=NONE){
                    foundation(p,level,plan.stone,x,col.grade,z);
                }
                if(col==null)continue;
                for(int i=0;i<col.heights.length;i++)p.put(x,col.heights[i],z,col.states[i]);
            }
        if(lower)SectRoster.place(this,level,clip);
    }

    private static int dot(int x,int z,BlockPos v){return v.getX()*x+v.getZ()*z;}

    private void foundation(Stonework p,WorldGenLevel level,Stone stone,int x,int y,int z){
        BlockPos at=localPosition(x,y,z);
        // Clear only the occupied columns. Never erase an entire square
        // of forest or cut the terrain below a bridge or floating island.
        var map=level instanceof net.minecraft.server.level.ServerLevel?
            net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE:
            net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG;
        int cap=Math.min(ABOVE-1,level.getHeight(map,at.getX(),at.getZ())-getWorldY(0)-1);
        for(int j=y+1;j<=cap;j++){
            if(!level.isEmptyBlock(getWorldPos(x,j,z)))p.put(x,j,z,Blocks.AIR);
        }
        int n=noise(x,z);
        // Course-work on the exposed side of the foundation. Stop at
        // existing soil or stone, even if there is a cave farther down.
        for(int d=1;d<=8;d++){
            var state=level.getBlockState(getWorldPos(x,y-d,z));
            if(!state.canBeReplaced() && state.getFluidState().isEmpty()
                    && !state.is(net.minecraft.tags.BlockTags.LEAVES) && !state.is(net.minecraft.tags.BlockTags.LOGS))return;
            var b=d==1?stone.edge():d==2 || d==6 && n<32?stone.wall():stone.rock();
            p.put(x,y-d,z,b);
        }
        p.pile(x,y-9,z,n<14?stone.wall():stone.rock());
    }

    static int tread(int from,int z){
        // -65 is the last unmodified block outside the site. -36 is the
        // first landing. Spread a shallow incline into distinct flights.
        int n=Math.abs(from+6);
        int k=Math.clamp(z+65,0,29);
        int rise=(k*n+14)/29;
        return from+Integer.signum(-6-from)*rise;
    }

    static int arrival(int from,int z){
        return from+Integer.signum(-from)*((Math.clamp(z+32,0,11)*Math.abs(from)+5)/11);
    }

    private int step(int z){return lower?arrival(road,z):tread(road,z);}

    private void approach(Stonework p,WorldGenLevel level,Stone stone,int x,int z){
        int here=step(z),prev=step(z-1),next=step(z+1);
        int i=Math.abs(x);
        foundation(p,level,stone,x,here,z);
        if(i>=6){
            p.put(x,here,z,stone.wall());
            p.put(x,here+1,z,stone.edge());
            if((z+64)%7==0){
                p.post(x,here+2,z,here+3,stone.wall());
                p.put(x,here+4,z,stone.finish());
                if(i==6){
                    p.put(x,here+5,z,stone.lamp());
                    p.put(x,here+6,z,stone.edge());
                }
            }
        }else if(here>prev || here>next){
            p.stair(x,here,z,stone.stair(),here>prev?Direction.NORTH:Direction.SOUTH);
        }else{
            p.put(x,here,z,i==5?stone.edge():i==4 || z%7==0?stone.wall():stone.road());
        }
    }
}
