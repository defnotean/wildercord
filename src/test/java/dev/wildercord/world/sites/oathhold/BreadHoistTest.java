package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BreadHoistTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void bothServingWindowsKeepTheirApproaches(){
        var p=BreadHoist.LANE;
        var r=p.bounds();
        assertTrue(r[0]>=571 && r[2]<=582 && r[1]>=-284 && r[3]<=-264);
        for(int z=-284;z<=-264;z++)for(int x=574;x<580;x++)for(int y=1;y<=3;y++)
            assertNull(p.at(x,y,z),x+","+y+","+z);
        for(int z:new int[]{-279,-269}){
            assertTrue(p.at(580,1,z).is(BreadHoist.FLAG));
            for(int j=-2;j<=2;j++)for(int y=1;y<=3;y++)
                assertNull(p.at(581,y,z+j),z+j+","+y);
            for(int j=-1;j<=1;j++)assertNull(p.at(580,2,z+j));
        }
        assertTrue(p.at(577,8,-281).is(BreadHoist.FLAG));
        assertTrue(p.at(581,8,-274).is(BreadHoist.FLAG));
        for(int u=0;u<2;u++)for(int z=-283;z<=-266;z++)for(int y=0;y<=9;y++)
            assertNull(p.at(u==0?570:583,y,z));
    }
}
