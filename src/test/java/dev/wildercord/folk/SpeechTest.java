package dev.wildercord.folk;

import dev.wildercord.folk.Speech.Mouth;
import dev.wildercord.folk.Speech.Shape;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeechTest {
    @Test void deliverAtTheCorrectTimeEvenWhenSpeechIsMuted(){
        assertNull(Speech.get("elsewhere"));
        var l=Speech.get("esme/thumb");
        assertEquals("Esme Tal",l.speaker());
        assertEquals(Mouth.CLOSED,l.mouth(-1));
        assertEquals(Mouth.CLOSED,l.mouth(1600));
        assertEquals(Mouth.CLOSED,l.mouth(l.duration()));
        assertNotEquals(Mouth.CLOSED,l.mouth(825));
        assertNotEquals(Mouth.CLOSED,l.mouth(3020));
    }
    @Test void wordBreaksAndCompleteSeals(){
        var symbols=new HashSet<String>();
        var events=new HashSet<String>();
        for(var line:Speech.all().values()){
            assertTrue(events.add(line.event()));
            assertTrue(line.ticks()*50>=line.duration());
            assertTrue(line.ticks()*50<line.duration()+50);
            assertNotNull(Speech.class.getResource("/assets/wildercord/sounds/voice/en_us/"+line.key()+".ogg"));
            int last=0;
            for(var p:line.phones()){
                assertTrue(p.from()>=last && p.until()>p.from());
                last=p.until();
                var m=line.mouth((p.from()+p.until())/2);
                assertTrue(m.open()>=0 && m.open()<=1);
                if(p.pose()==Shape.PRESS || p.pose()==Shape.REST)assertEquals(0F,m.open());
                if(p.pose()==Shape.TEETH && m!=Mouth.CLOSED)assertTrue(m.teeth()>.5F);
                symbols.add(p.symbol());
            }
            assertTrue(Math.abs(line.duration()-last)<=50,"misaligned "+line.key());
        }
        assertTrue(symbols.containsAll(List.of("P","M","B","V","F","SIL","OW","IY","TH")));
        assertTrue(events.size()>=40);
    }
    @Test void pellaCuesAreSpecificToThePageAndKeepTheVowSeparate(){
        var found=new HashSet<String>();
        for(String page:List.of("cold","awake","standing","recipe","progress.cold","progress.awake",
                "healed","story","bell","done","work","waiting","line2","declined","absent")){
            String key=Pella.recording("message.wildercord.sacred_pig."+page);
            assertFalse(key.isEmpty(),page);
            assertTrue(found.add(key),page);
            assertEquals("Sister Pella",Speech.get("pella/"+key).speaker());
        }
        assertNotNull(Speech.get("pella/together"));
        assertEquals("",Pella.recording("message.wildercord.sacred_pig.confirm"));
        assertEquals("",Pella.recording("message.wildercord.sacred_pig.another"));
        assertEquals("",Pella.recording("message.wildercord.other.cold"));
    }
    @Test void roundedAndWideVowelsAreDistinct(){
        var a=Mouth.key(Shape.ROUND);var b=Mouth.key(Shape.WIDE);
        assertTrue(a.width()<b.width() && a.round()>b.round());
        assertEquals(0F,Mouth.key(Shape.PRESS).open());
        assertTrue(Mouth.key(Shape.TONGUE).tongue()>.7F);
    }
}
