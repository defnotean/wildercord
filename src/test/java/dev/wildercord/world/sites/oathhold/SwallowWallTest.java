package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class SwallowWallTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void lightFromTheBackOfTheHall(){
        var hall=OathholdGreatHall.plan();
        int z=SwallowWall.WALL;
        for(int x=-13;x<=13;x++){
            int h=SwallowWall.roof(x);
            assertEquals(h,SwallowWall.roof(-x));
            for(int y=1;y<=h;y++){
                assertFalse(hall.at(x,y,z).isAir());
                assertEquals(hall.at(-x,y,z),hall.at(x,y,z));
            }
            assertTrue(hall.at(x,h,z).is(GOLD_BLOCK));
            assertTrue(hall.at(x,1,z).is(Math.abs(x)==13?OCHRE_FROGLIGHT:GOLD_BLOCK));
        }
        assertTrue(hall.at(0,SwallowWall.SUN-OathholdOrigin.ACROPOLIS_Y,z).is(OCHRE_FROGLIGHT));
        for(int s:new int[]{-1,1}){
            assertTrue(hall.at(15*s,8,z-1).is(OCHRE_FROGLIGHT));
            assertTrue(hall.at(9*s,11,z).isAir(),"blocked the old lancet");
            for(int x:new int[]{20,24})assertTrue(hall.at(x*s,8,z-1).is(OCHRE_FROGLIGHT));
        }
        assertTrue(hall.at(0,30,z).isAir());
        // The existing buttresses occupy 24..30 at the outer ends
        // of the third row. Two full rows run past both buttresses.
        for(int x=-34;x<=34;x++)for(int v=z-4;v<=z-2;v++)for(int y=1;y<=3;y++){
            if(v==z-2 && Math.abs(x)>=24 && Math.abs(x)<=30)continue;
            var at=hall.at(x,y,v);
            assertTrue(at==null || at.isAir(),"blocked crosswalk at "+x+" "+y+" "+v);
        }
        var entry=CityGates.plan(GateRoad.NORTH,false);
        for(int h=2;h<=14;h+=4)for(int side:new int[]{-1,1}){
            assertTrue(entry.at(8*side,h+2,h).is(GOLD_BLOCK));
            assertTrue(entry.at(8*side,h+3,h).is(OCHRE_FROGLIGHT));
        }
    }
}
