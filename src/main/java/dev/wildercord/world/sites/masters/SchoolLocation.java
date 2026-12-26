package dev.wildercord.world.sites.masters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;

import static dev.wildercord.world.sites.masters.MasterSitePiece.height;
import static net.minecraft.world.level.levelgen.Heightmap.Types.*;

/** Place a raised outer hall and the school's actual challenge as one
 * structure start. No changes are made to the coordinates inside a saved
 * trial. The court is centred on the start chunk for structure references. */
final class SchoolLocation {
    private SchoolLocation(){}

    static Optional<Structure.GenerationStub> locate(Structure.GenerationContext c,MasterSitePiece.Factory factory){
        var chunk=c.chunkPos();
        var center=new BlockPos(chunk.getMinBlockX()+8,0,chunk.getMinBlockZ()+8);
        int surface=height(c,center,WORLD_SURFACE_WG);
        if(surface<=c.chunkGenerator().getSeaLevel() || surface!=height(c,center,OCEAN_FLOOR_WG))
            return Optional.empty();
        // Allow broken terrain under the outer buttresses. The central
        // hall must remain above the hill at its heart.
        int high=surface;
        for(int dx:new int[]{-18,18})for(int dz:new int[]{-18,18}){
            int ground=height(c,center.offset(dx,0,dz),WORLD_SURFACE_WG);
            if(Math.abs(ground-surface)>24)return Optional.empty();
            high=Math.max(high,ground);
        }
        int grade=Math.max(surface+12,high+2);
        int floor=Math.max(c.heightAccessor().getMinY()+16,Math.min(surface-50,-20));
        if(grade+SchoolPlan.ABOVE-1>c.heightAccessor().getMaxY())return Optional.empty();
        boolean alt=MasterSitePiece.altFor(chunk);
        var facing=Direction.Plane.HORIZONTAL.getRandomDirection(c.random());
        for(int n=0;n<4;n++,facing=facing.getClockWise()){
            var hall=factory==null?
                new ResonanceChamberPiece(0,0,0,facing,alt,grade-floor+ResonanceChamberPiece.ABOVE):
                factory.make(0,0,0,facing,alt);
            placeHall(hall,center.atY(grade));
            var road=hall.localPosition(0,0,-1).subtract(hall.localPosition(0,0,0));
            var at=center.offset(road.getX()*128,0,road.getZ()*128);
            int outside=height(c,at,WORLD_SURFACE_WG);
            if(outside!=height(c,at,OCEAN_FLOOR_WG))continue;
            // The two seams are at -65 and -128. The last inhabited
            // column is -127, within eight chunks of the structure start.
            int landing=Math.clamp(outside+6,grade-31,grade-7);
            if(outside-landing< -11 || outside-landing>6)continue;
            var court=new SchoolCourtPiece(center.atY(grade),facing,hall.school(),landing-grade);
            var campus=SchoolCourtPiece.campus(court,outside-landing);
            // Caves and the overlying mountain have different biome tags.
            // Sample the cave at chamber depth, even with a campus above.
            BlockPos sample=hall instanceof ResonanceChamberPiece?
                    hall.localPosition(8,1,8):center.atY(surface);
            return Optional.of(new Structure.GenerationStub(sample,pieces->{
                pieces.addPiece(court);
                pieces.addPiece(campus);
                pieces.addPiece(hall);
            }));
        }
        return Optional.empty();
    }

    static void placeHall(MasterSitePiece hall,BlockPos center){
        var anchor=switch(hall){
            case ForgeDojoPiece f -> hall.localPosition(8,0,9);
            case WindGatePiece w -> hall.localPosition(7,0,7);
            case QuarryHallPiece q -> hall.localPosition(9,0,9);
            case WaterfallShrinePiece w -> hall.localPosition(8,0,8);
            case SundialCourtPiece d -> hall.localPosition(9,0,10);
            case RootTemplePiece r -> hall.localPosition(13,0,16);
            case StarTerracePiece s -> hall.localPosition(8,0,9);
            case ResonanceChamberPiece r -> hall.localPosition(8,r.surface(),2);
            default -> throw new IllegalArgumentException(hall.site());
        };
        hall.move(center.getX()-anchor.getX(),center.getY()-anchor.getY(),center.getZ()-anchor.getZ());
    }
}
