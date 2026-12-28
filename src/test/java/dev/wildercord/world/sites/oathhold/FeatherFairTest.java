package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FeatherFair.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FeatherFairTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void keepTheStreetAndBothAlleys(){
        assertArrayEquals(new int[]{480,FIRST,494,LAST},ROW.bounds());
        int stones=0;
        for(int z=FIRST;z<=LAST;z++){
            for(int x=ROAD-3;x<=ROAD+3;x++){
                assertTrue(ROW.at(x,0,z).is(INK) || x==ROAD && ROW.at(x,0,z).is(OCHRE_FROGLIGHT));
                for(int y=1;y<12;y++)assertNull(ROW.at(x,y,z));
                stones++;
            }
            for(int x:new int[]{479,483,491})for(int y=1;y<=3;y++)assertNull(ROW.at(x,y,z));
        }
        assertEquals(294,stones);
        for(int z=-256;z<=-254;z++)for(int x=483;x<=494;x++)
            for(int y=1;y<5;y++)assertNull(ROW.at(x,y,z));
    }
    @Test void wagonAndThreeCountersHavePhysicalSupports(){
        assertTrue(ROW.at(481,4,CART).is(HINGE));
        assertTrue(ROW.at(482,2,CART).is(GREEN));
        for(int i=0;i<4;i++){
            for(int x:new int[]{480,494}){
                assertTrue(ROW.at(x,9,chain(i)).is(GREEN));
                assertTrue(ROW.at(x,11,chain(i)).is(LANTERN));
            }
            if(i<3){
                assertTrue(ROW.at(492,1,stall(i)).is(HINGE));
                assertTrue(ROW.at(494,2,stall(i)).is(BOOKSHELF));
                for(int y=1;y<=3;y++)assertNull(ROW.at(493,y,stall(i)));
            }
        }
    }
}
