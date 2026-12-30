package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.MoonLine.*;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.KAVI;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.ELVA;
import static org.junit.jupiter.api.Assertions.*;

class LittleMoonTest {
    @Test void onlySomeonePresentCanRecogniseTheCut(){
        for(int wear=0;wear<=3;wear++)for(boolean group:List.of(true,false)){
            var roles=new HashSet<Mummer>();
            int count=wear==0?(group?10:5):group?6:4;
            for(int i=0;i<count;i++){
                var words=MoonRound.line(wear,group,i);
                assertNotNull(words);
                roles.add(words.role);
                if(wear==0 && i<4){
                    var pair=MasqueLines.between(KAVI);
                    assertEquals(pair.words(i),words.words);
                    assertEquals(pair.key(i),words.sound());
                }
            }
            assertNull(MoonRound.line(wear,group,count));
            assertTrue(roles.contains(ELVA) && roles.contains(KAVI));
            assertEquals(group,roles.contains(DancersBow.REMI));
        }
        assertSame(SAFE,MoonRound.line(0,false,4));
        assertSame(STEADY,MoonRound.line(0,true,6));
        assertSame(SEAT,MoonRound.line(3,true,5));
    }
    @Test void matchWordsAndSpeakersAndDoNotCrossCastThePrivateReply(){
        var keys=new HashSet<String>();
        for(var line:MoonLine.values()){
            assertTrue(keys.add(line.voice),line.voice);
            for(var role:Mummer.ALL)assertEquals(line.role==role,MasqueTalk.voice(role,line.voice),line.voice);
            var audio=Speech.get(line.voice);
            if(audio!=null){
                assertEquals(line.role.title(),audio.speaker());
                assertEquals(line.words,audio.words());
                assertEquals(line.voice,line.sound());
            }
        }
        var original=MasqueLines.between(Mummer.of(-1,1));
        assertEquals(TOW.words,original.words(1));
        assertEquals(LOOSE.words,original.words(3));
    }
    @Test void aSharedFinishHasOneRestTimeButUnrelatedBreaksStayIndividual(){
        var k=new java.util.UUID(0,49);
        var r=new java.util.UUID(0,92);
        var e=new java.util.UUID(281352,15211);
        assertEquals(MoonRound.next(1371,true,e,k),MoonRound.next(1371,true,e,r));
        assertEquals(43,MoonRound.next(1371,false,e,r)-MoonRound.next(1371,false,e,k));
        assertNotEquals(MoonRound.next(1371,true,e,k),MoonRound.next(1371,true,k,k));
    }
    @Test void aBlockedMeetingAMissedAlignmentAndTheClockSeam(){
        var a=new Vec3(-55.5,170,628.5);
        var b=a.add(4,0,0);
        var x=CuffStep.stop(a,KAVI);
        var y=CuffStep.stop(b,ELVA);
        assertTrue(CuffStep.placed(x,a,KAVI,270) && CuffStep.placed(y,b,ELVA,-270));
        assertTrue(CuffStep.close(x,-90,y,90));
        assertFalse(CuffStep.close(x,-90,y.add(.092,0,0),90));
        assertFalse(CuffStep.close(x,-91,y,98));
        assertFalse(CuffStep.placed(a,a,KAVI,-90));
        assertFalse(CuffStep.placed(x,a,KAVI,-76));
        for(long first:new long[]{0,1048571,153017284L}){
            int giver=CuffStep.mark(true,first);
            int receiver=CuffStep.mark(false,first);
            assertTrue(giver<(1<<24));
            assertTrue(CuffStep.holding(giver));assertFalse(CuffStep.holding(receiver));
            assertEquals(0,CuffStep.reach(giver,first-2));
            assertEquals(1,CuffStep.reach(giver,first+22));
            assertEquals(1,CuffStep.reach(receiver,first+22));
            assertEquals(0,CuffStep.reach(receiver,first+45));
            assertEquals(0,CuffStep.reach(2,first+23));
        }
        double total=0;
        for(int i=-1;i<=CuffStep.SPIN;i++){
            float step=CuffStep.sweep(i);
            assertTrue(step>=0 && step<11);
            total+=step;
        }
        assertEquals(360,total,.001);
    }
}
