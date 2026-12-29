package dev.wildercord.client.render;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StreetStrideTest {
    @Test void travelThroughOneCycleScalesWithLegLength(){
        for(float half:new float[]{1.73F,2.54F,3.18F,4.2F})
            for(float height:new float[]{.51F,.94F,1,1.16F,1.35F}){
                float blocks=4*half*height/16;
                assertEquals(.16F*half,StreetStride.phase("city_artisan",blocks*4,height),1e-5);
            }
        assertEquals(.32F/.95F,StreetStride.phase("road_courier",2,.95F),1e-6);
        assertEquals(.32F,StreetStride.phase("city_merchant",2,0),1e-6);
    }

    @Test void handsSettleBeforeToesLiftAndReturnInReverse(){
        float prev=0,worked=1;
        for(int i=0;i<=1000;i++){
            float v=i*.001F;
            float move=StreetStride.walk(v),work=StreetStride.work(v);
            assertTrue(move>=prev && move<=prev+.011F);
            assertTrue(work<=worked && work>=worked-.027F);
            assertEquals(0,move*work,1e-7);
            prev=move;
            worked=work;
        }
        assertEquals(1,prev);
        assertEquals(0,worked);
        assertTrue(StreetStride.walk(.1F)>.15F && StreetStride.walk(.1F)<.4F);
    }

    @Test void onlyNewRigsGetTheBlendedStride(){
        assertTrue(StreetStride.articulated("city_scholar_1"));
        assertTrue(StreetStride.articulated("road_surveyor"));
        assertFalse(StreetStride.articulated("disciple_novice"));
        assertFalse(StreetStride.articulated("sill_ink"));
    }
}
