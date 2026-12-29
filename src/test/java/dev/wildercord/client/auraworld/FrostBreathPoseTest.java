package dev.wildercord.client.auraworld;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static dev.wildercord.aura.world.FrostWyrmlingRules.*;
import static org.junit.jupiter.api.Assertions.*;

/** Verify the packed rig against the server's two possible frost lanes.
 * Reading the authored samples avoids needing a client resource manager. */
class FrostBreathPoseTest {
    private static final float RADIANS=(float)(Math.PI/180);
    private static final float UNIT=.99F/16;
    private final Map<String,Vector3f> pivots=new HashMap<>();
    private final JsonObject book;

    FrostBreathPoseTest() throws IOException {
        var geometry=read("models/entity/overhaul/frost_wyrmling.geo.json")
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        for(JsonElement element:geometry.getAsJsonArray("bones")) {
            var bone=element.getAsJsonObject();
            pivots.put(bone.get("name").getAsString(),vector(bone.get("pivot")));
        }
        book=read("animations/entity/overhaul/frost_wyrmling.animation.json")
                .getAsJsonObject("animations");
    }

    private static JsonObject read(String path) throws IOException {
        try(var in=FrostBreathPoseTest.class.getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static Vector3f vector(JsonElement point) {
        var xyz=point.getAsJsonArray();
        return new Vector3f(xyz.get(0).getAsFloat(),xyz.get(1).getAsFloat(),xyz.get(2).getAsFloat());
    }

    private static Vector3f key(JsonObject bone,String channel,float time) {
        if(bone==null||!bone.has(channel))return new Vector3f();
        var values=bone.getAsJsonObject(channel);
        // Constant tracks (e.g. keel rotation during breath) store only the endpoints.
        var first=values.entrySet().iterator().next().getValue();
        if(values.entrySet().stream().allMatch(entry->entry.getValue().equals(first)))return vector(first);
        for(var row:values.entrySet()) {
            if(Math.abs(time-Float.parseFloat(row.getKey()))<.0001F)return vector(row.getValue());
        }
        throw new AssertionError("Missing "+channel+" frame at "+time);
    }

    private void append(Matrix4f pose,JsonObject tracks,String joint,float time) {
        var track=tracks.getAsJsonObject(joint);
        var p=pivots.get(joint);
        var shift=key(track,"position",time);
        var r=key(track,"rotation",time).mul(RADIANS);
        pose.translate(p).translate(shift).rotateZYX(r.z,r.y,r.x).translate(-p.x,-p.y,-p.z);
    }

    private Matrix4f skull(JsonObject tracks,float time) {
        var pose=new Matrix4f();
        for(String bone:new String[]{"keel","throat","crest","skull"})append(pose,tracks,bone,time);
        return pose;
    }

    private Vector3f mouth(Matrix4f pose) {
        return pose.transformPosition(new Vector3f(pivots.get("skull")).add(0,-2.28F,-16.03F)).mul(UNIT);
    }

    @Test void windupLocksToTheChosenSideAndTell() {
        for(int side:new int[]{-1,1})for(int tell:new int[]{7,BREATH_TELL,27}) {
            var halfway=FrostWyrmlingRenderer.breath(side,false,tell/2F,tell);
            assertEquals(.5F,halfway.seconds(),1e-5F);
            assertEquals(side<0?"breath_reverse":"m7",halfway.clip());
            var end=FrostWyrmlingRenderer.breath(side,false,tell+48,tell);
            assertEquals(1+BREATH_TICKS/20F,end.seconds(),1e-5F);
        }
    }

    @Test void everyEmissionFollowsTheDirectedFanWithAnOpenJaw() {
        for(int side:new int[]{-1,1})for(boolean fierce:new boolean[]{false,true}) {
            int passes=fierce?2:1;
            for(int tick=0;tick<=BREATH_TICKS*passes;tick++) {
                var active=FrostWyrmlingRenderer.breath(side,fierce,BREATH_TELL+tick,BREATH_TELL);
                float time=active.seconds();
                String label=active.clip()+" / "+tick;
                assertEquals(1+tick/20F,time,.0001F,label);
                assertEquals(1F,active.weight(),.0001F,label);
                var tracks=book.getAsJsonObject("animation.frost_wyrmling."+active.clip()).getAsJsonObject("bones");
                var face=skull(tracks,time);
                var look=face.transformDirection(new Vector3f(0,0,-1));
                assertEquals(beam(side,tick),Math.toDegrees(Math.atan2(look.x,-look.z)),.05,label);
                assertTrue(mouth(face).distance(0,2.6F,-2.6F)<.11F,label);
                append(face,tracks,"jaw",time);
                var jaw=face.transformDirection(new Vector3f(0,0,-1));
                assertTrue(jaw.y<look.y-.35F,label);
            }
        }
    }

    @Test void foldedNoseMeetsTheSnowPuff() {
        var tracks=book.getAsJsonObject("animation.frost_wyrmling.bed").getAsJsonObject("bones");
        for(String stamp:tracks.getAsJsonObject("skull").getAsJsonObject("rotation").keySet()) {
            var nose=mouth(skull(tracks,Float.parseFloat(stamp)));
            assertTrue(nose.distance(-.8F,.9F,-1.2F)<.08F,nose::toString);
        }
    }
}
