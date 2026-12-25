package dev.wildercord.combat;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OmenArtTest {
    @Test void everyOmenSpriteHasItsOwnPixelsInTheParticleAtlas() throws Exception {
        var names=new HashSet<String>();
        var drawings=new HashSet<String>();
        String root="/assets/wildercord/";
        try(var stream=getClass().getResourceAsStream(root+"particles/sigil.json")){
            assertNotNull(stream);
            var atlas=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonArray("textures");
            for(var entry:atlas){
                String key=entry.getAsString();
                if(!key.startsWith("wildercord:omen/"))continue;
                var name=key.substring(key.indexOf('/')+1);
                assertTrue(names.add(name),name);
                try(var in=getClass().getResourceAsStream(root+"textures/particle/omen/"+name+".png")){
                    assertNotNull(in,name);
                    var img=ImageIO.read(in);
                    assertEquals(32,img.getWidth(),name);
                    assertEquals(32,img.getHeight(),name);
                    var pixels=img.getRGB(0,0,32,32,null,0,32);
                    assertTrue(Arrays.stream(pixels).anyMatch(rgb->rgb>>>24!=0),name);
                    assertTrue(Arrays.stream(pixels).anyMatch(rgb->rgb>>>24==0),name);
                    assertTrue(drawings.add(Arrays.toString(pixels)),name);
                }
            }
        }
        assertTrue(names.containsAll(List.of("sward","burnt_tuft","turn_sod","pads","berry","swordleaf",
            "turf","buckle","spray","echo","sprint","spearpoint")));
    }

    @Test void existingWarningNumbersStayStableWhenAddingGroveMaterials(){
        assertEquals(0,Omen.FAULT.ordinal());
        assertEquals(82,Omen.REFLECTION.ordinal());
        assertEquals(83,Omen.MOWN.ordinal());
        assertEquals(9,Omen.FLANK.ordinal()-Omen.MOWN.ordinal());
    }
}
