package dev.wildercord.client.render;

import com.google.gson.JsonParser;
import dev.wildercord.folk.LocalFolk;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TeaSteamTest {
    @Test void theSmokerExhalesTwicePerWorkingCycle(){
        assertEquals(0,TeaSteam.bellows(1.71F));
        assertTrue(TeaSteam.bellows(2.1F)>.85F);
        assertEquals(0,TeaSteam.bellows(2.5F));
        assertTrue(TeaSteam.bellows(2.68F)>.85F);
        assertEquals(0,TeaSteam.bellows(3.31F));
        int puffs=0;
        for(int k=1;k<447;k++)if(TeaSteam.bellows(.01F*k)>0 && TeaSteam.bellows(.01F*(k-1))==0)puffs++;
        assertEquals(2,puffs);
    }

    @Test void steamStaysAtTheSkilletAndFadesBeforeTheToss() throws Exception {
        float duration=LocalFolk.COOK.seconds;
        var dir=Path.of("src/main/resources/assets/wildercord");
        var clip=JsonParser.parseString(Files.readString(dir.resolve("animations/entity/folk/cook.animation.json")))
            .getAsJsonObject().getAsJsonObject("animations").getAsJsonObject("animation.cook.work");
        assertEquals(duration,clip.get("animation_length").getAsFloat(),.001);
        var keys=clip.getAsJsonObject("bones").getAsJsonObject("egg").getAsJsonObject("position");
        int high=0;
        for(var t:keys.entrySet()){
            if(t.getValue().getAsJsonArray().get(1).getAsFloat()>0){
                high++;
                assertEquals(0,TeaSteam.panHeat(Float.parseFloat(t.getKey()),duration,true),.001);
            }
        }
        assertTrue(high>=3);
        assertEquals(1,TeaSteam.panHeat(0,duration,true));
        assertEquals(1,TeaSteam.panHeat(.9F*duration,duration,true));
        assertEquals(1,TeaSteam.panHeat(.4F*duration,duration,false));
    }
}
