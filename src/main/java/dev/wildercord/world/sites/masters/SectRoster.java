package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectGather;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectRole;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import static dev.wildercord.aura.world.SectRole.*;

/** A place in each room, a place in the class and a place to return to.
 * Every spawn belongs to exactly one generating chunk. No chunk-load
 * population loop or proximity trigger recreates an existing school. */
final class SectRoster {
    record Place(int x,int y,int z){
        BlockPos at(SchoolCourtPiece piece){return piece.localPosition(x,y,z);}
    }
    record Seat(SectRole role,Place drill,Place study,Place dinner,Place night,int dx,int dz) {}
    static final List<Seat> CLASS=roster();

    private SectRoster(){}

    private static List<Seat> roster(){
        var members=new ArrayList<Seat>();
        for(int row=0;row<3;row++)for(int file=0;file<4;file++){
            int desk=-6+file*4,aisle=-5+row*5;
            var training=new Place(-34+file*6,1,-5+row*7);
            var study=new Place(-60-aisle,1,12+desk);
            var table=new Place(60+aisle,1,-12-desk);
            var room=new Place(-60-aisle,1,-12+desk);
            members.add(new Seat((file+row)%2==0?NOVICE:OUTER,training,study,table,room,0,1));
        }
        for(int x:new int[]{20,27}){
            members.add(new Seat(INTERMEDIATE,new Place(x,2,4),new Place(x,1,21),
                new Place(48,1,-12+(x==20?3:-3)),new Place(x,1,23),0,1));
            members.add(new Seat(INNER,new Place(x,2,7),new Place(x,1,17),
                new Place(48,1,-12+(x==20?6:-6)),new Place(x,1,25),0,-1));
        }
        members.add(new Seat(INSTRUCTOR,new Place(-25,1,16),new Place(-68,1,12),
            new Place(52,1,-15),new Place(-42,1,11),0,-1));
        members.add(new Seat(ELDER,new Place(-6,1,23),new Place(-7,1,20),
            new Place(52,1,-9),new Place(-6,1,23),0,-1));
        members.add(new Seat(ARCHIVIST,new Place(51,1,12),new Place(59,1,12),
            new Place(52,1,-6),new Place(60,1,12),-1,0));
        members.add(new Seat(SWEEPER,new Place(-10,1,-12),new Place(-36,1,-12),
            new Place(52,1,-18),new Place(-10,1,-12),1,0));
        members.add(new Seat(SWEEPER,new Place(10,1,-12),new Place(34,1,-12),
            new Place(52,1,-12),new Place(10,1,-12),-1,0));
        return List.copyOf(members);
    }

    static void place(SchoolCourtPiece piece,WorldGenLevel level,BoundingBox chunk){
        BlockPos origin=piece.localPosition(0,1,0);
        int seed=origin.getX()*138451+origin.getZ()*88289+piece.school().hashCode();
        if(piece.hasGrounds()){
            for(int[] spot:new int[][]{{-93,1,1},{-98,1,-4},{-101,1,5},{29,0,-26},{28,0,-28},{31,0,-26}}){
                var position=piece.localPosition(spot[0],spot[1],spot[2]);
                if(chunk.isInside(position))SectGather.seed(level,origin.asLong(),position,spot[0]>0);
            }
        }
        for(int i=0;i<CLASS.size();i++){
            Seat s=CLASS.get(i);
            BlockPos at=s.drill.at(piece);
            if(!chunk.isInside(at))continue;
            SectMember member=AuraWorld.SECT_MEMBER.create(level.getLevel(),EntitySpawnReason.STRUCTURE);
            if(member==null)continue;
            var direction=piece.localPosition(s.dx,1,s.dz).subtract(origin);
            float yaw=(float)Math.toDegrees(Math.atan2(-direction.getX(),direction.getZ()));
            String name=SectCast.at(i).nameIn(seed);
            member.recordSchool(seed);
            member.setGrounds(piece.hasGrounds());
            member.assign(piece.school(),s.role,i,name,yaw,at,s.study.at(piece),s.dinner.at(piece),s.night.at(piece));
            member.courtyard(List.of(
                piece.localPosition(-44,1,12),piece.localPosition(-44,1,-12),
                piece.localPosition(-21,1,-10),piece.localPosition(0,1,-10),
                piece.localPosition(21,1,-10),piece.localPosition(44,1,-12),
                piece.localPosition(44,1,12),piece.localPosition(0,1,18)));
            level.addFreshEntityWithPassengers(member);
        }
    }
}
