package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CivicRoadsTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void allResidentsReachTheirOwnRoomInEitherCapital(){
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        assertEquals(all.size(),CivicRoads.all().size());
        var pillows=new HashSet<Integer>();
        int steps=0,doors=0,stairs=0,lease=0,built=0,visits=0;
        for(var post:all){
            var room=CivicRoads.find(post.lx(),post.ly(),post.lz(),post.archetype());
            assertNotNull(room,()->"No bed for "+post);
            assertTrue(pillows.add(room.pillow));
            if(room.lease())lease++;
            if(room.furnished())built++;
            for(var origin:List.of(new BlockPos(-32,68,7200),new BlockPos(7460,132,-124))){
                var work=origin.offset(post.lx(),post.ly(),post.lz());
                assertEquals(origin,room.origin(work));
                assertEquals(origin.offset(CivicRoads.local(room.pillow)),room.bed(work));
            }
            if(!room.lease()){
                var last=CivicRoads.local(room.sleep.end());
                var bed=CivicRoads.local(room.pillow);
                assertEquals(bed.getY(),last.getY());
                assertTrue(last.distSqr(bed)<=4 && !last.equals(bed));
            }
            for(var route:List.of(room.sleep,room.wash,room.dinner,room.leisure,room.visit)){
                assertEquals(room.post,route.step(0));
                if(route!=room.sleep || !room.lease())assertTrue(route.last()>0);
                for(int i=1;i<=route.last();i++){
                    int x=route.step(i-1),y=route.step(i);
                    assertEquals(1,Math.abs(CivicRoads.x(x)-CivicRoads.x(y))+Math.abs(CivicRoads.z(x)-CivicRoads.z(y)));
                    assertTrue(Math.abs(CivicRoads.y(x)-CivicRoads.y(y))<=1);
                    steps++;
                    if(route.door(i)){
                        assertFalse(route.stair(i));
                        assertEquals(CivicRoads.y(x),CivicRoads.y(y));
                        doors++;
                    }
                    if(route.stair(i))stairs++;
                }
            }
            if(room.visit.neighbour!=0){
                visits++;
                var pal=room.friend();
                assertNotNull(pal);
                assertNotSame(pal,room);
                assertTrue(CivicRoads.local(pal.post).distSqr(CivicRoads.local(room.visit.end()))<=2);
            }
        }
        System.out.println("CIVIC "+all.size()+" people, "+steps+" steps "+doors+" doors "+stairs+
            " stairs "+visits+" social visits "+lease+" prior guests "+built+" extra beds");
        assertEquals(72,lease);
        // The arcades and stilt houses are open-fronted and need no door.
        assertTrue(doors>0 && stairs>0 && steps>1000000);
        assertEquals(13043,visits);
    }

    @Test void noOffMapOwner(){
        for(int x:new int[]{-1025,1024,Integer.MIN_VALUE,Integer.MAX_VALUE}){
            assertNull(CivicRoads.find(x,1,1,OathholdCitizenRules.Archetype.TOWNSFOLK));
            assertNull(CivicRoads.find(1,1,x,OathholdCitizenRules.Archetype.CITY_WATCHMAN));
        }
    }
}
