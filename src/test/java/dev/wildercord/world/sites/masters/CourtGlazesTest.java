package dev.wildercord.world.sites.masters;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class CourtGlazesTest {
    @Test void recipesAndFacesAreDistinctAndYieldOnlyPottery() throws Exception {
        var data = Path.of("src/main/resources/data/wildercord");
        var art = Path.of("src/main/resources/assets/wildercord/textures");
        var dyes = new HashSet<String>();
        var images = new HashSet<String>();
        for (var name : List.of("sunleaf", "moonpearl", "cobalt", "cinnabar", "jade", "stormgilt")) {
            var tile = name + "_tile";
            var recipe = JsonParser.parseString(Files.readString(data.resolve("recipe/" + tile + ".json"))).getAsJsonObject();
            assertTrue(dyes.add(recipe.getAsJsonObject("key").get("D").getAsString()));
            assertEquals(8, recipe.getAsJsonObject("result").get("count").getAsInt());
            assertEquals("wildercord:" + tile, recipe.getAsJsonObject("result").get("id").getAsString());
            for (var path : List.of("block/" + tile, "block/" + tile + "_top", "item/placed/" + tile)) {
                var file = art.resolve(path + ".png");
                var image = ImageIO.read(file.toFile());
                assertEquals(32, image.getWidth());
                assertEquals(32, image.getHeight());
                assertTrue(images.add(java.util.Base64.getEncoder().encodeToString(Files.readAllBytes(file))));
                for (int x=0; x<32; x++) for (int y=0; y<32; y++)
                    if (path.startsWith("block/")) assertEquals(255, image.getRGB(x,y)>>>24, path);
            }
        }
    }
}
