package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Speech;
import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RailRubbing.*;
import static org.junit.jupiter.api.Assertions.*;

final class RailRubbingTest {
    private static final UUID A=new UUID(18,31),C=new UUID(17,39),P=new UUID(76,19),Q=new UUID(32,45);
    private static final RailRubbing plan=new RailRubbing(A,C,P,123,0,true,AGREED);
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void bothMarksMustBeVisibleFromTheLanding(){
        assertTrue(room(.092,0,0));
        assertTrue(room(-.081,.11,.093));
        assertFalse(room(-.618,0,-1.168));
        assertFalse(room(.16,0,-.17));
        assertFalse(room(0,.5,0));
        assertFalse(room(.2,0,0));
    }
    @Test void noNewSheetFromAChangedClockOrASecondPlayer(){
        assertTrue(plan.belongs(BOAT,A));
        assertFalse(plan.belongs(BOAT,C));
        assertFalse(plan.display(A,C,plan,16*CityHours.DAY));
        assertSame(plan,plan.drawn(C));
        var sheet=plan.drawn(A);
        assertTrue(sheet.belongs(BOAT,A));
        assertFalse(sheet.belongs(LANDING,C));
        assertFalse(sheet.display(A,C,plan,23000));
        assertTrue(sheet.display(A,C,plan,35000));
        assertFalse(sheet.display(A,C,null,35000));
        assertFalse(sheet.display(Q,C,plan,35000));
        assertFalse(sheet.display(A,Q,plan,35000));
        for(var other:List.of(new RailRubbing(A,C,P,124,0,true,AGREED),new RailRubbing(A,C,Q,123,0,true,AGREED),
            new RailRubbing(A,C,P,123,1,true,AGREED),new RailRubbing(A,C,P,123,0,false,AGREED),
            new RailRubbing(A,Q,P,123,0,true,AGREED),new RailRubbing(Q,C,P,123,0,true,AGREED))){
            assertFalse(sheet.display(A,C,other,35000));
        }
        var kept=plan.delivered(C);
        assertFalse(sheet.display(A,C,kept,35000));
        assertFalse(sheet.delivered(A).offer(A,P));
        assertSame(kept,kept.given(C,Q));
        assertSame(kept,kept.given(A,P));
        assertTrue(kept.offer(C,P));
        assertFalse(kept.given(C,P).offer(C,P));
        assertFalse(new RailRubbing(A,C,LifeHistory.NONE,123,0,true,SEEN).offer(C,LifeHistory.NONE));
    }

