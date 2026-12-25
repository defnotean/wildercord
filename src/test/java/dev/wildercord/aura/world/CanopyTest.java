package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Arrays;
import static dev.wildercord.aura.world.SerpentRules.*;
import static org.junit.jupiter.api.Assertions.*;

class CanopyTest {
    @Test void eachSeasonHasItsOwnCrownAndTells() {
        var names=new HashSet<String>();
        var rested=new long[32];
        Arrays.fill(rested,10000);
        int contacts=0;
        for(int i=0;i<PICKS.length;i++){
            int m=PICKS[i];
            if(m<ARBOR)continue;
            for(boolean wet:new boolean[]{false,true}){
                var form=Canopy.of(m,wet);
                assertNotNull(form);
                assertTrue(names.add(form.clip()));
                assertSame(form,Canopy.of(m,form.contact(0)));
                assertTrue(SerpentRules.weights(6,false,rested,wet)[i]>0);
                assertEquals(0,SerpentRules.weights(6,false,new long[32],wet)[i]);
                for(var beat:form.beats()){
                    assertTrue(beat.warning()>=14);
                    assertNotNull(beat.omen());
                    contacts++;
                }
            }
        }
        assertEquals(10,names.size());
        assertEquals(25,contacts);
        assertNull(Canopy.of(STRIKE,0));
    }

    @Test void headToGroundAtEveryHalfTick() {
        var forms=new HashSet<String>();
        for(int m=ARBOR;m<=ORCHID;m++)for(boolean wet:new boolean[]{false,true}){
            var form=Canopy.of(m,wet);
            int tell=form.contact(0);
            double[][] first=SerpentSpine.canopy(m,6,tell);
            if(!wet)forms.add(Arrays.deepToString(first));
            for(float el=0;el<form.duration();el+=.5F){
                var pose=SerpentSpine.pose(m,el,tell,1);
                var head=SerpentSpine.neck(pose.neck());
                var rest=SerpentSpine.canopy(m,el,tell);
                String what=form.clip()+" at "+el;
                assertTrue(pose.jaw()>=0 && pose.jaw()<=1,what);
                assertEquals(SerpentSpine.JOINTS,head.length+rest.length-1);
                assertArrayEquals(head[head.length-1],rest[0],.0001,what);
                for(int i=1;i<head.length;i++){
                    var spacing=SerpentSpine.distance(head[i-1],head[i]);
                    assertTrue(spacing>.52 && spacing<.97,what+" neck "+spacing);
                }
                for(int i=1;i<rest.length;i++){
                    double spacing=SerpentSpine.distance(rest[i-1],rest[i]);
                    assertTrue(rest[i][1]>.2,what+" underground");
                    assertTrue(spacing>.46 && spacing<.752,what+" tail "+spacing);
                }
            }
        }
        assertEquals(5,forms.size());
    }

    @Test void marksNeverFallAfterTheSwingIncludingFollowups() {
        assertTrue(STRIKE_LOCK<STRIKE_CHAIN_TELL);
        assertTrue(LUNGE_LOCK<LUNGE_TELL*3/4);
        assertTrue(ROOT_LOCK<ROOT_TELL*3/4);
        assertTrue(TAIL_LOCK<TAIL_TELL*3/4);
        assertTrue(CONSTRICT_LOCK<CONSTRICT_TELL*3/4);
    }
}
