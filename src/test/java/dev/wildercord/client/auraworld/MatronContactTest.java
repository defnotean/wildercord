package dev.wildercord.client.auraworld;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.HollowMatronRules.*;
import static org.junit.jupiter.api.Assertions.*;

/** Read the packaged sections as well as their enclosing rig. A socket
 * at the right place does not suffice if the visible fang moves off it. */
class MatronContactTest {
    private static final float UNIT=.805F/16;
    private static final float RAD=(float)(Math.PI/180);
    private final Map<String,JsonObject> joints=new HashMap<>();
    private final JsonObject clips;

    MatronContactTest() throws IOException {
        var geo=read("models/entity/overhaul/hollow_matron.geo.json")
            .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        for(var value:geo.getAsJsonArray("bones")){
            var joint=value.getAsJsonObject();
            joints.put(joint.get("name").getAsString(),joint);
        }
        clips=read("animations/entity/overhaul/hollow_matron.animation.json")
            .getAsJsonObject("animations");
    }

    private static JsonObject read(String path) throws IOException {
        try(var in=MatronContactTest.class.getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static Vector3f xyz(JsonElement vector) {
        var v=vector.getAsJsonArray();
        return new Vector3f(v.get(0).getAsFloat(),v.get(1).getAsFloat(),v.get(2).getAsFloat());
    }

    private static Vector3f key(JsonObject track,String field,float second) {
        if(track==null||!track.has(field))return new Vector3f();
        var keys=track.getAsJsonObject(field).entrySet();
        var first=keys.iterator().next().getValue();
        if(keys.stream().allMatch(e->first.equals(e.getValue())))return xyz(first);
        for(var k:keys)if(Math.abs(Float.parseFloat(k.getKey())-second)<.0001F)return xyz(k.getValue());
        throw new AssertionError("Missing "+field+" at "+second);
    }

    private Matrix4f pose(String joint,JsonObject tracks,float time) {
        var bone=joints.get(joint);
        var parent=bone.has("parent")?pose(bone.get("parent").getAsString(),tracks,time):new Matrix4f();
        var pivot=xyz(bone.get("pivot"));
        var track=tracks.getAsJsonObject(joint);
        var turn=key(track,"rotation",time).mul(RAD);
        return parent.translate(pivot).translate(key(track,"position",time))
            .rotateZYX(turn.z,turn.y,turn.x).translate(-pivot.x,-pivot.y,-pivot.z);
    }

    private Vector3f fang(String name) {
        var cube=joints.get(name).getAsJsonArray("cubes").get(4).getAsJsonObject();
        var end=cube.getAsJsonArray("wildercord_sections").get(1).getAsJsonArray();
        assertEquals(.13F,end.get(2).getAsFloat(),.001F);
        var pivot=xyz(cube.get("pivot"));
        var rotation=xyz(cube.get("rotation")).mul(RAD);
        var point=xyz(cube.get("origin")).add(xyz(cube.get("size")).mul(.5F,1,.5F));
        point.add(end.get(0).getAsFloat(),0,end.get(1).getAsFloat());
        return new Matrix4f().translate(pivot).rotateZYX(rotation.z,rotation.y,rotation.x)
            .transformPosition(point.sub(pivot));
    }

    @Test void embeddedPointsHoldThroughEachTug() {
        for(int tick=0;tick<=STUCK_TICKS;tick++) {
            var action=HollowMatronRenderer.snag(tick);
            assertEquals("m20",action.clip());
            assertEquals(tick/20F,action.seconds(),1e-6F);
            var clip=clips.getAsJsonObject("animation.hollow_matron."+action.clip());
            assertEquals(STUCK_TICKS/20F,clip.get("animation_length").getAsFloat(),1e-6F);
            for(int s:new int[]{-1,1}){
                String joint=s<0?"fang_left":"fang_right";
                var frame=pose(joint,clip.getAsJsonObject("bones"),action.seconds());
                var at=frame.transformPosition(fang(joint)).mul(UNIT);
                assertEquals(2.41F*UNIT*s,at.x,.002F);
                assertEquals(-.49F*UNIT,at.y,.002F);
                assertEquals(-1.4F,at.z,.002F);
            }
        }
    }

    @Test void silkLeavesTheSpinneretAtBothLaunchHeights() {
        var cubes=joints.get("head").getAsJsonArray("cubes");
        var outlet=cubes.get(cubes.size()-1).getAsJsonObject();
        for(int move:new int[]{SPIT,REEL}) {
            var clip=clips.getAsJsonObject("animation.hollow_matron.m"+move);
            var frame=pose("head",clip.getAsJsonObject("bones"),1);
            var point=xyz(outlet.get("origin")).add(xyz(outlet.get("size")).mul(.5F));
            var at=frame.transformPosition(point).mul(UNIT);
            assertEquals(0,at.x,.001F);
            assertEquals(move==SPIT?1.3F:.9F,at.y,.001F);
            assertEquals(-1.4F,at.z,.001F);
        }
    }
}
