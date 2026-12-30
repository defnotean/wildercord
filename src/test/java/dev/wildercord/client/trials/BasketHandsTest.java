package dev.wildercord.client.trials;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BasketHandsTest {
    @Test void aFlyNeedsBothHandsSoTheLoavesCannotFloatBetweenThem(){
        for(String bundle:new String[]{"apples","loaves"}){
            assertFalse(BedrockGeoRig.setBasketDown(null,bundle));
            assertFalse(BedrockGeoRig.setBasketDown("",bundle));
            assertTrue(BedrockGeoRig.setBasketDown("talking_worker",bundle));
            assertTrue(BedrockGeoRig.setBasketDown("bedside",bundle));
            assertTrue(BedrockGeoRig.setBasketDown("unarmed",bundle));
        }
        for(String part:new String[]{"apron","braid","body","face","finger_l"})
            assertFalse(BedrockGeoRig.setBasketDown("talking_worker",part));
    }
}
