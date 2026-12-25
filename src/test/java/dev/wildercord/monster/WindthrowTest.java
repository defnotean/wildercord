package dev.wildercord.monster;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.monster.TimbermaulRules.*;

class WindthrowTest {
    @Test void reachFollowsTheMovingClaws() {
        var forward=new Vec3(0,0,1);
        for(int side:new int[]{1,-1}){
            for(int t=0;t<RAKE_SWEEP;t++){
                var p=TimberRake.tip(Vec3.ZERO,forward,side,t+.5);
                var box=new AABB(p,p).inflate(.13,.28,.13);
                assertTrue(TimberRake.clips(Vec3.ZERO,forward,side,t,box));
                assertFalse(TimberRake.clips(Vec3.ZERO,forward,side,t,box.move(0,1.48,0)));
                if(t>1)assertFalse(TimberRake.clips(Vec3.ZERO,forward,side,t-2,box));
                if(t+2<RAKE_SWEEP)assertFalse(TimberRake.clips(Vec3.ZERO,forward,side,t+2,box));
                assertFalse(TimberRake.clips(Vec3.ZERO,forward,side,t,box.move(0,0,-5.8)));
            }
            assertFalse(rakes(2.5,72*side,side,180));
        }
    }

    private static JsonObject read(String path)throws Exception {
        try(var input=WindthrowTest.class.getResourceAsStream("/assets/wildercord/"+path)) {
            assertNotNull(input);
            return JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    private static Vector3d xyz(JsonArray a){
        return new Vector3d(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());
    }
    private static Vector3d sample(JsonObject bone,String channel,double t){
        if(bone==null || !bone.has(channel))return new Vector3d();
        var keys=bone.getAsJsonObject(channel);
        double before=-1;
        Vector3d last=new Vector3d();
        for(var e:keys.entrySet()){
            double time=Double.parseDouble(e.getKey());
            var v=xyz(e.getValue().getAsJsonArray());
            if(time==t)return v;
            if(time>t)return last.lerp(v,(t-before)/(time-before));
            before=time;
            last=v;
        }
        return last;
    }
    @Test void assetAndSimulationMeetAtEveryKnuckleAndNail()throws Exception{
        var geo=read("models/entity/overhaul/timbermaul_bear.geo.json")
            .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        var animations=read("animations/entity/overhaul/timbermaul_bear.animation.json").getAsJsonObject("animations");
        for(int side:new int[]{-1,1})for(int beat=0;beat<=RAKE_SWEEP*2;beat++){
            var track=animations.getAsJsonObject("animation.timbermaul_bear."+(side==1?"m15":"m2")).getAsJsonObject("bones");
            var transforms=new HashMap<String,Matrix4d>();
            float t=TimberRake.time(RAKE_TELL-1+beat*.5F,RAKE_TELL);
            int tested=0;
            for(var part:geo){
                var bone=part.getAsJsonObject();
                String name=bone.get("name").getAsString();
                var pivot=xyz(bone.getAsJsonArray("pivot"));
                var pose=track.getAsJsonObject(name);
                var rot=sample(pose,"rotation",t).mul(Math.PI/180);
                var step=sample(pose,"position",t);
                var mat=bone.has("parent")?new Matrix4d(transforms.get(bone.get("parent").getAsString())):new Matrix4d();
                mat.translate(pivot).translate(step).rotateZYX(rot.z,rot.y,rot.x).translate(pivot.negate());
                transforms.put(name,mat);
                if(!name.equals(side>0?"paw_right":"paw_left"))continue;
                int nail=0,base=0;
                for(var block:bone.getAsJsonArray("cubes")){
                    var cube=block.getAsJsonObject();
                    Vector3d size=xyz(cube.getAsJsonArray("size"));
                    boolean tip=Math.abs(size.x-1.14)<.01;
                    if(!tip && Math.abs(size.x-3.26)>.01)continue;
                    Vector3d actual=mat.transformPosition(xyz(cube.getAsJsonArray("origin")).add(size.mul(.5)))
                        .mul(TimberRake.SCALE/16);
                    Vec3 server=TimberRake.point(side,tip?nail++:base++,tip?1:0,beat*.5);
                    assertEquals(0,server.distanceTo(new Vec3(actual.x,actual.y,-actual.z)),.0001,name+" at "+t);
                    tested++;
                }
            }
            assertEquals(10,tested);
        }
    }

    @Test void bothMoodsMoveTheEntireBack() {
        var clips=new HashSet<String>();
        int count=0;
        for(boolean angry:new boolean[]{true,false})for(int m:PICKS){
            var form=Windthrow.of(m,angry);
            if(form==null)continue;
            assertTrue(clips.add(form.clip()));
            for(var beat:form.beats()){
                assertTrue(beat.warning()>=14);
                assertNotNull(beat.omen());
                count++;
            }
        }
        assertEquals(10,clips.size());
        assertEquals(25,count);
    }
}
