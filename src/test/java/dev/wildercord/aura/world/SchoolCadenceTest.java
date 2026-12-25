package dev.wildercord.aura.world;

import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SchoolCadenceTest {
    @Test
    void everySchoolHasItsOwnRhythmAndAReadableOpening() {
        var clocks=new HashSet<List<Integer>>();
        var paths=new HashSet<List<Double>>();
        for(int i=0;i<MastersRules.SCHOOLS;i++) {
            String name=MastersRules.schoolId(i);
            var pace=SchoolCadence.of(name);
            assertEquals(i,pace.ordinal(),name);
            assertTrue(clocks.add(List.of(pace.sweep,pace.point,pace.cast,pace.rest)),name);
            assertTrue(paths.add(List.of(pace.progress(.27),pace.progress(.61),pace.arc(.29))),name);
            for(var move : List.of(MastersRules.Move.THRUST,MastersRules.Move.SWEEP,
                    MastersRules.Move.BREAK_CAST,MastersRules.Move.CRESCENT)) {
                assertTrue(pace.tell(move)>=8 && pace.tell(move)<=15,name);
                assertTrue(pace.recovery(move)>=6 && pace.recovery(move)<=14,name);
            }
            for(int tick=0;tick<70;tick++)
                assertTrue(pace.progress(tick/70d)<=pace.progress((tick+1)/70d),name);
        }
        assertEquals(16,clocks.size());
        assertEquals(16,paths.size());
        for(var t : MasterTechniques.all()) {
            assertTrue(t.impact(0)>=8,t.key());
            for(var s : t.strikes()) assertTrue(s.tell()>=6,t.key());
        }
    }

    @Test
    void everyDisciplineChangesFootingAndReadsMovementWithoutRepeatingTheLastForm() {
        var evasions=new HashSet<Double>();
        var rotations=new HashSet<List<Integer>>();
        for(var style : SchoolCadence.values()) {
            assertTrue(evasions.add(style.sidestepAngle(0)));
            var choices=new java.util.ArrayList<Integer>();
            int school=style.ordinal(),last=0,prior=0;
            for(int i=0;i<48;i++) {
                int phase=i%3;
                double distance=i%2==0?3.4:4.75;
                var pick=style.reply(distance,(i&2)!=0,(i&4)!=0,(i&8)!=0,i,phase,0);
                var form=SchoolForms.choose(school,distance,MastersRules.AURA_MAX,phase,last,prior,pick);
                assertNotNull(form,style.name());
                assertEquals(school,form.school());
                if(i==0) assertEquals(SchoolForms.FIRST+4*school,form.id());
                assertNotEquals(last,form.id());
                prior=last;
                last=form.id();
                choices.add(style.usesField(i,distance,phase)?last%4:-1);
            }
            assertTrue(rotations.add(choices),style.name());
        }
        assertEquals(16,rotations.size());
    }

    @Test
    void allSchoolPathsReturnToTheirAnnouncedEndpoint() {
        for(var form : SchoolForms.all()) {
            var pace=SchoolCadence.of(MastersRules.schoolId(form.school()));
            for(var beat : form.beats()) {
                double x=0,z=0;
                for(int n=0;n<beat.tell();n++) {
                    double a=(double)n/beat.tell(),b=(n+1d)/beat.tell();
                    double p=pace.progress(b)-pace.progress(a);
                    x+=beat.across()*p+pace.arc(b)-pace.arc(a);
                    z+=beat.advance()*p;
                }
                assertEquals(beat.across(),x,1e-6);
                assertEquals(beat.advance(),z,1e-6);
            }
        }
    }
}
