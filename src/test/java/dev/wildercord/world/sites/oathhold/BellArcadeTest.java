package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BellArcadeTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static BlockState at(BellHouse b,int x,int y,int z){
        var stair=b.steps();
        return PalaceFalls.plan(stair).at(b.x(x)-stair.x(0),y,b.z(z)+128);
    }
    private static void free(BellHouse b,int x,int y,int z){
        var p=b.local(x,y,z);
        var q=at(b,x,y,z);
        assertTrue(q!=null && !q.isAir(),()->"ground "+p);
        for(int h=1;h<=2;h++){
            var block=at(b,x,y+h,z);
            assertTrue(block==null || block.isAir(),()->"path "+p+" "+block);
        }
    }
    @Test void bothSidesOfTheTuningBenchOpenToTheStreet(){
        for(var b:java.util.List.of(BellHouse.WREN,BellHouse.HERON)){
            for(int i=-6;i<=6;i++)for(int z=-216;z<=-215;z++)free(b,9+i,0,b.side*(z-b.z));
            assertTrue(at(b,9,1,b.side*(-214-b.z)).is(CHISELED_QUARTZ_BLOCK));
        }
    }
    @Test void fourContinuousBarrelVaultsUnderFourIntactStairs(){
        var tiles=new HashSet<BlockPos>();
        var colours=new HashSet<Integer>();
        for(var b:BellHouse.ALL){
            assertTrue(colours.add(b.dye));
            assertEquals(b.steps().z(b.mid()),b.z);
            for(int z=-8;z<=8;z++)for(int x=-2;x<=2;x++){
                assertTrue(tiles.add(b.local(x,0,z)));
                free(b,x,0,z);
                if(abs(z)<=6)assertFalse(at(b,x,7,z).isAir());
            }
            for(int z=-5;z<=5;z++){
                int y=0;
                for(int v=23;v>=0;v--){
                    boolean tread=v>=16 || v>=5 && v<=12;
                    if(tread)y++;
                    // The existing terminal piers have a two-block
                    // plinth either side of the last three pavers.
                    if(abs(z)==5 && v>=2 && v<=4)
                        assertTrue(at(b,v-13,y+1,z).is(TUFF_BRICKS));
                    else free(b,v-13,y,z);
                    if(tread && abs(z)<=2)assertTrue(at(b,v-13,y,z).is(QUARTZ_STAIRS));
                }
                assertEquals(16,y);
            }
            for(int z=-4;z<=4;z++)free(b,-5,0,z);
            for(int s:new int[]{-1,1})for(int x=-5;x<=0;x++)free(b,x,0,s*2);
            assertTrue(at(b,-3,3,0).isAir());
            assertTrue(at(b,-3,4,0).is(QUARTZ_STAIRS));
            assertTrue(at(b,-4,1,0).is(LODESTONE));
            assertTrue(at(b,-6,5,0).is(GOLD_BLOCK));
            assertTrue(at(b,4,2,0).is(OCHRE_FROGLIGHT));
        }
        assertEquals(340,tiles.size());
    }
}
