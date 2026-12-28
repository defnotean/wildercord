package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.cooking.SchoolDish;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MorningEditionTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void theFirstPrintingSurvivesRebindingAndOneReaderPerSchoolSigns(){
        assertThrows(IllegalArgumentException.class,()->MorningEdition.copy(FirstPost.EMPTY));
        var b=RelayLettersTest.edition(10);
        assertFalse(MorningEdition.sameRun(b,null));
        var first=MorningEdition.copy(b);
        assertTrue(MorningEdition.sameRun(b,first));
        assertFalse(MorningEdition.sameRun(RelayLettersTest.edition(11),first));
        var pages=first.pages();
        assertEquals(10,pages.size());
        for(var f:RelayHand.ALL)assertTrue(pages.stream().anyMatch(p->p.raw().getString().contains(f.name())));
        assertSame(b,b.note(-1,1,3));
        assertSame(b,b.note(16,1,3));
        assertSame(b,b.note(0,-1,3));
        assertSame(b,b.note(0,SectCast.ROLL.size(),3));
        for(var d:SchoolDish.ALL){
            int i=d.school,s=(i+7)%SectCast.ROLL.size();
            int campus=(i-12)*1234567;
            b=RelayLettersTest.save(b.note(i,s,campus));
            assertEquals(SectCast.at(s).nameIn(campus),b.reader(i));
            assertSame(b,b.note(i,1,9));
            var line=RelayVoice.words(RelayHand.get(d.ordinal()/4*2+1),b,RelayVoice.NEWS);
            var firstSchool=SchoolDish.ALL.get(d.ordinal()/4*4);
            assertTrue(line.words().getString().contains(b.reader(firstSchool.school)));
        }
        assertEquals(16,b.notes());
        assertTrue(MorningEdition.sameRun(b,first));
        var second=MorningEdition.copy(b);
        assertTrue(MorningEdition.sameRun(b,second));
        assertEquals(10,first.pages().size());
        var revised=second.pages();
        assertEquals(27,revised.size());
        assertEquals(pages,revised.subList(0,10));
        for(int i=0;i<16;i++){
            var d=SchoolDish.ALL.get(i);
            var page=revised.get(10+i).raw().getString();
            assertTrue(page.contains(b.reader(d.school)));
            assertTrue(page.contains(MorningEdition.remark(b,d)));
            assertTrue(page.length()<212,page);
        }
    }
    @Test void readEveryDeliveredReplyInOrderEvenIfOneSchoolHasNotWritten(){
        for(int code=0;code<16;code++)for(var f:RelayHand.ALL){
            var b=RelayLettersTest.edition(11);
            int base=4*f.house().ordinal();
            for(int j=0;j<4;j++)if((code&1<<j)!=0){
                b=b.note(SchoolDish.ALL.get(base+j).school,j,13+j);
            }
            int n=RelayVoice.NEWS;
            for(int j=0;j<4;j++)if((code&1<<j)!=0){
                var letter=RelayVoice.words(f,b,n);
                var d=SchoolDish.ALL.get(base+j);
                assertTrue(letter.words().getString().contains(b.reader(d.school)));
                assertTrue(letter.words().getString().contains(MorningEdition.remark(b,d)));
                assertEquals(0,letter.menu().getLast().next());
                n=letter.menu().getFirst().next();
            }
            if(code!=0)assertEquals(0,n);
            else assertEquals(0,RelayVoice.words(f,b,n).menu().getFirst().next());
        }
    }
    @Test void eachPersonAndBothHeadlinesChangeTheReply(){
        var red=RelayLettersTest.edition(0);
        var blue=RelayLettersTest.edition(15);
        var voices=new HashSet<String>();
        for(var d:SchoolDish.ALL){
            assertTrue(voices.add(MorningEdition.remark(red,d)));
            assertTrue(voices.add(MorningEdition.remark(blue,d)));
        }
        for(var who:SectCast.ROLL)assertTrue(voices.add(MorningEdition.comment(who)));
    }
}