    @Test void readValidCopiesAndRejectDamagedStages(){
        for(int stage=AGREED;stage<=GIVEN;stage++){
            var note=new RailRubbing(A,C,P,123,0,true,stage);
            var json=CODEC.encodeStart(JsonOps.INSTANCE,note).getOrThrow();
            assertEquals(note,CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
            json.getAsJsonObject().addProperty("stage",stage==GIVEN?0:GIVEN+1);
            assertTrue(CODEC.parse(JsonOps.INSTANCE,json).isError());
        }
        assertFalse(new RailRubbing(A,A,P,123,0,true,AGREED).belongs(BOAT,A));
        assertFalse(new RailRubbing(A,C,A,123,0,true,SEEN).offer(C,A));
    }

    @Test void absenceCanOnlyFinishWorkThatWasActuallyInProgress(){
        assertEquals(0,plan.continued(A,0,30,2000));
        assertEquals(0,plan.continued(A,96,30,2000));
        assertEquals(0,plan.continued(A,26,0,2000));
        assertEquals(0,plan.continued(C,26,30,2000));
        assertEquals(0,plan.continued(A,26,30,29));
        assertEquals(0,plan.drawn(A).continued(A,26,30,2000));
        assertEquals(26,plan.continued(A,26,30,31));
        assertEquals(54,plan.continued(A,26,30,59));
        assertEquals(95,plan.continued(A,26,30,2000));
        assertEquals(95,plan.continued(A,1,30,Long.MAX_VALUE));
    }

    @Test void aSingleStartMarkWorksAcrossTheClockWrapAndExpires(){
        for(long tick:new long[]{0,65505L,(1L<<43)+9}){
            for(boolean box:List.of(false,true)){
                int cue=LowBank.pass(tick,box);
                assertEquals(box?4:3,cue&7);
                assertEquals(-1,LowBank.elapsed(cue,tick-1));
                for(int phase=0;phase<96;phase++)assertEquals(phase,LowBank.elapsed(cue,tick+phase));
                assertEquals(-1,LowBank.elapsed(cue,tick+96));
            }
        }
        for(int prop=0;prop<=2;prop++)assertEquals(-1,LowBank.elapsed(prop,0));
    }

    @Test void canWorkOnAQuietDayButKeepsFoodRestAndWeatherFirst(){
        for(var task:CityHours.Task.values()){
            boolean can=switch(task){
                case DUTY,RECOVER,STROLL,SHOP,VISIT->true;
                default->false;
            };
            assertEquals(can,plan.work(A,task,22,34),task.name());
            assertFalse(plan.work(A,task,79,34));
            assertFalse(plan.work(A,task,27,87));
            assertFalse(plan.work(C,task,22,34));
            assertFalse(plan.drawn(A).work(A,task,22,34));
        }
    }

    @Test void lateCallersWaitForAnotherDay(){
        assertTrue(canStart(10900));assertFalse(hour(10899));
        assertTrue(canStart(36000));assertTrue(hour(12899));
        assertFalse(canStart(12899));assertFalse(hour(12900));
        assertTrue(LowBank.suggest(60,64,10));
        assertFalse(LowBank.suggest(60,64,-1));
        assertFalse(LowBank.suggest(34,61,100));
    }

    @Test void allRecordedRepliesBelongToTheRightNeighbour(){
        var keys=new HashSet<>(List.of("unfold","thanks"));
        for(var box:List.of(false,true))for(var here:List.of(false,true)){
            for(int i=0;i<11;i++)keys.add(LowBank.turn(false,box,here,i));
            for(int i=0;i<4;i++)keys.add(LowBank.turn(true,box,here,i));
        }
        assertEquals(23,keys.size());
        for(String id:keys){
            var line=Speech.get("tilt/"+id);
            assertNotNull(line,id);
            assertEquals(LowBank.carpenter(id)?LowBank.CARPENTER:LowBank.FRIEND,line.speaker(),id);
            assertEquals(LowBank.words(id),line.words(),id);
            assertFalse(line.phones().isEmpty(),id);
            assertEquals(Speech.Mouth.CLOSED,line.mouth(-1),id);
            assertEquals(Speech.Mouth.CLOSED,line.mouth(line.duration()),id);
            assertTrue(line.phones().getLast().until()<=line.ticks()*50,id);
        }
    }

    @Test void theSameHeightsAndTwoDifferentSouvenirs(){
        var box=RailPortrait.draw(true);var rail=RailPortrait.draw(false);
        assertEquals(128*128,box.length);
        assertArrayEquals(box,RailPortrait.draw(true));
        assertArrayEquals(rail,RailPortrait.draw(false));
        assertArrayEquals(Arrays.copyOf(box,128*68),Arrays.copyOf(rail,128*68));
        int changed=0;
        for(int i=0;i<box.length;i++){
            assertNotEquals(0,box[i]&252);assertNotEquals(0,rail[i]&252);
            if(box[i]!=rail[i])changed++;
        }
        assertTrue(changed>750,"box and pencil "+changed);
    }

    @Test void aFullBackpackLeavesArmourAndOffHandAlone(){
        assertEquals(-1,RailPortrait.empty(41,i->i>=36));
        assertEquals(35,RailPortrait.empty(41,i->i>=35));
        assertEquals(0,RailPortrait.empty(41,i->true));
        assertEquals(-1,RailPortrait.empty(5,i->i==5));
        assertEquals(4,RailPortrait.empty(5,i->i==4));
    }
}
