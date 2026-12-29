package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static org.junit.jupiter.api.Assertions.*;

class MarketWalkTest {
    private static CityHours.Rhythm hours(CivicRoads.Home home,UUID id){
        return CityHours.make(home,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),false,false);
    }
    @Test void ordinaryBreakMustFitWithoutTakingAnyoneFromFoodDutyOrSleep(){
        var h=CivicRoads.find(-41,1,615,TOWNSFOLK);
        var clock=hours(h,new UUID(388,119));
        assertEquals(DUTY,clock.plan(3140,false,false,19,13));
        assertTrue(MarketHours.room(clock,3140,DUTY,false)>1100);
        assertEquals(0,MarketHours.room(clock,3140,DUTY,true));
        var guard=CityHours.make(h,new UUID(388,119),30,56,22,true,true);
        for(var next:CityHours.Task.values()){
            assertEquals(0,MarketHours.room(guard,3140,next,false));
            if(next!=DUTY && next!=STROLL && next!=SHOP){
                assertFalse(MarketHours.canStay(next));
                assertEquals(0,MarketHours.room(clock,3140,next,false));
            }
        }
        var turns=new HashSet<Integer>();
        int gaps=0,breaks=0;
        for(var home:CivicRoads.all()){
            if(home.lease())continue;
            var job=ofId(home.role);
            var plan=CityHours.make(home,new UUID(12811,home.post),53,60,53,false,job.essential);
            for(int k=plan.work();k<plan.wakeful();k+=59){
                long sky=plan.dawn()+k;
                var next=plan.plan(sky,false,false,24,33);
                int span=MarketHours.room(plan,sky,next,job.merchant);
                if(span==0)continue;
                assertTrue(span>=MarketHours.MINIMUM && span<=1210);
                assertFalse(job.essential || job==CITY_WATCHMAN);
                assertFalse(job.merchant && next==DUTY);
                assertTrue(MarketHours.canStay(next));
                assertTrue(k>=plan.commute().open()+71);
                for(int n=1;n<span;n+=41){
                    var future=plan.plan(sky+n,false,false,27,35);
                    assertTrue(MarketHours.canStay(future));
                    if(future==DUTY && job.merchant)gaps++;
                }
                turns.add(k);breaks++;break;
            }
        }
        assertEquals(0,gaps);
        assertTrue(turns.size()>600 && breaks>5000);
        System.out.println("MARKET potential breaks "+breaks+" at "+turns.size()+
            " distinct local times before authored roles, loaded destinations and access");
    }
    @Test void motivesAndOldFriendsCompeteWithDistanceAndMoney(){
        var known=new LifeHistory.Tie(new UUID(19,1),9,10,6,4,0,0,4,0,17);
        var stranger=new LifeHistory.Tie(new UUID(12,2),0,0,0,0,0,0,0,0,0);
        var afraid=new LifeHistory.Tie(new UUID(19,1),9,10,6,4,0,9,13,0,7);
        var social=new MarketHours.Wish(20,30,65,89,93,19,true);
        var hungry=new MarketHours.Wish(63,12,13,15,19,19,true);
        var broke=new MarketHours.Wish(63,37,55,54,88,19,false);
        assertTrue(social.value(STAGE,3,7,false,stranger)>social.value(BREAD,3,7,false,stranger));
        assertTrue(hungry.value(BREAD,3,7,false,stranger)>hungry.value(STAGE,3,7,false,stranger));
        assertTrue(social.value(WINDOW,3,11,true,known)>social.value(WINDOW,3,4,false,stranger));
        assertEquals(Integer.MIN_VALUE,social.value(COMPANY,3,4,true,afraid));
        assertEquals(Integer.MIN_VALUE,social.value(COMPANY,3,4,false,stranger));
        assertEquals(Integer.MIN_VALUE,broke.value(BREAD,3,4,false,stranger));
        assertEquals(Integer.MIN_VALUE,broke.value(TEA,3,4,false,stranger));
        assertTrue(broke.sit());
    }
    @Test void aPavedDetourAndOneRealStairAreReversibleAtOtherCityOrigins(){
        for(var base:List.of(BlockPos.ZERO,new BlockPos(803,72,-6421))){
            var from=base.offset(55,1,-642);
            var before=from.east();
            var stair=before.east().above();
            var top=stair.east();
            var to=top.north(2);
            var gap=top.north();
            assertNull(MarketPath.across(base,from,to,p->true));
            var route=MarketPath.landing(base,from,to,stair,before,top,q->!q.equals(gap));
            assertNotNull(route);
            assertEquals(7,route.last());
            for(int i=0;i<=route.last();i++){
                var at=CivicRoads.at(base,route.step(i));
                assertEquals(i==2,route.stair(i));
                assertNotEquals(gap,at);
                if(i==0)assertEquals(from,at);
                if(i==route.last())assertEquals(to,at);
            }
            assertNull(MarketPath.landing(base,from,to,stair,before,top,q->!q.equals(before)));
            assertNull(MarketPath.across(base,from,from.east(36),q->true));
            assertNull(MarketPath.across(base,from,from.east(4),q->q.getX()!=from.getX()+1));
            var view=new MarketPath.Spot(to,Direction.EAST);
            assertEquals(to.west(),view.seat());
            assertEquals(to.getY()+.5,view.here().y);
        }
    }
    @Test void bothChoicesHaveDistinctMemoriesAtEachStop(){
        var spot=new MarketPath.Spot(new BlockPos(21,1,32),null);
        var path=MarketPath.across(BlockPos.ZERO,spot.stop().west(2),spot.stop(),q->true);
        var unique=new HashSet<String>();
        for(var kind:MarketHours.Stop.values()){
            var stop=new MarketStop(kind,new UUID(21,1),"Tyne",spot,path,261);
            var words=MarketTalk.words(stop);
            assertNotEquals(words.first(),words.second());
            assertNotEquals(words.one(),words.two());
            for(int n=1;n<=2;n++){
                var memory=MarketTalk.memory(stop,n);
                assertTrue(unique.add(memory));
                assertNotNull(MarketTalk.later(memory));
                if(kind==STAGE)assertTrue(MarketTalk.later(memory).contains("Tyne"));
            }
        }
        assertNull(MarketTalk.later(LeftWord.CHECKED));
    }
}
