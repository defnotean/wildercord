package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VisitorBookTest {
    @Test void privatePerPersonAndPerSchoolAcrossLoads(){
        var a=VisitorBook.EMPTY.with("sect/15/3001/angler",4).with("sect/15/3001/sleeper",1);
        var b=a.with("sect/15/3001/angler",5);
        assertEquals(4,a.find("sect/15/3001/angler"));
        assertEquals(0,a.find("sect/15/3002/angler"));
        assertEquals(5,b.find("sect/15/3001/angler"));
        assertEquals(1,b.find("sect/15/3001/sleeper"));
        assertEquals(2,b.notes().size());
        assertEquals(0,VisitorBook.EMPTY.find("sect/15/3001/angler"));
        var tree=VisitorBook.CODEC.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        assertEquals(b,VisitorBook.CODEC.parse(JsonOps.INSTANCE,tree).getOrThrow());
    }

    @Test void oldestNotesLeaveFirst(){
        var b=VisitorBook.EMPTY;
        for(int i=0;i<VisitorBook.LIMIT+1;i++)b=b.with("friend"+i,2);
        assertEquals(0,b.find("friend0"));
        assertEquals(2,b.find("friend1"));
        assertEquals(VisitorBook.LIMIT,b.notes().size());
    }

    @Test void storiesAndSecondOpinionsAreIndividual() throws Exception {
        var file=Path.of("src/main/resources/assets/wildercord/lang/en_us.json");
        var text=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        String prefix="sect.wildercord.talk.";
        var linked=new HashSet<SectCast>();
        var unique=new HashSet<String>();
        for(var person:SectCast.ROLL){
            assertNotEquals(person,person.friend());
            linked.add(person.friend());
            for(String topic:List.of("hello","again","start","turn","question","answer_a","answer_b",
                "later_a","later_b","friend","report_a","report_b","yes","no")){
                String key=prefix+person.rig()+"."+topic;
                assertTrue(text.has(key),key);
                String line=text.get(key).getAsString();
                assertFalse(line.isBlank(),key);
                if(topic.equals("yes") || topic.equals("no"))assertTrue(line.length()<=23,key);
                else assertTrue(unique.add(line),key);
                if(topic.equals("friend") || topic.startsWith("report_"))assertTrue(line.contains("%1$s"),key);
            }
        }
        assertTrue(linked.containsAll(SectCast.ROLL));
        for(var duty:SectDuty.values())assertTrue(text.has(prefix+"doing."+duty.name().toLowerCase(Locale.ROOT)));
        for(int i=0;i<MastersRules.SCHOOLS;i++)assertTrue(text.has(prefix+"home."+MastersRules.schoolId(i)));
    }
}
