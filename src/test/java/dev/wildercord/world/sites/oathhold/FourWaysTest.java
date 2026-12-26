package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FourWaysTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void clocksBowersAwningsAndMastsStandOnTheOldLampFeet(){
        int[] wards=new int[4];
        var jobs=OathholdPopulation.sampleAllPlannedCitizens();
        for(int x=-960;x<=960;x+=48)for(int z=-960;z<=960;z+=48){
            var w=Waypost.at(x,z);
            if(w==null)continue;
            wards[w.ward()]++;
            var plan=FourWays.of(w);
            assertTrue(plan.at(0,10,0).is(SEA_LANTERN));
            for(int a=-5;a<=5;a++)for(int b=-5;b<=5;b++){
                if(Math.abs(a)==3 && Math.abs(b)==3){
                    assertEquals(w,Waypost.column(x+a,z+b));
                    assertTrue(plan.at(a,2,b).is(GILDED_BLACKSTONE));
                    assertTrue(plan.at(a,3,b).is(CHISELED_STONE_BRICKS));
                }else{
                    assertNull(Waypost.column(x+a,z+b));
                }
                if(Math.abs(a)>2 && Math.abs(b)>2)continue;
                for(int y=1;y<=4;y++)assertNull(plan.at(a,y,b),w.toString());
            }
            for(var j:jobs)assertTrue(Math.abs(j.lx()-x)>5 || Math.abs(j.lz()-z)>5);
        }
        assertArrayEquals(new int[]{94,81,97,82},wards);
    }

    @Test void everySignNamesTheClosestOpenWindowOfEachKind(){
        var shops=new java.util.ArrayList<Lane>();
        for(int x=-888;x<=888;x+=48)for(int z=-888;z<=888;z+=48)shops.addAll(Lane.block(x,z));
        for(int x=-864;x<=864;x+=48)for(int z=-864;z<=864;z+=48){
            var w=Waypost.at(x,z);
            if(w==null)continue;
            var kinds=new HashSet<Lane.Use>();
            for(var s:Whereabouts.nearby(w)){
                assertTrue(kinds.add(s.trade()));
                assertEquals(w.ward(),s.trade().ward());
                assertEquals(s,Lane.counter(s.x(1),s.z()));
                double d=Math.hypot(s.x(1)-x,s.z()-z);
                for(var q:shops){
                    if(q.trade()==s.trade())assertTrue(d<=Math.hypot(q.x(1)-x,q.z()-z));
                }
            }
            assertEquals(4,kinds.size());
            int card=0;
            for(int i=0;i<4;i++){
                var next=Whereabouts.next(w,card);
                int index=LostMail.OFFICES.indexOf(next);
                assertEquals(w.ward(),index/4);
                assertEquals(0,card&(1<<index));
                card|=1<<index;
            }
            assertNotNull(Whereabouts.next(w,card));
        }
        assertEquals("southwest",Whereabouts.heading(-43,61));
        assertEquals("here",Whereabouts.heading(-1,1));
        assertEquals("north",Whereabouts.heading(2,-43));
    }
}
