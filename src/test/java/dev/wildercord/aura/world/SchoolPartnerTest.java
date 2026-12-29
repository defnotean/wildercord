package dev.wildercord.aura.world;

import dev.wildercord.aura.world.CourtWalk.Moment;
import dev.wildercord.aura.world.CourtWalk.Place;
import dev.wildercord.aura.world.CourtWalk.Visit;
import dev.wildercord.aura.world.RoadForm.Cut;
import dev.wildercord.aura.world.TrainingNotes.Mark;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.TrainingNotes.Outcome.*;
import static org.junit.jupiter.api.Assertions.*;

class SchoolPartnerTest {
    @Test void taughtGuardsRequireContactForAParryAndMovementRequiresALiveEdge(){
        assertEquals(PARRY,TrainingNotes.result(true,true,false,true));
        assertEquals(TOUCH,TrainingNotes.result(false,true,true,true));
        assertEquals(DODGE,TrainingNotes.result(false,false,true,true));
        assertEquals(DODGE,TrainingNotes.result(true,false,true,true));
        assertEquals(SET,TrainingNotes.result(true,false,false,true));
        assertEquals(SHORT,TrainingNotes.result(false,false,false,true));
        assertEquals(OUT,TrainingNotes.result(true,false,true,false));
        assertTrue(SET.earned && PARRY.earned && DODGE.earned);
        assertFalse(OUT.earned || TOUCH.earned || SHORT.earned);
        assertNotEquals(new Mark(Cut.SCYTHE,PARRY).answer(),new Mark(Cut.SCYTHE,SET).answer());
    }

    @Test void rememberAnActualOpeningBeforeCelebratingOtherCatches(){
        var seen=new HashSet<String>();
        for(var cut:Cut.values())if(cut!=Cut.WAVE){
            var gap=new Mark(cut,TOUCH);
            assertTrue(seen.add(gap.advice()));
            assertTrue(gap.repeat());
            assertTrue(gap.recall().contains(gap.advice()));
            var caught=new Mark(cut,PARRY);
            assertFalse(caught.repeat());
            assertEquals(gap,TrainingNotes.remember(gap,caught));
            assertEquals(gap,TrainingNotes.remember(caught,gap));
            for(var outcome:TrainingNotes.Outcome.values()){
                var note=new Mark(cut,outcome);
                assertEquals(note,Mark.parse(note.key()));
                assertFalse(note.recall().isBlank());
            }
        }
        assertNull(Mark.parse("yard/HEW/NEW"));
        assertNull(Mark.parse("yard/WAVE/TOUCH"));
        assertNull(Mark.parse("yard/HEW/TOUCH/"));
        assertNull(Mark.parse("school.spring"));
    }

    @Test void onlyDistanceActuallySharedCountsEvenWithRealFollowLag(){
        var steps=new CourtWalk.Steps();
        for(int i=0;i<90;i++)assertEquals(0,steps.count(.22,0,16,true));
        assertEquals(0,steps.count(4,.22,9,true));
        for(int i=0;i<90;i++)assertEquals(0,steps.count(0,.22,9,true));
        assertEquals(0,steps.count(.25,1.3,2,true));
        assertEquals(0,steps.count(.25,.2,82,true));
        assertEquals(0,steps.count(.25,.2,6,false));
        assertEquals(0,steps.count(Double.NaN,.2,6,true));
        for(int i=0;i<8;i++)assertEquals(0,steps.count(.25,0,9,true));
        for(int i=1;i<=8;i++)assertEquals(.25*i,steps.count(0,.25,9,true));
        for(int i=1;i<=50;i++)assertEquals(2+.20*i,steps.count(.2,.2,9,true),1e-6);
        assertEquals(12,steps.count(20,20,9,true),1e-6);
    }

    @Test void everyWalkNoteNamesTheRightPlaceAndRetainsItsOccasion(){
        var places=new HashSet<Place>();
        for(int x=-77;x<=77;x++)for(int z=-30;z<=30;z++)places.add(Place.at(x,z));
        assertEquals(Place.values().length,places.size());
        assertEquals(Place.TABLE,Place.at(60,-12));
        assertEquals(Place.WATER,Place.at(30,-23));
        assertEquals(Place.BELL,Place.at(13,26));
        assertEquals(Place.STONES,Place.at(-34,-5));
        for(var place:places)for(var moment:Moment.values()){
            var visit=new Visit(place,moment);
            assertEquals(visit,Visit.parse(visit.key()));
            assertTrue(visit.recall().contains(place.name));
            assertTrue(visit.key().length()<=96);
        }
        assertNull(Visit.parse("walk/BRIDGE/RAIN"));
        assertNull(Visit.parse("walk/WATER/FROST"));
        assertNull(Visit.parse("school.night"));
        var voices=new HashSet<String>();
        for(var p:SectCast.ROLL)assertTrue(voices.add(CourtWalk.habit(p)));
        for(var s:SchoolCadence.values())assertTrue(voices.add(CourtWalk.school(s)));
        assertEquals(37,voices.size());
    }
}
