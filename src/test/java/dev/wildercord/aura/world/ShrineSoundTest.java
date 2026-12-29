package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.ShrineSound.*;
import static org.junit.jupiter.api.Assertions.*;

class ShrineSoundTest {
    @Test void bothPhasesSpeakAtTheirCommittedPoseOrInsideTheReleasedField(){
        int count=0,beats=0,returns=0;
        var touched=new HashSet<Part>();
        var base=new Vec3(-17.5,181,49.5);
        for(var voice:values()){
            assertTrue(voice.prepare());
            var bank=OathSteel.resource("animations/entity/overhaul/"+voice.model+".animation.json")
                .getAsJsonObject("animations");
            assertEquals(voice.idle,bank.getAsJsonObject("animation."+voice.model+".idle")
                .get("animation_length").getAsFloat(),.001);
            var forms=new HashSet<String>();
            var warnings=new HashSet<Note>();
            for(int move=1;move<=6;move++)for(boolean phase:List.of(false,true)){
                var form=voice.form(move,phase);
                assertTrue(forms.add(form.clip()));
                assertTrue(warnings.add(voice.note(form,-1)),form.clip());
                count++;
                for(int i=-1;i<form.beats().size();i++){
                    var note=voice.note(form,i);
                    assertNotNull(note,form.clip());
                    assertTrue(note.rate()>=.75 && note.rate()<=1.25);
                    if(i>=0){
                        beats++;
                        int age=form.contact(i);
                        assertEquals(1,form.clipTime(age),.0001);
                        assertEquals(1,form.weight(age),.0001);
                        var anchor=form.beats().get(i).anchor();
                        assertEquals(anchor!=EncounterPattern.Anchor.START,note.part()==null,form.clip());
                        if(anchor==EncounterPattern.Anchor.RETARGET)returns++;
                    }
                    if(note.part()!=null)touched.add(note.part());
                    var canonical=note.part()==null?null:voice.source(note,Vec3.ZERO,0,41,form,i,null);
                    for(float aim:new float[]{-.76F,0,.34F,1.71F,3.12F}){
                        var ahead=new Vec3(Math.sin(aim),0,Math.cos(aim));
                        var mark=i<0?null:new StrikeCue(base.add(ahead.scale(5.5)),ahead,form.beats().get(i).field());
                        var p=voice.source(note,base,aim,41,form,i,mark);
                        if(canonical!=null){
                            assertTrue(canonical.y>.08 && canonical.y<6,form.clip()+" "+canonical);
                            var turned=base.add(canonical.x*ahead.z+canonical.z*ahead.x,
                                canonical.y,canonical.z*ahead.z-canonical.x*ahead.x);
                            assertTrue(p.distanceTo(turned)<.00002,form.clip()+" "+p+" vs "+turned);
                        }else{
                            // Quantise as the clientbound sound packet does.
                            var delta=new Vec3((int)(p.x*8)/8.,base.y,(int)(p.z*8)/8.).subtract(mark.origin());
                            assertTrue(mark.field().hits(delta.z*ahead.x-delta.x*ahead.z,delta.dot(ahead),0,false),
                                form.clip()+" "+i+" "+p);
                        }
                    }
                }
                assertNull(voice.note(form,form.beats().size()));
            }
            assertEquals(voice.rows.keySet(),forms);
        }
        assertEquals(Set.of(Part.values()),touched);
        assertEquals(24,count);
        assertEquals(68,beats);
        assertEquals(5,returns);
    }

