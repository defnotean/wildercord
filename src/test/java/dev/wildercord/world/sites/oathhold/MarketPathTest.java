package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CivicRoads.local;
import static dev.wildercord.world.sites.oathhold.LaneTrip.Act.*;
import static org.junit.jupiter.api.Assertions.*;

class MarketPathTest {
    @Test void aShorterApproachToTheSameAlleyCanBeTheOnlyWayThereWithinBudget(){
        String[] rows={"...#####....","..##.#...##.","..##..##..#.",".#..#..#.#..",
            "......#...#.","........#..#",".#.##..###..",".#.#..#..#.."};
        var open=new HashSet<BlockPos>();
        for(int z=0;z<rows.length;z++)for(int x=0;x<rows[z].length();x++)
            if(rows[z].charAt(x)=='.')open.add(new BlockPos(x,1,z));
        for(int x=11;x<29;x++)open.add(new BlockPos(x,1,6));
        var here=new BlockPos(0,1,0);
        var there=new BlockPos(27,1,6);
        var path=MarketPath.across(BlockPos.ZERO,here,there,open::contains);
        assertNotNull(path);
        assertEquals(35,path.last());
        for(int i=1;i<=path.last();i++){
            assertTrue(open.contains(local(path.step(i))));
            assertEquals(1,local(path.step(i-1)).distManhattan(local(path.step(i))));
        }
        assertNull(MarketPath.across(BlockPos.ZERO,here,there.east(),open::contains));
    }
    @Test void allEightApproachesCanBeConsideredAndRemainInOrder(){
        var counter=new BlockPos(32,2,65);
        var from=Vec3.atBottomCenterOf(counter.west(6));
        var places=MarketPath.counter(counter,from,p->true);
        assertEquals(8,places.size());
        assertEquals(8,new HashSet<>(places).size());
        assertEquals(counter.west(2),places.getFirst().stop());
        var open=MarketPath.counter(counter,from,p->p.getX()>=32);
        assertEquals(5,open.size());
        double range=0;
        for(var p:open){
            assertEquals(2,p.stop().distManhattan(counter));
            double r=p.stop().distToCenterSqr(from);
            assertTrue(r>=range);
            range=r;
        }
    }
    @Test void workingWindowIsAtTheActualLaneNotAClosedHouseOrTheAppointedVisitorsPlace(){
        var home=new BlockPos(240,169,718);
        for(var trade:Lane.Use.values()){
            var booth=new Lane(19,11,1,trade,0,false);
            var shift=new LaneTrip(9,3,1,true,List.of(booth),0);
            var there=shift.standingAt(home,booth);
            assertTrue(home.distManhattan(there)>5);
            long cue=LaneTrip.cue(110,COUNTER,trade,1,true);
            var feet=Vec3.atBottomCenterOf(there);
            assertEquals(there,MarketStop.window(shift,home,feet,cue,183,3850));
            assertNull(MarketStop.window(shift,home,Vec3.atBottomCenterOf(home),cue,183,3850));
            assertNull(MarketStop.window(shift,home,feet,cue,183,17143));
            assertNull(MarketStop.window(shift,home,feet,cue,LaneTrip.TEA,3850));
            assertNull(MarketStop.window(shift,home,feet,LaneTrip.cue(100,COUNTER,trade,1,false),183,3850));
            for(var act:List.of(CHAT,HANDOFF,COLLECT,BROWSE,SIP,REST))
                assertNull(MarketStop.window(shift,home,feet,LaneTrip.cue(100,act,trade,1,true),183,3850));
            var guest=shift.spot(home,booth,2,-1);
            var between=shift.spot(home,booth,2,0);
            assertFalse(MarketStop.publicPlace(shift,home,guest,183));
            assertFalse(MarketStop.publicPlace(shift,home,between,183));
            assertTrue(MarketStop.publicPlace(shift,home,there.east(2),183));
        }
    }
}
