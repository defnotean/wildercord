package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import dev.wildercord.folk.Temperament;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static org.junit.jupiter.api.Assertions.*;

class CornersTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void anOccupiedHalfNeverHidesTheOtherHalfOfARow(){
        var post=new BlockPos(-2742,69,9251);
        for(int salt:new int[]{Integer.MIN_VALUE,-431,0,357,Integer.MAX_VALUE}){
            var probed=new HashSet<BlockPos>();
            assertTrue(MarketPath.benches(post,salt,q->{assertTrue(probed.add(q));return null;},s->true).isEmpty());
            assertEquals(624,probed.size());
            for(var face:Direction.Plane.HORIZONTAL){
                for(int radius:new int[]{4,7,11,14})for(int dx:new int[]{-1,1})for(int dz:new int[]{-1,1}){
                    var a=post.offset(dx*radius,radius<=7?1:0,dz*(radius-1));
                    var b=a.relative(face.getClockWise());
                    var pair=Set.of(a,b);
                    for(var used:pair){
                        var next=MarketPath.benches(post,salt,q->pair.contains(q)?face:null,
                            spot->pair.contains(spot.seat())&&!used.equals(spot.seat()));
                        assertEquals(1,next.size());
                        assertEquals(used.equals(a)?b:a,next.getFirst().seat());
                        assertEquals(next.getFirst().seat().relative(face),next.getFirst().stop());
                    }
                }
            }
        }
    }
    @Test void aLongBenchContributesAtMostFourDifferentApproaches(){
        var post=BlockPos.ZERO;
        var chairs=new HashSet<BlockPos>();
        for(int x=-8;x<=8;x++)chairs.add(post.offset(x,0,-6));
        var spots=MarketPath.benches(post,12,q->chairs.contains(q)?Direction.SOUTH:null,s->chairs.contains(s.seat()));
        assertEquals(4,spots.size());
        assertEquals(4,new HashSet<>(spots).size());
        assertTrue(spots.stream().allMatch(q->q.stop().getZ()==-5));
        assertTrue(MarketPath.benches(post,12,q->chairs.contains(q)?Direction.SOUTH:null,s->false).isEmpty());
        int[] checks={0};
        assertTrue(MarketPath.benches(post,-4,q->Direction.EAST,s->{checks[0]++;return false;}).isEmpty());
        assertEquals(48,checks[0]);
    }
    private static boolean floor(BlockPos at){
        var plan=KingsExchange.PLAN;
        int x=at.getX(),z=at.getZ(),y=at.getY();
        var base=plan.at(x,y-1,z);
        var step=plan.at(x,y,z);
        var head=plan.at(x,y+1,z);
        return base!=null && base.isSolidRender() && (step==null || step.isAir()) && (head==null || head.isAir());
    }
    @Test void bothTowerWorkersCanCrossTheWindingRoomToTheirActualWindowSeat(){
        for(int sign:new int[]{-1,1}){
            var job=sign>0?CARPENTER_MASON:SCHOLAR_SCRIBE;
            var id=new UUID(388,sign>0?40:7);
            var h=CivicRoads.find(4*sign,41,579,job);
            var post=CivicRoads.local(h.post);
            var c=CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
                Temperament.innate(id,SOCIABILITY),false,false);
            long start=sign>0?9898:10434;
            assertEquals(DUTY,c.plan(start-80,false,false,19,13));
            assertEquals(SHOP,c.plan(start,false,false,20,14));
            assertTrue(MarketHours.room(c,start,SHOP,job.merchant)>=1160);
            var places=MarketPath.benches(post,c.salt(start),q->{
                var b=KingsExchange.PLAN.at(q.getX(),q.getY(),q.getZ());
                return b!=null && b.is(Blocks.SPRUCE_STAIRS)?StreetSeat.Place.facing(b):null;
            },spot->{
                var q=spot.seat();
                var b=KingsExchange.PLAN.at(q.getX(),q.getY(),q.getZ());
                return b!=null && b.is(Blocks.SPRUCE_STAIRS) && StreetSeat.Place.facing(b)==spot.toward()
                    && floor(spot.stop());
            });
            assertFalse(places.isEmpty());
            var first=places.getFirst();
            assertEquals(new BlockPos(13*sign,41,568),first.seat());
            var walk=MarketPath.across(BlockPos.ZERO,post,first.stop(),CornersTest::floor);
            assertNotNull(walk);
            assertEquals(19,walk.last());
        }
    }
}
