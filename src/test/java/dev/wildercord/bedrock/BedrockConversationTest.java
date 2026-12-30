package dev.wildercord.bedrock;

import com.google.gson.JsonParser;
import dev.wildercord.bedrock.BedrockConversation.Playback;
import dev.wildercord.bedrock.BedrockConversation.Turn;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static dev.wildercord.folk.Utterance.*;
import static org.junit.jupiter.api.Assertions.*;

class BedrockConversationTest {
    private static final UUID A=new UUID(3,5),B=new UUID(3,6),ACTOR=new UUID(4,11);

    @Test void commandsNameTheExactOfferAndOnlyItsVisitorCanSpendIt(){
        var keys=new HashSet<String>();
        for(long offer:new long[]{Long.MIN_VALUE,-1,0,1,Integer.MAX_VALUE,1L<<32,Long.MAX_VALUE}){
            var t=new Turn(A,ACTOR,12,offer,3,50,4);
            assertTrue(keys.add(t.ticket()));
            assertEquals(offer,Long.parseUnsignedLong(t.ticket(),36));
            assertEquals("/wc reply "+t.ticket()+" 2",t.command(2));
            assertTrue(t.accepts(A,t.ticket(),0));
            assertTrue(t.accepts(A,t.ticket(),3));
            assertFalse(t.accepts(A,t.ticket(),4));
            assertFalse(t.accepts(A,t.ticket(),-1));
            assertFalse(t.accepts(B,t.ticket(),1));
            assertFalse(t.accepts(A,t.ticket()+"0",1));
        }
    }
    @Test void aSecondDecoderCallbackCannotCloseThePrivateTextFallback(){
        var received=new java.util.ArrayList<Integer>();
        var form=BedrockConversation.firstReply(received::add);
        form.accept(-1);
        form.accept(3);
        form.accept(0);
        assertEquals(java.util.List.of(-1),received);
        var next=BedrockConversation.firstReply(received::add);
        next.accept(2);
        next.accept(3);
        assertEquals(java.util.List.of(-1,2),received);
    }
    @Test void checkTheSpeakerEvenIfAnEntityNumberIsReusedOrTheVisitorTakesAHit(){
        var t=new Turn(A,ACTOR,12,-172,6,50,4);
        assertTrue(t.current(ACTOR,12,50,4,true));
        assertFalse(t.current(ACTOR,12,51,4,true));
        assertFalse(t.current(ACTOR,13,44,4,true));
        assertFalse(t.current(B,12,42,4,true));
        assertFalse(t.current(ACTOR,12,42,6,true));
        assertFalse(t.current(ACTOR,12,42,4,false));
    }
    @Test void everyFormButtonUsesTheSameOneBasedChoiceAsItsCommand(){
        for(int count=0;count<=6;count++){
            var t=new Turn(A,ACTOR,12,count*134L,count,50,4);
            for(int i=0;i<count;i++)assertEquals(i+1,t.button(i));
            assertEquals(0,t.button(count));
            assertEquals(-1,t.button(-1));
            assertEquals(-1,t.button(count+1));
        }
    }
    @Test void onlyTheActualStudentMetersAreExposed(){
        assertEquals("",BedrockConversation.meters(0));
        assertEquals("Food 58  Energy 18  Strength 7  Affinity 95",
            BedrockConversation.meters(1<<28|58|18<<7|7<<14|95<<21));
    }

