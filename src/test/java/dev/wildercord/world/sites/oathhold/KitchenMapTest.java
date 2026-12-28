package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.cooking.SchoolDish;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KitchenMapTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyStallIsTheNearestOnItsOwnKerb(){
        var visits=new HashSet<BlockPos>();
        for(var f:StreetCook.people()){
            var d=f.dish();
            var here=KitchenMap.approach(f);
            assertEquals(f.counterZ()+f.side(),here.getZ());
            assertTrue(visits.add(here));
            assertSame(f,KitchenMap.nearest(d,here));
            var stop=KitchenMap.stop(d.ordinal(),0,here);
            assertEquals(here,stop.local());
            assertEquals(d.title,stop.name());
            assertTrue(stop.hint().contains(f.square().name()));
            assertTrue(stop.hint().contains(d.hall()));
            assertNotEquals(here.getZ(),f.counterZ());
        }
        assertEquals(628,visits.size());
        for(var d:SchoolDish.ALL)for(int x:new int[]{-160032,0,521,814})
            for(int z:new int[]{-1030,208,1737}){
                var local=new BlockPos(x,-17,z);
                var best=KitchenMap.approach(KitchenMap.nearest(d,local));
                for(var f:StreetCook.people())if(f.dish()==d)
                    assertTrue(best.distSqr(local)<=KitchenMap.approach(f).distSqr(local));
            }
    }

    @Test void oneRecipeMovesThroughBothLegsWithoutGivingAnythingAway(){
        long allDone=0;
        for(var food:SchoolDish.ALL){
            int n=food.ordinal();
            var kitchen=KitchenMap.nearest(food,null);
            var before=SecondHelping.EMPTY;
            var order=before.wrap(kitchen,false);
            var reply=order.sign(food,2,-4441);
            var done=reply.home(food);
            assertEquals(n,KitchenMap.suggest(KitchenMap.stamp(before,food,false,true)));
            for(var b:List.of(before,order,reply,done))
                for(boolean carrying:new boolean[]{true,false})
                    for(boolean known:new boolean[]{true,false}){
                        long ink=KitchenMap.stamp(b,food,carrying,known);
                        var stop=KitchenMap.stop(n,ink,null);
                        assertEquals(food.title,stop.name());
                        assertEquals(b==order && carrying && known,KitchenMap.delivering(ink,n));
                        assertEquals(b==done,stop.done());
                        if(b==reply || b==order)assertEquals(n,KitchenMap.suggest(ink));
                        if(b==done || b==order && !carrying)assertTrue(stop.hint().contains(KitchenTales.of(food).supply()));
                        assertTrue(stop.hint().length()<=144,stop.hint());
                        for(int i=0;i<16;i++)if(n!=i)assertFalse(KitchenMap.delivering(ink,i));
                    }
            allDone|=KitchenMap.stamp(done,food,true,true);
        }
        assertEquals(-1L,allDone);
        assertEquals(0,KitchenMap.suggest(allDone));
        for(int n=0;n<16;n++)assertTrue(KitchenMap.stop(n,allDone,null).done());
        // Ready reply, then a packed meal with an address, then a known friend.
        assertEquals(3,KitchenMap.suggest(0x2d80));
        assertEquals(2,KitchenMap.suggest(0xd80));
        assertEquals(1,KitchenMap.suggest(0x80));
    }

    @Test void bothMembersOfEveryHearingSurviveTheOldAddressFormat(){
        var map=new CourtMap(Optional.of(new BlockPos(23,41,55)),List.of());
        for(int n=0;n<16;n++){
            var guest=new CourtRoll.Host(n,n,673+n,new UUID(891,n),new BlockPos(n*7,83,-198),-1);
            map=map.meet(guest);
            assertSame(map,map.meet(guest));
        }
        assertEquals(16,map.friends().size());
        var saved=CourtMap.CODEC.encodeStart(JsonOps.INSTANCE,map).getOrThrow();
        var read=CourtMap.CODEC.parse(JsonOps.INSTANCE,saved).getOrThrow();
        assertEquals(map,read);
        for(int n=0;n<16;n++)assertEquals(n,read.atSchool(n).seat());
        var replacement=new CourtRoll.Host(11,19,892,new UUID(273,3),new BlockPos(221,74,-49),-1);
        var next=read.meet(replacement);
        assertEquals(16,next.friends().size());
        assertEquals(replacement,next.atSchool(11));
        assertEquals(11,read.atSchool(11).seat());
        var old=new CourtMap(Optional.empty(),map.friends().subList(0,8));
        var ancient=CourtMap.CODEC.encodeStart(JsonOps.INSTANCE,old).getOrThrow();
        assertEquals(old,CourtMap.CODEC.parse(JsonOps.INSTANCE,ancient).getOrThrow());
    }
}
