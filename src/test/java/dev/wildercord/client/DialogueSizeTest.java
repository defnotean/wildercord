package dev.wildercord.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DialogueSizeTest {
    @Test void useEachExactJobTitleOnce(){
        assertEquals("Quinn Yvette Ironbrow",DialogueSize.speaker("Quinn Yvette Ironbrow — Citizen","Citizen"));
        assertEquals("Quinn — Citizen",DialogueSize.speaker("Quinn — Citizen","Canals"));
        assertEquals("Citizen",DialogueSize.speaker("Citizen","Citizen"));
        assertEquals("Mina — North",DialogueSize.speaker("Mina — North — Pupil","Pupil"));
        assertEquals("橋の下 — 船頭",DialogueSize.speaker("橋の下 — 船頭",""));
    }

    @Test void readShortRepliesAndScrollLongConversationsWithoutLosingTheScene(){
        int n=0;
        for(int width:new int[]{320,356,400,427,640,960,1920})
        for(int height:new int[]{240,270,360,540,720})
        for(boolean bars:new boolean[]{false,true})
        for(boolean large:new boolean[]{false,true})
        for(int words:new int[]{0,1,3,11,98})
        for(int count=0;count<=6;count++)
        for(int longest:new int[]{0,44,89,180,415,2966}){
            var b=DialogueSize.fit(width,height,count,longest,words,bars,large);
            assertTrue(b.height()<=height*(large?.45:.3),b.toString());
            assertTrue(b.width()<=width-8 && b.cell()>65);
            assertTrue(b.lines()>0 && b.rows()<=2);
            for(int i=0;i<count;i++){
                assertTrue(b.x(i)>=6 && b.x(i)+b.cell()<=b.width()-6);
                assertTrue(b.y(i)>=b.header()+b.step()*b.lines()+b.meter());
                assertTrue(b.y(i)+b.reply()<=b.height()-4);
                for(int j=0;j<i;j++)
                    assertTrue(Math.abs(b.x(i)-b.x(j))>=b.cell()+3 || Math.abs(b.y(i)-b.y(j))>=b.reply());
            }
            assertEquals(0,b.offset(-2,words));
            int off=b.offset(10000,words);
            assertTrue(off+b.lines()>=words);
            if(b.pages())assertEquals(words,off+b.lines());
            n++;
        }
        System.out.println("READING "+n+" layouts including six replies and all four meters");
        assertThrows(IllegalArgumentException.class,()->DialogueSize.fit(480,240,7,71,9,false,false));
    }
    @Test void atTheDefaultScaleKeepTheChoiceAndAboutAQuarterOfTheWindowTogether(){
        var b=DialogueSize.fit(427,240,2,142,3,false,false);
        assertEquals(1,b.rows());
        assertTrue(b.height()>=60 && b.height()<=72);
        assertEquals(3,b.lines());
        assertFalse(b.pages());
    }
}
