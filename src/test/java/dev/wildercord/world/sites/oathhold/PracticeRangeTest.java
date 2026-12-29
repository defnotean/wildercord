package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class PracticeRangeTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static BlockState at(WallCourt q,int bay,int x,int y,int z){
        return Garrison.plan(q).at(q.x(bay-x,37-z)-q.x(0,0),y,q.z(bay-x,37-z)-q.z(0,0));
    }

    private static void clear(WallCourt q,int bay,int x,int z,int h){
        assertTrue(at(q,bay,x,0,z).isSolidRender());
        for(int y=1;y<=h;y++){
            var b=at(q,bay,x,y,z);
            assertTrue(b==null || b.isAir(),()->q+" bay "+bay+" blocked "+x+","+z+" by "+b);
        }
    }

    @Test void benchesLeaveTheCrossingAndTheWatchPostsClear(){
        int shelters=0,seats=0;
        var regions=new HashSet<GateRoad>();
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.STAIRS){
            shelters++;
            regions.add(q.side());
            for(int x=-2;x<=2;x++)for(int z=-4;z<=4;z++)clear(q,10,x,z,3);
            for(int x=-5;x<=5;x++)clear(q,10,x,-1,2);
            clear(q,-10,-2,3,2); // the watchman at u=-8, v=34
            for(int z=0;z<=2;z++){
                var seat=at(q,10,-4,1,z);
                var face=StreetSeat.Place.facing(seat);
                assertNotNull(face);
                assertEquals(q.x(13,37-z)-q.x(14,37-z),face.getStepX());
                assertEquals(q.z(13,37-z)-q.z(14,37-z),face.getStepZ());
                assertTrue(StreetSeat.Place.row(seat,at(q,10,-4,1,z==2?1:z+1)));
                assertNull(at(q,10,-4,2,z));
                assertNull(at(q,10,-4,3,z));
                clear(q,10,-3,z,2);
                clear(q,10,3,z,2);
                seats++;
            }
            switch(q.side()){
                case SOUTH -> assertTrue(at(q,10,0,9,0).is(BELL));
                case WEST -> {
                    for(int s:new int[]{-1,1}){
                        assertTrue(at(q,10,s*4,1,-2).is(BLAST_FURNACE));
                        assertTrue(at(q,10,s*4,11,-2).is(DEEPSLATE_TILE_SLAB));
                    }
                }
                case NORTH -> {
                    assertTrue(at(q,10,0,10,3).is(WOOL.cyan()));
                    assertEquals(3,(int)at(q,10,4,1,0).getValue(LayeredCauldronBlock.LEVEL));
                }
                case EAST -> assertTrue(at(q,10,4,11,0).is(CUT_COPPER.waxed().weathered()));
            }
            assertTrue(at(q,10,-3,1,-2).is(CRAFTING_TABLE));
            assertTrue(at(q,10,3,1,-2).is(GRINDSTONE));
            assertTrue(at(q,10,4,1,1).is(switch(q.side()){
                case SOUTH -> CARTOGRAPHY_TABLE;
                case WEST -> SMITHING_TABLE;
                case NORTH -> LOOM;
                case EAST -> STONECUTTER;
            }));
        }
        assertEquals(30,shelters);
        assertEquals(4,regions.size());
        assertEquals(90,seats);
    }

    @Test void everyOriginalTargetHasTwoIndependentLampsAndAClearShot(){
        int figures=0;
        for(var q:WallCourt.COURTS){
            boolean stairs=q.use()==WallCourt.Use.STAIRS;
            if(!stairs && q.use()!=WallCourt.Use.ARMORER)continue;
            int z=stairs?-1:0;
            for(int x:stairs?new int[]{-5,0,5}:new int[]{-3,3}){
                figures++;
                var mark=at(q,-10,x,4,z+1);
                assertTrue(mark.is(TARGET));
                assertEquals(0,mark.getValue(BlockStateProperties.POWER));
                assertEquals(q.side().face,at(q,-10,x,6,z).getValue(CarvedPumpkinBlock.FACING));
                for(int s:new int[]{-1,1}){
                    var lamp=at(q,-10,x+s,4,z+1);
                    assertTrue(lamp.is(REDSTONE_LAMP));
                    assertFalse(lamp.getValue(RedstoneLampBlock.LIT));
                }
                assertTrue(at(q,-10,x,0,4).is(CHISELED_STONE_BRICKS));
                for(int i=z+2;i<=4;i++)clear(q,-10,x,i,4);
            }
            // Floor markings and higher arms never fence off the mat.
            for(int i=-4;i<=4;i++)for(int x=-6;x<=6;x++){
                boolean foot=i==z && (stairs?x%5==0:Math.abs(x)==3);
                if(!foot)clear(q,-10,x,i,2);
            }
        }
        assertEquals(140,figures);
    }
}