    @Test void actualChimeCapsToeCapsFluesAndBellAreOnTheCurrentMesh(){
        var anchors=new HashSet<Part>();
        for(var voice:values()){
            var bones=OathSteel.resource("models/entity/overhaul/"+voice.model+".geo.json")
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            for(var entry:bones){
                var bone=entry.getAsJsonObject();
                var name=bone.get("name").getAsString();
                for(var part:Part.values())if(name.equals(part.joint)){
                    anchors.add(part);
                    var pivot=OathSteel.vec(bone.get("pivot"));
                    if(part==Part.YOKE){
                        assertEquals(47,pivot.y,.001);
                        continue;
                    }
                    var v=OathSteel.mesh(bone,pivot,List.of()).vertices();
                    var expected=new Vec3(part.x,part.y,part.z);
                    double nearest=Double.POSITIVE_INFINITY,low=nearest,high=-nearest;
                    for(int p=0;p<v.length;p+=24){
                        var center=Vec3.ZERO;
                        for(int j=p;j<p+24;j+=3)center=center.add(v[j],v[j+1],v[j+2]);
                        center=center.scale(.125);
                        low=Math.min(low,center.y);
                        high=Math.max(high,center.y);
                        nearest=Math.min(nearest,center.distanceTo(expected));
                    }
                    assertTrue(nearest<.009,part+" off casting "+nearest);
                    if(name.startsWith("chime_") || name.startsWith("iron_"))
                        assertEquals(low,part.y,.002,part.name());
                    if(name.startsWith("flue_"))assertEquals(high,part.y,.002,part.name());
                }
            }
        }
        assertEquals(Set.of(Part.values()),anchors);
    }

    @Test void changesOfRegisterTravelAlongTheRig(){
        var f=BELL.form(3,false);
        var l=BELL.source(BELL.note(f,0),Vec3.ZERO,0,1,f,0,null);
        var r=BELL.source(BELL.note(f,1),Vec3.ZERO,0,1,f,1,null);
        assertTrue(l.x>1 && r.x< -1 && l.distanceTo(r)>2.5);
        for(boolean second:List.of(false,true)){
            var draft=WIDOW.form(1,second);
            var a=WIDOW.source(WIDOW.note(draft,0),Vec3.ZERO,0,1,draft,0,null);
            var b=WIDOW.source(WIDOW.note(draft,1),Vec3.ZERO,0,1,draft,1,null);
            assertTrue(a.y>3 && b.y>3 && a.distanceTo(b)>1);
            assertEquals(second,a.x>0);
            assertEquals(!second,b.x>0);
        }
    }

    @Test void allThirtySixTakesHaveReachSubtitleAndAnActualLocalFile(){
        var bank=OathSteel.resource("sounds.json");
        var kit=OathSteel.resource("kit_sounds.json").getAsJsonObject("events");
        var language=OathSteel.resource("lang/en_us.json");
        var used=new HashSet<String>();
        var paths=new HashSet<String>();
        for(var voice:values()){
            used.add(voice.death);
            for(var row:voice.rows.values())for(var note:row)used.add(voice.key(note));
        }
        assertEquals(12,used.size());
        for(String key:used){
            var spec=bank.getAsJsonObject(key);
            assertNotNull(spec,key);
            assertEquals("monster",kit.getAsJsonObject(key).get("part").getAsString());
            var subtitle=spec.get("subtitle").getAsString();
            assertEquals("subtitles.wildercord."+key,subtitle);
            assertFalse(language.get(subtitle).getAsString().isBlank());
            var sounds=spec.getAsJsonArray("sounds");
            assertEquals(3,sounds.size(),key);
            int distance=Set.of("hollow_bell_frame","hollow_bell_chain","kiln_widow_draw").contains(key)?17:21;
            for(var take:sounds){
                var clip=take.getAsJsonObject();
                var path=clip.get("name").getAsString();
                assertEquals(distance,clip.get("attenuation_distance").getAsInt(),key);
                assertTrue(clip.get("volume").getAsDouble()>0,key);
                assertTrue(path.startsWith("wildercord:guardian/"+key+"_"));
                assertTrue(paths.add(path),path);
                assertNotNull(getClass().getResource("/assets/wildercord/sounds/"+path.substring(11)+".ogg"),path);
            }
        }
        assertEquals(36,paths.size());
    }
}
