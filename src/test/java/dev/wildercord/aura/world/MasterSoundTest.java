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
import java.util.EnumSet;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MasterSoundTest {
    private static final AABB PERSON=new AABB(-.3,0,-.3,.3,1.8,.3);

    @Test void aClosePassCarriesUnderTheSchoolStrokeWithoutRaisingThePeak() {
        for(var detail:new MasterSound.Detail[]{MasterSound.Detail.PASS_LIGHT,
                MasterSound.Detail.PASS_HEAVY,MasterSound.Detail.PASS_POINT}) {
            double previous=0;
            for(int speed=65;speed<=1600;speed++) {
                double v=speed/100.;
                double base=Math.min(.58,.25+v*.032);
                double level=MasterSound.passGain(detail,v);
                assertTrue(level>=previous && level>=base && level<=.58);
                if(v<9)assertTrue(level>base);
                previous=level;
            }
            assertEquals(.58,previous,1.e-8);
        }
        // Moving tip speeds from the three observed escapes.
        assertEquals(.5285,MasterSound.passGain(MasterSound.Detail.PASS_LIGHT,4.5624),.001);
        assertEquals(.4406,MasterSound.passGain(MasterSound.Detail.PASS_HEAVY,2.9271),.001);
        assertEquals(.4516,MasterSound.passGain(MasterSound.Detail.PASS_POINT,1.5926),.001);
    }

    @Test void aQuietPassRequiresMovingSteelAndARealEscape() {
        var straight=new Vec3[]{new Vec3(-1,1,.5),new Vec3(1,1,.5)};
        var pass=MasterSound.near(straight,PERSON);
        assertNotNull(pass);
        assertEquals(.2,Math.sqrt(PERSON.distanceToSqr(pass.at())),.001);
        assertEquals(new Vec3(1,0,0),pass.direction());
        assertEquals(2,pass.speed());
        assertNull(MasterSound.near(new Vec3[]{new Vec3(-1,1,0),new Vec3(1,1,0)},PERSON));
        assertNull(MasterSound.near(new Vec3[]{new Vec3(-1,1,.57),new Vec3(1,1,.57)},PERSON));
        assertNull(MasterSound.near(new Vec3[]{new Vec3(-1,2,.5),new Vec3(1,2,.5)},PERSON));
        assertNull(MasterSound.near(new Vec3[]{new Vec3(.2,1,.46),new Vec3(.21,1,.46)},PERSON));
        assertNull(MasterSound.near(new Vec3[]{straight[0],straight[1],new Vec3(0,.4,0)},PERSON));
        assertNull(MasterSound.fastest(new Vec3[0]));
        assertNull(MasterSound.fastest(new Vec3[]{Vec3.ZERO,Vec3.ZERO}));
    }

    @Test void compareThePassingBladeAndMovingBodyAtTheSameInstant() {
        Vec3[] pass={new Vec3(-1,1,.5),new Vec3(1,1,.5)};
        assertNotNull(MasterSound.near(pass,PERSON));
        assertNull(MasterSound.near(pass,PERSON.move(0,0,1),PERSON));
        Vec3[] away={new Vec3(-1,1,1),new Vec3(1,1,1)};
        assertNull(MasterSound.near(away,PERSON));
        var brush=MasterSound.near(away,PERSON.move(0,0,.78),PERSON);
        assertNotNull(brush);
        assertTrue(brush.time()>.28 && brush.time()<.35);
        assertEquals(-1+2*brush.time(),brush.at().x,1.e-9);
        Vec3[] high={new Vec3(-1,1.98,0),new Vec3(1,1.98,0)};
        assertNotNull(MasterSound.near(high,PERSON));
        var crouched=new AABB(-.3,0,-.3,.3,1.2,.3);
        assertNull(MasterSound.near(high,PERSON,crouched));
        assertNull(MasterSound.near(high,crouched,PERSON));
    }

    @Test void speedPeakAndClosestPassCanOccurOnDifferentSidesOfTheTarget() {
        Vec3[] trace={new Vec3(-7,1,1),new Vec3(-1,1,.5),new Vec3(1,1,.5)};
        var release=MasterSound.fastest(trace);
        var near=MasterSound.near(trace,PERSON);
        assertNotNull(release);
        assertNotNull(near);
        assertEquals(-4,release.at().x,.001);
        assertTrue(Math.abs(near.at().x)<.31);
        assertTrue(release.speed()>near.speed());
        var reversed=MasterSound.near(new Vec3[]{trace[2],trace[1],trace[0]},PERSON);
        assertNotNull(reversed);
        assertEquals(-1,near.direction().dot(reversed.direction()),.001);
    }

    @Test void everySchoolAndBeatUseARealIndexedVertexAcrossBothHands() {
        int beats=0;
        var kinds=EnumSet.noneOf(MasterSound.Detail.class);
        var foot=new Vec3(25761203.46,74.0,-24729814.9);
        for(var form:SchoolForms.all()) {
            var method=MastersRules.schoolId(form.school());
            var blade=SwordMesh.SCHOOL.get(method);
            var combo=form.combo();
            for(int i=0;i<combo.strikes().size();i++) {
                beats++;
                var motion=new BladeMotion(method,MasterAnimationRules.TECHNIQUE,
                    combo.id(),combo.lastImpact(),combo.recovery(),0,combo.impact(i));
                var cut=MasterSound.cut(combo.strikes().get(i));
                for(boolean left:List.of(false,true)) {
                    var edge=motion.sweep(129,1.06F,left);
                    var path=MasterSound.path(blade,edge,foot);
                    assertEquals(25,path.length);
                    var release=MasterSound.fastest(path);
                    assertNotNull(release,combo.key());
                    var edgeKind=MasterSound.edge(cut,release,path,129,SchoolCadence.of(method).pitch);
                    var close=MasterSound.pass(edgeKind);
                    kinds.add(close);
                    if(i==0 && form.id()%4==0) switch(method) {
                        case "ember" -> assertEquals(MasterSound.Detail.PASS_HEAVY,close);
                        case "gale" -> assertEquals(MasterSound.Detail.PASS_LIGHT,close);
                        case "rime" -> assertEquals(MasterSound.Detail.PASS_POINT,close);
                    }
                    assertTrue(release.speed()>0 && Double.isFinite(release.speed()),combo.key());
                    assertTrue(release.at().distanceToSqr(foot)<128,combo.key());
                    var grip=BladeMotion.axes(129,1.06F,left).mul(motion.grip(.5F));
                    var points=blade.vertices();
                    boolean actual=false;
                    for(int n:blade.weapon()) {
                        var p=grip.transformPosition(points[n],points[n+1],points[n+2],new Vector3f());
                        if(foot.add(p.x,p.y,p.z).distanceToSqr(path[12])<1.e-8) { actual=true; break; }
                    }
                    assertTrue(actual,combo.key()+" point fell outside indexed steel");
                }
            }
        }
        assertEquals(64,SchoolForms.all().size());
        assertTrue(beats>=128);
        assertEquals(3,kinds.size());
        System.out.println("Master acoustic markers "+beats+" beats across both hands");
    }

    @Test void warningsAndFirstReleasesHaveSixteenDifferentLocalVoices() throws IOException {
        var events=json("kit_sounds.json").getAsJsonObject("events");
        var warnings=new HashSet<String>();
        var releases=new HashSet<String>();
        for(int school=0;school<MastersRules.SCHOOLS;school++) {
            var method=MastersRules.schoolId(school);
            var open=SchoolReading.of(school).cue();
            var release=AuraFx.family(method).swing();
            assertTrue(warnings.add(open) && events.has(open),open);
            assertTrue(releases.add(release) && events.has(release),release);
            assertEquals("aura_"+method+"_swing",release);
        }
        assertEquals(16,releases.size());
    }

    @Test void shortPositionalEscapesAndMaterialResponsesUseDifferentRecordings() throws Exception {
        var kit=json("kit_sounds.json").getAsJsonObject("events");
        var sounds=json("sounds.json");
        var text=json("lang/en_us.json");
        var hashes=new HashSet<String>();
        var titles=new HashSet<String>();
        var digest=MessageDigest.getInstance("SHA-256");
        for(var detail:MasterSound.Detail.values()) {
            var id=detail.key;
            assertTrue(kit.has(id),id);
            assertEquals("yard",kit.getAsJsonObject(id).get("part").getAsString(),id);
            var spec=sounds.getAsJsonObject(id);
            var title=text.get(spec.get("subtitle").getAsString()).getAsString();
            assertTrue(!title.isBlank() && titles.add(title),title);
            var takes=spec.getAsJsonArray("sounds");
            assertTrue(takes.size()>=2,id);
            for(var take:takes) {
                var entry=take.getAsJsonObject();
                int reach=entry.get("attenuation_distance").getAsInt();
                assertTrue(reach>=6 && reach<=(id.startsWith("yard_pass_")?8:14),id);
                var path=entry.get("name").getAsString();
                try(var in=getClass().getResourceAsStream("/assets/wildercord/sounds/"+path.substring("wildercord:".length())+".ogg")) {
                    assertNotNull(in,path);
                    var samples=in.readAllBytes();
                    assertTrue(hashes.add(HexFormat.of().formatHex(digest.digest(samples))),path);
                    var bytes=ByteBuffer.wrap(samples).order(ByteOrder.LITTLE_ENDIAN);
                    var packets=new String(samples,StandardCharsets.ISO_8859_1);
                    int head=packets.indexOf("vorbis"),tail=packets.lastIndexOf("OggS");
                    assertTrue(head>0 && tail>head,path);
                    assertEquals(1,bytes.get(head+10),path);
                    double duration=(double)bytes.getLong(tail+6)/bytes.getInt(head+11);
                    assertTrue(duration>=.1 && duration<.86,path+" "+duration);
                }
            }
        }
        assertEquals(8,titles.size());
    }

    private JsonObject json(String path) throws IOException {
        try(var in=getClass().getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
