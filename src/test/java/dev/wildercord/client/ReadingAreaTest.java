package dev.wildercord.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadingAreaTest {
    @Test void leaveRoomForTheActualHotbarAndEveryExtraRow(){
        assertEquals(52,ReadingArea.speechSpace(20,0,false,0,0));
        assertEquals(62,ReadingArea.speechSpace(20,8,false,0,0));
        assertEquals(72,ReadingArea.speechSpace(21,8,false,0,0));
        assertEquals(76,ReadingArea.speechSpace(20,0,true,0,0));
        assertEquals(76,ReadingArea.speechSpace(20,0,false,1,0));
        assertEquals(76,ReadingArea.speechSpace(20,0,false,0,1));
        assertTrue(ReadingArea.speechSpace(80,8,false,2,0)>76);
    }
    @Test void panelOrSubtitlesConsumeOnlyThePixelsTheyUse(){
        var vacant=ReadingArea.fit(320,240,52,7,7,0,-1,-1,-1);
        assertEquals(164,vacant.bottom());
        assertEquals(320,vacant.width());
        var tucked=ReadingArea.fit(320,240,52,7,7,208,158,235,127);
        assertEquals(205,tucked.width());
        assertEquals(164,tucked.bottom());
        var narrow=ReadingArea.fit(320,240,52,7,7,208,158,153,126);
        assertEquals(320,narrow.width());
        assertEquals(123,narrow.bottom());
        var above=ReadingArea.fit(320,240,126,7,7,208,158,153,126);
        assertEquals(320,above.width());
        assertEquals(114,above.bottom());
    }
    @Test void aWrappedSpellNameAndCurrentSubtitleStackResetTogether(){
        ReadingArea.reset();
        try{
            ReadingArea.panel(218,151);
            ReadingArea.panel(167,106);
            ReadingArea.subtitle(217,100);
            ReadingArea.subtitle(217,90);
            assertEquals(106,ReadingArea.panelTop());
            assertEquals(167,ReadingArea.panelLeft());
            assertEquals(105,ReadingArea.subtitleBottom());
            var narrow=new ReadingArea(164,164,113,127);
            var voice=narrow.forVoice(320);
            assertEquals(320,voice.width());
            assertEquals(82,voice.bottom());
            assertEquals(164,narrow.width());
            ReadingArea.subtitle(109,62);
            assertSame(narrow,narrow.forVoice(320));
        }finally{ReadingArea.reset();}
        assertEquals(-1,ReadingArea.panelTop());
        assertEquals(-1,ReadingArea.subtitleBottom());
    }
    @Test void raisingVanillaSubtitlesNeverMovesTheConversationAcrossTheScreen(){
        for(int w:new int[]{320,427,640,841})for(int height:new int[]{240,360,720})
        for(boolean large:new boolean[]{false,true}){
            var book=DialogueSize.fit(w,height,new int[]{311,225,85,103,63,140},20,true,large);
            int right=(w-book.width())/2+book.width(),top=height-book.height()-Math.min(9,Math.max(3,height/39));
            for(int left:new int[]{126,220,w/2,right-1,right,w}){
                int rise=SpellHud.subtitleLift(height,left,right,top);
                if(left<right)assertTrue(height-30-rise<top);
                else assertEquals(0,rise);
            }
        }
    }
    @Test void noHeldPromptCoversAnActiveGripStringSigilOrTool(){
        for(int width:new int[]{320,400,640,1000})for(int height:new int[]{240,270,360,540,720})
        for(int pad:new int[]{52,106,118,145,151})for(float scale:new float[]{1,1.25F})
        for(int aim:new int[]{7,33,(int)Math.ceil(Math.min(width,height)*.18)+15}){
            var area=ReadingArea.fit(width,height,pad,7,aim,width-113,height-82,width-145,height-132);
            int rows=DialogueSize.walkingRows(area,scale,false,12);
            if(rows<0)continue;
            assertTrue(area.bottom()<=height-Math.max(pad,76));
            assertTrue(area.bottom()-Math.ceil((17+10*rows)*scale)>=height/2+aim);
            assertTrue(area.width()<width-145 || area.bottom()<height-132);
        }
    }
}
