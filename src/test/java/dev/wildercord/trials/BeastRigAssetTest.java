package dev.wildercord.trials;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** The pack, skin, two emissive masks, rig hierarchy and each advertised
 * move must agree. A typo would otherwise fail silently in the renderer. */
class BeastRigAssetTest {
    private static final String ASSETS="/assets/wildercord/";
    private static final Map<String,Integer> ROSTER=Map.ofEntries(
        Map.entry("tide_scribe",9),Map.entry("star_eater",10),
        Map.entry("storm_conductor",10),Map.entry("root_guardian",9),
        Map.entry("gravekeeper",13),Map.entry("ashen_stag",20),
        Map.entry("drowned_bell_warden",18),Map.entry("frost_wyrmling",17),
        Map.entry("lantern_bearer",16),Map.entry("hollow_matron",21),
        Map.entry("glass_cartographer",6),Map.entry("reed_crowned_ferryman",6),
        Map.entry("hollow_bell",12),Map.entry("kiln_widow",12),Map.entry("sandmaw_wyrm",19),
        Map.entry("timbermaul_bear",22),
        Map.entry("giant_elder",28), Map.entry("giant_colossus",28), Map.entry("giant_matriarch",28),
        Map.entry("guardian_yuki",12),Map.entry("guardian_odie",12),
        Map.entry("guardian_freya",12),Map.entry("guardian_kuro",12),
        Map.entry("bandit_captain",8),Map.entry("riftcaller",10),
        Map.entry("tribulation_herald",10),Map.entry("tribulation_shadow",10),
        Map.entry("oathbound_bastion",19),Map.entry("oathbound_blade_champion",18),
        Map.entry("oathbound_halberdier",18),Map.entry("oathbound_banner_marshal",18)
    );

