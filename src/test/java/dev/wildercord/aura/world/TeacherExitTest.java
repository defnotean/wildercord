package dev.wildercord.aura.world;

import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class TeacherExitTest {
    @Test void aMissCarriesTheHandsAroundTheShoulderBeforeTheNextGuard(){
        float worst=0;
        int frames=0;
        String at="";
        for(int school=0;school<16;school++)
            for(var actor:List.of(new Figure(Kind.TEACHER,school),new Figure(Kind.TEACHER,school,3,2),
                    new Figure(Kind.CROWN,school),new Figure(Kind.HUNTER,6))){
                if(actor.kind()==Kind.HUNTER && school!=0)continue;
                var moves=EnumSet.noneOf(Cut.class);
                for(int k=0;k<6;k++){
                    moves.add(actor.decide(k,false,false,false));
                    moves.add(actor.decide(k,true,false,false));
                    moves.add(actor.decide(k,false,true,false));
                    moves.add(actor.decide(k,false,false,true));
                }
                for(var cut:moves){
                    var form=new RoadForm(actor,cut,4,false,0);
                    var last=RoadGrip.fit(form.frame(form.finish,true),form,form.finish,null);
                    for(float t=form.finish+.125F;t<=form.length;t+=.125F){
                        var frame=form.frame(t,true);
                        var now=RoadGrip.fit(frame,form,t,null);
                        for(String bone:List.of("fore_left","arm_left","fore_right","arm_right","hand_right")){
                            float step=1-Math.abs(last.get(bone).dot(now.get(bone)));
                            if(step>worst){worst=step;at=actor+" "+cut+" "+bone+" "+t;}
                            assertTrue(Float.isFinite(step));
                        }
                        assertFalse(form.dangerous((int)Math.ceil(t)));
                        if(actor.weapon().lowest(frame.weapon())<-.015F)
                            fail("tip struck the floor "+actor+" "+cut+" "+t);
                        frames++;
                        last=now;
                    }
                }
            }
        double angle=Math.toDegrees(2*Math.acos(1-worst));
        System.out.println("ROAD EXIT "+frames+" eighths peak "+angle+" degrees "+at);
        assertTrue(angle<40,at);
    }
}
