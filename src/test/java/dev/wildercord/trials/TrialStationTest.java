package dev.wildercord.trials;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrialStationTest {
    private static final String ROOT="/assets/wildercord/";
    private static final List<String> THEMES=List.of("crucible","umbra","belfry");

    private JsonObject read(String dir,String stem,String ext) throws Exception {
        String file=ROOT+dir+"/entity/trials/rite/"+stem+ext;
        try(var stream=getClass().getResourceAsStream(file)){
            assertNotNull(stream,file);
            return JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void eachStationHasACompleteHierarchyAndItsOwnArtAndClips() throws Exception {
        var forms=new HashSet<String>();
        for(String theme:THEMES)for(String role:List.of("refuge","beacon","drift")){
            var stem=theme+"_"+role;
            var rig=read("models",stem,".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var desc=rig.getAsJsonObject("description");
            var names=new HashSet<String>();
            var bones=rig.getAsJsonArray("bones");
            assertTrue(forms.add(bones.toString()),stem);
            for(var element:bones){
                var b=element.getAsJsonObject();
                if(b.has("parent")) assertTrue(names.contains(b.get("parent").getAsString()),stem);
                assertTrue(names.add(b.get("name").getAsString()),stem);
            }
            var actions=read("animations",stem,".animation.json").getAsJsonObject("animations");
            for(String key:switch(role){
                case "refuge"->List.of("open","held");
                case "beacon"->List.of("call");
                default->List.of("travel");
            }){
                var clip=actions.getAsJsonObject("animation."+stem+"."+key);
                assertNotNull(clip,stem+" "+key);
                assertEquals(!role.equals("refuge"),clip.get("loop").getAsBoolean(),stem);
                var channels=clip.getAsJsonObject("bones");
                assertFalse(channels.keySet().isEmpty(),stem);
                assertTrue(names.containsAll(channels.keySet()),stem);
            }
            for(String suffix:List.of("", "_glow")){
                String path=ROOT+"textures/entity/trials/rite/"+stem+suffix+".png";
                try(var in=getClass().getResourceAsStream(path)){
                    assertNotNull(in,path);
                    var atlas=ImageIO.read(in);
                    assertEquals(desc.get("texture_width").getAsInt(),atlas.getWidth());
                    assertEquals(desc.get("texture_height").getAsInt(),atlas.getHeight());
                    boolean ink=false;
                    for(int y=0;y<atlas.getHeight() && !ink;y++) for(int x=0;x<atlas.getWidth();x++)
                        if((atlas.getRGB(x,y)>>>24)>0){ink=true;break;}
                    assertTrue(ink,path);
                }
            }
        }
    }

    @Test void occupancyFoldsAllTwelveVanesEvenWithoutColour() throws Exception {
        for(String theme:THEMES){
            var stem=theme+"_refuge";
            String prefix="animation."+stem+".";
            var clips=read("animations",stem,".animation.json").getAsJsonObject("animations");
            var open=clips.getAsJsonObject(prefix+"open").getAsJsonObject("bones");
            var held=clips.getAsJsonObject(prefix+"held").getAsJsonObject("bones");
            for(int i=0;i<12;i++){
                String key="vane"+i;
                var ready=open.getAsJsonObject(key).getAsJsonObject("rotation");
                var folded=held.getAsJsonObject(key).getAsJsonObject("rotation");
                assertTrue(ready.size()>=4);
                for(var frame:folded.entrySet()){
                    assertTrue(frame.getValue().getAsJsonArray().get(0).getAsDouble()>75,stem+" "+key);
                }
                assertEquals(open.get("arch"+i),held.get("arch"+i),stem);
            }
        }
    }

    @Test void stationsFollowTheActualBlockMaskAndStopAtTimeout(){
        var center=new net.minecraft.world.phys.Vec3(64.5,181,-330.5);
        var coords=VaelkhorRules.CONDUIT_OFFSETS;
        for(int mask=0;mask<16;mask++){
            var sites=TrialStation.blocks(center,mask,coords,0xe8da83,19,100);
            assertEquals(Integer.bitCount(mask),sites.size());
            assertTrue(TrialStation.blocks(center,mask,coords,0xe8da83,100,100).isEmpty());
            int next=0;
            for(int i=0;i<4;i++)if((mask&(1<<i))!=0){
                var site=sites.get(next++);
                assertEquals(center.add(coords[i][0],0,coords[i][1]),site.floor());
                assertEquals(0,site.radius());
                assertEquals(0xe8da83,site.color());
            }
        }
    }

    @Test void soloAndFullArenaOffsetsRemainReachableAndSeparated() {
        for(int[] p:VaelkhorRules.CONDUIT_OFFSETS)
            assertTrue(Math.hypot(p[0],p[1])<VaelkhorRules.ARENA_RADIUS);
        for(double[] a:VaelkhorRules.SOAK_OFFSETS){
            for(double[] b:VaelkhorRules.SOAK_OFFSETS)if(a!=b)
                assertTrue(Math.hypot(a[0]-b[0],a[1]-b[1])>2*VaelkhorRules.SOAK_RADIUS);
            assertTrue(Math.hypot(a[0],a[1])+VaelkhorRules.SOAK_RADIUS<VaelkhorRules.ARENA_RADIUS);
        }
    }
}
