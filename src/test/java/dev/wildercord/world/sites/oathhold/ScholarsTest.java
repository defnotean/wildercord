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

class ScholarsTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    private void climb(FairDay f,int x,int y,int z,int n,int step,Block stone){
        var lot=f.plan();
        for(int i=0;i<n;i++)for(int u=x-1;u<=x+1;u++){
            var tread=lot.at(u,y+i,z+step*i);
            assertTrue(tread!=null && tread.is(stone),f+" tread "+i+" x "+u+" "+tread);
            assertEquals(step<0?Direction.NORTH:Direction.SOUTH,tread.getValue(StairBlock.FACING));
            for(int j=1;j<=2;j++){
                var space=lot.at(u,y+i+j,z+step*i);
                assertTrue(space==null || space.isAir(),f+" headroom "+i+" x "+u+" "+space);
            }
        }
    }

    @Test void twoRoutesToTheGlassAndThePipes(){
        for(int s:new int[]{-1,1}){
            climb(LILY,s*8,1,11,16,-1,QUARTZ_STAIRS);
            climb(ORGAN,s*3,1,-17,7,1,QUARTZ_STAIRS);
        }
        climb(ORRERY,0,1,20,9,-1,QUARTZ_STAIRS);
        assertTrue(ORRERY.plan().at(0,11,0).is(LODESTONE));
        for(int x=-8;x<=8;x++)for(int z=-6;z<=-5;z++)for(int y=17;y<=19;y++){
            var space=LILY.plan().at(x,y,z);
            assertTrue(space==null || space.isAir(),"lily bridge "+x+" "+y+" "+z+" "+space);
        }
        assertTrue(LILY.plan().at(0,17,-7).is(LODESTONE));
        assertTrue(ORGAN.plan().at(0,3,0).is(LODESTONE));
    }

    @Test void alternatingMarginsMakeThreeFlights(){
        climb(STACKS,12,1,5,9,-1,SPRUCE_STAIRS);
        climb(STACKS,-12,10,-5,9,1,SPRUCE_STAIRS);
        climb(STACKS,12,19,5,9,-1,SPRUCE_STAIRS);
        assertTrue(STACKS.plan().at(0,27,0).is(SEA_LANTERN));
    }

    @Test void leaveAnAisleAtTalsDeskAndReachBothCabinets(){
        var lot=STACKS.plan();
        for(int s:new int[]{-1,1}){
            for(int x=-4;x<=-3;x++)for(int z=5;z<=7;z++)for(int y=1;y<=2;y++)
                assertNull(lot.at(x,y,s*z),"reader at "+x+" "+z);
            for(int z=0;z<9;z++)for(int y=28;y<=30;y++){
                assertNull(lot.at(0,y,s*z));
                assertTrue(lot.at(0,27,s*z).isSolid());
            }
            assertTrue(lot.at(0,29,9*s).is(CHISELED_BOOKSHELF));
        }
    }

    @Test void raisedKeyPatternLeavesTheWholeFrontRowFree(){
        var lot=ORGAN.plan();
        int accidentals=0;
        for(int x=-12;x<=12;x++){
            boolean black=TideOrgan.black(x);
            if(black)accidentals++;
            assertEquals(black,lot.at(x,0,9).is(POLISHED_BLACKSTONE));
            assertFalse(lot.at(x,0,11).is(POLISHED_BLACKSTONE));
            for(int z=8;z<=12;z++)for(int y=1;y<=2;y++)assertNull(lot.at(x,y,z),x+" "+y+" "+z);
        }
        assertEquals(9,accidentals);
    }
}
