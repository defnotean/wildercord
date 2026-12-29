package dev.wildercord.aura.world;

import dev.wildercord.aura.world.BedrockWatch.Beat;
import dev.wildercord.aura.world.WatchWeapon.Action;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.EnumSet;
import java.util.List;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BedrockWatchTest {
    @Test void everyWatchStrokeTracksTheRenderedPointAndActiveClock(){
        for(var move:List.of(Action.THRUST,Action.DRIVE,Action.SWING)){
            for(boolean veteran:new boolean[]{false,true}){
                long cue=move.send(400,37,veteran);
                assertNull(BedrockWatch.watch(cue,399,0,171));
                for(int age=0;age<move.duration;age++){
                    var frame=BedrockWatch.watch(cue,400+age,0,171);
                    assertNotNull(frame);
                    assertEquals(move.active(age)?Beat.STRIKE:age<=move.first?Beat.LOAD:Beat.READY,frame.beat());
                    assertEquals(4,frame.offsets().size());
                    var pose=WatchWeapon.fromCue(cue,age,1);
                    var expected=pose.world(Action.bearing(cue),CityDress.height(Archetype.CITY_WATCHMAN,0))
                        .transformPosition(0,23.2F,-1.12F,new Vector3f());
                    var tip=frame.offsets().getFirst();
                    assertEquals(expected.x,tip.x,1e-6);
                    assertEquals(expected.y,tip.y,1e-6);
                    assertEquals(expected.z,tip.z,1e-6);
                }
                assertNull(BedrockWatch.watch(cue,400+move.duration,0,171));
            }
        }
    }
    @Test void aCallOrAWithdrawalDoesNotLookLikeAnotherAttack(){
        assertNull(BedrockWatch.watch(0,50,0,0));
        for(var move:List.of(Action.SIGNAL,Action.YIELD,Action.POST,Action.SET,Action.STUMBLE,Action.STAND)){
            var frame=BedrockWatch.watch(move.send(5,0),8,0,0);
            assertEquals(switch(move){
                case SIGNAL->Beat.SIGNAL;
                case YIELD,STUMBLE,STAND->Beat.FALL_BACK;
                default->Beat.READY;
            },frame.beat());
        }
        assertNotEquals(BedrockWatch.watch(Action.POST.send(5,0,true),8,0,0).tint(),
            BedrockWatch.watch(Action.POST.send(5,0,false),8,0,0).tint());
    }
    @Test void allHousesFollowTheCommittedMetalAndLeaveRealGapsBetweenStrokes(){
        var houses=EnumSet.noneOf(OathForm.House.class);
        int spells=0,combinations=0;
        int tell=16;
        float yaw=-44;
        for(var house:OathForm.House.values())for(int id=1;id<=OathForm.GIVE_GROUND;id++){
            if(id==19 && house!=OathForm.House.BASTION)continue;
            var form=new OathForm(house,id);
            assertNull(BedrockWatch.knight(form,-1,tell,yaw));
            assertNull(BedrockWatch.knight(form,form.through(tell)+1,tell,yaw));
            for(int i=0;i<form.strokes();i++){
                int start=form.start(tell,i);
                int contact=form.contact(tell,i);
                if(form.bone(i)==null){
                    assertNull(BedrockWatch.knight(form,contact,tell,yaw));
                    if(form.damage())spells++;
                    continue;
                }
                houses.add(house);
                var frame=BedrockWatch.knight(form,contact,tell,yaw);
                assertEquals(Beat.LOAD,BedrockWatch.knight(form,start,tell,yaw).beat());
                assertEquals(Beat.STRIKE,frame.beat());
                var leading=OathSteel.forHouse(house).leading(form,i,yaw,form.time(contact,tell));
                assertEquals(leading,frame.offsets().getFirst());
                if(i+1<form.strokes()){
                    combinations++;
                    assertEquals(Beat.LOAD,BedrockWatch.knight(form,start+form.span()+1,tell,yaw).beat());
                }
            }
        }
        assertEquals(EnumSet.allOf(OathForm.House.class),houses);
        assertTrue(spells>10 && combinations>8);
    }
}
