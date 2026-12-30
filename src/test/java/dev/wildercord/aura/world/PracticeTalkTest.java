package dev.wildercord.aura.world;

import dev.wildercord.folk.Speech;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.ExchangeRead.*;
import static dev.wildercord.aura.world.MastersRules.*;
import static org.junit.jupiter.api.Assertions.*;

class PracticeTalkTest {
    @Test void neverGiveTheTurnToAPupilWhoDidNotHearTheWholeAnswer(){
        var lead=PracticeVoice.read(GALE,14,"press","one");
        var back=PracticeVoice.read(GALE,15,"space","two");
        var end=PracticeVoice.read(GALE,14,"step","three");
        var review=new PracticeTalk(null,null,101,lead,back,end,true,true);
        assertFalse(review.heard(4,2));
        assertFalse(review.heard(1,2));
        assertFalse(review.heard(5,0));
        assertTrue(review.heard(5,2));
        assertNotEquals(lead.ticks(),back.ticks());
        assertEquals(101+lead.ticks()+back.ticks()+end.ticks(),review.end());
        for(int i=0;i<=2;i++){
            int count=review.line(i).ticks();
            var clip=Speech.get(review.line(i).key());
            assertNotNull(clip);
            assertEquals(clip.ticks()+9,count);
            assertEquals(i,review.phase(review.until(i)-count));
            assertEquals(i,review.phase(review.until(i)-1));
            assertEquals(clip.words(),review.line(i).words());
        }
        var empty=PracticeVoice.read(GALE,14,"yes","");
        var invitation=new PracticeTalk(null,null,5,lead,back,empty,true,false);
        assertEquals(5+lead.ticks()+back.ticks(),invitation.end());
        assertEquals(1,invitation.phase(invitation.end()-1));
        assertTrue(invitation.heard(1,2));
        assertFalse(invitation.heard(1,0));
    }

    @Test void answerTheQuestionOnlyWhenTheWinnerAskedAboutAnInjury(){
        assertEquals("rise",PracticeTalk.cue(Turn.RISE,true,0));
        assertEquals("stand",PracticeTalk.cue(Turn.RISE,true,1));
        assertEquals("low",PracticeTalk.cue(Turn.RISE,false,0));
        assertEquals("thumb",PracticeTalk.cue(Turn.RISE,false,1));
        assertEquals("bend",PracticeTalk.cue(Turn.RISE,false,2));
    }

    @Test void eachSchoolAndSeatOwnTheirVoice(){
        var entries=new HashSet<String>();
        var keys=new HashSet<String>();
        for(String key:"ask bold guard yes friend dare hurt wary tired respect".split(" "))keys.add(key);
        for(var turn:Turn.values()){
            if(turn==Turn.UNDECIDED)continue;
            for(int i=0;i<(turn==Turn.RESET?2:3);i++){
                keys.add(PracticeTalk.cue(turn,true,i));
                keys.add(PracticeTalk.cue(turn,false,i));
            }
        }
        assertEquals(36,keys.size());
        for(int seat:new int[]{12,14,15})for(var key:keys){
            var line=PracticeVoice.read(GALE,seat,key,"Unrecorded");
            assertTrue(line.spoken(),key);
            assertTrue(PracticeVoice.belongs(GALE,seat,line.key()));
            assertFalse(PracticeVoice.belongs(GALE,seat^1,line.key()));
            assertFalse(PracticeVoice.belongs(EMBER,seat,line.key()));
            assertTrue(entries.add(line.key()));
        }
        assertEquals("Older words",PracticeVoice.read(GALE,13,"missing","Older words").words());
        assertEquals(64,PracticeVoice.read(GALE,13,"missing","Older words").ticks());
        assertFalse(PracticeVoice.read(GALE,14,"missing","Older words").spoken());
        assertFalse(PracticeVoice.belongs(GALE,14,"yard_gale_140/step"));
        assertFalse(PracticeVoice.belongs(GALE,13,"cuff/alone"));
        assertFalse(PracticeVoice.belongs(GALE,4,"yard_gale_4/guard"));
    }

    private Student pupil(int rest,int trust,int hurt){
        return new Student(50,rest,75,71,46,62,trust,17,0,false,hurt);
    }
    @Test void fearFatigueAndInjuryStillHaveSeparateBoundaries(){
        assertEquals("friend",PracticeTalk.answer(pupil(67,63,0)));
        assertEquals("yes",PracticeTalk.answer(pupil(67,3,0)));
        assertEquals("hurt",PracticeTalk.answer(pupil(67,63,28)));
        assertEquals("wary",PracticeTalk.answer(pupil(67,-28,0)));
        assertEquals("tired",PracticeTalk.answer(pupil(21,63,0)));
        assertEquals("ask",PracticeTalk.invite(pupil(67,0,0)));
    }
}
