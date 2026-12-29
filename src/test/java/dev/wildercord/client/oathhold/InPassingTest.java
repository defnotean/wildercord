package dev.wildercord.client.oathhold;

import dev.wildercord.client.ReadingArea;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InPassingTest {
    @Test void makeRoomForWrappedLeadsAndAccessibilitySpacing(){
        assertEquals(52,InPassing.room(0,1,0));
        assertEquals(82,InPassing.room(4,1,0));
        assertEquals(73,InPassing.room(3,.5,1));
        for(int i=1;i<=12;i++)for(double scale:new double[]{.25,.65,1})for(double gap:new double[]{0,.1,.5,1})
            assertTrue(InPassing.room(i,scale,gap)>=40+9*i*scale*(1+gap));
    }
    @Test void spokenAndWrittenWarningsLeaveTheReticleAndSubtitlesClear(){
        int cases=0;
        for(int width:new int[]{320,400,427,640,844,1260})
        for(int height:new int[]{240,270,360,540,720})
        for(int bottom:new int[]{52,74,82,106,130,160})
        for(int extent:new int[]{6,85,192,344,622,2092})
        for(float scale:new float[]{1,1.25F})
        for(boolean spoken:new boolean[]{false,true}){
            var plate=InPassing.fit(width,height,bottom,extent,scale,spoken);
            assertTrue(plate.width()<=width-24);
            assertTrue(plate.wrap()*scale+14<=plate.width());
            assertTrue(plate.step()>=scale*10);
            for(int count=1;count<=plate.rows();count++){
                int y=plate.top(count),end=y+plate.height(count);
                assertTrue(y>=6 && end<=height-bottom);
                assertTrue(end<=height/2-6 || y>=height/2+6);
                assertTrue(plate.height(count)<=height/4);
                cases++;
            }
        }
        assertTrue(cases>13000);
    }
    @Test void stackedToolsAndClashingSwordsCannotCoverAWarning(){
        int visible=0;
        for(int width:new int[]{162,208,320,427,640,844})
        for(int height:new int[]{240,270,360,540})
        for(int pad:new int[]{76,106,118,151,190,242})
        for(int guard:new int[]{7,33,58})for(float scale:new float[]{1,1.25F})
        for(boolean spoken:new boolean[]{false,true}){
            var area=new ReadingArea(width,height-pad,height/2-guard,height/2+guard);
            var cap=InPassing.fit(area,height,900,scale,spoken);
            if(cap.width()==0){
                assertTrue(area.bottom()<14+cap.step());
                continue;
            }
            assertTrue(cap.left()>=0 && cap.left()+cap.width()<=width);
            assertTrue(cap.wrap()>72);
            for(int n=1;n<=cap.rows();n++){
                int y=cap.top(n),end=y+cap.height(n);
                assertTrue(y>=6 && end<=area.bottom());
                assertTrue(y>=area.below() || end<=area.above());
                visible++;
            }
        }
        assertTrue(visible>3500);
    }
    @Test void aLongTranslationReachesEveryLineAndStopsOnTheLastPage(){
        var plate=InPassing.fit(320,240,74,1879,1.25F,true);
        assertEquals(2,plate.rows());
        assertEquals(132,plate.top(2));
        for(int n=1;n<=30;n++){
            var shown=new boolean[n];
            for(int tick=-24;tick<=156;tick++){
                int i=plate.first(n,tick,156);
                assertTrue(i>=0 && i<n);
                for(int j=i;j<Math.min(n,i+plate.rows());j++)shown[j]=true;
            }
            for(boolean found:shown)assertTrue(found);
            assertEquals((n-1)/plate.rows()*plate.rows(),plate.first(n,900,156));
        }
    }
    private Utterance cue(int id,int listener,long time,int volume){
        return new Utterance(id,new UUID(id,1),listener,-1,time,"hua/want",volume);
    }
    @Test void aPrivateAnswerCannotBeDisplacedBySomeoneBrushingPast(){
        var mine=cue(7,2,21,Utterance.PRIVATE);
        var theirs=cue(8,3,20,Utterance.PRIVATE);
        var call=cue(9,2,20,Utterance.CALL);
        var passer=cue(10,11,20,Utterance.STREET);
        for(int shown:new int[]{-1,7,8,9,10})for(double d:new double[]{0,.1,.99,2,5}){
            assertTrue(StreetVoices.leads(mine,35,passer,d,2,shown));
            assertTrue(StreetVoices.leads(call,85,passer,d,2,shown));
            assertFalse(StreetVoices.leads(passer,d,mine,35,2,shown));
            assertFalse(StreetVoices.leads(call,d,mine,35,2,shown));
            assertFalse(StreetVoices.leads(theirs,d,null,0,2,shown));
            assertFalse(StreetVoices.leads(theirs,d,passer,13,2,shown));
            assertTrue(StreetVoices.leads(mine,35,cue(12,2,19,Utterance.PRIVATE),d,2,shown));
        }
    }
    @Test void walkingPartnersKeepTheirLineWhenTheirDistancesNearlyMatch(){
        var first=cue(7,8,15,Utterance.STREET);
        var second=cue(8,7,20,Utterance.STREET);
        assertTrue(StreetVoices.leads(first,4,second,4,3,-1));
        assertFalse(StreetVoices.leads(second,4,first,4,3,-1));
        assertFalse(StreetVoices.leads(second,3.9,first,4,3,7));
        assertTrue(StreetVoices.leads(first,4,second,3.9,3,7));
        assertTrue(StreetVoices.leads(second,2,first,4,3,7));
    }
    @Test void neverLogAnUnseenPageFromAnInterruptedOrLateLine(){
        var complete=new InPassing.Reading();
        for(int frame=0;frame<30;frame++)assertFalse(complete.completed(184,0,2,3));
        assertTrue(complete.completed(184,2,3,3));
        assertFalse(complete.completed(184,2,3,3));
        var late=new InPassing.Reading();
        assertFalse(late.completed(184,2,3,3));
        var interrupted=new InPassing.Reading();
        assertFalse(interrupted.completed(184,0,2,6));
        assertFalse(interrupted.completed(184,4,6,6));
        assertFalse(interrupted.completed(322,2,3,3));
        assertTrue(interrupted.completed(322,0,3,3));
    }
}
