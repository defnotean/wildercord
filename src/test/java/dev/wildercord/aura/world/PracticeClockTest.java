package dev.wildercord.aura.world;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PracticeClockTest {
    @Test void promotionRetainsTheOngoingGuardUntilTheNextWholePass(){
        long now=2_080_078_991L;
        for(var p:SectCast.ROLL)if(p.rank.sword())for(int school=0;school<16;school++){
            var form=DiscipleForm.of(p);
            int before=DiscipleLife.initial(p);
            long old=PracticeClock.next(0,now,form,school,8,before,before,117);
            var first=PracticeClock.sample(old,now,0,form,school);
            long at=PracticeClock.start(old)+first.duration();
            for(long tick=Math.max(now,PracticeClock.start(old)+1);tick<at;tick++){
                long current=PracticeClock.next(old,tick,form,school,12,100,100,117);
                assertEquals(old,current,"mid-cut "+p+" "+school);
            }
            long promoted=PracticeClock.next(old,at,form,school,12,100,100,117);
            var after=PracticeClock.sample(promoted,at,0,form,school);
            assertEquals(0,after.phase());
            assertEquals(0,after.seconds(0));
            assertEquals(3,after.grade());
            assertTrue(after.force()>first.force(),p.rig());
            assertTrue(after.duration()<first.duration(),p.rig()+" "+school);
            assertEquals(4.8,PracticeClock.sample(old,at-1,1,form,school).seconds(0),.0001);
            assertEquals(PracticeClock.sample(old,at-1,1,form,school).weight(),after.weight(),.0001);
            assertEquals(promoted,PracticeClock.next(promoted,at+after.duration(),form,school,12,100,100,117));
        }
    }

    @Test void lateObserversUseWorldTicksEvenWhenTheFirstObserverHasGone(){
        var form=DiscipleForm.of(SectCast.RUNNER);
        long saved=PracticeClock.next(0,75,form,4,6,29,26,17);
        long returned=Long.parseLong(Long.toString(saved));
        assertTrue(PracticeClock.valid(saved));
        assertFalse(PracticeClock.valid(0));
        assertFalse(PracticeClock.valid(-1));
        var original=PracticeClock.sample(saved,75,.25F,form,4);
        for(int personalAge:new int[]{0,19,46,971,11_281}){
            long now=75L+original.duration()*14_090_071L+personalAge;
            var seen=PracticeClock.sample(returned,now,.25F,form,4);
            var expected=PracticeClock.sample(saved,75L+personalAge,.25F,form,4);
            assertEquals(expected,seen);
            assertEquals(expected.seconds(.6F),seen.seconds(.6F));
            assertEquals(expected.weight(1.6F),seen.weight(1.6F));
        }
    }

    @Test void eachPupilAndHouseHasAPhysicalCadenceAndAudibleAirOnTheCorrectBeat(){
        int count=0;
        for(var p:SectCast.ROLL)if(p.rank.sword()){
            var form=DiscipleForm.of(p);
            var rhythms=new HashSet<String>();
            for(int school=0;school<16;school++){
                for(int skill:new int[]{DiscipleLife.initial(p),100})for(int energy:new int[]{1,skill}){
                    int mood=energy==1?1:14;
                    long stamp=PracticeClock.next(0,15,form,school,mood,skill,energy,83);
                    long start=PracticeClock.start(stamp);
                    var s=PracticeClock.sample(stamp,start,0,form,school);
                    int n=s.duration();
                    if(skill==100 && energy==skill){
                        float lead=s.seconds(-form.hit(0)*.57F*n);
                        assertTrue(rhythms.add(n+"/"+lead+"/"+s.wake()),p.rig()+" "+school);
                    }
                    float t=-1;
                    for(int i=0;i<=512;i++){
                        float pose=s.seconds(-i/512F*n);
                        assertTrue(pose>t,"hand reversed");
                        t=pose;
                    }
                    int[] sounds=new int[form.beats()];
                    int preps=0;
                    for(int i=0;i<n;i++){
                        var stroke=PracticeClock.sample(stamp,start+i,0,form,school);
                        assertTrue(stroke.weight()>=.78F && stroke.weight()<=1.001F);
                        var cue=PracticeSound.cue(school,stroke);
                        if(cue==null)continue;
                        switch(cue.cut()){
                            case TURN,PLANT,PIVOT,GRIP->preps++;
                            case CUT,RISE,THRUST,SWING->{
                                for(int j=0;j<form.beats();j++)if(stroke.beat()==form.hit(j))sounds[j]++;
                                assertEquals(0,stroke.offset()+PracticeSound.advance(cue.cut(),cue.rate()),.501F);
                            }
                            default->fail("false clash");
                        }
                    }
                    assertEquals(1,preps,p.rig());
                    for(int j=0;j<form.beats();j++){
                        assertEquals(form.hit(j)*4.8F,s.seconds(-form.hit(j)*n),.00001);
                        assertEquals(1,sounds[j],p.rig()+" "+school+" "+skill+" "+energy+" "+j);
                    }
                    count++;
                }
            }
        }
        assertEquals(1024,count);
    }
}
