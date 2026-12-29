package dev.wildercord.client.render;

import com.google.gson.JsonParser;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FamiliarPosturesTest {
    @Test void everyRestingPropHasAnAnimatedGrip() throws Exception {
        var roles=new HashSet<SectCast>();
        var poses=new HashSet<String>();
        var root=Path.of("src/main/resources/assets/wildercord");
        for(var who:SectCast.ROLL){
            String prop=FolkPortrait.keepsake(who);
            if(prop==null)continue;
            roles.add(who);
            var path=root.resolve("animations/entity/folk/"+who.rig()+".animation.json");
            var keys=JsonParser.parseString(Files.readString(path)).getAsJsonObject().getAsJsonObject("animations");
            var track=keys.getAsJsonObject("animation."+who.rig()+".at_ease").getAsJsonObject("bones");
            assertTrue(poses.add(track.toString()));
            assertTrue(track.has("grip_right") && track.has("grip_left") && track.has("head"),who.toString());
            if(prop.equals("unarmed"))continue;
            var geo=root.resolve("models/entity/folk/"+who.rig()+".geo.json");
            var bones=JsonParser.parseString(Files.readString(geo)).getAsJsonObject()
                    .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            var found=0;
            for(var item:bones){
                var node=item.getAsJsonObject();
                if(node.get("name").getAsString().equals(prop)){
                    found++;
                    assertTrue(node.get("parent").getAsString().startsWith("grip_"),prop);
                    assertFalse(node.getAsJsonArray("cubes").isEmpty());
                }
            }
            assertEquals(1,found,prop);
        }
        assertEquals(10,roles.size());
    }
    @Test void carryingBooksDoesNotInterruptAPracticeOrVisit(){
        for(var who:SectCast.ROLL)for(var duty:new SectDuty[]{SectDuty.DRILL,SectDuty.BOW,SectDuty.SLEEP,
                SectDuty.TRAVEL,SectDuty.TAKE,SectDuty.HUNT,SectDuty.SPEAK,SectDuty.FISH})
            assertFalse(FolkPortrait.between(who,duty,405));
        assertFalse(FolkPortrait.between(SectCast.READER,SectDuty.STUDY,99));
        assertTrue(FolkPortrait.between(SectCast.READER,SectDuty.STUDY,405));
        assertFalse(FolkPortrait.between(SectCast.READER,SectDuty.STUDY,532));
        assertTrue(FolkPortrait.between(SectCast.ANGLER,SectDuty.CREEL,405));
        assertFalse(FolkPortrait.between(SectCast.ANGLER,SectDuty.STUDY,405));
    }
}
