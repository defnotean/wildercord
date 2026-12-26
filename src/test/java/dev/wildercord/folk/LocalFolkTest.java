package dev.wildercord.folk;

import com.google.gson.JsonParser;
import dev.wildercord.town.WayfarerKeeper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class LocalFolkTest {
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void matchOnlySiteSpecificResidentTags(){
        assertEquals(LocalFolk.NONE,LocalFolk.forSite(Set.of("wildercord.site_resident","other.villager")));
        for(var outfit:LocalFolk.values())if(outfit.tag!=null)
            assertEquals(outfit,LocalFolk.forSite(Set.of("unrelated",outfit.tag)));
        for(var role:WayfarerKeeper.Role.values())assertEquals(role.id,LocalFolk.valueOf(role.name()).id);
    }

    @Test void toolsHaveFittedHandsAndIndividualTiming() throws Exception {
        Path base=Path.of("src/main/resources/assets/wildercord");
        var distinct=new HashSet<String>();
        for(var role:LocalFolk.values()){
            if(role==LocalFolk.NONE)continue;
            var id=role.id;
            String model=Files.readString(base.resolve("models/entity/folk/"+id+".geo.json"));
            assertTrue(distinct.add(model.replace(id,"")));
            assertTrue(model.contains("\"grip_right\"") && model.contains("\"grip_left\""));
            assertTrue(Files.size(base.resolve("textures/entity/folk/"+id+".png"))>1200);
            var clips=JsonParser.parseString(Files.readString(base.resolve("animations/entity/folk/"+id+".animation.json")))
                .getAsJsonObject().getAsJsonObject("animations");
            for(String name:List.of("idle","walk","work","talk","greet")){
                var clip=clips.getAsJsonObject("animation."+id+"."+name);
                assertNotNull(clip,id+" "+name);
                if(name.equals("work"))assertEquals(role.seconds,clip.get("animation_length").getAsFloat(),.002F,id);
            }
        }
    }
}
