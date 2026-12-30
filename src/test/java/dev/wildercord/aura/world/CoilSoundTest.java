package dev.wildercord.aura.world;

import dev.wildercord.combat.StrikeCue;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.CoilSound.*;
import static dev.wildercord.aura.world.SerpentRules.*;
import static org.junit.jupiter.api.Assertions.*;

class CoilSoundTest {
    @Test void resinWarnsAtAlternatingFangsAndResetsAboveTheFloor(){
        assertEquals(0, resinDrop(0, -1));
        assertTrue(resinDrop(0, 1)>0);
        for(int tick=0;tick<SPRAY_TELL;tick+=2){
            double a=resinDrop(tick, -1), b=resinDrop(tick, 1);
            assertTrue(a>=0 && b>=0 && a<.60 && b<.60 && a!=b);
            assertEquals(a,resinDrop(tick+10, -1));
            if(tick%10<=4)assertTrue(b>a);
        }
        assertTrue(resinDrop(6,-1)-resinDrop(4,-1)>resinDrop(4,-1)-resinDrop(2,-1));
    }
    @Test void distinctWarningsAndTrueFieldAndBodyPositions(){
        int contacts=0,leads=0;
        var warnings=new HashSet<String>();
        for(int move=ARBOR;move<=ORCHID;move++){
            var row=CROWN.get(move);
            assertTrue(warnings.add(row.getFirst().key()));
            for(boolean wet:List.of(false,true)){
                var form=Canopy.of(move,wet);
                var used=new HashSet<String>();
                used.add(row.getFirst().key());
                for(int i=0;i<form.beats().size();i++){
                    var cue=row.get(i+1);
                    assertTrue(used.add(cue.key()));
                    int age=form.contact(i)-cue.lead();
                    if(cue.lead()>0){
                        assertEquals(i,form.current(age));
                        assertEquals(form.clip(form.contact(i)),form.clip(age));
                        int peak=cue.part()==Part.TAIL?440:280;
                        for(float pitch:List.of(.97F,1.03F))
                            assertEquals(cue.lead(),peak/(50.*cue.pitch()*pitch),.35);
                        leads++;
                    }
                    var mark=new StrikeCue(new Vec3(18,76,31),new Vec3(3,0,-4),form.beats().get(i).field());
                    var body=new Vec3(1,61,-7);
                    int tell=form.contact(0);
                    var at=source(cue,body,0,move,age,tell,mark);
                    if(cue.part()==Part.FIELD){
                        var v=at.subtract(mark.origin());
                        double x=v.z*mark.forward().x-v.x*mark.forward().z;
                        assertTrue(mark.field().hits(x,v.dot(mark.forward()),0,false),form.clip()+" "+at);
                        if(move==RAINFOIL && wet && i==2)
                            assertTrue(v.horizontalDistance()>2.32,"ring emitted from safe centre");
                    }else{
                        var flat=at.subtract(body);
                        var turn=source(cue,body,90,move,age,tell,null).subtract(body);
                        assertEquals(-flat.z,turn.x,1.e-5);
                        assertEquals(flat.x,turn.z,1.e-5);
                        assertTrue(flat.y>.19 && flat.y<6);
                        if(cue.part()==Part.HEAD){
                            var p=SerpentSpine.neck(SerpentSpine.pose(move,age,tell).neck())[0];
                            assertEquals(0,flat.distanceTo(new Vec3(p[0],p[1],p[2])),1.e-6);
                        }else{
                            assertEquals(BOA,move);
                            assertTrue(flat.z< -3);
                            for(var joint:SerpentSpine.canopy(move,age,tell))assertTrue(flat.z<=joint[2]+1.e-5);
                        }
                    }
                    contacts++;
                }
            }
        }
        assertEquals(25,contacts);
        assertEquals(5,warnings.size());
        assertEquals(3,leads);
    }

