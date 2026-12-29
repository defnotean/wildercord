package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.GarrisonRoll.*;
import static dev.wildercord.world.sites.oathhold.GarrisonRoll.Task.*;
import static org.junit.jupiter.api.Assertions.*;

class GarrisonRollTest {
    @Test void eachPermanentPostingHasOneShiftAndEachSleeperHasOnePillow(){
        var title=new HashSet<String>();
        var spaces=new HashSet<BlockPos>();
        var beds=new HashSet<BlockPos>();
        for(int i=0;i<49;i++){
            var a=ALL.get(i);
            assertEquals(i,a.number());
            assertSame(a,find(a.x(),a.y(),a.z(),a.house()));
            assertSame(a,a.mate(a.slot()));
            assertTrue(title.add(a.name()));
            assertTrue(spaces.add(a.position()));
            assertEquals(i>=45,a.training());
            if(a.room()==null)continue;
            assertTrue(beds.add(a.room().bed(a.slot())));
            assertTrue(beds.add(a.room().bed(a.slot()).relative(a.room().forward().getOpposite())));
            assertEquals(2,a.room().bed(a.slot()).distManhattan(a.room().aisle(a.slot())));
        }
        assertEquals(50,beds.size());
    }
    @Test void nobodyHasTwoPlacesToBeAtOnceAndReliefIsMutual(){
        for(var a:ALL){
            if(a.training())continue;
            long at=a.arrival()+72000;
            assertEquals(REST,a.plan(at-1,false,false));
            assertEquals(WAKE,a.plan(at,true,true));
            assertEquals(BRIEF,a.plan(at+520,false,false));
            assertEquals(BRIEF,a.mate(a.slot()-1).plan(at+520,false,false));
            assertEquals(REST,a.plan(at+a.bedTime(),true,true));
            assertEquals(TURN_IN,a.plan(at+a.bedTime()-1,false,false));
            if(a.room()!=null){
                assertEquals(-a.routeLane(at+2583),a.opposite(at+2583).routeLane(at+2583));
                assertSame(a,a.opposite(at+2583).opposite(at+2583));
            }
            assertEquals(MEAL,a.plan(at+a.span()+1737,false,false));
            assertEquals(a.plan(at-2091,true,false),a.plan(at+24000-2091,true,false));
            assertFalse(a.asleep(at+1154));
            for(long tick=at;tick<at+a.span();tick+=17){
                var duty=a.plan(tick,true,true);
                assertTrue(duty.station() || duty==WAKE || duty==BRIEF);
                if(duty==WAKE)assertFalse(a.mate(a.slot()-1).asleep(tick));
            }
        }
    }
    @Test void theSamePatrolFindsTheDoorInBothDirections(){
        for(var room:HOUSES){
            assertEquals(room.at(-4,0,-8),room.step().relative(room.forward()));
            assertEquals(room.at(1,0,0),room.at(0,0,0).relative(room.across()));
            var steps=new java.util.ArrayList<BlockPos>();
            steps.add(room.at(-4,0,-11));steps.add(room.at(-4,0,-10));steps.add(room.step());
            for(int h=0;h<8;h++)steps.add(room.at(-4,h+1,h-8));
            steps.add(room.at(-4,8,0));
            var walk=new CivicRoads.Walk(steps,3,10);
            assertEquals(11,walk.last());
            for(int j=0;j<12;j++){
                assertEquals(steps.get(j),CivicRoads.local(walk.step(j)));
                assertEquals(j>=3 && j<=10,walk.stair(j));
                assertFalse(walk.slab(j) || walk.door(j));
            }
        }
    }
}
