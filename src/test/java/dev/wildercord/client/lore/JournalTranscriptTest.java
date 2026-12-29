package dev.wildercord.client.lore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JournalTranscriptTest {
    @Test void theRecentVisitNeverMutatesTheTeachersPermanentRecord(){
        var teachers=new ArrayList<Component>(List.of(Component.literal("The instructor's first lesson.")));
        var heard=List.<Component>of(Component.literal("Hua   I could use a length of string."),
            Component.literal("Esme   Give me the blue one."));
        var page=JournalTranscript.combine(teachers,heard);
        assertEquals(1,teachers.size());
        assertEquals(teachers.getFirst(),page.getFirst());
        assertEquals(heard,page.subList(page.size()-2,page.size()));
        assertEquals(teachers,JournalTranscript.combine(teachers,List.of()));
        assertThrows(UnsupportedOperationException.class,()->page.add(Component.empty()));
    }
    @Test void largePrintKeepsEachTurnReadableAndNarratesItOnce(){
        var words=List.<Component>of(Component.literal("Hua"),Component.literal("Esme"),Component.literal("Valo"));
        for(float scale:new float[]{1,1.25F})for(int width:new int[]{268,319,388}){
            var page=new JournalTranscript(words,width,44,scale,(text,wrap)->{
                assertTrue(wrap*scale<=width && wrap*scale>width-2);
                return List.of(FormattedCharSequence.EMPTY,FormattedCharSequence.EMPTY);
            });
            assertEquals(scale==1?4:3,page.visible);
            assertTrue(page.visible*page.step<=44);
            var top=page.narration(0).getString();
            assertTrue(top.contains("Hua") && top.contains("Esme") && !top.contains("Valo"));
            assertEquals(top.indexOf("Hua"),top.lastIndexOf("Hua"));
            var end=page.narration(Integer.MAX_VALUE).getString();
            assertTrue(!end.contains("Hua") && end.contains("Esme") && end.indexOf("Esme")<end.indexOf("Valo"));
            assertEquals(6-page.visible,page.maximum());
        }
    }
    @Test void typingEndAndDownDuringTheSameFrameDoesNotWrapToTheBeginning(){
        assertEquals(Integer.MAX_VALUE,JournalTranscript.move(Integer.MAX_VALUE,8));
        assertEquals(Integer.MAX_VALUE,JournalTranscript.move(Integer.MAX_VALUE-2,3));
        assertEquals(0,JournalTranscript.move(1,-3));
        assertEquals(38,JournalTranscript.move(41,-3));
    }
}
