package dev.wildercord.combat;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OmenArtTest {
    @Test void theAtlasContainsEveryPaintedPrint() throws Exception {
        Path assets=Path.of("src/main/resources/assets/wildercord");
        var atlas=JsonParser.parseString(Files.readString(assets.resolve("particles/sigil.json")))
            .getAsJsonObject().getAsJsonArray("textures");
        var names=new HashSet<String>();
        var masks=new HashSet<String>();
        for(var value:atlas) {
            String name=value.getAsString();
            if(!name.startsWith("wildercord:omen/")) continue;
            assertTrue(names.add(name));
            Path file=assets.resolve("textures/particle/"+name.substring(name.indexOf(':')+1)+".png");
            var pixels=ImageIO.read(file.toFile());
            assertEquals(32,pixels.getWidth());
            assertEquals(32,pixels.getHeight());
            var mask=new StringBuilder();
            for(int y=0;y<32;y++) for(int x=0;x<32;x++)
                mask.append((char)(pixels.getRGB(x,y)>>>24));
            assertTrue(mask.chars().anyMatch(a->a==0),name);
            assertTrue(mask.chars().anyMatch(a->a>125),name);
            assertTrue(masks.add(mask.toString()),name);
        }
        assertEquals(85,names.size());
        for(String id:new String[]{"mortar","merlon","fray","plume_ribbon","talon","pinion","wound","iris","notch","doubloon","cloister","tablet","silvering","splinter_glass","daybreak","laurels","shide","whisker","fan_sun","coal","suzu","sakura","night_eye","sable","paw","claw","spruce","splinter","shelf","caldera","clinker","bud","roar","drift","agate","flint","grind","viper","bract","hibiscus","chladni","peal","quartz","bisque","boil","draught","reach","pale","lantern","floe","rime"})
            assertTrue(names.contains("wildercord:omen/"+id),id);
    }
}
