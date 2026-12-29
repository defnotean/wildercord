package dev.wildercord.trials;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrialSoundTest {
    @Test void everyRotationHasOneDistinctWarningThenOneNotePerRealRelease() {
        var clips=new HashSet<String>();
        var openings=new HashSet<String>();
        int count=0;
        for(var score:TrialScore.values()) for(int slot=2;slot<=8;slot++) {
            var pattern=score.pattern(slot);
            if(pattern==null) continue;
            var id=pattern.clip();
            assertTrue(clips.add(id),id);
            var notes=TrialSound.FIELDS.get(id);
            assertNotNull(notes,id);
            assertTrue(openings.add(notes.getFirst()),"Repeated opener "+id);
            assertEquals(pattern.beats().size()+1,notes.size(),id);
            assertEquals(notes.size(),new HashSet<>(notes).size(),id);
            count+=pattern.beats().size();
        }
        assertEquals(TrialSound.FIELDS.keySet(),clips);
        assertEquals(13,clips.size());
        assertEquals(32,count);
    }

    @Test void laneSweepsAndFissuresResonateAlongTheActualBearing() {
        Vec3 mark=new Vec3(-17,63,23),east=new Vec3(1,0,0);
        var lanes=TrialScore.KHARVOK.pattern(6).beats();
        var left=new StrikeCue(mark,east,lanes.get(0).field());
        var right=new StrikeCue(mark,east,lanes.get(1).field());
        assertEquals(0,TrialSound.source(left).distanceTo(mark.add(5.5,.86,-1.86)),1.e-8);
        assertEquals(0,TrialSound.source(right).distanceTo(mark.add(7,.86,1.86)),1.e-8);
        var crack=new StrikeCue(mark,east,TrialStroke.CRACK);
        assertEquals(0,TrialSound.source(crack).distanceTo(mark.add(2.32,.14,0)),1.e-8);
    }

    @Test void floorScissorsAndHighThreadKeepTheirElevationEvenIfTheCasterMoves() {
        Vec3 mark=new Vec3(17,80,-31),bearing=new Vec3(.8,0,-.6);
        var cage=TrialScore.NYXARA.pattern(7).beats();
        double[] heights={.86,1.57,.14};
        for(int i=0;i<cage.size();i++) {
            var cue=new StrikeCue(mark,bearing,cage.get(i).field());
            assertEquals(mark.add(0,heights[i],0),TrialSound.source(cue));
        }
        var rings=StrikeField.draw().circle(3,4,2).circle(0,0,1).build();
        var cue=new StrikeCue(mark,bearing,rings);
        assertEquals(cue.point(3,4,.86),TrialSound.source(cue));
        var spokes=new StrikeCue(mark,bearing,TrialScore.VAELKHOR.pattern(7).beats().getFirst().field());
        assertEquals(mark.add(0,.86,0),TrialSound.source(spokes));
    }

    @Test void bellCountdownChangesOnTheExistingFourTicks() {
        var seen=new HashSet<String>();
        for(int t=20;t<VaelkhorRules.CONDUIT_WINDOW_TICKS;t+=20)
            assertTrue(seen.add(TrialSound.toll(t).key));
        assertEquals(4,seen.size());
        assertEquals(TrialSound.TOLL_LAST,TrialSound.toll(80));
    }

    @Test void bodyRequestsDoNotAliasOrDependOnLanguageSettings() {
        var voices=new HashSet<String>();
        for(var score:TrialScore.values()) for(var role:List.of("breath","hurt","death","rise")) {
            var name=TrialSound.voiceKey(score,role);
            assertTrue(name.matches("(kharvok|nyxara|vaelkhor)_"+role));
            assertTrue(voices.add(name),name);
        }
        assertEquals(12,voices.size());
    }

    @Test void eachGuardianVoiceHasDistinctLocalMonoTakesAndAMeaningfulCaption() throws Exception {
        var kit=json("kit_sounds.json").getAsJsonObject("events");
        var sounds=json("sounds.json");
        var text=json("lang/en_us.json");
        var digests=new HashSet<String>();
        var hash=MessageDigest.getInstance("SHA-256");
        for(var score:TrialScore.values()) for(var role:List.of("breath","hurt","death","rise")) {
            var id=TrialSound.voiceKey(score,role);
            assertTrue(kit.has(id),id);
            assertEquals("monster",kit.getAsJsonObject(id).get("part").getAsString(),id);
            var event=sounds.getAsJsonObject(id);
            var caption=text.get(event.get("subtitle").getAsString()).getAsString();
            assertTrue(caption.toUpperCase(java.util.Locale.ROOT).startsWith(score.name()),caption);
            var takes=event.getAsJsonArray("sounds");
            assertTrue(takes.size()>=(role.equals("breath")?2:1),id);
            for(var entry:takes) {
                var spec=entry.getAsJsonObject();
                var clip=spec.get("name").getAsString();
                assertTrue(clip.startsWith("wildercord:guardian/"+id+"_"),clip);
                float gain=spec.get("volume").getAsFloat();
                assertTrue(gain>0 && gain<=(role.equals("breath")?.6F:1F),clip);
                assertTrue(spec.get("attenuation_distance").getAsInt()>=12,clip);
                String file="/assets/wildercord/sounds/"+clip.substring("wildercord:".length())+".ogg";
                try(var in=getClass().getResourceAsStream(file)) {
                    assertNotNull(in,file);
                    var data=in.readAllBytes();
                    assertTrue(digests.add(HexFormat.of().formatHex(hash.digest(data))),"Repeated take "+clip);
                    var bytes=ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                    var packets=new String(data,StandardCharsets.ISO_8859_1);
                    int first=packets.indexOf("vorbis"),last=packets.lastIndexOf("OggS");
                    assertTrue(packets.startsWith("OggS") && first>0 && last>first,clip);
                    assertEquals(1,bytes.get(first+10),"Stereo prevents positional playback "+clip);
                    double seconds=(double)bytes.getLong(last+6)/bytes.getInt(first+11);
                    assertTrue(switch(role) {
                        case "hurt" -> seconds>=.18 && seconds<=.6;
                        case "breath" -> seconds>=.4 && seconds<=2.5;
                        case "rise" -> seconds>=1.1 && seconds<=2.3;
                        default -> seconds>=1.7 && seconds<=3.6;
                    },clip+" duration "+seconds);
                }
            }
        }
    }

    @Test void everyMaterialAndFieldCueHasAPlayableLocalFileAndCaption() throws IOException {
        var kit=json("kit_sounds.json").getAsJsonObject("events");
        var sounds=json("sounds.json");
        var language=json("lang/en_us.json");
        var keys=new HashSet<String>();
        for(var cue:TrialSound.values()) keys.add(cue.key);
        for(var notes:TrialSound.FIELDS.values()) keys.addAll(notes);
        for(var key:keys) {
            assertTrue(kit.has(key),key);
            var sound=sounds.getAsJsonObject(key);
            assertNotNull(sound,key);
            assertTrue(language.has(sound.get("subtitle").getAsString()),key);
            assertTrue(sound.getAsJsonArray("sounds").size()>0,key);
            for(var variation:sound.getAsJsonArray("sounds")) {
                String path=variation.isJsonPrimitive()?variation.getAsString()
                    :variation.getAsJsonObject().get("name").getAsString();
                assertTrue(path.startsWith("wildercord:"),path);
                var file="/assets/wildercord/sounds/"+path.substring("wildercord:".length())+".ogg";
                try(var in=getClass().getResourceAsStream(file)) {
                    assertNotNull(in,file);
                    assertEquals("OggS",new String(in.readNBytes(4),StandardCharsets.US_ASCII),path);
                }
            }
        }
    }

    private JsonObject json(String path) throws IOException {
        try(var in=getClass().getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
