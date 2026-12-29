package dev.wildercord.aura.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.wildercord.aura.AuraFx;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.MastersRules.Move;
import static org.junit.jupiter.api.Assertions.*;

class SignatureSoundTest {
    private static final Vec3 BASE=new Vec3(-1741256.5,86,29127302.5);

    @Test void fireSoundsOnlyInAnOpenOccupiedSector() {
        boolean[] sectors=new boolean[EmberKilnRules.SECTORS];
        assertNull(SignatureSound.kiln(BASE,0,sectors));
        for(int i=0;i<sectors.length;i++) {
            sectors[i]=true;
            for(int yaw=0;yaw<360;yaw+=11) {
                var at=SignatureSound.kiln(BASE,yaw,sectors);
                assertNotNull(at);
                var d=at.subtract(BASE);
                assertEquals(i,EmberKilnRules.sector(d.x,d.z));
                assertTrue(EmberKilnRules.hits(d.x,d.z,d.y));
            }
            sectors[i]=false;
        }
    }

    @Test void separatedChallengersHearOneRealCellEach() {
        var left=SignatureSound.ice(BASE,new double[]{-3.14,.43});
        var right=SignatureSound.ice(BASE,new double[]{2.99,-.72});
        var lattice=List.of(left,right,left);
        assertEquals(BASE.add(-3.75,0,.75),left);
        assertEquals(BASE.add(2.25,0,-.75),right);
        assertSame(left,SignatureSound.nearest(lattice,BASE.add(-4,1.62,0)));
        assertSame(right,SignatureSound.nearest(lattice,BASE.add(3,1.62,-.33)));
        assertNull(SignatureSound.nearest(List.of(),BASE));
        assertSame(left,SignatureSound.nearest(lattice,left.lerp(right,.5)));
        assertSame(right,SignatureSound.nearest(List.of(right,left),left.lerp(right,.5)));
    }

    @Test void lockedHammerAdvancingWaveAndSandFlankStayOnTheWarnedSurface() {
        for(int yaw=-180;yaw<180;yaw+=5) {
            Vec3 aim=Vec3.directionFromRotation(0,yaw).normalize();
            Vec3 spot=BASE.add(aim.scale(4.63)).add(.36,0,.63);
            var side=new Vec3(-aim.z,0,aim.x);
            for(var kind:List.of(Move.IRON_ANVIL_VERDICT,Move.TIDE_UNDERTOW_RING,Move.DUNE_SHIFTING_SANDS)) {
                for(int phase=0;phase<=1;phase++) {
                    var at=SignatureSound.wave(kind,phase,BASE,aim,spot);
                    boolean hammer=kind==Move.IRON_ANVIL_VERDICT && phase==0;
                    if(hammer) assertSame(spot,at);
                    Vec3 relative=at.subtract(hammer?spot:BASE);
                    assertTrue(MethodsASignatureRules.hits(kind,phase,relative.dot(aim),
                        relative.dot(side),relative.y,true),kind+" phase "+phase);
                    if(kind==Move.DUNE_SHIFTING_SANDS)
                        assertFalse(MethodsASignatureRules.hits(kind,1-phase,relative.dot(aim),
                            relative.dot(side),relative.y,true));
                }
            }
        }
    }

    @Test void theFivePhysicalFollowupsUseRealSteelAtEveryContactTick() {
        assertEquals(1,probe("gale",Move.CROSSWIND_REPRISE,GaleRepriseRules.TELL));
        assertEquals(1,probe("stone",Move.STONE_FRACTURE,StoneFractureRules.TELL));
        assertEquals(2,probe("hourglass",Move.HOURGLASS_REWIND,
            HourglassRewindRules.STRIKE,HourglassRewindRules.REPLAY));
        assertEquals(4,probe("crimson",Move.CRIMSON_FRENZY,CrimsonFrenzyRules.BEATS));
        for(int i=0;i<MastersRules.SCHOOLS;i++)
            assertEquals(1,probe(MastersRules.schoolId(i),Move.PURSUIT_BREAK,MasterPursuitRules.TELL));
    }

