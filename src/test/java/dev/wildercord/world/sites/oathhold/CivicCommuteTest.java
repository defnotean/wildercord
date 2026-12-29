package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static org.junit.jupiter.api.Assertions.*;

class CivicCommuteTest {
    @BeforeAll static void setup(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void budgetEveryPersonalRouteWithoutDelayingAProtectedShift(){
        int mapped=0,saved=0,first=0,second=0,tooShort=0,protectedPost=0;
        for(var h:CivicRoads.all()){
            var role=Archetype.ofId(h.role);
            var id=new UUID(311,h.post);
            var a=CityHours.make(h,id,52,33,59,false,role.essential);
            var c=a.commute();
            int old=809+floorMod(a.seed()>>>4,640);
            if(role.essential || a.watch() || h.lease()){
                assertFalse(c.personal());
                assertEquals(old,a.work());
                assertEquals(floorMod(a.dawn()+old,CityHours.DAY),a.returnAt());
                protectedPost++;
                continue;
            }
            mapped++;
            assertTrue(c.personal());
            assertTrue(a.work()>=old);
            assertTrue(c.open()>a.work());
            assertEquals(floorMod(a.dawn()+c.open(),CityHours.DAY),a.returnAt());
            assertTrue(a.lunch()-210-391>=c.open()+863);
            int walk=h.sleep.last()+h.wash.last();
            if((walk-1)/a.speed()+42>old/2)tooShort++;
            double pace=.87*a.speed();
            int wash=walk-2*c.basinTurn();
            int eat=h.wash.last()+h.dinner.last()-2*c.tableTurn();
            assertTrue(c.breakfast()>=163+wash/pace+42+48);
            assertTrue(c.work()>=c.breakfast()+eat/pace+86+48);
            assertTrue(c.open()>=c.work()+h.dinner.last()/pace+24);
            assertTrue(c.lunchLength()>=(h.visit.last()+h.dinner.last())/pace+86+48);
            assertTrue(h.dinner.last()/pace+86+48<672);
            if(c.basinTurn()>0)first++;
            if(c.tableTurn()>0)second++;
            saved+=2*(c.basinTurn()+c.tableTurn());
            assertEquals(c,CityHours.make(h,id,52,33,59,false,false).commute());
            assertFalse(CityHours.make(h,id,52,33,59,true,false).commute().personal());
        }
        System.out.println("MORNING mapped "+mapped+" protected incl leases "+protectedPost+
            " wash turns "+first+" breakfast turns "+second+" fewer blocks "+saved+
            " old wash window shorter than estimated walk and rinse "+tooShort);
        assertTrue(mapped>11000 && protectedPost>1100 && first>4000 && second>4000);
        assertTrue(saved>120000 && tooShort>2000);
    }

    @Test void changeRouteOnlyOnThePhysicalJunction(){
        var base=new BlockPos(5248,64,-7352);
        int seen=0;
        for(var h:CivicRoads.all()){
            if(h.lease())continue;
            var c=CivicCommute.between(h,152,1020,1120);
            for(int n=1;n<=2;n++){
                int turn=n==1?c.basinTurn():c.tableTurn();
                if(turn==0)continue;
                var from=n==1?h.sleep:h.wash;
                var to=n==1?h.wash:h.dinner;
                var task=n==1?WASH:BREAKFAST;
                for(int i=0;i<=turn;i++)assertEquals(from.step(i),to.step(i));
                if(turn<min(from.last(),to.last()))assertNotEquals(from.step(turn+1),to.step(turn+1));
                var p=CivicRoads.at(base,from.step(turn));
                double x=p.getX()+.5,z=p.getZ()+.5,y=p.getY();
                assertTrue(c.joins(n,task,from,base,x,y,z));
                assertTrue(c.joins(n,task,from,base,x+.05,y+.03,z-.08));
                assertFalse(c.joins(n,task,from,base,x+.17,y,z));
                assertFalse(c.joins(n,task,from,base,x,y,z-.17));
                assertFalse(c.joins(n,task,from,base,x,y+1,z));
                assertFalse(c.joins(n,task,from,base,x,y-1,z));
                assertFalse(c.joins(n,DUTY,from,base,x,y,z));
                assertFalse(c.joins(n,DINNER,from,base,x,y,z));
                seen++;
            }
        }
        assertTrue(seen>8000);
    }

    @Test void oneLunchVisitEvenWhenTakingAnEarlyBite(){
        var h=CivicRoads.find(643,1,-943,Archetype.TOWNSFOLK);
        assertNotNull(h);
        var a=CityHours.make(h,new UUID(14117,4849),41,62,34,false,false);
        assertEquals(42,a.commute().basinTurn());
        assertEquals(new BlockPos(636,2,-908),CivicRoads.local(h.sleep.step(42)));
        for(int d=0;d<7;d++){
            long start=a.dawn()+d*24000L;
            long meal=start+a.lunch()+floorMod(a.salt(start),421)-210;
            assertNotEquals(DINNER,a.plan(meal-392,false,false,75,0,1));
            assertEquals(DINNER,a.plan(meal-391,false,false,75,0,1));
            assertNotEquals(DINNER,a.plan(meal-86,false,false,34,0,1));
            for(long t=meal-214;t<meal+a.length();t+=17)
                assertEquals(DINNER,a.plan(t,false,false,34,0,3));
            assertNotEquals(DINNER,a.plan(meal+a.length(),false,false,34,0,3));
            if(a.free(start)){
                long leave=start+a.wakeful()-672-a.commute().settle();
                assertEquals(RECOVER,a.plan(leave,false,false,20,10,3));
                assertEquals(SUPPER,a.plan(start+a.wakeful()-672,false,false,20,10,3));
            }
        }
    }
}
