package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Speech;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.STREET_SWEEPER;
import static org.junit.jupiter.api.Assertions.*;

final class PersonalReadingTest {
    @org.junit.jupiter.api.BeforeAll static void setup(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    @Test void aPrintedNameCanCarryAnOfficeButNeverAnotherPersonsVoice(){
        var person=OathholdCitizenRules.identityFor(-35,1,631,STREET_SWEEPER);
        var name=person.givenName();
        assertTrue(PersonalReading.matches(person.fullName(),name));
        assertTrue(PersonalReading.matches(name,name));
        assertFalse(PersonalReading.matches(person.fullName(),"Florian"));
        assertFalse(PersonalReading.matches(person.fullName(),name+"s"));
        assertEquals("shoelace/work",PersonalReading.find(name,DayBook.of(STREET_SWEEPER).ambition()));
        assertEquals("shoelace/heartbeat",PersonalReading.find(name,MarketTalk.later("carry your shoes")));
        assertEquals("shoelace/drawing",PersonalReading.find(name,MarketTalk.later("sketched bridge")));
        assertNull(PersonalReading.find("Florian Fenn",MarketTalk.later("carry your shoes")));
        assertNull(PersonalReading.find(name,MarketTalk.later("carry your shoes")+"!"));
    }
    @Test void everyRecordingIsReachableByExactSentence(){
        int n=0;
        for(var line:Speech.all().values())if(line.key().startsWith("shoelace/")){
            assertEquals(line.key(),PersonalReading.find(line.speaker(),line.words()));
            n++;
        }
        assertEquals(31,n);
    }
}
