package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.WheelClock.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FairDayTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void counterSurfacesAndCupsAgree(){
        for(int i=0;i<5;i++){
            var block=FairDay.KILNS.plan().at(5,2,11+i);
            assertTrue(block.is(TERRACOTTA) || block.is(CLAY));
            assertNull(FairDay.KILNS.plan().at(5,3,11+i));
        }
        for(int x:new int[]{-4,4})for(int z:new int[]{-4,4}){
            assertTrue(FairDay.KETTLE.plan().at(x,9,z).is(STRIPPED_SPRUCE_LOG));
            assertNull(FairDay.KETTLE.plan().at(x,10,z));
        }
    }

    @Test void onlyCommonsAndNoDuplicatedSigns(){
        var books=new HashSet<String>();
        var corners=new HashSet<String>();
        var styles=new HashSet<CivicPlan>();
        for(var fair:FairDay.values()){
            var lot=WardPlan.at(fair.x-20,fair.z-20);
            assertEquals(fair.x,Lane.center(fair.x));
            assertEquals(fair.z,Lane.center(fair.z));
            assertSame(fair,FairDay.at(fair.x,fair.z));
            assertFalse(OathholdOrigin.overlapsMajorFeature(fair.x-20,fair.z-20,fair.x+20,fair.z+20));
            assertEquals(WardPlan.Layout.COMMON,lot.layout());
            assertSame(fair.plan(),WardStreets.yard(lot));
            assertTrue(books.add(fair.title) && fair.title.length()<=32);
            assertTrue(corners.add(fair.name) && styles.add(fair.plan()));
            for(var page:fair.pages)assertTrue(page.length()<=214,page);
            assertTrue(fair.plan().at(0,fair.markerHeight()-1,fair.markerSouth()).is(fair.markerBlock()),fair.name);
            int[] b=fair.plan().bounds();
            assertTrue(b[0]>=-21 && b[1]>=-21 && b[2]<=21 && b[3]<=21);
            for(int x:new int[]{-4,4})for(int z:new int[]{-6,6})for(int h=1;h<=3;h++){
                var block=fair.plan().at(x,h,z);
                assertTrue(block==null || block.isAir(),fair+" "+x+","+h+","+z+" "+block);
            }
        }
    }

    @Test void aClearWayAroundTheLetterDesks(){
        var p=FairDay.ROOKERY.plan();
        for(int x:new int[]{-4,-3,3,4}){
            assertTrue(p.at(x,1,10).isSolid());
            assertNull(p.at(x,2,10));
            assertNull(p.at(x,3,10));
        }
        for(int z=-5;z<=5;z++){
            assertTrue(p.at(1,10,z)!=null && p.at(1,10,z).isSolid());
            for(int y=11;y<=13;y++){
                var state=p.at(1,y,z);
                assertTrue(state==null || state.isAir(),y+" at "+z);
            }
        }
    }

    @Test void clearCarriagesAndStableCrank(){
        var plan=FairDay.WHEEL.plan();
        assertTrue(plan.at(0,22,0).is(SEA_LANTERN));
        assertTrue(plan.at(2,1,7).is(LODESTONE));
        var seats=new HashSet<Integer>();
        for(int i=0;i<ROUND;i++){
            double a=phase(i,0),b=phase(i+1,0);
            assertTrue(Math.hypot(x(a)-x(b),height(a)-height(b))<.21);
            assertTrue(floorY(a)>2 && height(a)<42);
            if(i%BEAT==0){
                seats.add(next(i));
                assertEquals(0,x(phase(i,next(i))),.0001);
                assertEquals(2.24,floorY(phase(i,next(i))),.0001);
            }
            for(int x=(int)Math.floor(x(a)-1.35);x<=Math.ceil(x(a)+1.35);x++)
                for(int z=-2;z<=2;z++)
                    for(int y=(int)Math.floor(floorY(a));y<=Math.ceil(height(a));y++){
                        var block=plan.at(x,y-1,z);
                        if(block!=null && !block.isAir())fail(i+" hits "+block+" at "+x+","+y+","+z);
                    }
        }
        assertEquals(HOURS,seats.size());
    }
}
