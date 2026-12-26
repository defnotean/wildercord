package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static dev.wildercord.world.sites.wilds.CherryBanks.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class CherryBanksTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void roadMeetsGateInBothDirections(){
        for(District d:District.values())for(int delta=-6;delta<=5;delta++){
            var blocks=new HashMap<BlockPos,BlockState>();
            var p=new Stonework((x,y,z,b)->blocks.put(new BlockPos(x,y,z),b),(x,y,z,b)->{});
            frame(p,d,delta);
            int prev=delta;
            for(int i=0;i<=8;i++){
                int y=rise(delta,d.ground(0),i);
                assertTrue(Math.abs(y-prev)<=1);
                for(int x=d.gate-2;x<=d.gate+2;x++){
                    var floor=blocks.get(new BlockPos(x,y,i));
                    if(i<Math.abs(delta-d.ground(0))){
                        assertTrue(floor.is(STONE_BRICK_STAIRS));
                        assertEquals(delta<d.ground(0)?NORTH:SOUTH,floor.getValue(StairBlock.FACING));
                    }else assertFalse(floor.isAir());
                    for(int j=1;j<=3;j++)assertTrue(blocks.get(new BlockPos(x,y+j,i)).isAir());
                    for(int j=-6;j<y;j++)assertFalse(blocks.get(new BlockPos(x,j,i)).isAir());
                }
                prev=y;
            }
            assertEquals(d.ground(0),prev);
        }
    }

    @Test void subPlanRotatesItsStairAndFoundationTogether(){
        for(Direction facing:Direction.Plane.HORIZONTAL){
            var m=new HashMap<BlockPos,BlockState>();
            var p=new Stonework((x,y,z,b)->m.put(new BlockPos(x,y,z),b),(x,y,z,b)->m.put(new BlockPos(x,y,z),b));
            var side=p.at(10,5,10,facing);
            side.stair(0,0,2,SPRUCE_STAIRS,NORTH);
            side.pile(0,-1,2,STONE);
            BlockPos foot=new BlockPos(10+2*facing.getStepX(),5,10-2*facing.getStepZ());
            assertTrue(m.get(foot.below()).is(STONE));
            assertEquals(facing,m.get(foot).getValue(StairBlock.FACING));
        }
    }

    @Test void eachPlanFitsAndKeepsTheFootOfTheRoadOpen(){
        for(District d:District.values()){
            int high=switch(d){
                case PORT,FESTIVAL -> 25;
                case KEEP -> 33;
                case SPRINGS -> 27;
            };
            var cells=new HashMap<BlockPos,BlockState>();
            var p=new Stonework((x,y,z,b)->{
                if(x<0 || x>=64 || y< -6 || y>high || z<0 || z>=68)
                    fail(d+" "+x+"/"+y+"/"+z+" "+b);
                cells.put(new BlockPos(x,y,z),b);
            },(x,y,z,b)->assertEquals(-7,y));
            frame(p,d,5);
            switch(d){
                case FESTIVAL -> CherryFestival.build(p);
                case PORT -> CherryQuay.build(p);
                case SPRINGS -> CherrySprings.build(p);
                case KEEP -> CherryKeep.build(p);
            }
            for(int z=0;z<=8;z++)for(int x=d.gate-2;x<=d.gate+2;x++)
                for(int y=rise(5,d.ground(0),z)+1;y<=rise(5,d.ground(0),z)+3;y++){
                    var pos=new BlockPos(x,y,z);
                    assertTrue(cells.get(pos).isAir(),d+" "+pos+" "+cells.get(pos));
                }
        }
    }
}
