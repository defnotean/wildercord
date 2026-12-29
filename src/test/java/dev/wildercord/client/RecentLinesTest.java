package dev.wildercord.client;

import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecentLinesTest {
    private static final UUID HUA=new UUID(1,2),OTHER=new UUID(3,4);
    private static final Speech.Line VOICE=Speech.get("hua/finger");
    private static Utterance cue(UUID actor,long time,int volume){
        return new Utterance(6,actor,7,-1,time,VOICE.key(),volume);
    }
    private static void menu(RecentLines log,long stamp){
        log.text(HUA,stamp,Component.literal("Hua at the sill"),Component.literal(VOICE.words()));
    }
    @Test void oneVisitCanReadTheVoiceButItsNeighbourCannot(){
        var a=new RecentLines();
        var b=new RecentLines();
        var turn=cue(HUA,40,Utterance.PRIVATE);
        for(int i=0;i<80;i++){
            a.voice(turn,7,VOICE,"Hua");
            b.voice(turn,8,VOICE,"Hua");
        }
        assertEquals(1,a.read().size());
        assertEquals("Hua   "+VOICE.words(),a.read().getFirst().getString());
        assertTrue(b.read().isEmpty());
        b.voice(cue(HUA,41,Utterance.STOP),7,VOICE,"Hua");
        b.voice(turn,7,Speech.get("esme/thumb"),"Esme");
        assertTrue(b.read().isEmpty());
    }
    @Test void theSameMenuAndSpokenLineAppearOnlyOnceInEitherOrder(){
        for(boolean textFirst:new boolean[]{false,true}){
            var log=new RecentLines();
            if(textFirst)menu(log,37);
            log.voice(cue(HUA,40,Utterance.PRIVATE),7,VOICE,"Hua");
            if(!textFirst)menu(log,42);
            assertEquals(1,log.read().size());
            assertTrue(log.read().getFirst().getString().startsWith("Hua at the sill"));
            log.voice(cue(OTHER,40,Utterance.STREET),7,VOICE,"Hua");
            log.voice(cue(HUA,400,Utterance.PRIVATE),7,VOICE,"Hua");
            assertEquals(3,log.read().size());
        }
    }
    @Test void stowingAPrivateReplyKeepsItsDirectionsButDoesNotRepeatTheVoice(){
        for(var separator:new String[]{" ","  ","\n"})for(boolean menuFirst:new boolean[]{true,false}){
            var log=new RecentLines();
            String page=VOICE.words()+separator+"Ask at the east window.";
            var cue=cue(HUA,40,Utterance.PRIVATE);
            if(!menuFirst)log.voice(cue,7,VOICE,"Hua");
            log.text(HUA,37,Component.literal("Hua at the sill"),Component.literal(page));
            if(menuFirst)log.voice(cue,7,VOICE,"Hua");
            assertEquals(1,log.read().size());
            assertEquals("Hua at the sill   "+page,log.read().getFirst().getString());
            log.voice(cue(HUA,400,Utterance.PRIVATE),7,VOICE,"Hua");
            assertEquals(2,log.read().size());
        }
    }
    @Test void aQuotationOrAnUnrelatedWordIsNotADuplicate(){
        for(var page:new String[]{"He said "+VOICE.words(),VOICE.words()+"ish","A different direction."}){
            var log=new RecentLines();
            log.text(HUA,37,Component.literal("Hua at the sill"),Component.literal(page));
            log.voice(cue(HUA,40,Utterance.PRIVATE),7,VOICE,"Hua");
            assertEquals(2,log.read().size());
        }
    }
    @Test void theRecordIsBoundedAndClearedWhenTheSessionEnds(){
        var log=new RecentLines();
        for(int i=0;i<36;i++)log.text(null,i,Component.literal("You"),Component.literal("Answer "+i));
        var snapshot=log.read();
        assertEquals(24,snapshot.size());
        assertTrue(snapshot.getFirst().getString().endsWith("Answer 12"));
        assertTrue(snapshot.getLast().getString().endsWith("Answer 35"));
        assertThrows(UnsupportedOperationException.class,snapshot::clear);
        log.clear();
        assertTrue(log.read().isEmpty());
    }
}
