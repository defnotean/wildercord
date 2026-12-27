package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.FoldRace.*;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;

class FoldRaceTest {
    private final BlockPos h=new BlockPos(-2840,68,9000);

    @Test void everyRouteCanBeWonWithWalkingAndHasARealOpponent(){
        for(var g:Season.PORTS)for(int day=0;day<16;day++){
            var run=new FoldRace(h,g.ordinal(),479,day,0);
            assertEquals(g,run.gate());
            assertEquals(0,run.age(479));
            assertEquals(NEAR,run.distance(READY),.0001);
            assertEquals(NEAR,run.distance(run.finish()),.0001);
            assertEquals(FAR,run.distance((run.cross(3)+run.cross(4))*.5),.001);
            int[] stationary=new int[3];
            for(int j=0;j<8;j++){
                int k=run.cross(j);
                assertEquals(j,run.due(k-.01));
                assertEquals(j+1,run.due(k));
                assertEquals(run.v(j),run.distance(k),.00001);
                assertTrue(k-(j==0?READY:run.cross(j-1))>=34);
                double steer=run.u(j);
                assertEquals(steer,run.helm(h.getX()+g.x+.5+steer*g.face),.000001);
                assertTrue(run.clear(j,steer+RADIUS-.013));
                assertFalse(run.clear(j,steer-RADIUS-.001));
                assertEquals(run.rivalClear(j),run.clear(j,run.otherU(k)));
                assertTrue(PaperFleet.caption(run,k).length()<88);
                stationary[run.target(j)+1]++;
                run=run.score(j,steer).score(j,steer);
                assertEquals(j+1,run.score());
            }
            for(int count:stationary)assertTrue(count<WIN);
            assertEquals(5,run.otherScore(run.finish()));
            assertEquals(END,run.due(run.finish()));
        }
    }
    @Test void theFourSailsAndAnInscriptionOnlyPayOnce(){
        int bits=0;
        for(var g:Season.PORTS){
            int zero=enter(bits,g,0);
            assertTrue(tried(zero,g));
            assertEquals(bits,enter(bits,g,-1));
            assertEquals(bits,enter(bits,g,9));
            int draw=enter(zero,g,5);
            assertEquals(0,credit(bits,draw,g));
            assertEquals(enter(draw,g,0),draw);
            assertEquals(draw,inscription(draw,true,5));
            int win=enter(draw,g,6),all=enter(win,g,8);
            assertEquals(100,credit(draw,win,g));
            assertEquals(50,credit(win,all,g));
            assertEquals(150,credit(draw,all,g));
            assertEquals(0,credit(all,enter(all,g,8),g));
            assertEquals(all,enter(all,g,3));
            bits=all;
        }
        assertEquals(4,wins(bits));
        assertEquals(4,gilded(bits));
        assertEquals(27,survivors(bits));
        assertEquals(bits,inscription(bits,false,5));
        assertEquals(bits,inscription(bits,true,6));
        int counts=inscription(bits,true,5);
        assertEquals(bits|COUNTED,counts);
        for(int n:new int[]{6,7}){
            int chosen=inscription(counts,true,n);
            assertEquals(counts|(n==6?LIGHTS:RESCUE),chosen);
            assertEquals(chosen,inscription(chosen,true,13-n));
            assertEquals(4,wins(chosen));
        }
    }
}
