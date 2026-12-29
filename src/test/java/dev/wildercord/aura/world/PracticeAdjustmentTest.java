package dev.wildercord.aura.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.CourtCoach.*;
import static org.junit.jupiter.api.Assertions.*;

/** Exercise the actual shipped form tracks and shoe dimensions. */
class PracticeAdjustmentTest {
    private static final Path ROOT=Path.of("src/main/resources/assets/wildercord");
    private static final String[] BONES={"leg_left","shin_left","foot_left","body","arm_right",
        "fore_right","hand_right","grip_right","head","kit_steel"};
    private static float[] vec(JsonArray v){
        return new float[]{v.get(0).getAsFloat(),v.get(1).getAsFloat(),v.get(2).getAsFloat()};
    }
    private static Quaternionf rotation(float[] v){
        float d=(float)Math.PI/180;
        return new Quaternionf().rotationZYX(v[2]*d,v[1]*d,v[0]*d);
    }
    private static Quaternionf key(JsonObject tracks,String name,float seconds,Vector3f shift){
        if(!tracks.has(name))return new Quaternionf();
        var keys=tracks.getAsJsonObject(name).getAsJsonObject(shift==null?"rotation":"position");
        if(keys==null)return new Quaternionf();
        float t=0;
        float[] a=null;
        for(var key:keys.entrySet()){
            float end=Float.parseFloat(key.getKey());
            var b=vec(key.getValue().getAsJsonArray());
            if(seconds<=end){
                float f=a==null?1:(seconds-t)/(end-t);
                if(a==null)a=b;
                if(shift!=null)shift.set(a).lerp(new Vector3f(b),f);
                return rotation(a).slerp(rotation(b),f);
            }
            t=end;
            a=b;
        }
        if(shift!=null)shift.set(a);
        return rotation(a);
    }

    private static Matrix4f sole(Quaternionf[] q,Vector3f root){
        return new Matrix4f().translation(root).translate(-1.79F,14.54F,0)
            .rotate(q[0]).translate(0,-7.35F,0).rotate(q[1]).translate(0,-5.73F,0).rotate(q[2]);
    }
    private static Matrix4f wrist(Quaternionf[] q,Vector3f root){
        return new Matrix4f().translation(root).translate(0,14.18F,0)
            .rotate(q[3]).translate(4.03F,9.26F,.12F).rotate(q[4]).translate(0,-5.03F,-.12F)
            .rotate(q[5]).translate(0,-4.85F,-.24F);
    }
    private static float low(Matrix4f shoe,float toe){
        float lowest=Float.MAX_VALUE;
        for(float x:new float[]{-1.82F,1.82F})for(float z:new float[]{-toe,1.78F})
            lowest=Math.min(lowest,shoe.transformPosition(new Vector3f(x,-1.46F,z)).y);
        return lowest;
    }

