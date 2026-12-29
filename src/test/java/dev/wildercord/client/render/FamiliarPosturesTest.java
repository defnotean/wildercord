package dev.wildercord.client.render;

import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FamiliarPosturesTest {
    @Test void everyRestingPropHasAnAnimatedGrip() throws Exception {
        var roles=new HashSet<SectCast>();
        var poses=new HashSet<String>();
        var root=Path.of("src/main/resources/assets/wildercord");
        for(var who:SectCast.ROLL){
            String prop=FolkPortrait.keepsake(who);
            if(prop==null)continue;
            roles.add(who);
            var path=root.resolve("animations/entity/folk/"+who.rig()+".animation.json");
            var keys=JsonParser.parseString(Files.readString(path)).getAsJsonObject().getAsJsonObject("animations");
            var track=keys.getAsJsonObject("animation."+who.rig()+".at_ease").getAsJsonObject("bones");
            assertTrue(poses.add(track.toString()));
            assertTrue(track.has("grip_right") && track.has("grip_left") && track.has("head"),who.toString());
            if(prop.equals("unarmed"))continue;
            var geo=root.resolve("models/entity/folk/"+who.rig()+".geo.json");
            var bones=JsonParser.parseString(Files.readString(geo)).getAsJsonObject()
                    .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            var found=0;
            for(var item:bones){
                var node=item.getAsJsonObject();
                if(node.get("name").getAsString().equals(prop)){
                    found++;
                    assertTrue(node.get("parent").getAsString().startsWith("grip_"),prop);
                    assertFalse(node.getAsJsonArray("cubes").isEmpty());
                }
            }
            assertEquals(1,found,prop);
        }
        assertTrue(roles.contains(SectCast.INTERMEDIATE) && roles.contains(SectCast.INNER));
        assertEquals("kit_seedling",FolkPortrait.keepsake(SectCast.GARDENER));
        assertFalse(FolkPortrait.between(SectCast.GARDENER,SectDuty.SWEEP,405));
        assertEquals(17,roles.size());
    }
    @Test void carryingBooksDoesNotInterruptAPracticeOrVisit(){
        for(var who:SectCast.ROLL)for(var duty:new SectDuty[]{SectDuty.DRILL,SectDuty.BOW,SectDuty.SLEEP,
                SectDuty.TRAVEL,SectDuty.TAKE,SectDuty.HUNT,SectDuty.SPEAK,SectDuty.FISH})
            assertFalse(FolkPortrait.between(who,duty,405));
        assertFalse(FolkPortrait.between(SectCast.READER,SectDuty.STUDY,99));
        assertTrue(FolkPortrait.between(SectCast.READER,SectDuty.STUDY,405));
        assertFalse(FolkPortrait.between(SectCast.READER,SectDuty.STUDY,532));
        assertTrue(FolkPortrait.between(SectCast.ANGLER,SectDuty.CREEL,405));
        assertFalse(FolkPortrait.between(SectCast.ANGLER,SectDuty.STUDY,405));
    }

    @Test void woodenBladesHaveReachAndClearTheFloor() throws Exception {
        var root=Path.of("src/main/resources/assets/wildercord");
        for(var who:new SectCast[]{SectCast.NOVICE,SectCast.SPRINTER,SectCast.RUNNER,SectCast.WANDERER}){
            String id=who.rig();
            assertEquals("kit_waster",FolkPortrait.keepsake(who));
            var geo=JsonParser.parseString(Files.readString(root.resolve("models/entity/folk/"+id+".geo.json")))
                    .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var joints=new java.util.HashMap<String,JsonObject>();
            for(var node:geo.getAsJsonArray("bones"))joints.put(node.getAsJsonObject().get("name").getAsString(),node.getAsJsonObject());
            var clip=JsonParser.parseString(Files.readString(root.resolve("animations/entity/folk/"+id+".animation.json")))
                    .getAsJsonObject().getAsJsonObject("animations").getAsJsonObject("animation."+id+".at_ease");
            var rotations=clip.getAsJsonObject("bones");
            var torso=rotations.getAsJsonObject("body").getAsJsonObject("rotation").entrySet().stream()
                    .map(e->read(e.getValue())).toList();
            var sword=joints.get("kit_waster");
            float low=Float.MAX_VALUE, across=Float.MAX_VALUE;
            for(int step=0;step<192;step++){
                float phase=step/192f*(torso.size()-1);
                int frame=(int)phase;
                var pose=new Matrix4f();
                var turn=torso.get(frame).lerp(torso.get(frame+1),phase-frame,new Vector3f());
                pivot(pose,joints.get("body"),turn);
                String grip=sword.get("parent").getAsString();
                assertTrue(grip.equals("grip_left") || grip.equals("grip_right"));
                String side=grip.substring(5);
                for(var part:new String[]{"arm_"+side,"fore_"+side,grip}){
                    var track=rotations.getAsJsonObject(part).getAsJsonObject("rotation");
                    var angle=read(track.entrySet().iterator().next().getValue());
                    for(var key:track.entrySet())assertEquals(angle,read(key.getValue()),part);
                    pivot(pose,joints.get(part),angle);
                }
                var hand=pose.transformPosition(read(sword.get("pivot")));
                float span=0;
                for(var element:sword.getAsJsonArray("cubes")){
                    var cube=element.getAsJsonObject();
                    var from=read(cube.get("origin"));
                    var size=read(cube.get("size"));
                    var at=new Matrix4f(pose);
                    if(cube.has("rotation"))pivot(at,cube,read(cube.get("rotation")));
                    for(int n=0;n<8;n++){
                        var v=at.transformPosition(new Vector3f(from).add((n&1)==0?0:size.x,(n&2)==0?0:size.y,(n&4)==0?0:size.z));
                        low=Math.min(low,v.y);
                        span=Math.max(span,Math.abs(hand.x-v.x));
                    }
                }
                across=Math.min(across,span);
            }
            assertTrue(low>.25f && across>5,id+" minimum height "+low+", horizontal reach "+across);
        }
    }

    private static void pivot(Matrix4f into,JsonObject joint,Vector3f degrees){
        var p=read(joint.get("pivot"));
        float rad=(float)Math.PI/180;
        into.translate(p).rotateZYX(degrees.z*rad,degrees.y*rad,degrees.x*rad).translate(-p.x,-p.y,-p.z);
    }

    private static Vector3f read(JsonElement triple){
        var values=triple.getAsJsonArray();
        return new Vector3f(values.get(0).getAsFloat(),values.get(1).getAsFloat(),values.get(2).getAsFloat());
    }
}
