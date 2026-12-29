package dev.wildercord.aura.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FencerFitTest {
    @Test void longLegsAndNarrowShouldersUseTheSameWeaponAndTheSameFootPlants(){
        float worst=0;
        int count=0;
        for(int id=0;id<16;id++){
            for(int form:FencingSchool.of(id).lessons){
                var pair=new FencingPass(id,12,form|34<<7|65<<14);
                for(float t=0;t<pair.duration();t+=.5F){
                    var move=pair.sample(t);
                    for(boolean lead:new boolean[]{true,false}){
                        int seat=lead?pair.leader():pair.leader()^1;
                        var blade=SwordMesh.practice(id,(seat&1)+2);
                        var motion=FighterRig.pose(move,lead,SectCast.at(seat).height,blade,true);
                        var fit=FencerFit.school(motion.joints());
                        var j=fit.angles();
                        for(var q:j.values())assertTrue(q.isFinite());
                        var spine=j.get("body");
                        var fore=new Quaternionf(spine).mul(j.get("arm_right"));
                        var grip=new Vector3f(4.03F,9.26F,.12F)
                            .add(fit.shifts().getOrDefault("arm_right",new Vector3f()))
                            .rotate(spine).add(0,14.18F+motion.lift(),0)
                            .add(new Vector3f(0,-5.03F,-.12F).rotate(fore))
                            .add(new Vector3f(0,-4.85F,-.24F).rotate(fore.mul(j.get("fore_right"))));
                        float err=grip.distance(motion.weapon().getTranslation(new Vector3f()));
                        worst=Math.max(worst,err);
                        assertEquals(0,err,.015F,"separated sword at "+t+" / "+id);
                        for(String k:new String[]{"left","right"}){
                            int s=k.equals("right")?1:-1;
                            var src=motion.joints();
                            var old=new Vector3f(0,-4.29F,0).rotate(src.get("shin_"+k)).add(0,-5.79F,0)
                                .rotate(src.get("leg_"+k)).add(2.07F*s,11.7F-1.62F,0);
                            var now=new Vector3f(0,-5.73F,0).rotate(j.get("shin_"+k)).add(0,-7.35F,0)
                                .rotate(j.get("leg_"+k)).add(1.79F*s,14.54F-1.46F,0)
                                .add(fit.shifts().getOrDefault("leg_"+k,new Vector3f()));
                            assertEquals(0,now.distance(old),.004F,"lost stance");
                            var foot=new Quaternionf(j.get("leg_"+k)).mul(j.get("shin_"+k)).mul(j.get("foot_"+k));
                            var original=new Quaternionf(src.get("leg_"+k)).mul(src.get("shin_"+k)).mul(src.get("foot_"+k));
                            assertEquals(1,Math.abs(foot.dot(original)),.0001);
                        }
                        count++;
                    }
                }
            }
        }
        System.out.println("Measured "+count+" positions. Largest wrist error in model pixels "+worst);
    }

    @Test void everyStreetCostumeReachesTheSameToolsAndFlagstones() throws Exception {
        var dir=Path.of("src/main/resources/assets/wildercord/models/entity/folk");
        var widths=new java.util.HashSet<Float>();
        int size=0,points=0;
        float worst=0;
        for(var office:dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.values()){
            for(int cut=0;cut<4;cut++){
                String key=dev.wildercord.world.sites.oathhold.CityDress.rig(office,cut);
                var model=JsonParser.parseString(Files.readString(dir.resolve(key+".geo.json")))
                    .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                var bones=new HashMap<String,Vector3f>();
                int sections=0;
                for(var one:model.getAsJsonArray("bones")){
                    var bone=one.getAsJsonObject();
                    bones.put(bone.get("name").getAsString(),OathSteel.vec(bone.get("pivot")));
                    for(var part:bone.getAsJsonArray("cubes"))
                        if(part.getAsJsonObject().has("wildercord_sections"))sections++;
                }
                float shoulder=bones.get("arm_right").x,hip=bones.get("leg_right").x;
                assertTrue(sections>40 && shoulder>3 && shoulder<8,key);
                assertEquals(14.18,bones.get("body").y,.001,key);
                widths.add(shoulder);
                size++;
                for(String k:new String[]{"left","right"}){
                    int s=k.equals("right")?1:-1;
                    var arm=bones.get("arm_"+k);
                    var elbow=bones.get("fore_"+k);
                    var wrist=bones.get("grip_"+k);
                    assertEquals(s*shoulder,arm.x,.001,key);
                    assertEquals(23.44,arm.y,.001,key);
                    assertEquals(18.41,elbow.y,.001,key);
                    assertEquals(13.56,wrist.y,.001,key);
                    assertEquals(14.54,bones.get("leg_"+k).y,.001,key);
                    assertEquals(7.19,bones.get("shin_"+k).y,.001,key);
                    assertEquals(1.46,bones.get("foot_"+k).y,.001,key);
                    for(int sample=0;sample<48;sample++){
                        float q=sample/47F;
                        var src=new HashMap<String,Quaternionf>();
                        var spine=new Quaternionf().rotationYXZ(.43F*q,.11F-q*.2F,-.14F*q);
                        src.put("body",spine);
                        src.put("arm_"+k,new Quaternionf().rotationYXZ(-s*.63F*q,1.86F*q,s*.24F));
                        src.put("fore_"+k,new Quaternionf().rotateX(1.87F*q));
                        src.put("leg_"+k,new Quaternionf().rotateX(1.24F*q));
                        src.put("shin_"+k,new Quaternionf().rotateX(-.92F*q));
                        var target=new Vector3f(0,-4.05F,-.24F).rotate(src.get("fore_"+k))
                            .add(0,-4.73F,-.12F).rotate(src.get("arm_"+k))
                            .add(s*6.25F,9.85F,.12F).rotate(spine).add(0,11.4F,0);
                        var fit=FencerFit.civic(src,shoulder,hip);
                        var j=fit.angles();
                        var actual=new Vector3f(wrist).sub(elbow).rotate(j.get("fore_"+k))
                            .add(new Vector3f(elbow).sub(arm)).rotate(j.get("arm_"+k))
                            .add(new Vector3f(arm).sub(bones.get("body")))
                            .add(fit.shifts().getOrDefault("arm_"+k,new Vector3f()))
                            .rotate(spine).add(bones.get("body"));
                        float diff=target.distance(actual);
                        worst=Math.max(diff,worst);
                        assertEquals(0,diff,.003,key+" "+k);
                        var shoe=new Vector3f(0,-5.73F,0).rotate(j.get("shin_"+k)).add(0,-7.35F,0)
                            .rotate(j.get("leg_"+k)).add(hip*s,14.54F-1.46F,0)
                            .add(fit.shifts().getOrDefault("leg_"+k,new Vector3f()));
                        var old=new Vector3f(0,-4.29F,0).rotate(src.get("shin_"+k)).add(0,-5.79F,0)
                            .rotate(src.get("leg_"+k)).add(2.07F*s,11.7F-1.62F,0);
                        assertEquals(0,old.distance(shoe),.003,key);
                        points++;
                    }
                }
            }
        }
        assertTrue(widths.size()>=16);
        assertEquals(64,size);
        System.out.println("COSTUMES "+size+" shoulder spans "+widths.size()+" samples "+points+" wrist error "+worst);
    }

    @Test void referenceFrameReplacesTheOldBodyAndSurvivesTheCompatibilityEnvelope() throws Exception {
        var dir=Path.of("src/main/resources/assets/wildercord/models/entity/folk");
        for(var person:SectCast.ROLL){
            var model=JsonParser.parseString(Files.readString(dir.resolve(person.rig()+".geo.json")))
                .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var bones=new HashMap<String,JsonObject>();
            for(var item:model.getAsJsonArray("bones")){
                var bone=item.getAsJsonObject();
                bones.put(bone.get("name").getAsString(),bone);
            }
            assertTrue(bones.containsKey("hand_right") && bones.containsKey("hand_left"),person.rig());
            var wrist=bones.get("grip_right").getAsJsonArray("pivot");
            assertEquals(4.03,wrist.get(0).getAsDouble(),.0001,person.rig());
            assertEquals(13.56,wrist.get(1).getAsDouble(),.0001);
            assertEquals(14.18,bones.get("body").getAsJsonArray("pivot").get(1).getAsDouble(),.0001);
            assertEquals(7.19,bones.get("shin_left").getAsJsonArray("pivot").get(1).getAsDouble(),.0001);
            int cuts=0, cheeks=0;
            for(var joint:bones.values())for(var item:joint.getAsJsonArray("cubes")){
                var cube=item.getAsJsonObject();
                if(!cube.has("wildercord_sections"))continue;
                if(cube.has("wildercord_cheek")){
                    assertEquals("head",joint.get("name").getAsString());
                    cheeks++;
                }
                assertEquals(6,cube.getAsJsonObject("uv").size());
                var rings=cube.getAsJsonArray("wildercord_sections");
                assertEquals(2,rings.size());
                for(var row:rings){
                    var ring=row.getAsJsonArray();
                    assertEquals(7,ring.size());
                    float r=ring.get(4).getAsFloat();
                    assertTrue(r>0 && r*2<Math.min(ring.get(2).getAsFloat(),ring.get(3).getAsFloat()));
                }
                cuts++;
            }
            assertTrue(cuts>=16,person.rig());
            assertTrue(cheeks>=2,person.rig());
        }
    }
}