    private static Playback take(int volume,long start,UUID actor){
        var line=Speech.all().values().iterator().next();
        return new Playback(A,new Utterance(11,actor,15,17,start,line.key(),volume),line,false);
    }
    @Test void protectPrivateAudioThroughListenerChangesAndWalls(){
        var p=take(PRIVATE,500,ACTOR);
        assertTrue(p.admits(A,15,36,true));
        assertFalse(p.admits(B,15,1,true));
        assertFalse(p.admits(A,17,1,true));
        assertFalse(p.admits(A,15,1,false));
        assertFalse(p.admits(A,15,37,true));
        assertFalse(take(STREET,500,ACTOR).admits(A,15,38,false));
        assertTrue(take(CALL,500,ACTOR).admits(A,15,291,true));
        String words=p.line().words();
        var t=new Turn(A,ACTOR,11,318,4,720,0);
        assertEquals("",p.unread(t,15,words,497));
        assertEquals(words,p.unread(new Turn(A,B,11,318,4,720,0),15,words,497));
        assertEquals(words,p.unread(t,15,words,498));
    }
    @Test void aPrivateCaptionLeavesUnvoicedDirectionsForTheSameGuestOnly(){
        for(var line:Speech.all().values()){
            var cue=new Utterance(11,ACTOR,15,17,500,line.key(),PRIVATE);
            var p=new Playback(A,cue,line,false);
            var t=new Turn(A,ACTOR,11,318,4,720,0);
            String note="Bring the string here before lunch.",page=line.words()+"  "+note;
            assertEquals(note,p.unread(t,15,page,497));
            assertEquals(page,p.unread(t,17,page,497));
            assertEquals(page,p.unread(new Turn(B,ACTOR,11,318,4,720,0),15,page,497));
            assertEquals(page,p.unread(new Turn(A,ACTOR,12,318,4,720,0),15,page,497));
            assertEquals(page,p.unread(t,15,page,496));
            assertEquals(page,p.unread(t,15,page,498));
            assertEquals(line.words()+"ish",p.unread(t,15,line.words()+"ish",497));
            assertEquals("He said "+page,p.unread(t,15,"He said "+page,497));
            assertEquals(page,take(STREET,500,ACTOR).unread(t,15,page,497));
        }
    }
    @Test void lateListenNeverRestartsAClipAndOnlyOneVoiceCanLead(){
        var street=take(STREET,500,ACTOR);
        var request=take(PRIVATE,501,B);
        assertTrue(street.available(497));
        assertTrue(street.available(500));
        assertFalse(street.available(501));
        assertFalse(street.available(496));
        assertFalse(street.mayReplace(street,498));
        assertFalse(street.mayReplace(request,498));
        assertTrue(request.mayReplace(street,498));
        assertFalse(take(QUIET,502,B).mayReplace(street,499));
        assertTrue(take(QUIET,502,ACTOR).mayReplace(street,499));
        assertTrue(take(STREET,street.end(),B).mayReplace(street,street.end()));
        assertFalse(take(STOP,500,ACTOR).available(499));
        assertTrue(street.gain()<take(CALL,500,ACTOR).gain());
    }
    @Test void closeBladeAlternatesUseTheSameMaterialOnTheBridge(){
        for(String cut:java.util.List.of("tap","glance","stop","bind","pressure")){
            int count=cut.equals("bind") || cut.equals("pressure")?2:4;
            for(int i=0;i<count;i++)
                assertEquals(BedrockConversation.substitute("yard_"+cut),
                    BedrockConversation.substitute("yard_steel_"+cut+"_"+i));
            assertNull(BedrockConversation.substitute("yard_steel_"+cut+"_"+count));
        }
        assertNull(BedrockConversation.substitute("yard_steel_piece_0"));
    }
    @Test void everyDrillAndWatchCueHasAnOptInMaterialReplacement() throws Exception {
        try(var in=getClass().getResourceAsStream("/assets/wildercord/sounds.json")){
            assertNotNull(in);
            var events=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            var covered=new HashSet<BedrockConversation.Material>();
            for(String name:events.keySet()){
                if(!name.startsWith("yard_") && !name.startsWith("duelist_")
                    && !name.equals("shield_block") && !name.equals("aura_awaken_steel"))continue;
                var material=BedrockConversation.substitute(name);
                assertNotNull(material,name);
                covered.add(material);
            }
            assertEquals(BedrockConversation.Material.values().length,covered.size());
            assertNotEquals(BedrockConversation.substitute("yard_swing"),BedrockConversation.substitute("yard_bind"));
            for(String miss:java.util.List.of("light","heavy","point"))
                assertEquals(BedrockConversation.Material.AIR,BedrockConversation.substitute("yard_pass_"+miss));
            var grazes=java.util.List.of("wood","metal","stone","soil").stream()
                .map(kind->BedrockConversation.substitute("yard_scrape_"+kind)).distinct().toList();
            assertEquals(4,grazes.size());
            assertFalse(grazes.contains(BedrockConversation.Material.HIT));
            assertNotEquals(BedrockConversation.Material.BOARD,BedrockConversation.substitute("yard_lever"));
            assertNull(BedrockConversation.substitute("generic_weather"));
            assertNull(BedrockConversation.substitute("voice_pella_cold"));
        }
    }
    @Test void allRecordingsHaveTheExactExportKeysAndRealOggPayloads() throws Exception {
        var bank=Speech.all();
        assertFalse(bank.isEmpty());
        var ids=new HashSet<String>();
        try(var in=getClass().getResourceAsStream("/assets/wildercord/sounds.json")){
            assertNotNull(in);
            var events=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var line:bank.values()){
                var cue=new Utterance(3,ACTOR,15,31,51,line.key(),STREET);
                var voice=new Playback(A,cue,line,false);
                var key=voice.sound();
                assertEquals("minecraft",key.getNamespace());
                assertEquals("wildercord."+line.event(),key.getPath());
                assertTrue(ids.add(key.getPath()),line.event());
                var event=events.getAsJsonObject(line.event());
                assertNotNull(event,line.event());
                var list=event.getAsJsonArray("sounds");
                assertEquals(1,list.size(),line.event());
                var entry=list.get(0);
                var asset=entry.isJsonObject()?entry.getAsJsonObject().get("name").getAsString():entry.getAsString();
                assertTrue(asset.startsWith("wildercord:voice/"),asset);
                String path="/assets/wildercord/sounds/"+asset.substring(11)+".ogg";
                try(var audio=getClass().getResourceAsStream(path)){
                    assertNotNull(audio,path);
                    assertArrayEquals(new byte[]{'O','g','g','S'},audio.readNBytes(4),path);
                }
            }
        }
        assertEquals(bank.size(),ids.size());
    }
}
