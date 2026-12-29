package dev.wildercord.aura.world;

import dev.wildercord.combat.StrikeCue;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.BelfrySound.*;
import static dev.wildercord.aura.world.BellWardenRules.*;
import static org.junit.jupiter.api.Assertions.*;

class BelfrySoundTest {
    @Test void twoPhasesUseRealBonesAndDirectionalFields(){
        assertTrue(prepare());
        var openings=new HashSet<String>();
        var parts=EnumSet.noneOf(Part.class);
        int count=0;
        for(boolean split:List.of(false,true))for(int id=0;id<=CRACK;id++){
            var form=Belfry.of(id,split);
            if(form==null)continue;
            openings.add(note(id,-1).key);
            var voices=new HashSet<String>();
            for(int i=0;i<form.beats().size();i++){
                var voice=note(id,i);
                assertNotNull(voice);
                assertTrue(voices.add(voice.key),"unvaried sequence "+form.clip());
                var part=voice.part;
                parts.add(part);
                int t=form.contact(i);
                assertEquals(1,form.weight(t),.001);
                assertEquals(1,form.clipTime(t),.001);
                var body=new Vec3(91.5,82,-74.3);
                var start=new Vec3(.5,80,-2.5);
                var cue=new StrikeCue(start,new Vec3(1,0,0),form.beats().get(i).field());
                var v=source(part,body,0,form.clip(t),form.clipTime(t),cue);
                if(part==Part.SEAM)assertEquals(cue.point(0,4.1,.09),v);
                else if(part==Part.NET)assertEquals(cue.point(0,3.12,.14),v);
                else{
                    var p=v.subtract(body);
                    assertTrue(p.horizontalDistance()>.44 && p.y>.03 && p.y<5.3,"off body "+part+" "+p);
                    var r=offset(part,form.clip(t),90,1);
                    assertEquals(p.x,r.z,1.e-5);
                    assertEquals(-p.z,r.x,1.e-5);
                    if(part==Part.LEFT)assertTrue(p.x>1.3);
                    if(part==Part.RIGHT)assertTrue(p.x< -1.3);
                }
                count++;
            }
        }
        assertEquals(22,count);
        assertEquals(4,openings.size());
        assertEquals(EnumSet.complementOf(EnumSet.of(Part.SLEEVE)),parts);
        assertNull(note(-3,0));
        assertTrue(offset(Part.TONGUE,"missing",0,0).lengthSqr()>0);
    }

    @Test void airArrivesOnTheAttackAndTheStuckClapperStaysPlanted(){
        for(boolean split:List.of(false,true)){
            var form=Belfry.of(SWING,split);
            assertTrue(swing(form)>0);
            double peak=swing(form)+4/(split?1.045:1);
            assertEquals(form.contact(0),peak,.20);
        }
        var impact=offset(Part.TONGUE,"m16",0,1);
        assertEquals(3.4,impact.z,.015);
        assertTrue(impact.y>.08 && impact.y<.22);
        assertTrue(offset(Part.TONGUE,"m5",0,1).distanceTo(impact)>1.2);
        var beats=new java.util.ArrayList<Integer>();
        for(int t=0;t<=STUCK_TICKS;t++){
            assertTrue(impact.distanceTo(offset(Part.TONGUE,"stuck",0,t/20F))<.012);
            if(effort(t)!=null)beats.add(t);
        }
        assertEquals(List.of(5,12,24,36),beats);
    }

    @Test void noMissingEventsCaptionsOrSoundFiles(){
        var events=OathSteel.resource("sounds.json");
        var kit=OathSteel.resource("kit_sounds.json").getAsJsonObject("events");
        var text=OathSteel.resource("lang/en_us.json");
        var keys=new HashSet<>(List.of("yard_check","yard_plates","matter_breath"));
        for(var note:Note.values()){
            keys.add(note.key);
            assertTrue(note.volume>0 && note.volume<=1.6F && note.pitch>.65F && note.pitch<1.3F);
        }
        for(String key:keys){
            assertTrue(kit.has(key),key);
            var event=events.getAsJsonObject(key);
            assertNotNull(event,key);
            assertTrue(text.has(event.get("subtitle").getAsString()),key);
            var files=event.getAsJsonArray("sounds");
            assertFalse(files.isEmpty());
            for(var file:files){
                var id=file.isJsonObject()?file.getAsJsonObject().get("name").getAsString():file.getAsString();
                assertTrue(id.startsWith("wildercord:"));
                assertNotNull(getClass().getResource("/assets/wildercord/sounds/"+id.substring(11)+".ogg"),id);
            }
        }
    }
}