    @Test void theTwoFangsReallyCrossSides(){
        for(boolean wet:List.of(false,true)){
            var form=Canopy.of(FORK,wet);
            var a=head(Vec3.ZERO,0,FORK,form.contact(0),form.contact(0),1);
            var b=head(Vec3.ZERO,0,FORK,form.contact(1),form.contact(0),1);
            assertTrue(a.x>3 && b.x< -4);
            assertTrue(a.distanceTo(b)>7.5);
            for(int i=0;i<2;i++){
                var d=i==0?a:b;
                assertTrue(form.beats().get(i).field().hits(-d.x,d.z,0,false));
            }
        }
    }

    @Test void tailSoundMatchesTheLastRenderJointThroughoutEitherTurn(){
        for(int side:List.of(1,-1))for(int tell:List.of(SWEEP_TELL,SWEEP_TELL*3/4)){
            for(int tick=0;tick<tell+SWEEP_TICKS;tick++){
                var joints=SerpentSpine.sweep(tick,tell,side);
                var end=joints[joints.length-1];
                for(float yaw:List.of(-73F,0F,122F)){
                    var p=SerpentSpine.toWorld(end,yaw);
                    var sound=sweep(Vec3.ZERO,yaw,tick,tell,side);
                    assertEquals(0,sound.distanceTo(new Vec3(p[0],p[1],p[2])),.00002);
                }
            }
        }
    }

    @Test void tailSlamTravelsFromHighToLowAndPeaksAtGroundContact(){
        for(int tell:List.of(TAIL_TELL,TAIL_TELL*3/4)){
            var high=hammer(Vec3.ZERO,0,tell-8,tell);
            assertTrue(high.y>10);
            for(var joint:SerpentSpine.slam(tell-8,tell))assertTrue(joint[1]<=high.y);
            for(float variation:List.of(.97F,1.03F))assertEquals(tell,tell-8+440/(50.*1.1*variation),.26);
        }
    }

    @Test void theForkDoesNotTripleTheNoiseAtOnePointInTime(){
        int dry=0,wet=0;
        for(int tick=3;tick<=12;tick+=3){
            if(rootCue(tick,0,false)!=null)dry++;
            int active=0;
            for(float angle:List.of((float)-ROOT_FAN,0F,(float)ROOT_FAN))
                if(rootCue(tick,angle,true)!=null)active++;
            assertTrue(active<=1);
            wet+=active;
        }
        assertEquals(2,dry);
        assertEquals(3,wet);
        assertEquals("matter_wood",rootCue(3,(float)-ROOT_FAN,true));
        assertEquals("matter_trunk",rootCue(6,0,true));
        assertEquals("matter_seed",rootCue(9,(float)ROOT_FAN,true));
    }

    @Test void allCuesHaveLocalTakesAndSubtitles(){
        var events=OathSteel.resource("sounds.json");
        var kit=OathSteel.resource("kit_sounds.json").getAsJsonObject("events");
        var names=OathSteel.resource("lang/en_us.json");
        var keys=new HashSet<>(List.of("yard_check","yard_plates","matter_slide","aura_serpent_constrict",
            "aura_serpent_wake","aura_serpent_hurt","aura_serpent_death","aura_serpent_dive","aura_serpent_burst",
            "aura_serpent_sidestep","matter_inhale","matter_wood","matter_trunk","matter_scree","matter_gust",
            "yard_fault","matter_roll"));
        for(var row:CROWN.values())for(var cue:row)keys.add(cue.key());
        for(String key:keys){
            assertTrue(kit.has(key),key);
            var event=events.getAsJsonObject(key);
            assertTrue(names.has(event.get("subtitle").getAsString()),key);
            var takes=event.getAsJsonArray("sounds");
            assertFalse(takes.isEmpty());
            for(var take:takes){
                String id=take.isJsonObject()?take.getAsJsonObject().get("name").getAsString():take.getAsString();
                assertTrue(id.startsWith("wildercord:"));
                assertNotNull(getClass().getResource("/assets/wildercord/sounds/"+id.substring(11)+".ogg"),id);
            }
        }
    }
}
