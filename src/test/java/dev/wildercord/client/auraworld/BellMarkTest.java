package dev.wildercord.client.auraworld;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.BellWardenRules.*;
import static org.junit.jupiter.api.Assertions.*;

class BellMarkTest {
    private static final float UNIT=BellWardenRenderer.SIZE/16;

    @Test void bothWarningsAndAllHeightsReachTheFixedPoint() throws IOException {
        var clip=read("animations/entity/overhaul/drowned_bell_warden.animation.json")
            .getAsJsonObject("animations").getAsJsonObject("animation.drowned_bell_warden.cover");
        var track=clip.getAsJsonObject("bones").getAsJsonObject("bell");
        var start=key(track,"position",1);
        assertEquals(start,key(track,"position",2.19F));
        assertEquals(new Vector3f(),key(track,"rotation",1));
        assertEquals(new Vector3f(),key(track,"rotation",2.19F));
        float y=Float.POSITIVE_INFINITY;
        int pieces=0;
        var geo=read("models/entity/overhaul/drowned_bell_warden.geo.json");
        for(var bone:geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")){
            var body=bone.getAsJsonObject();
            if(!"bell".equals(body.get("name").getAsString()))continue;
            assertEquals("root",body.get("parent").getAsString());
            for(var piece:body.getAsJsonArray("cubes")){
                var cube=piece.getAsJsonObject();
                if(!cube.has("wildercord_sections"))continue;
                var low=cube.getAsJsonArray("origin").get(1).getAsFloat();
                // Fifteen rim panels and their flares. Exclude the long
                // luminous crack and the recessed inside of the hood.
                if(low<36 && cube.getAsJsonArray("size").get(1).getAsFloat()<3){
                    pieces++;
                    y=Math.min(y,low);
                }
            }
        }
        assertEquals(30,pieces);
        for(int tell:new int[]{COVER_TELL,COVER_TELL_CHAINED})for(float h:new float[]{-4.5F,0,.5F,2})
            for(double gap:new double[]{1,3.273,6}){
                float range=(float)drop(gap);
                for(int k=0;k<94;k++){
                    var mark=BellWardenRenderer.cover(tell+k/4F,tell,range,h);
                    assertEquals("cover",mark.clip());
                    assertEquals(1,mark.weight(),.0001F);
                    var stack=new PoseStack();
                    assertTrue(mark.shift().test("wreck",stack));
                    assertTrue(mark.shift().test("tongue",stack));
                    assertEquals(0,stack.last().pose().m32(),.0001F);
                    assertEquals(0,stack.last().pose().m31(),.0001F);
                    assertTrue(mark.shift().test("bell",stack));
                    var p=stack.last().pose().transformPosition(new Vector3f(0,y,-15.32F).add(start)).mul(UNIT);
                    assertEquals(0,p.x,.001F);
                    assertEquals(h,p.y,.013F);
                    assertEquals(-range,p.z,.001F);
                }
                for(int tick:new int[]{0,tell/2,tell+COVER_HOLD}){
                    var mark=BellWardenRenderer.cover(tick,tell,range,h);
                    assertEquals(0,mark.shift().y(),.001F);
                    assertEquals(0,mark.shift().z(),.001F);
                }
            }
    }

    @Test void lastHammerAndAllThirtySixTicksShareTheClapper() throws IOException {
        var book=read("animations/entity/overhaul/drowned_bell_warden.animation.json").getAsJsonObject("animations");
        var snag=book.getAsJsonObject("animation.drowned_bell_warden.stuck");
        var swing=book.getAsJsonObject("animation.drowned_bell_warden.m16");
        assertEquals(STUCK_TICKS/20F,snag.get("animation_length").getAsFloat(),.0001F);
        for(String joint:new String[]{"wreck","bell","tongue","knuckles_left","knuckles_right"}){
            var p=swing.getAsJsonObject("bones").getAsJsonObject(joint);
            var q=snag.getAsJsonObject("bones").getAsJsonObject(joint);
            for(String path:new String[]{"rotation","position"})if(p.has(path)){
                assertEquals(key(p,path,1),key(q,path,0));
            }
        }
        for(int k=0;k<=STUCK_TICKS;k++){
            var a=BellWardenRenderer.lodged(k);
            assertEquals("stuck",a.clip());
            assertEquals(1,a.weight(),.001F);
            assertEquals(k/20F,a.seconds(),.001F);
        }
    }

    private static Vector3f key(JsonObject track,String path,float sec){
        for(var entry:track.getAsJsonObject(path).entrySet()){
            if(Math.abs(sec-Float.parseFloat(entry.getKey()))>.00001F)continue;
            var p=entry.getValue().getAsJsonArray();
            return new Vector3f(p.get(0).getAsFloat(),p.get(1).getAsFloat(),p.get(2).getAsFloat());
        }
        throw new AssertionError("Missing "+path+" at "+sec);
    }

    private static JsonObject read(String path) throws IOException {
        try(var in=BellMarkTest.class.getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(in,path);
            return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
