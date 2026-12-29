package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.CourtGuest;
import dev.wildercord.world.sites.oathhold.HearingTurn;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.HearingTurn.*;
import static org.junit.jupiter.api.Assertions.*;

class HearingPoseTest {
    private final Map<String,Map<String,Vector3f>> models=new HashMap<>();

    @Test void theFittedElbowsKeepThePetitionersHandsOnTheTrayAndSilk(){
        int frames=0;
        for(var person:CourtGuest.ALL)if(person.hearing()!=null || person.usher()){
            var role=person.post().archetype();
            for(int style=0;style<4;style++){
                String rig=CityDress.rig(role,style);
                var pivot=models.computeIfAbsent(rig,NaveFaceTest::pivots);
                float height=CityDress.height(role,style|(style*2<<10));
                for(int action=LISTEN;action<=TRY;action++)for(int plan=1;plan<=2;plan++){
                    long cue=cue(7331,action,SPAN,plan);
                    for(int age:new int[]{0,3,19,32,NOD-1,NOD,NOD+1,71,91}){
                        int frame=pose(cue,7331+age,age>=NOD?plan:0);
                        var h=LampHands.at(person,7331+age,0,height,true,0,0,false,frame);
                        assertTrue(HearingHands.live(h));
                        assertTrue(h.joints().get("mouth").equals(new Quaternionf(),.001F),"silent mouth");
                        for(int s:new int[]{-1,1}){
                            var wrist=NaveFaceTest.wrist(h,s,pivot);
                            var drift=wrist.distance(h.hand(s));
                            assertTrue(drift<.013,()->person.name()+" "+rig+" "+drift);
                        }
                        if(person.usher())assertTrue(h.hand(1).distance(h.hand(-1))>6,"staff grips");
                        if(person.hearing()!=null && !person.drill()){
                            double spread=h.hand(1).distance(h.hand(-1));
                            assertTrue(spread>7.4 && spread<9.18,person.name()+" "+spread);
                        }
                        frames++;
                    }
                }
            }
        }
        assertEquals(5184,frames);
    }
    @Test void eachRoadHasAPhysicalModelAndTwoRecognisableWitnessMarks(){
        var output=new NaveFaceTest.Count();
        var paint=new FairPaint(new PoseStack().last(),output,true);
        var origin=paint.pos(2,3,4);
        var widths=new HashSet<Float>();
        var faces=new HashSet<Double>();
        for(var role:CourtGuest.ALL){
            for(int style=0;style<4;style++){
                String rig=CityDress.rig(role.post().archetype(),style);
                var pivots=models.computeIfAbsent(rig,NaveFaceTest::pivots);
                var shoulder=pivots.get("arm_right").x;
                var depth=CourtTools.facing(role,shoulder);
                assertTrue(depth>shoulder*.55 && depth<shoulder*.86,rig+" "+depth);
                if(role.id()==7){widths.add(shoulder);faces.add(depth);}
                var shapes=new HashSet<Long>();
                for(int badge=0;badge<3;badge++){
                    int p=(role.hearing()!=null || role.usher())?pose(cue(440,TRY,SPAN,2),482,badge):0;
                    var h=LampHands.at(role,482,0,1,true,0,0,false,p);
                    output.vertices=0;output.point=0;
                    if(HearingHands.live(h)){
                        h=h.wearing(HearingHands.expression(h,481));
                        NaveHands.perform(paint,h,481,2);
                        assertEquals(origin,paint.pos(2,3,4));
                    }
                    h.draw(paint,2,15728880,shoulder);
                    assertEquals(origin,paint.pos(2,3,4));
                    assertTrue(output.vertices>90 && output.vertices<18700,rig+" "+output.vertices);
                    shapes.add(output.point);
                }
                if(role.hearing()!=null)assertEquals(3,shapes.size(),role.name());
            }
        }
        assertEquals(4,widths.size());assertEquals(4,faces.size());
    }
    @Test void longPrivateTurnsAndLateArrivalKeepOneClock(){
        for(long stamp:new long[]{99,1_540_032_010L,(1L<<40)-74}){
            long signal=cue(stamp,SPEAK,349,2);
            long wire=((signal+1)<<7)|59;
            assertEquals(signal,(wire>>>7)-1);
            assertEquals(0,pose(signal,stamp-1,0));
            assertEquals(0,pose(signal,stamp+349,0));
            for(int i=0;i<349;i++){
                int frame=pose(signal,stamp+i+.25,1);
                assertEquals(SPEAK,action(frame));assertEquals(1,ribbon(frame));
                assertEquals(2,plan(frame));assertEquals(i+.25,age(frame));
                assertTrue(HearingTurn.weight(frame)>=0 && HearingTurn.weight(frame)<=1);
            }
            var motion=cue(stamp,TRY,SPAN,1);
            assertEquals(1,lift(pose(motion,stamp+NOD,1)),.0001);
            assertEquals(2,ribbon(pose(-1,stamp,2)));
        }
    }
}
