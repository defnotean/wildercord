package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.world.sites.oathhold.HighLetters.*;
import static dev.wildercord.world.sites.oathhold.LostMail.*;
import static org.junit.jupiter.api.Assertions.*;

class LoftPostTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everySignatureStillHasItsOwnRoofAndTwoDoors(){
        var names=new java.util.HashSet<String>();
        var birds=new java.util.HashSet<String>();
        var kinds=new java.util.HashSet<String>();
        for(var h:OFFICES){
            var actual=h.address().house();
            assertTrue(actual.attic());
            assertEquals(h.top(),actual.top());
            assertEquals(h.turn(),actual.turn());
            int cx=48*Math.floorDiv(h.x(),48)+24,cz=48*Math.floorDiv(h.z(),48)+24;
            assertFalse(OathholdOrigin.overlapsMajorFeature(cx-20,cz-20,cx+20,cz+20));
            var b=WardPlan.at(cx-20,cz-20);
            var link=GalleryLink.forBlock(b,WardStreets.addresses(b));
            assertNotNull(link);
            assertEquals(h.z()-2*h.turn(),link.z());
            assertTrue(h.page().length()<=198);
            assertTrue(names.add(h.writer()));
            assertTrue(birds.add(h.bird()));
            assertTrue(kinds.add(actual.theme()+"/"+actual.roof()));
        }
        assertEquals(16,kinds.size());
    }

    @Test void climbAndTurnOutsideTheWindow(){
        assertEquals(new PostFlight(0,0,0),PostFlight.at(-1));
        assertEquals(0,PostFlight.at(PostFlight.END).out(),1e-8);
        var prev=PostFlight.at(0);
        for(int j=1;j<396;j++){
            double t=j*.25;
            var at=PostFlight.at(t);
            if(at.out()>=1.61 && at.out()<4.86){
                assertEquals(0,at.along(),.001);
                assertEquals(1.14,at.height(),.001);
            }
            assertTrue(at.out()<10 && Math.abs(at.along())<9 && at.height()<21);
            assertTrue(Math.abs(at.out()-prev.out())<.26 && Math.abs(at.height()-prev.height())<.32
                && Math.abs(at.along()-prev.along())<.34);
            assertTrue(Double.isFinite(at.heading(t)) && Math.abs(at.climb(t))<=.81);
            prev=at;
        }
    }

    @Test void fourIndependentRoundsAndFourDistinctJourneys(){
        int card=0;
        for(int ward:new int[]{3,0,2,1}){
            for(int bit:new int[]{1,0,3,2}){
                int i=ward*4+bit;
                for(int j=0;j<4;j++)assertEquals(card,receive(card,4*ward+j,true));
                card=receive(card,i,false);
                assertEquals(card,receive(card,i,false));
                var stops=new java.util.HashSet<Integer>();
                int next=i;
                for(int k=0;k<4;k++){
                    assertTrue(stops.add(next/4));
                    next=destination(next);
                }
                assertEquals(i,next);
            }
            assertFalse(delivered(card,ward));
            assertEquals(4,read(card,ward));
            for(int i=0;i<4;i++){
                int answer=receive(card,4*ward+i,true);
                assertEquals(PUZZLES.get(ward).recipient()==i,delivered(answer,ward));
            }
            card=receive(card,4*ward+PUZZLES.get(ward).recipient(),true);
            for(int j=0;j<4;j++)assertEquals(card,receive(card,4*ward+j,true));
            assertTrue(delivered(card,ward));
        }
        assertTrue(complete(card));
    }
}
