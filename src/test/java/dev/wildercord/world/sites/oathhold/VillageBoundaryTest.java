package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.levelgen.structure.BuiltinStructures.*;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.VillageBoundary.*;

class VillageBoundaryTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void onlyTheFiveVillages(){
        assertEquals(java.util.Set.of(VILLAGE_DESERT,VILLAGE_TAIGA,VILLAGE_SAVANNA,VILLAGE_PLAINS,VILLAGE_SNOWY),VILLAGES);
        assertFalse(VILLAGES.contains(MINESHAFT));
        assertFalse(VILLAGES.contains(PILLAGER_OUTPOST));
    }
    @Test void allFourEdgesAreHalfOpenEvenOnANegativeSeedCoordinate(){
        int ox=-2840,oz=9000;
        var h=new OathholdOrigin.Origin(ox,68,oz);
        assertTrue(touches(h,new BoundingBox(-2542,180,8939,-2445,201,8946)));
        for(int x:new int[]{-1025,-1024,-100,0,1023,1024})for(int z:new int[]{-1025,-1024,0,1023,1024}){
            var one=new BoundingBox(ox+x,243,oz+z,ox+x,245,oz+z);
            assertEquals(x>=-1024 && x<1024 && z>=-1024 && z<1024,touches(h,one));
        }
        assertTrue(touches(h,new BoundingBox(ox+1023,65,oz-1122,ox+1124,69,oz-1024)));
        assertFalse(touches(h,new BoundingBox(ox+1024,65,oz-1122,ox+1124,69,oz-1024)));
    }
}