    private int probe(String school,Move move,int... contacts) {
        for(int at:contacts) {
            var motion=new BladeMotion(school,move.ordinal()+1,0,move.tell,move.recovery,0,at);
            for(boolean left:List.of(false,true)) {
                var sweep=motion.sweep(-72.31F,1.0F,left);
                var path=MasterSound.path(SwordMesh.SCHOOL.get(school),sweep,BASE);
                var rush=MasterSound.fastest(path);
                assertNotNull(rush,school+" "+move+" at "+at);
                assertTrue(rush.at().distanceTo(BASE)<7 && rush.speed()>0);
                assertTrue(rush.time()>0 && rush.time()<1);
            }
        }
        return contacts.length;
    }

    @Test void everyFamilyLeadAndFallbackResolvesToAnActualLocalSample() throws IOException {
        var kit=data("kit_sounds.json").getAsJsonObject("events");
        var sounds=data("sounds.json");
        var unique=new HashSet<String>();
        for(int i=0;i<MastersRules.SCHOOLS;i++) {
            var family=AuraFx.family(MastersRules.schoolId(i));
            for(String cue:List.of(family.art(),family.impact(),SchoolReading.of(i).cue())) {
                assertTrue(unique.add(cue),cue);
                assertTrue(kit.has(cue) && sounds.has(cue),cue);
                assertFalse(sounds.getAsJsonObject(cue).getAsJsonArray("sounds").isEmpty(),cue);
            }
        }
        for(var accent:SignatureSound.Accent.values()) assertTrue(unique.contains(accent.fallback),accent.fallback);
        assertEquals(MastersRules.SCHOOLS*3,unique.size());
        for(Move move:Move.values()) assertEquals(move.ordinal()>Move.BREAK_CAST.ordinal(),SignatureSound.special(move));
    }

    @Test void materialPackIsEitherAbsentOrFullyLocallyPlayable() throws Exception {
        var kit=data("kit_sounds.json").getAsJsonObject("events");
        var sounds=data("sounds.json");
        var lang=data("lang/en_us.json");
        var hashes=new HashSet<String>();
        var captions=new HashSet<String>();
        var digest=MessageDigest.getInstance("SHA-256");
        for(var accent:SignatureSound.Accent.values()) {
            var key=accent.event;
            if(!kit.has(key) && !sounds.has(key)) continue;
            assertEquals("yard",kit.getAsJsonObject(key).get("part").getAsString(),key);
            var spec=sounds.getAsJsonObject(key);
            String text=lang.get(spec.get("subtitle").getAsString()).getAsString();
            assertTrue(!text.isBlank() && captions.add(text),key);
            var takes=spec.getAsJsonArray("sounds");
            assertTrue(takes.size()>=2,key);
            for(var raw:takes) {
                var take=raw.getAsJsonObject();
                int range=take.get("attenuation_distance").getAsInt();
                assertTrue(range>=12 && range<=21,key+" range "+range);
                var path=take.get("name").getAsString().substring("wildercord:".length());
                try(var in=getClass().getResourceAsStream("/assets/wildercord/sounds/"+path+".ogg")) {
                    assertNotNull(in,path);
                    byte[] samples=in.readAllBytes();
                    assertTrue(hashes.add(HexFormat.of().formatHex(digest.digest(samples))),path+" duplicated");
                    var data=ByteBuffer.wrap(samples).order(ByteOrder.LITTLE_ENDIAN);
                    var bytes=new String(samples,StandardCharsets.ISO_8859_1);
                    int head=bytes.indexOf("vorbis"),tail=bytes.lastIndexOf("OggS");
                    assertTrue(head>0 && tail>head,key);
                    assertEquals(1,data.get(head+10),key);
                    double duration=(double)data.getLong(tail+6)/data.getInt(head+11);
                    assertTrue(duration>=.1 && duration<1.15,key+" duration "+duration);
                }
            }
        }
        int expected=SignatureSound.Accent.values().length;
        assertTrue(captions.isEmpty() || captions.size()==expected,"partial accent pack "+captions);
        System.out.println("Signature material cuts "+hashes.size()+" on "+captions.size()+" events");
    }

    private JsonObject data(String path) throws IOException {
        try(var in=getClass().getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