    @Test void correctionsKeepTheToeFingersAndSteelConnectedAcrossAllHouses() throws Exception {
        int count=0;
        for(var who:SectCast.ROLL)if(who.rank.sword()){
            var rig=who.rig();
            var model=ROOT.resolve("models/entity/folk/"+rig+".geo.json");
            var entry=JsonParser.parseString(Files.readString(model)).getAsJsonObject();
            var bones=entry.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            Map<String,Integer> names=new HashMap<>();
            for(int i=0;i<BONES.length;i++)names.put(BONES[i],i);
            Map<String,float[]> pivots=new HashMap<>();
            float toe=0;
            for(var node:bones){
                var bone=node.getAsJsonObject();
                var name=bone.get("name").getAsString();
                if(!names.containsKey(name))continue;
                pivots.put(name,vec(bone.getAsJsonArray("pivot")));
                if(name.equals("foot_left"))for(var cube:bone.getAsJsonArray("cubes"))
                    toe=Math.max(toe,-vec(cube.getAsJsonObject().getAsJsonArray("origin"))[2]);
            }
            var path="animations/entity/folk/"+rig+".animation.json";
            var clips=JsonParser.parseString(Files.readString(ROOT.resolve(path))).getAsJsonObject().getAsJsonObject("animations");
            var exercise=PracticeAdjustment.bind(path,names,pivots,toe);
            assertNotNull(exercise,rig);
            var form=DiscipleForm.of(who);
            for(int school=0;school<16;school++){
                String house=MastersRules.schoolId(school);
                String key="animation."+rig+".form_"+house;
                var tracks=clips.getAsJsonObject(key).getAsJsonObject("bones");
                for(float fraction:new float[]{0,.195F,.55F,.7F,.95F,1}){
                    float t=fraction*form.hit(0);
                    var q=new Quaternionf[BONES.length];
                    var root=new Vector3f();
                    key(tracks,"root",t*4.8F,root);
                    for(int i=0;i<BONES.length;i++)q[i]=key(tracks,BONES[i],t*4.8F,null);
                    var flat=sole(q,root);
                    var old=wrist(q,root).getTranslation(new Vector3f());
                    var relative=new Quaternionf(q[6]).conjugate().mul(q[7]);
                    for(int stage=1;stage<=PracticeAdjustment.variants();stage++){
                        var actual=new Quaternionf[q.length];
                        for(int i=0;i<q.length;i++)actual[i]=new Quaternionf(q[i]);
                        exercise.sample(actual,t,1,stage);
                        var boot=sole(actual,root);
                        var toePoint=new Vector3f(0,-1.46F,-toe);
                        var anchor=flat.transformPosition(new Vector3f(toePoint));
                        assertEquals(0,anchor.distance(boot.transformPosition(toePoint)),.00005F,key);
                        assertTrue(low(boot,toe)>-.09F,key+" below floor "+low(boot,toe));
                        if(fraction==.55F && stage==LIGHT_HEEL){
                            var heel=new Vector3f(0,-1.46F,1.55F);
                            assertTrue(boot.transformPosition(heel).y>1.25F,key);
                        }
                        if(fraction>=.55F && stage==SET_HEEL)assertEquals(flat,boot);
                        if(fraction==0 || fraction>=.95F)assertArrayEquals(q,actual);
                        if(fraction==.55F && stage==OPEN_HAND)assertNotEquals(q[5],actual[5]);
                        var hand=wrist(actual,root);
                        assertEquals(0,old.distance(hand.getTranslation(new Vector3f())),.00004F,key);
                        var fit=new Quaternionf(actual[6]).conjugate().mul(actual[7]);
                        assertEquals(1,Math.abs(fit.dot(relative)),.00001F,key);
                        int seat=who.ordinal();
                        var steel=SwordMesh.practice(school,3);
                        var blade=hand.rotate(actual[7]).rotateX((float)Math.PI/2)
                            .rotateZ((float)Math.PI/2+(seat%7-3)*.113F)
                            .scale(1,1+((seat*3)%7-3)*.039F,1+(seat%5-2)*.012F);
                        var planted=steel.contact(blade);
                        assertTrue(steel.lowest(planted)>=.079F,key+" steel underfoot");
                        assertEquals(0,old.distance(planted.getTranslation(new Vector3f())),.00004F,key);
                        count++;
                    }
                }
            }
            pivots.remove("kit_steel");
            assertNull(PracticeAdjustment.bind(path,names,pivots,toe));
        }
        assertEquals(6144,count);
    }

    @Test void aPracticeOverlayNeverReplacesAnOrdinaryCut(){
        var step=DiscipleForm.of(SectCast.RUNNER).sample(110,0,27,20);
        assertEquals("form_dawn",step.clip("dawn"));
        var keys=new java.util.HashSet<String>();
        for(int stage=1;stage<=4;stage++){
            var clip=step.coached(stage).clip("dawn");
            assertTrue(clip.startsWith("form_dawn.") && keys.add(clip));
            assertEquals("animation.runner."+clip,PracticeAdjustment.clip("animation.runner.form_dawn",stage));
        }
        assertEquals("form_dawn",PracticeAdjustment.clip("form_dawn",255));
    }
}
