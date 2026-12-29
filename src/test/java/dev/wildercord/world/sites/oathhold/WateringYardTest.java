package dev.wildercord.world.sites.oathhold;

import java.util.EnumMap;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class WateringYardTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    // Measure in bay coordinates after both the court and the inner
    // front elevation have been rotated into the actual street.
    private static BlockState at(WallCourt yard,int x,int y,int z){
        int u=10-x,v=37-z;
        return Garrison.plan(yard).at(yard.x(u,v)-yard.x(0,0),y,yard.z(u,v)-yard.z(0,0));
    }

    private static void air(WallCourt q,int x,int y,int z){
        var s=at(q,x,y,z);
        assertTrue(s==null || s.isAir(),()->q+" obstruction at "+x+","+y+","+z+" "+s);
    }

    @Test void theTradeAboveEachApproachMatchesTheWorkbenchAndFacesTheRider(){
        var city=new BlockPos(627,114,-819);
        var seen=new HashSet<BlockPos>();
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.STABLE){
            var middle=city.offset(q.x(10,37),WateringYard.HEIGHT,q.z(10,37));
            assertEquals(WateringYard.RING,Math.max(Math.abs(q.x(10,37)),Math.abs(q.z(10,37))));
            for(int d:new int[]{-1,1}){
                var facing=d>0?q.side().face:q.side().face.getOpposite();
                var marker=middle.relative(facing,6);
                var sign=WateringYard.SIGNS.stream()
                    .filter(s->city.offset(s.x(),WateringYard.HEIGHT,s.z()).equals(marker))
                    .findFirst().orElseThrow();
                assertTrue(seen.add(marker));
                assertEquals(facing,sign.face());
                assertTrue(at(q,0,WateringYard.HEIGHT,d*6).is(STAINED_GLASS.white()));
                assertTrue(at(q,0,WateringYard.HEIGHT+2,d*6).is(GOLD_BLOCK));
                assertTrue(at(q,0,WateringYard.HEIGHT-2,d*6).is(OCHRE_FROGLIGHT));
                assertTrue(at(q,-3,1,-3).is(switch(sign.trade()){
                    case OATS -> SMOKER;
                    case SHOE -> ANVIL;
                    case LINEN -> LOOM;
                    case SAIL -> CARTOGRAPHY_TABLE;
                }));
                air(q,0,WateringYard.HEIGHT,d*7);
            }
        }
        assertEquals(50,seen.size());
        assertEquals(seen.size(),WateringYard.SIGNS.size());
    }

    @Test void mountedApproachFromTheExistingDoubleGatesToTheWard(){
        int yards=0;
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.STABLE){
            yards++;
            for(int x:new int[]{0,1})assertTrue(at(q,x,1,22).is(SPRUCE_FENCE_GATE));
            for(int z=-7;z<22;z++){
                for(int x=-2;x<=2;x++){
                    assertTrue(at(q,x,0,z).isSolidRender());
                    for(int y=1;y<=5;y++)air(q,x,y,z);
                }
            }
            // The crossing cuts the bed, keeping both illuminated ends.
            assertTrue(at(q,-5,2,7).is(LANTERN));
            assertTrue(at(q,3,2,7).is(LANTERN));
            for(int d:new int[]{-1,1}){
                assertTrue(at(q,0,6,d*6).is(OCHRE_FROGLIGHT));
                for(int x=-2;x<=2;x++){
                    boolean covered=false;
                    for(int y=6;y<=13;y++){
                        var tile=at(q,x,y,d*3);
                        if(tile!=null && !tile.isAir())covered=true;
                    }
                    assertTrue(covered);
                }
            }
        }
        assertEquals(25,yards);
    }

    @Test void theTroughsBenchAndRepairStandAreReachableFromBothEntrances(){
        var counts=new EnumMap<GateRoad,Integer>(GateRoad.class);
        var profiles=new HashSet<String>();
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.STABLE){
            counts.merge(q.side(),1,Integer::sum);
            for(int s:new int[]{-1,1})for(int z=0;z<=1;z++){
                var tub=at(q,s*3,1,z);
                assertTrue(tub.is(WATER_CAULDRON));
                assertEquals(3,tub.getValue(LayeredCauldronBlock.LEVEL));
                air(q,s*3,2,z);
            }
            for(int z=2;z<=4;z++){
                var state=at(q,3,1,z);
                assertTrue(state.is(SPRUCE_STAIRS));
                Direction facing=StreetSeat.Place.facing(state);
                assertEquals(q.x(8,37-z)-q.x(7,37-z),facing.getStepX());
                assertEquals(q.z(8,37-z)-q.z(7,37-z),facing.getStepZ());
                assertTrue(StreetSeat.Place.row(state,at(q,3,1,z==4?3:z+1)));
                air(q,3,2,z);
                air(q,3,3,z);
            }
            assertTrue(at(q,-3,1,3).is(SPRUCE_FENCE));
            assertTrue(at(q,3,1,-3).is(CRAFTING_TABLE));
            assertTrue(at(q,-3,1,-3).is(switch(q.side()){
                case SOUTH -> SMOKER;
                case WEST -> ANVIL;
                case NORTH -> LOOM;
                case EAST -> CARTOGRAPHY_TABLE;
            }));
            air(q,-3,2,-3);
            air(q,3,2,-3);
            for(int x=-4;x<=4;x++){
                air(q,x,1,-1);
                air(q,x,2,-1);
            }
            StringBuilder shape=new StringBuilder();
            for(int x=-6;x<=6;x++){
                int top=20;
                while(top>0 && (at(q,x,top,0)==null || at(q,x,top,0).isAir()))top--;
                shape.append(' ').append(top);
            }
            profiles.add(shape.toString());
        }
        assertEquals(4,counts.size());
        assertEquals(4,profiles.size());
    }
}
