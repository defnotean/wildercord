package dev.wildercord.bedrock;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisitorTranscriptTest {
    private static final UUID YOU=new UUID(9,1),HUA=new UUID(8,2),ESME=new UUID(8,3);

    @Test void onlyTheOwnerCanReviewTheMostRecentTwentyFourMessages(){
        var book=new VisitorTranscript(YOU);
        assertTrue(book.pages(YOU).isEmpty());
        var expected=new ArrayList<String>();
        for(int i=0;i<100;i++){
            String words="Bottle "+i;
            book.sent(HUA,-1,"Hua",words);
            if(i>=76)expected.add(words);
        }
        var pages=book.pages(YOU);
        assertEquals(8,pages.size());
        var history=pages.reversed().stream().flatMap(List::stream).map(VisitorTranscript.Line::words).toList();
        assertEquals(expected,history);
        assertTrue(book.pages(ESME).isEmpty());
        assertThrows(UnsupportedOperationException.class,()->pages.getFirst().clear());
        book.sent(ESME,-1,"Esme","A different line");
        assertEquals("Bottle 99",pages.getFirst().getLast().words());
        assertEquals("A different line",book.pages(YOU).getFirst().getLast().words());
    }

    @Test void aTurnoverOrDuplicateFormCannotNavigateAnotherVisit(){
        var book=new VisitorTranscript(YOU);
        book.sent(ESME,-1,"Esme","One spool.");
        var pages=book.pages(YOU);
        Object first=book.hold(pages);
        book.sent(HUA,-1,"Hua","One needle.");
        assertTrue(book.take(ESME,first).isEmpty());
        assertEquals(pages,book.take(YOU,first));
        assertTrue(book.take(YOU,first).isEmpty());
        Object old=book.hold(pages),fresh=book.hold(book.pages(YOU));
        assertTrue(book.take(YOU,old).isEmpty());
        assertEquals(2,book.take(YOU,fresh).getFirst().size());
        var held=book.hold(pages);
        book.close();
        assertTrue(book.take(YOU,held).isEmpty());
        assertTrue(new VisitorTranscript(YOU).take(YOU,held).isEmpty());
    }

    @Test void privateSpeechAndTheUnvoicedInstructionShareOneEntry(){
        String first="The hem is torn.";
        var book=new VisitorTranscript(YOU);
        book.sent(ESME,-1,"Esme",first);
        book.sent(HUA,83,"Hua",first);
        book.page(HUA,80,"Hua",first+" Take the blue thread.","I'll fix it.");
        var page=book.pages(YOU).getFirst();
        assertEquals(3,page.size());
        assertEquals(ESME,page.get(0).actor());
        assertEquals("You",page.get(1).name());
        assertEquals("I'll fix it.",page.get(1).words());
        assertEquals(first+" Take the blue thread.",page.get(2).words());
        for(int different=0;different<3;different++){
            var separate=new VisitorTranscript(YOU);
            separate.sent(HUA,different==0?81:83,"Hua",first);
            separate.page(different==1?ESME:HUA,80,"Hua",first+(different==2?"ish":" extra"),"");
            assertEquals(2,separate.pages(YOU).getFirst().size());
        }
    }

    @Test void noUnspentQuestionOrForeignTurnCanBecomeAVisitorReply(){
        UUID owner=YOU;
        var prior=new BedrockConversation.Turn(owner,HUA,2,3L,4,100,0);
        var pressed=new BedrockConversation.Submitted(prior,"I'll help.");
        var next=new BedrockConversation.Turn(owner,HUA,2,4L,1,140,0);
        assertEquals("I'll help.",pressed.accepted(next,false));
        assertEquals("",pressed.accepted(next,true));
        assertEquals("",pressed.accepted(prior,false));
        assertEquals("",pressed.accepted(new BedrockConversation.Turn(ESME,HUA,2,4L,1,140,0),false));
        assertEquals("",pressed.accepted(new BedrockConversation.Turn(owner,ESME,2,4L,1,140,0),false));
        assertEquals("",pressed.accepted(new BedrockConversation.Turn(owner,HUA,4,4L,1,140,0),false));
    }

    @Test void textBudgetAndUnicodeSurviveLongLettersAndHostileStyling(){
        var book=new VisitorTranscript(YOU);
        book.sent(HUA,-1,"§aHua\nEast","§cPlease\rwait.");
        book.sent(ESME,-1,"M".repeat(83)+"🎣","B".repeat(1022)+"🎣".repeat(14));
        book.sent(ESME,-1,"Esme","  ");
        book.sent(ESME,-1,"Esme","Yes.");
        var pages=book.pages(YOU);
        assertEquals(3,pages.size());
        var longLine=pages.get(1).getFirst();
        assertEquals("M".repeat(83)+"…",longLine.name());
        assertEquals("B".repeat(1022)+"…",longLine.words());
        assertEquals("Hua East",pages.get(2).getFirst().name());
        assertEquals("Please wait.",pages.get(2).getFirst().words());
        assertEquals("Yes.",pages.getFirst().getFirst().words());
    }
}
