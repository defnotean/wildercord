package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.Bedside.State.*;
import static org.junit.jupiter.api.Assertions.*;

class BedsideTest {
    @Test void aPassingGapDoesNotDislodgeSomeoneOrGiveSightThroughWalls(){
        int free=Bedside.consecutive(0,CLEAR,true);
        assertEquals(1,free);
        for(var reason:List.of(MISSING,BLOCKED,TAKEN))
            assertEquals(0,Bedside.consecutive(free,reason,true));
        assertEquals(0,Bedside.consecutive(free,CLEAR,false));
        assertEquals(2,Bedside.consecutive(free,CLEAR,true));
    }
    @Test void noRetreatAcrossStairsOrBackIntoTheShop(){
        int head=CivicRoads.pack(5,2,4);
        var path=new CivicRoads.Walk(List.of(new BlockPos(5,2,4),new BlockPos(5,1,4),
            new BlockPos(4,2,4),new BlockPos(4,2,5),new BlockPos(5,2,5)),2,2);
        assertFalse(Bedside.inRoom(path,0,head));
        assertFalse(Bedside.inRoom(path,1,head));
        assertFalse(Bedside.inRoom(path,2,head));
        assertTrue(Bedside.inRoom(path,3,head));
        assertTrue(Bedside.inRoom(path,4,head));
        assertFalse(Bedside.inRoom(path,3,CivicRoads.pack(5,2,10)));
    }
    @Test void checkMappedLandingsWithoutAssumingTheyAreUnoccupied(){
        int houses=0,pair=0,three=0;
        for(var h:CivicRoads.all())if(!h.lease()){
            houses++;
            int count=0;
            for(int k=h.sleep.last();k>0 && count<3 && Bedside.inRoom(h.sleep,k,h.pillow);k--)count++;
            if(count>=2)pair++;
            if(count==3)three++;
        }
        assertTrue(houses>12000);
        assertTrue(pair>=houses*.97 && three>=houses*.92);
        System.out.println("BEDSIDE "+houses+" mapped, flat adjacent approaches "+pair+", third steps "+three);
    }
}
