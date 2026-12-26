package dev.wildercord.folk;

import com.google.gson.JsonParser;
import dev.wildercord.ocean.OceanRules.MerchantProfession;
import dev.wildercord.wildlife.SakuraVillager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class HarborPeopleTest {
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void eachSeasideRoleIsReachable(){
        var roles=new HashSet<HarborPerson>();
        for(int n=0;n<SakuraVillager.ROLE_COUNT;n++)assertTrue(roles.add(HarborPerson.blossom(n)));
        for(var job:MerchantProfession.values()){
            var actor=HarborPerson.ocean(job);
            assertEquals(job.key,actor.id);
            assertTrue(roles.add(actor));
        }
        assertEquals(HarborPerson.values().length,roles.size());
    }

    @Test void toolsHaveFittedHandsAndIndividualTiming() throws Exception {
        Path base=Path.of("src/main/resources/assets/wildercord");
        var distinct=new HashSet<String>();
        for(var role:HarborPerson.values())for(int i=0;i<3;i++){
            var id=role.rig(new UUID(0,i));
            assertEquals(i==0?role.id:role.id+"_"+i,id);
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
