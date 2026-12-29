package dev.wildercord.aura.world;

import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class TeacherMovementTest {
    private static final List<String> ARMS=List.of("arm_right","fore_right","arm_left","fore_left");

    private static EnumSet<Cut> taught(Figure actor){
        var lesson=EnumSet.of(Cut.RIPOSTE);
        for(int k=0;k<4;k++){
            lesson.add(actor.decide(k,false,false,false));
            lesson.add(actor.decide(k,true,false,false));
            lesson.add(actor.decide(k,false,false,true));
        }
        return lesson;
    }

    @Test void noElbowOrForearmReversalsDuringTheSchoolsPreparations(){
        int n=0,forms=0;
        float worst=0;
        String at="";
        for(int i=0;i<16;i++)for(var actor:List.of(new Figure(Kind.TEACHER,i),
                new Figure(Kind.TEACHER,i,0,0),new Figure(Kind.TEACHER,i,3,2))){
            for(int level:new int[]{1,5})for(var cut:taught(actor)){
                var form=new RoadForm(actor,cut,level,false,0);
                var last=form.frame(0,true);
                forms++;
                for(float t=.125F;t<=form.launch;t+=.125F){
                    var pose=form.frame(t,true);
                    for(String part:ARMS){
                        float dot=Math.abs(pose.joints().get(part).dot(last.joints().get(part)));
                        if(!Float.isFinite(dot))fail("nonfinite "+part+" "+actor);
                        if(1-dot>worst){
                            worst=1-dot;
                            at=actor+" "+cut+" "+part+" "+t;
                        }
                    }
                    last=pose;
                    n++;
                }
            }
        }
        double max=Math.toDegrees(2*Math.acos(1-worst));
        System.out.println("LESSON LOAD "+forms+" forms "+n+" eighths worst "+max+" degrees "+at);
        assertTrue(max<36,at);
    }

    @Test void freeHandTakesAHeavyHiltOnceAndComesAwayAfterTheCheck(){
        for(var cut:List.of(Cut.HEAD,Cut.HEW,Cut.BELL)){
            var actor=new Figure(Kind.TEACHER,school("iron"),2,2);
            var form=new RoadForm(actor,cut,4,false,0);
            assertEquals(0,form.support(0));
            assertEquals(0,form.support(form.launch-3));
            assertEquals(form.brace/2,form.support(form.launch-1.5F),.001);
            assertEquals(form.brace,form.support(form.launch));
            assertEquals(form.brace,form.support(form.finish));
            assertEquals(0,form.support(form.length));
            var ready=FighterRig.pose(RoadForm.rest(actor.waiting(),actor.waiting(),0),true,
                actor.scale(),actor.weapon(),true);
            var released=LessonGuard.recover(form,form.length,form.contact);
            for(String part:ARMS)
                assertEquals(1,Math.abs(ready.joints().get(part).dot(released.joints().get(part))),.0001);
        }
    }
}
