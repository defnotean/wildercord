package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class DrapersTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}


    private void stair(FairDay fair,int x,int y,int z,int n, Direction heading){
        var lot=fair.plan();
        int u=heading.getStepX(),w=heading.getStepZ();
        for(int i=0;i<n;i++)for(int j=-1;j<=1;j++){
            int a=x+u*i+w*j,b=y+i,c=z+w*i-u*j;
            String at=fair+" "+a+","+b+","+c;
            var state=lot.at(a,b,c);
            assertTrue(state!=null && state.getBlock() instanceof StairBlock,at+" "+state);
            assertEquals(heading,state.getValue(StairBlock.FACING),at);
            for(int k=1;k<=2;k++){
                var above=lot.at(a,b+k,c);
                assertTrue(above==null || above.isAir(),at+" "+above);
            }
        }
    }
    @Test void goodsCanBeCarriedThreeAbreast(){
        for(int s:new int[]{-1,1}){
            stair(FairDay.LOOM,s*10,1,13,10,Direction.NORTH);
            stair(SPICE,s*12,1,8,13,Direction.NORTH);
            stair(ORCHARD,s*11,1,19,11,Direction.NORTH);
        }
        stair(FairDay.CAKE,9,1,5,8,Direction.NORTH);
        stair(FairDay.CAKE,-6,9,-5,8,Direction.SOUTH);
        stair(FairDay.CAKE,3,17,4,8,Direction.NORTH);
        stair(ORCHARD,-10,12,4,12,Direction.NORTH);
        stair(ORCHARD,-5,24,-12,12,Direction.EAST);
        stair(ORCHARD,11,36,-7,12,Direction.SOUTH);
    }

    @Test void aWeddingPartyCanReachTheTables(){
        for(int x=-4;x<=4;x++)for(int z=3;z<=9;z++){
            var plan=ORCHARD.plan();
            assertNotNull(plan.at(x,11,z));
            for(int y=12;y<=14;y++){
                var b=plan.at(x,y,z);
                assertTrue(b==null || b.isAir(),x+" "+y+" "+z+" "+b);
            }
        }
        for(int i=-1;i<=1;i++)assertTrue(FairDay.LOOM.plan().at(i*3,12,-2).is(net.minecraft.world.level.block.Blocks.LOOM));
        assertTrue(FairDay.CAKE.plan().at(-3,26,0).is(LODESTONE));
        assertTrue(ORCHARD.plan().at(0,12,1).is(LODESTONE));
        assertTrue(SPICE.plan().at(0,2,3).is(STRIPPED_JUNGLE_LOG));
    }
}
