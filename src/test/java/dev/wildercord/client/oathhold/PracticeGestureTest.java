package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SwordMesh;
import dev.wildercord.client.auraworld.PracticeSteel;
import dev.wildercord.folk.Speech;
import java.util.HashSet;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PracticeGestureTest {
    @Test void onlyTheSpeakerArticulatesAndOnlyTheDemonstratorLiftsThePoint(){
        var line=Speech.get("yard_gale_14/wrist");
        boolean lips=false,show=false,look=false;
        for(int ms=0;ms<line.duration();ms+=17){
            var ringer=SpeakingPose.frame(line,ms,true,14,4,14);
            var guard=SpeakingPose.frame(line,ms,false,-18,-4,15);
            assertEquals(Speech.Mouth.CLOSED,guard.mouth());
            assertEquals(line.mouth(ms),ringer.mouth());
            assertEquals(0,PracticeGesture.show(guard));
            assertTrue(PracticeGesture.aim(guard,15,1).x>5);
            lips|=ringer.mouth().open()>.27;
            show|=PracticeGesture.show(ringer)>.79;
            look|=guard.down()<-.62;
        }
        assertTrue(lips && show && look);
        var rest=PracticeGesture.waitForPartner(12,216);
        assertEquals(Speech.Mouth.CLOSED,rest.mouth());
        assertEquals(0,PracticeGesture.show(rest));
        var no=Speech.get("yard_gale_15/wary");
        var away=SpeakingPose.frame(no,no.duration()/2,true,-9,0,15);
        assertTrue(away.roll()<0 && away.worry()>.24 && away.anger()>.24);
    }

    @Test void gradedBladesStayInThePalmOnTheOutside(){
        for(int school=0;school<MastersRules.SCHOOLS;school++)for(int grade=0;grade<4;grade++){
            var blade=SwordMesh.practice(school,grade);
            for(int seat=12;seat<16;seat++)for(int i=0;i<=20;i++){
                var wrist=new Matrix4f().translation(6.1F,14.6F+i*.18F,-2.22F).rotateZ(.63F);
                var grip=blade.contact(PracticeSteel.lowered(wrist,seat,i/20F));
                assertEquals(wrist.m30(),grip.m30(),.0001);
                assertEquals(wrist.m31(),grip.m31(),.0001);
                assertEquals(wrist.m32(),grip.m32(),.0001);
                assertTrue(grip.m20()<-.44F);
                assertTrue(grip.isFinite());
                assertTrue(blade.lowest(grip)>-.02F);
            }
        }
    }

    @Test void theBellRingerKeepsTheColoursOfHerOwnAtlas(){
        var gale=PracticeInk.on(MastersRules.GALE,14);
        assertEquals(0xaf5c3d,gale.skin());
        assertEquals(0x325021,gale.eye());
        var tones=new HashSet<Integer>();
        for(int school=0;school<MastersRules.SCHOOLS;school++){
            for(int seat=12;seat<16;seat++)tones.add(PracticeInk.on(school,seat).skin());
        }
        assertTrue(tones.size()>=7);
    }
}
