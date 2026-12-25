package dev.wildercord.world.dungeons;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class LandmarkTest {
    @BeforeAll static void start(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    static Map<BlockPos,BlockState> draw(int width,int low,int high,int depth,Consumer<Stonework> build){
        var cells=new HashMap<BlockPos,BlockState>();
        JapaneseArchitecture.BlockPlacer place=(x,y,z,b)->{
            var key=new BlockPos(x,y,z);
            if(x<0 || x>=width || y<low || y>high || z<0 || z>=depth)
                fail(b+" outside "+width+"x"+depth+" at "+key);
            cells.put(key,b);
        };
        build.accept(new Stonework(place,place));
        return cells;
    }

    @Test void theVaultLeavesBothHarvestRoutesClearAndExtendsPiersUnderEveryCorner(){
        var m=draw(29,-4,23,37,GlassConservatory::build);
        for(int x:new int[]{1,27})for(int z:new int[]{1,35}){
            assertTrue(m.containsKey(new BlockPos(x,-4,z)));
            assertTrue(m.get(new BlockPos(x,14,z)).is(OCHRE_FROGLIGHT));
        }
        for(int x=13;x<=15;x++)for(int z=0;z<=36;z++)for(int y=1;y<=3;y++)
            assertFalse(m.containsKey(new BlockPos(x,y,z)));
        for(int x=5;x<=9;x++)for(int z=7;z<=13;z++){
            if(x!=5 || z!=12)assertFalse(m.get(new BlockPos(x,7,z)).isAir());
            assertFalse(m.containsKey(new BlockPos(x,2,z)) && x!=9);
        }
        assertTrue(m.get(new BlockPos(14,17,18)).is(OCHRE_FROGLIGHT));
        assertTrue(m.containsKey(new BlockPos(25,23,14)));
    }

    @Test void allFourGalleriesFitAndBothCatEyesAreBacklit(){
        var m=draw(57,-1,67,74,ShrineGalleries::build);
        for(int x=25;x<=31;x++)for(int z=0;z<=22;z++)for(int y=5;y<9;y++)
            assertFalse(m.containsKey(new BlockPos(x,y,z)));
        for(int side:new int[]{-1,1})for(int z:new int[]{22,64}){
            assertTrue(m.get(new BlockPos(28+side*7,46,z)).is(OCHRE_FROGLIGHT));
            assertTrue(m.get(new BlockPos(28+side*8,46,z)).is(POLISHED_BLACKSTONE));
        }
        for(int high:new int[]{13,22,31})assertTrue(m.containsKey(new BlockPos(28,high+5,
            switch(high){case 13->13;case 22->15;case 31->17;default->22;})));
    }

    @Test void theDialsAndSparsDoNotObstructEitherMovingOrFixedCrossings(){
        var m=draw(25,-8,21,29,Skyship::build);
        for(int x:new int[]{5,11,12,13,19})for(int z=7;z<=19;z++)for(int y=6;y<=9;y++)
            assertFalse(m.containsKey(new BlockPos(x,y,z)));
        assertTrue(m.get(new BlockPos(12,-8,14)).is(END_ROD));
        assertTrue(m.get(new BlockPos(12,21,17)).is(OCHRE_FROGLIGHT));
    }

    @Test void chimneyTopsAreOpenAndVisitorsCanWalkUnderTheCurtain(){
        var m=draw(39,-1,31,48,BathhouseRoof::build);
        for(int[] top:new int[][]{{9,30,26},{29,27,24}}){
            var at=new BlockPos(top[0],top[1],top[2]);
            assertTrue(m.get(at.below()).is(CAMPFIRE));
            assertTrue(m.get(at).isAir());
            assertFalse(m.containsKey(at.above()));
        }
        for(int x=17;x<=21;x++)for(int z=0;z<=34;z++)for(int y=5;y<=7;y++)
            assertFalse(m.containsKey(new BlockPos(x,y,z)));
    }
}
