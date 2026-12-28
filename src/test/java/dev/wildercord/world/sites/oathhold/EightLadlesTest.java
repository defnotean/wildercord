package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.EightLadles.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class EightLadlesTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void aClearRoadBetweenWorkingKerbs(){
        assertArrayEquals(new int[]{505,-34,530,-29},KITCHEN.bounds());
        for(int x=START;x<=END;x++){
            for(int z=-32;z<=-30;z++){
                for(int y=2;y<7;y++)assertNull(KITCHEN.at(x,y,z));
                var block=KITCHEN.at(x,1,z);
                assertTrue(block!=null && !block.isAir());
            }
            for(int z=-36;z<=-35;z++)for(int y=1;y<14;y++)assertNull(KITCHEN.at(x,y,z));
            for(int z=-28;z<=-26;z++)for(int y=1;y<14;y++)assertNull(KITCHEN.at(x,y,z));
        }
        for(int x:new int[]{513,518,523})for(int z=-34;z<=BAR;z++)
            for(int y=2;y<5;y++)assertNull(KITCHEN.at(x,y,z));
        for(int x=523;x<=529;x++)for(int y=2;y<=5;y++)assertNull(KITCHEN.at(x,y,BENCH));
    }
    @Test void rivetsReplaceOnlyTheFourOuterPlanks(){
        assertArrayEquals(new int[]{539,-37,539,-27},FRAME.bounds());
        for(int z=-37;z<=-27;z++)for(int y=2;y<=7;y++){
            var b=FRAME.at(VISTA,y,z);
            if((z==-37 || z==-27) && (y==3 || y==6)){
                assertTrue(b.is(y==3?SEAL:OCHRE_FROGLIGHT));
                assertTrue(EastQuay.PLAN.at(VISTA,y,z).is(OAK_PLANKS));
            }else assertNull(b);
        }
    }
    @Test void signsAndBothKitchensAreAnchored(){
        for(int z:new int[]{-34,BENCH}){
            for(int i=0;i<4;i++){
                assertTrue(KITCHEN.at(line(i),8,z).is(SEAL));
                assertTrue(KITCHEN.at(line(i),9,z).is(OCHRE_FROGLIGHT));
            }
            assertTrue(KITCHEN.at(COOK,9,z).is(SEAL));
        }
        assertEquals(513,COOK);
        assertTrue(COOK>512 && COOK<line(1));
        assertTrue(KITCHEN.at(506,5,-34).is(WOOL.cyan()));
        assertNull(KITCHEN.at(509,5,BAR));
        assertNull(KITCHEN.at(511,5,BAR));
        assertTrue(KITCHEN.at(509,2,BAR).is(PIN));
        assertTrue(KITCHEN.at(520,2,BAR).is(SEAL));
        assertTrue(KITCHEN.at(506,2,-34).is(SMOKER));
        for(int x=START;x<=END;x+=5){
            assertTrue(KITCHEN.at(x,1,ROAD).is(OCHRE_FROGLIGHT));
            for(int z:new int[]{-32,-30})assertTrue(KITCHEN.at(x,1,z).is(PIN));
        }
    }
}
