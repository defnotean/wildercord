package dev.wildercord.client.oathhold;

import dev.wildercord.folk.Speech;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class PageReadingTest {
    @Test void readsTheWordsThenLooksUpForTheQuestion(){
        var line=Speech.get("shoelace/margin");
        assertNotNull(line);
        var early=PageReading.sample(line,1640);
        var later=PageReading.sample(line,3750);
        assertTrue(early.page()>.91F && later.page()==0 && later.right()>early.right());
        assertTrue(later.smile()>early.smile());
        assertNull(PageReading.sample(line,-1));
        assertNull(PageReading.sample(line,line.duration()));
    }
    @Test void noBorrowedOrExtraSyllables(){
        int closures=0,pauses=0;
        for(var line:Speech.all().values())if(line.key().startsWith("shoelace/")){
            for(int t=0;t<line.duration();t+=17)
                assertEquals(line.mouth(t),PageReading.sample(line,t).mouth());
            for(var phone:line.phones())if(phone.pose()==Speech.Shape.PRESS){
                assertEquals(0,PageReading.sample(line,(phone.from()+phone.until())/2).mouth().open());
                closures++;
            }
            for(var rest:line.rests()){
                assertEquals(Speech.Mouth.CLOSED,PageReading.sample(line,(rest.from()+rest.until())/2).mouth());
                pauses++;
            }
        }
        assertTrue(closures>20 && pauses>10,closures+" closures "+pauses+" pauses");
    }
}
