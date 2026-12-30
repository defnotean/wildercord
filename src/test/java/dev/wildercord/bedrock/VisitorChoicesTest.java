package dev.wildercord.bedrock;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisitorChoicesTest {
    @Test void ordinaryVisitsKeepTheOriginalWordsAndOrder(){
        var choices=List.of("Take the blue thread.","No, thank you.");
        var page=VisitorChoices.arrange("Hua Pei","North window\n\nWhich thread?",choices);
        assertEquals("Hua Pei",page.title());
        assertEquals("North window\n\nWhich thread?",page.body());
        assertEquals(choices,page.buttons());
        assertTrue(VisitorChoices.arrange("Esme Tal","Come back tomorrow.",List.of()).buttons().isEmpty());
    }
    @Test void longSimilarRepliesHaveDifferentNumbersAndUnabridgedWording(){
        String a="I can bring the missing bread to the western counter before supper.";
        String b="I can bring the missing bread to the eastern counter after the market closes.";
        var labels=new ArrayList<>(List.of(a,"Tell me why.",b,"Leave."));
        var page=VisitorChoices.arrange("Hua","At the counter",labels);
        assertEquals("At the counter\n\n1. "+a+"\n3. "+b,page.body());
        assertEquals(4,page.buttons().size());
        assertTrue(page.buttons().get(0).startsWith("1. I can bring") && page.buttons().get(0).endsWith("…"));
        assertEquals("2. Tell me why.",page.buttons().get(1));
        assertTrue(page.buttons().get(2).startsWith("3. I can bring"));
        assertEquals("4. Leave.",page.buttons().get(3));
        labels.clear();
        assertEquals(4,page.buttons().size());
        assertThrows(UnsupportedOperationException.class,()->page.buttons().clear());
    }
    @Test void translatedNamesLineBreaksAndJoinedCharactersStayIntact(){
        String title="The seventh archivist of a house beyond the western gate";
        String emoji="👨‍👨‍👧‍👧";
        String accent="a\u0301";
        var text=List.of("Tengo dos cañas.\n¿Una vuelta?",accent.repeat(40),"海".repeat(25),
            emoji.repeat(35),"خُذْ طريقًا مختصرًا عبر السوق حتى نصل إلى الرصيف.","Thank you.");
        var page=VisitorChoices.arrange(title,"Guest house",text);
        assertTrue(page.body().startsWith(title+"\nGuest house"));
        assertTrue(page.title().endsWith("…"));
        for(int i=0;i<5;i++){
            assertTrue(page.body().contains((i+1)+". "+text.get(i)));
            assertFalse(page.buttons().get(i).contains("\n"));
        }
        assertEquals("2. "+accent.repeat(26)+"…",page.buttons().get(1));
        assertEquals("3. "+"海".repeat(13)+"…",page.buttons().get(2));
        assertEquals("4. "+emoji.repeat(13)+"…",page.buttons().get(3));
    }
}
