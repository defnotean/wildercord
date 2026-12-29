package dev.wildercord.aura.world;

import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.RoadForm.*;
import static org.junit.jupiter.api.Assertions.*;

class StrikeBalanceTest {
    @Test void theFreeArmClearsTheRibsDuringAThrustAndAnOverheadChop(){
        float worst=0;
        int frames=0;
        String at="";
        for(int school=0;school<16;school++)for(var actor:List.of(
            new Figure(Kind.TEACHER,school),new Figure(Kind.CROWN,school),new Figure(Kind.HUNTER,6),
            new Figure(Kind.TEACHER,school,0,0),new Figure(Kind.TEACHER,school,3,2))){
            if(actor.kind()==Kind.HUNTER && school>0)continue;
            var attacks=EnumSet.noneOf(Cut.class);
            for(int choice=0;choice<6;choice++){
                attacks.add(actor.decide(choice,false,false,false));
                attacks.add(actor.decide(choice,true,false,false));
                attacks.add(actor.decide(choice,false,false,true));
                attacks.add(actor.decide(choice,false,true,false));
            }
            for(var cut:attacks){
                var form=new RoadForm(actor,cut,4,false,0);
                var before=RoadGrip.fit(form.frame(form.launch,true),form,form.launch,null);
                for(float t=form.launch+.125F;t<=form.finish;t+=.125F){
                    var frame=form.frame(t,true);
                    var after=RoadGrip.fit(frame,form,t,null);
                    for(String joint:List.of("arm_left","fore_left","arm_right","fore_right","hand_right")){
                        float step=1-Math.abs(before.get(joint).dot(after.get(joint)));
                        if(!Float.isFinite(step))fail("nonfinite "+actor+" "+joint);
                        if(step>worst){worst=step;at=actor+" "+cut+" "+t+" "+joint;}
                    }
                    assertEquals(form.frame(t,false).weapon(),frame.weapon());
                    before=after;
                    frames++;
                }
            }
        }
        double angle=2*Math.toDegrees(Math.acos(1-worst));
        System.out.println("ROAD BALANCE "+frames+" active eighths peak "+angle+" degrees "+at);
        assertTrue(frames>12000 && angle<41,at);
    }
}
