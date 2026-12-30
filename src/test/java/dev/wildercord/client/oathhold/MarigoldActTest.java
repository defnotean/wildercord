package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarigoldActTest {
    private static SpeakingPose at(String key,int moment,boolean lead,int actor){
        var line=new Speech.Line(key,"Marigold","festival","...","quiet",4000,
            List.of(new Speech.Phone("AA",100,3900,Speech.Shape.OPEN)),List.of(new Speech.Rest(3000,3370)));
        return SpeakingPose.frame(line,moment,lead,17,6,actor);
    }
    @Test void takingAMomentBeforeAnswering(){
        var lost=at("elva/last",1716,true,4);
        var away=at("elva/away",2290,true,4);
        var peace=at("elva/peace",3580,true,4);
        assertTrue(lost.worry()>.8 && lost.down()<-.4);
        assertTrue(away.anger()>.42 && away.joy()<0);
        assertTrue(peace.joy()>.68 && peace.worry()<.21);
        assertTrue(lost.mouth().open()>.9);
        assertEquals(Speech.Mouth.CLOSED,at("elva/away",3211,true,4).mouth());
    }
    @Test void theWitnessReactsToTheDiscoveryBeforeTakingTheFloor(){
        var friend=at("elva/last",2170,false,3);
        var remi=at("elva/last",2170,false,5);
        assertNotEquals(friend.response(),remi.response());
        assertTrue(remi.worry()>friend.worry());
        assertEquals(Speech.Mouth.CLOSED,remi.mouth());
        var asks=at("remi/steady",2630,false,4);
        assertTrue(asks.worry()>.7);
        assertEquals(Speech.Mouth.CLOSED,asks.mouth());
    }
    @Test void aPatientInvitationAndAWelcomeBack(){
        var wait=at("remi/wait",1630,true,5);
        assertTrue(at("remi/again",1130,true,5).joy()>wait.joy()+.52);
        assertTrue(wait.down()<-.48);
        assertEquals(SpeakingPose.Action.SHOW,at("kavi/cuff",1224,true,3).action());
    }
}
