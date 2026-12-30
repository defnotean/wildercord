package dev.wildercord.client;

import java.util.Arrays;
import net.minecraft.network.chat.FormattedText;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadingPassageTest {
    private static int[] marks(String source,String... split){
        return ReadingPassage.positions(source,Arrays.stream(split).map(FormattedText::of).toList());
    }

    @Test void twoSentencesCanShareThePageWithoutLeavingOneWordOnItsOwn(){
        String line="I keep thinking about that note in the margin. I'd carry somebody's shoes in a heartbeat.";
        assertEquals(line.indexOf(" I'd"),ReadingPassage.sentenceBreak(line));
        assertEquals(11,ReadingPassage.sentenceBreak("Was it her? That's a relief."));
        assertEquals(5,ReadingPassage.sentenceBreak("茶はある？ あるよ。"));
        for(String keep:new String[]{"","Wait. I can see the ferry coming back.","Over\nthere? All right.","Stay a little longer, please.","It's 14.5 minutes.","Hi!"})
            assertEquals(-1,ReadingPassage.sentenceBreak(keep),keep);
    }

    @Test void wrappingRetainsLogicalOrderWithoutInventingSpaces(){
        String source="Esme  荷物を運ぶ。\nZoë 🎣   اليوم";
        int[] narrow=marks(source,"Esme","荷物を","運ぶ。","Zoë","🎣","اليوم");
        int[] wide=marks(source,"Esme  荷物を運ぶ。","Zoë 🎣   اليوم");
        assertArrayEquals(new int[]{0,source.indexOf("荷"),source.indexOf("運"),source.indexOf("Z"),
            source.indexOf("🎣"),source.indexOf("ا"),source.length()},narrow);
        assertEquals(wide[1],narrow[3]);
        for(int cursor=0;cursor<source.length();cursor++){
            for(int[] offsets:new int[][]{narrow,wide})for(boolean history:new boolean[]{true,false}){
                var box=ReadingPassage.window(offsets,2,cursor,history);
                assertTrue(offsets[box.first()]<=cursor && cursor<offsets[box.end()]);
            }
        }
    }

    @Test void noDuplicateOrMissingWordsWhenReturningFromAPartialPage(){
        for(int count=1;count<=101;count++)for(int rows=1;rows<=10;rows++)for(boolean log:new boolean[]{false,true}){
            var marks=new int[count+1];
            for(int i=1;i<=count;i++)marks[i]=marks[i-1]+11+i%31;
            int next=0;
            while(next<count){
                var got=ReadingPassage.window(marks,rows,marks[next],log);
                assertEquals(next,got.first());
                assertTrue(got.end()>next && got.end()-next<=rows);
                if(got.end()!=count){
                    var after=ReadingPassage.window(marks,rows,marks[got.end()],log);
                    assertEquals(got.end(),after.first());
                    assertEquals(got,ReadingPassage.window(marks,rows,marks[after.first()-1],log));
                }
                next=got.end();
            }
            var last=ReadingPassage.window(marks,rows,Integer.MAX_VALUE,log);
            assertEquals(count,last.end());
            if(log)assertEquals(Math.max(0,count-rows),last.first());
        }
        assertEquals(new ReadingPassage.Window(0,0),ReadingPassage.window(new int[]{0},2,Integer.MAX_VALUE,true));
    }

    @Test void walkingKeepsTheActualWordWhenTheVisitChangesWidth(){
        String source="The quay  •  Meet beside the steps after six.";
        int[] wide=marks(source,"The quay  •  Meet","beside the steps","after six.");
        int[] small=marks(source,"The quay","•","Meet","beside","the steps","after six.");
        int[] visible={0,8,9,13,19,28,38};
        var read=new ReadingClock();
        read.begin(wide[1]);
        assertEquals(3,read.show(visible,small,1,0,16));
        assertEquals(wide[1],read.anchor());
        for(int i=1;i<=ReadingClock.dwell(6,16);i++)read.show(visible,small,1,i,16);
        assertEquals(source.indexOf("the steps"),read.anchor());
        assertEquals(new ReadingPassage.Window(1,2),ReadingPassage.window(wide,1,read.anchor(),false));
    }
}
