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
