package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.oathhold.SillFolk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeakingPoseTest {
    @Test void everyPhoneDrivesOnlyItsOwnActorAtNormalAndSlowSpeed(){
        int closures=0,frames=0;
        for(var line:Speech.all().values()){
            int role=line.key().startsWith("esme")?12:line.key().startsWith("hua")?11:10;
            var maker=SillFolk.get(role);
            for(int ms=-30;ms<=line.duration()+90;ms+=13){
                var active=SpeakingPose.frame(line,ms,true,17,-11,role);
                var student=SpeakingPose.frame(line,ms,false,-23,24,role+1);
                assertEquals(line.mouth(ms),active.mouth());
                assertEquals(Speech.Mouth.CLOSED,student.mouth());
                if(ms<0 || ms>=line.duration())assertEquals(0,active.mouth().open());
                if(ms%39==0){
                    var body=LampHands.at(maker,ms*.02,35,.94F,false,.74,.214).perform(active,1);
                    for(var q:body.joints().values())assertTrue(q.isFinite());
                    for(int side:new int[]{1,-1}){
                        var at=body.spine().transform(new org.joml.Vector3f(6.25F*side,9.85F,.12F)).add(0,11.4F+body.lift(),0);
                        assertTrue(at.distance(body.hand(side))<8.692);
                    }
                }
                if(active.mouth().open()==0)closures++;
                frames++;
            }
        }
        assertTrue(closures>370 && frames>7400);
    }
    @Test void sleeveTugAndWorriedListenerUseTheRealPause(){
        var finger=Speech.get("hua/finger");
        assertNotNull(finger);
        var face=SpeakingPose.frame(finger,863,true,0,0,11);
        assertTrue(face.aside()>.78 && face.worry()>.48 && face.joy()>.55);
        assertEquals(Speech.Mouth.CLOSED,face.mouth());
        assertEquals(SpeakingPose.Action.COVER,face.action());
        assertEquals(SpeakingPose.Action.LISTEN,SpeakingPose.frame(finger,2481,false,0,0,12).action());
        var late=SpeakingPose.frame(finger,2813,true,0,0,11);
        assertTrue(late.worry()>face.worry() && late.joy()<.04);
    }
}
