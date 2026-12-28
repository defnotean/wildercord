package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FirstBellHouseTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void aFreeWayAlongTheStairAndAnEntranceOnBothSides(){
        var p=FirstBellHouse.HOUSE;
        var r=p.bounds();
        assertTrue(r[0]>=13 && r[2]<=30 && r[1]>=-34 && r[3]<=-18);
        assertTrue(p.at(19,1,-27).is(FirstBellHouse.TAG));
        assertTrue(p.at(19,5,-27).is(FirstBellHouse.BELL));
        assertTrue(p.at(23,0,-27).is(FirstBellHouse.BELL));
        assertTrue(p.at(27,0,-27).is(FirstBellHouse.TAG));
        for(int x=21;x<=30;x++)for(int z=-34;z<=-18;z++)
            for(int y=1;y<=3;y++)assertNull(p.at(x,y,z),x+","+y+","+z);
        for(int z:new int[]{-31,-23})for(int x=19;x<=27;x++)for(int y=1;y<4;y++)
            assertNull(p.at(x,y,z),x+","+y+","+z);
        for(int x=15;x<=18;x++)for(int y=1;y<=3;y++){
            assertNull(p.at(x,y,-27));
            assertNull(p.at(x,y,-31));
        }
        for(int y=1;y<=3;y++)assertNull(p.at(16,y,-31));
    }
}