    private JsonObject read(String path) throws Exception {
        try(var stream=getClass().getResourceAsStream(ASSETS+path)) {
            assertNotNull(stream,path);
            return JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void noOrphansOrOffAtlasFaces() throws Exception {
        var actors=new HashSet<>(ROSTER.keySet());
        actors.add("rootcoil_serpent");
        for(String id:actors) {
            var obj=read("models/entity/overhaul/"+id+".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var joints=new HashSet<String>();
            var desc=obj.getAsJsonObject("description");
            int width=desc.get("texture_width").getAsInt(),height=desc.get("texture_height").getAsInt();
            int parts=0;
            for(var element:obj.getAsJsonArray("bones")) {
                var bone=element.getAsJsonObject();
                String key=bone.get("name").getAsString();
                if(bone.has("parent")) assertTrue(joints.contains(bone.get("parent").getAsString()),id+" / "+key);
                assertTrue(joints.add(key),id+" duplicate bone "+key);
                for(var block:bone.getAsJsonArray("cubes")) {
                    parts++;
                    var cube=block.getAsJsonObject();
                    for(var size:cube.getAsJsonArray("size")) assertTrue(size.getAsDouble()>0,key);
                    var faces=cube.getAsJsonObject("uv");
                    assertEquals(6,faces.size(),id+" / "+key);
                    for(var entry:faces.entrySet()) {
                        var map=entry.getValue().getAsJsonObject();
                        var start=map.getAsJsonArray("uv");
                        var size=map.getAsJsonArray("uv_size");
                        for(int i=0;i<2;i++) {
                            int a=start.get(i).getAsInt(),b=size.get(i).getAsInt();
                            assertTrue(a>0 && b>0 && a+b<(i==0?width:height),id+" off atlas "+key);
                        }
                    }
                }
            }
            assertTrue(joints.size()>=12 && parts>=90,id+" incomplete skeleton");
            var clips=read("animations/entity/overhaul/"+id+".animation.json").getAsJsonObject("animations");
            for(var entry:clips.entrySet()) {
                var clip=entry.getValue().getAsJsonObject();
                double duration=clip.get("animation_length").getAsDouble();
                assertTrue(duration>0 && Double.isFinite(duration),entry.getKey());
                for(var track:clip.getAsJsonObject("bones").entrySet()) {
                    assertTrue(joints.contains(track.getKey()),id+" missing "+track.getKey());
                    for(var channel:track.getValue().getAsJsonObject().entrySet()) {
                        for(var node:channel.getValue().getAsJsonObject().entrySet()) {
                            double t=Double.parseDouble(node.getKey());
                            assertTrue(t>=0 && t<=duration+.0001,entry.getKey());
                            for(var n:node.getValue().getAsJsonArray()) assertTrue(Double.isFinite(n.getAsDouble()));
                        }
                    }
                }
            }
            for(String suffix:List.of("","_glow","_eyes")) {
                try(var stream=getClass().getResourceAsStream(ASSETS+"textures/entity/overhaul/"+id+suffix+".png")) {
                    assertNotNull(stream,id+suffix);
                    var skin=ImageIO.read(stream);
                    assertEquals(width,skin.getWidth(),id);
                    assertEquals(height,skin.getHeight(),id);
                    int colored=0;
                    for(int y=0;y<height;y++) for(int x=0;x<width;x++) if((skin.getRGB(x,y)>>>24)>0) colored++;
                    assertTrue(colored>=8,id+suffix);
                }
            }
        }
    }

    @Test void rivalWearsAnOpaqueGloveBeneathCopiedArmour() throws Exception {
        try(var stream=getClass().getResourceAsStream(ASSETS+"textures/entity/overhaul/mirror_coat.png")){
            var coat=ImageIO.read(stream);
            assertEquals(64,coat.getWidth());
            assertEquals(64,coat.getHeight());
            for(int y=20;y<32;y++)for(int x=40;x<56;x++)assertEquals(255,coat.getRGB(x,y)>>>24);
        }
    }

    @Test void herdGallopsIndependently() throws Exception {
        var geo=read("models/entity/overhaul/ember_deer.geo.json");
        var bones=geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        assertTrue(bones.size()>=12);
        var walk=read("animations/entity/overhaul/ember_deer.animation.json").getAsJsonObject("animations")
            .getAsJsonObject("animation.ember_deer.walk");
        assertTrue(walk.get("loop").getAsBoolean());
        assertTrue(walk.getAsJsonObject("bones").size()>=11);
        assertNotNull(getClass().getResource(ASSETS+"textures/entity/overhaul/ember_deer.png"));
    }

    @Test void aHingedViperClosesOverAnUnbrokenCoat() throws Exception {
        var tracks=read("animations/entity/overhaul/rootcoil_serpent.animation.json").getAsJsonObject("animations");
        for(var pose:List.of("watch","pin","lash","spray","plough","crown","wilt","grasp","sleep")) {
            var bones=tracks.getAsJsonObject("animation.rootcoil_serpent."+pose).getAsJsonObject("bones");
            for(var name:List.of("lower","tongue","fang_left","fang_right","hood_left","hood_right","ivy_left","ivy_right"))
                assertTrue(bones.has(name),pose+" / "+name);
        }
        try(var stream=getClass().getResourceAsStream(ASSETS+"textures/entity/overhaul/forest_scales.png")){
            var band=ImageIO.read(stream);
            assertEquals(128,band.getWidth());
            assertEquals(64,band.getHeight());
            for(int y=0;y<64;y++)for(int x=0;x<128;x++)assertEquals(255,band.getRGB(x,y)>>>24);
        }
        for(String id:List.of("rootcoil_leaf","rootcoil_bloom")){
            var geo=read("models/entity/overhaul/"+id+".geo.json").getAsJsonArray("minecraft:geometry")
                .get(0).getAsJsonObject().getAsJsonArray("bones");
            assertTrue(geo.get(0).getAsJsonObject().getAsJsonArray("cubes").size()>=10);
            assertTrue(read("animations/entity/overhaul/"+id+".animation.json").has("animations"));
        }
    }

    @Test void bodyTracksAndActionContactsAreDistinct() throws Exception {
        for(var boss:ROSTER.entrySet()) {
            String id=boss.getKey(),prefix="animation."+id+".";
            var clips=read("animations/entity/overhaul/"+id+".animation.json").getAsJsonObject("animations");
            for(String name:List.of("idle","walk","cast","open","die")) assertTrue(clips.has(prefix+name),id+" "+name);
            var strokes=new HashSet<JsonElement>();
            for(int i=1;i<=boss.getValue();i++) {
                String label=prefix+"m"+i;
                var action=clips.getAsJsonObject(label);
                assertNotNull(action,label);
                assertTrue(action.get("animation_length").getAsDouble()>1,label);
                var tracks=action.getAsJsonObject("bones");
                assertTrue(strokes.add(tracks),label+" duplicates another action");
                boolean touched=false;
                for(var part:tracks.entrySet()) for(var axis:part.getValue().getAsJsonObject().entrySet())
                    for(String stamp:axis.getValue().getAsJsonObject().keySet())
                        touched|=Math.abs(Double.parseDouble(stamp)-1)<.0001;
                assertTrue(touched,label+" missing impact sample");
            }
        }
    }
}
