package dev.wildercord.aura.world;

import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.FenceSound.Cut.*;
import static org.junit.jupiter.api.Assertions.*;

class PracticeSoundTest {
    @Test void eachVisibleStrokeHasOneAirSoundAndNeverInventsAContact(){
        for(int school=0;school<MastersRules.SCHOOLS;school++){
            for(var person:SectCast.ROLL){
                if(!person.rank.sword())continue;
                var form=DiscipleForm.of(person,person.rank);
                for(int strength:new int[]{DiscipleLife.initial(person),81,100}){
                    for(int energy:new int[]{1,strength}){
                        int n=form.period(strength);
                        int[] heard=new int[form.beats()];
                        int preps=0;
                        for(int age=-n;age<2*n;age++){
                            var stroke=form.sample(age,0,strength,energy);
                            var cue=PracticeSound.cue(school,stroke);
                            if(cue==null)continue;
                            assertTrue(.1<=cue.gain() && cue.gain()<.7);
                            if(EnumSet.of(GRIP,TURN,PLANT,PIVOT).contains(cue.cut())){
                                preps++;
                                continue;
                            }
                            assertTrue(EnumSet.of(CUT,SWING,THRUST,RISE).contains(cue.cut()));
                            int advance=PracticeSound.advance(cue.cut(),cue.rate());
                            assertEquals(0,stroke.offset()+advance,.501F);
                            boolean counted=false;
                            for(int i=0;i<form.beats();i++)if(form.hit(i)==stroke.beat()){
                                heard[i]++;
                                counted=true;
                            }
                            assertTrue(counted);
                        }
                        String who=school+" "+person+" "+strength;
                        assertEquals(3,preps,who);
                        for(int cuts:heard)assertEquals(3,cuts,who);
                    }
                }
            }
        }
    }
    @Test void legacySeatAndRoleDisagreementUsesTheSameGradeAsTheBody(){
        for(var person:SectCast.ROLL)for(var grade:SectRole.values())if(grade.sword()){
            var clock=DiscipleForm.of(person,grade);
            assertEquals(grade,clock.pupil().rank);
            if(person.rank==grade)assertSame(DiscipleForm.of(person),clock);
        }
    }
}
