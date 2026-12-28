package dev.wildercord.client.render;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpokenLineTest {
    @Test void closeConversationAtTheCorners(){
        for(float y:new float[]{.54F,1.2F,2F,8F})for(float ratio:new float[]{1.3F,1.778F,2.3F,.78F}){
            float w=y*ratio;
            for(float u:new float[]{-.93F,0,.93F})for(float v:new float[]{-.88F,.4F,.96F,1.35F})
                for(int width:new int[]{42,112,157})for(int count:new int[]{1,2,4}){
                    var p=SpokenLine.fit(w*u,y*v,w,y,.0195F,width,count);
                    assertNotNull(p);
                    assertTrue(p.pixel()>0 && p.pixel()<=.0195F);
                    assertTrue(Math.abs(w*u+p.dx())+width*.5F*p.pixel()<w*.94F);
                    assertTrue(y*v+p.dy()+(10*count+6)*p.pixel()<y*.92F);
                    assertTrue(y*v+p.dy()-6*p.pixel()>-.94F*y);
                    if(u==0)assertEquals(0,p.dx());
                }
        }
    }
    @Test void otherSideOfRoomAndOtherSideOfCamera(){
        var usual=SpokenLine.fit(.05F,1,5,4,.0195F,157,2);
        assertEquals(.0195F,usual.pixel());
        assertEquals(0,usual.dx());assertEquals(0,usual.dy());
        assertNull(SpokenLine.fit(0,0,-3,-1,.0195F,157,2));
        assertNull(SpokenLine.fit(-4,0,1,1,.0195F,157,2));
        assertNull(SpokenLine.fit(0,1,1,1,.0195F,0,0));
    }
}