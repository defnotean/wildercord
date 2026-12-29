package dev.wildercord.client.render;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EventReflectionTest {
    @BeforeAll static void boot() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void missingSkinsAndAnEmptyHandNeverNeedAProfile() {
        assertFalse(EventMantle.reflects(ItemStack.EMPTY));
        assertFalse(EventMantle.reflects(Items.AIR,false));
        assertFalse(EventMantle.reflects(Items.PLAYER_HEAD,false));
        assertFalse(EventMantle.reflects(Items.IRON_SWORD,true));
        assertTrue(EventMantle.reflects(Items.IRON_SWORD,false));
        assertTrue(EventMantle.reflects(Items.FISHING_ROD,false));
    }

    @Test void customEquipmentLayersKeepTheirOriginalBody() {
        assertFalse(EventMantle.ownsReflection(false,true));
        assertFalse(EventMantle.ownsReflection(true,false));
        assertTrue(EventMantle.ownsReflection(true,true));
        assertTrue(EventMantle.ownsReflection(true,null));
    }

    @Test void theReflectionMovesWithTheGlassOnEveryClip() throws Exception {
        String stem="/assets/wildercord/animations/entity/overhaul/tribulation_shadow.animation.json";
        try(var raw=getClass().getResourceAsStream(stem)){
            assertNotNull(raw);
            var clips=JsonParser.parseReader(new InputStreamReader(raw,StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonObject("animations");
            assertEquals(15,clips.size());
            for(var entry:clips.entrySet()){
                var bones=entry.getValue().getAsJsonObject().getAsJsonObject("bones");
                assertTrue(bones.has(EventMantle.SHARD),entry.getKey());
                var glass=bones.getAsJsonObject(EventMantle.SHARD);
                assertTrue(glass.has("rotation") && glass.has("position"));
            }
        }
    }
}
