package dev.wildercord.client.render;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SchoolCaptionTest {
    @Test void closeViewsStayInsideTheScreenAndClearTheSpeaker(){
        for(float h:new float[]{.55F,1.1F,1.84F,2.4F})for(float ratio:new float[]{.78F,1.33F,1.778F,2.34F}){
            float w=h*ratio;
            for(float u:new float[]{-.93F,-.01F,0,.01F,.93F})for(float size:new float[]{.87F,1.06F})
                for(int width:new int[]{42,100,157})for(int rows:new int[]{1,2,4}){
                    float x=w*u,y=h*1.15F;
                    var place=SchoolCaption.place(x,y,w,h,size,width,rows,true);
                    var p=SpokenLine.fit(x,y,w,h,place.close()?.0179F:.0195F,width,rows);
                    float centre=x+p.dx()+place.shift()/(place.close()?.706F:1);
                    float half=p.pixel()*(width*.5F+1);
                    assertTrue(Math.abs(centre)+half<w*.94F);
                    if(!place.close())assertTrue(Math.abs(centre-x)-half>=size*.485F-.0011F);
                    if(place.close())assertFalse(SchoolCaption.place(x,y,w,h,size,width,rows,false).close());
                }
        }
    }

    @Test void aCrouchedVisitorCanReadAcrossTheTable(){
        // An herbalist at the table, eye level below the top of the
        // braid. This was the cut-off two-line meal reply.
        float h=1.19F,w=h*16/9;
        for(float x:new float[]{-.02F,0,.02F}){
            var caption=SchoolCaption.place(x,1.26F,w,h,.912F,104,3,true);
            var paper=SpokenLine.fit(x,1.26F,w,h,.0195F,104,3);
            assertFalse(caption.close());
            assertTrue(caption.shift()-paper.pixel()*53>.43F);
        }
        var distant=SchoolCaption.place(.05F,.21F,4,2.25F,1,157,2,true);
        assertEquals(0,distant.shift());
        assertFalse(distant.close());
        assertEquals(0,SchoolCaption.place(0,1,-1,-1,1,111,1,true).shift());
    }
}
