package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Temperament;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.DUTY;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static org.junit.jupiter.api.Assertions.*;

class MarketCallsTest {
    private static final UUID QUENTIN=new UUID(783,84),ALARIC=new UUID(784,1);
    private static CityHours.Rhythm hours(CivicRoads.Home h,UUID id){
        return CityHours.make(h,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
            Temperament.innate(id,SOCIABILITY),false,false);
    }
    @Test void aVisitorOnlyStartsAFullConversationWhenBothHaveTime(){
        var h=CivicRoads.find(-15,1,615,TOWNSFOLK);
        var other=CivicRoads.find(-24,1,615,TOWNSFOLK);
        assertSame(other,h.friend());
        var guest=hours(h,QUENTIN);
        var host=hours(other,ALARIC);
        assertEquals(0,MarketHours.room(guest,3105,DUTY,false));
        int room=MarketHours.room(guest,3226,DUTY,false);
        assertTrue(room>=1100);
        assertTrue(MarketWalk.enoughTime(host,3302,room-160,22,15));
        assertFalse(MarketWalk.enoughTime(host,3302,Doorstep.FOUR_TURNS-1,22,15));
        long dinner=LastHeel.bell(host,3302);
        assertFalse(MarketWalk.enoughTime(host,dinner-47,room,22,15));
        int salt=CityHours.mix(guest.salt(3226)^ALARIC.hashCode());
        for(boolean yes:new boolean[]{true,false})
            assertEquals(1,Doorstep.choose(salt,yes,TOWNSFOLK.ordinal(),0,21,Temperament.innate(QUENTIN,COMPASSION)));
        var story=DayBook.of(TOWNSFOLK);
        assertTrue(story.line(1,0).contains("pear"));
        assertTrue(story.line(1,2).contains("supper"));
    }
    @Test void roomForAllFourRepliesIncludingTheWaitToFinish(){
        for(var job:OathholdCitizenRules.Archetype.values()){
            var book=DayBook.of(job);
            for(int topic=0;topic<=2;topic++){
                int last=5;
                for(int i=0;i<4;i++){
                    var line=topic==2?Doorstep.roundLine(i,71,40):book.line(topic,i);
                    last+=5+Math.clamp(line.length()+29,64,135);
                }
                assertTrue(last<=Doorstep.FOUR_TURNS,job+" "+last);
            }
        }
    }
}
