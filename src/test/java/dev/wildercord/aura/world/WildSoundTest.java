package dev.wildercord.aura.world;

import dev.wildercord.combat.StrikeCue;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.WildSound.*;
import static org.junit.jupiter.api.Assertions.*;

class WildSoundTest {
    @Test void allFormsFitTheVisibleClipAndTheAdvertisedField(){
        int forms=0,beats=0,early=0;
        var openings=new HashSet<String>();
        for(var voice:values()){
            assertTrue(voice.prepare());
            var bank=OathSteel.resource("animations/entity/overhaul/"+voice.model+".animation.json")
                .getAsJsonObject("animations");
            float period=bank.getAsJsonObject("animation."+voice.model+".idle")
                .get("animation_length").getAsFloat();
            assertEquals(period,voice.idle,.001);
            int different=openings.size();
            for(int id=0;id<=48;id++)for(boolean phase:List.of(false,true)){
                var form=voice.form(id,phase);
                if(form==null)continue;
                forms++;
                var first=voice.cue(id,-1);
                assertNotNull(first);
                assertNotNull(first.joint());
                openings.add(first.key());
                var keys=new HashSet<String>();
                keys.add(first.key());
                for(int i=0;i<form.beats().size();i++){
                    var cue=voice.cue(id,i);
                    assertNotNull(cue,form.clip());
                    assertTrue(keys.add(cue.key()),"same take twice in "+form.clip());
                    int contact=form.contact(i),age=contact-cue.before();
                    assertTrue(age>0 && age<=contact);
                    assertEquals(form.clip(contact),form.clip(age));
                    assertEquals(1,form.weight(age),.001,"voice under crossfade "+form.clip());
                    if(cue.before()>0){
                        assertNotNull(cue.joint(),"only body sounds can lead");
                        assertEquals(i,form.current(age));
                        early++;
                    }
                    var mark=new StrikeCue(new Vec3(7,92,14),new Vec3(0,0,1),form.beats().get(i).field());
                    var body=new Vec3(19,77,4);
                    var point=voice.source(id,cue,body,0,391,form,age,mark);
                    if(cue.joint()!=null){
                        var p=point.subtract(body);
                        assertTrue(p.lengthSqr()>.09 && p.lengthSqr()<36 && p.y>.08,cue+" "+p);
                        var turned=voice.source(id,cue,body,90,391,form,age,mark).subtract(body);
                        assertEquals(-p.z,turned.x,1.e-5);
                        assertEquals(p.x,turned.z,1.e-5);
                        assertTrue(p.horizontalDistance()>.04,"missing joint "+cue);
                    }else{
                        var d=point.subtract(mark.origin());
                        assertTrue(mark.field().hits(-d.x,d.z,0,false),form.clip()+" outside its own field "+point);
                    }
                    beats++;
                }
            }
            assertEquals(different+voice.moves.size(),openings.size());
        }
        assertEquals(35,forms);
        assertEquals(87,beats);
        assertEquals(12,early);
    }

    @Test void launchingJointAndTakePeakAgreeAcrossBothPhases(){
        check(STAG,AshenStagRules.BUCK,0,"hoof_right1",50);
        check(LANTERN,LanternBearerRules.REAP,0,"staff",285);
        check(WYRM,FrostWyrmlingRules.TAIL,0,"tail3",255);
        check(WYRM,FrostWyrmlingRules.BITE,1,"jaw",85);
        check(MATRON,HollowMatronRules.BITE,1,"fang_right",115);
        check(MATRON,HollowMatronRules.SCYTHE,0,"tip_left0",135);
        var form=MATRON.form(HollowMatronRules.SCYTHE,true);
        var high=MATRON.cue(HollowMatronRules.SCYTHE,0);
        var low=MATRON.cue(HollowMatronRules.SCYTHE,1);
        var a=MATRON.source(HollowMatronRules.SCYTHE,high,Vec3.ZERO,0,0,form,form.contact(0),null);
        var b=MATRON.source(HollowMatronRules.SCYTHE,low,Vec3.ZERO,0,0,form,form.contact(1),null);
        assertTrue(a.x>1 && b.x< -1 && a.y-b.y>.8);
    }

    private static void check(WildSound voice,int id,int index,String bone,int peakMs){
        var cue=voice.cue(id,index);
        assertEquals(bone,cue.joint());
        for(boolean phase:List.of(false,true)){
            var form=voice.form(id,phase);
            int at=form.contact(index)-cue.before();
            for(float pitch:List.of(.97F,1.03F))
                assertEquals(form.contact(index),at+peakMs/(50.*cue.pitch()*pitch),.68);
            if(bone.equals("tail3") || bone.equals("hoof_right1")){
                var p=voice.source(id,cue,Vec3.ZERO,0,0,form,at,null);
                assertTrue(p.z< -1.1,"rear warning emitted in front "+p);
            }
        }
    }

    @Test void fireFollowsTheRenderedLanternOnBothClocks(){
        int samples=0;
        for(int move:LANTERN.moves.keySet())for(boolean roused:List.of(false,true)){
            var form=LANTERN.form(move,roused);
            for(int i=-1;i<form.beats().size();i++){
                var cue=LANTERN.cue(move,i);
                if(!"beacon".equals(cue.joint()))continue;
                int age=i<0?0:form.contact(i);
                for(float yaw:List.of(-92F,0F,133F)){
                    var sound=LANTERN.source(move,cue,Vec3.ZERO,yaw,247,form,age,null);
                    var fire=LanternCarry.offset(move,age,form.contact(0),roused,yaw,false,247);
                    assertTrue(sound.distanceTo(fire)<.005,form.clip()+" "+sound+" "+fire);
                    samples++;
                }
            }
        }
        assertEquals(30,samples);
    }

    @Test void spadeClearsItsGripAndFollowsEveryTempo(){
        for(int move:List.of(SwordTombRules.SWEEP,SwordTombRules.THRUST)){
            var cue=GRAVE.cue(move,0);
            var raised=GRAVE.source(move,GRAVE.cue(move,-1),Vec3.ZERO,0,17,null,0,null);
            assertTrue(raised.y>2.45 && raised.x< -1);
            for(int speed:List.of(SwordTombRules.WINDUP,SwordTombRules.ROUSED_WINDUP,SwordTombRules.CHAIN_WINDUP)){
                var form=WildDance.tomb(move,speed);
                assertEquals(speed,form.contact(0));
                var edge=GRAVE.source(move,cue,Vec3.ZERO,0,17,form,speed,null);
                assertTrue(edge.z>2 && edge.y<1.33,form.clip()+" "+edge);
            }
        }
    }

    @Test void registeredPlayableTakesWithMatchingCaptions(){
        var assets=OathSteel.resource("sounds.json");
        var kit=OathSteel.resource("kit_sounds.json").getAsJsonObject("events");
        var text=OathSteel.resource("lang/en_us.json");
        var keys=new HashSet<>(Set.of("yard_check","yard_plates","aura_hollow_matron_splat"));
        for(var score:values())for(var row:score.moves.values())for(var c:row)keys.add(c.key());
        assertTrue(keys.containsAll(List.of("aura_ashen_stag_kick","aura_frost_wyrmling_bite",
            "aura_frost_wyrmling_tail","aura_hollow_matron_sweep")));
        for(String key:keys){
            var event=assets.getAsJsonObject(key);
            assertNotNull(event,key);
            assertTrue(kit.has(key),key);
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
