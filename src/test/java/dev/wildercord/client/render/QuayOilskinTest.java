package dev.wildercord.client.render;

import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class QuayOilskinTest {
    @Test void rainLeavesEveryOtherWardrobeAlone(){
        for(var job:Archetype.values())for(int cut=0;cut<4;cut++){
            for(int style:new int[]{cut,cut|0x3fc,cut|0x1ffc}){
                String dry=CityDress.rig(job,style);
                String wet=QuayOilskin.exposed(dry,true);
                assertSame(dry,QuayOilskin.exposed(dry,false));
                if(job==Archetype.FISHMONGER_SAILOR && cut==0){
                    assertEquals("city_fishmonger_rain",wet);
                    assertTrue(StreetStride.articulated(wet));
                    for(float phase:new float[]{0,1.42F,47.21F}){
                        float scale=CityDress.height(job,style);
                        assertEquals(StreetStride.phase(dry,phase,scale),StreetStride.phase(wet,phase,scale));
                    }
                }else assertSame(dry,wet);
            }
        }
    }
}
