package dev.wildercord.aura.world;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Server-side subset of BedrockGeoRig. Only the ancestors of the actual
 * striking bone are kept. The server uses its own bundled geometry and
 * tracks, regardless of a player's resource packs. No client classes or
 * client-supplied positions participate in contact.
 */
public final class OathSteel {
    private static final Map<OathForm.House,OathSteel> ARMORY=new ConcurrentHashMap<>();
    private static final int[] BOX={0,1,3,2, 4,6,7,5, 0,4,5,1, 2,3,7,6, 0,2,6,4, 1,5,7,3};
    private static final float DEG=(float)Math.PI/180;
    private final Map<String,Mesh> metal=new HashMap<>();
    private final Map<String,Mesh> striking=new HashMap<>();
    private final Map<Integer,Map<String,Track>> clips=new HashMap<>();

    record Mesh(float[] vertices,int[] quads,List<String> lineage) {}
    private record Pose(float stamp,Vector3f offset,Quaternionf rotation) {}
    private record Track(Vector3f pivot,List<Pose> positions,List<Pose> rotations) {
        static List<Pose> read(JsonObject bone,String channel,boolean orientation) {
            if(bone==null || !bone.has(channel))return List.of();
            var frames=new ArrayList<Pose>();
            for(var entry:bone.getAsJsonObject(channel).entrySet()) {
                var v=vec(entry.getValue());
                frames.add(new Pose(Float.parseFloat(entry.getKey()),v,orientation?rot(v):new Quaternionf()));
            }
            frames.sort(java.util.Comparator.comparingDouble(Pose::stamp));
            return List.copyOf(frames);
        }

        private static int left(List<Pose> keys,float t){
            int low=0,high=keys.size();
            while(low+1<high) {
                int mid=(low+high)>>>1;
                if(keys.get(mid).stamp<=t)low=mid;
                else high=mid;
            }
            return low;
        }
        private static float mix(float t,Pose a,Pose b) {
            return a==b?0:Math.clamp((t-a.stamp)/(b.stamp-a.stamp),0,1);
        }
        void apply(Matrix4f matrix,float t) {
            matrix.translate(pivot);
            if(!positions.isEmpty()){
                int i=left(positions,t);
                Pose a=positions.get(i),b=positions.get(Math.min(i+1,positions.size()-1));
                matrix.translate(a.offset.lerp(b.offset,mix(t,a,b),new Vector3f()));
            }
            if(!rotations.isEmpty()){
                int i=left(rotations,t);
                Pose a=rotations.get(i),b=rotations.get(Math.min(i+1,rotations.size()-1));
                matrix.rotate(a.rotation.slerp(b.rotation,mix(t,a,b),new Quaternionf()));
            }
        }
    }

    static Vector3f vec(JsonElement v) {
        var a=v.getAsJsonArray();
        return new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());
    }
    private static Quaternionf rot(Vector3f v) {
        return new Quaternionf().rotationZYX(v.z*DEG,v.y*DEG,v.x*DEG);
    }
    static JsonObject resource(String path) {
        try(var data=OathSteel.class.getResourceAsStream("/assets/wildercord/"+path)){
            if(data==null)throw new IllegalStateException("Missing "+path);
            return JsonParser.parseReader(new InputStreamReader(data,StandardCharsets.UTF_8)).getAsJsonObject();
        } catch(IOException ex){throw new IllegalStateException(path,ex);}
    }
    static Mesh mesh(JsonObject e,Vector3f pivot,List<String> path) {
        var boxes=e.getAsJsonArray("cubes");
        float[] points=new float[boxes.size()*24];
        int[] index=new int[boxes.size()*24];
        for(int i=0;i<boxes.size();i++) {
            var cube=boxes.get(i).getAsJsonObject();
            Vector3f start=vec(cube.get("origin")),size=vec(cube.get("size"));
            Quaternionf turn=cube.has("rotation")?rot(vec(cube.get("rotation"))):new Quaternionf();
            Vector3f center=cube.has("pivot")?vec(cube.get("pivot")):new Vector3f(start).fma(.5F,size);
            float inf=cube.has("inflate")?cube.get("inflate").getAsFloat():0;
            for(int q=0;q<8;q++){
                var v=new Vector3f((q&1)==0?-inf:size.x+inf,(q&2)==0?-inf:size.y+inf,(q&4)==0?-inf:size.z+inf);
                v.add(start).sub(center).rotate(turn).add(center).sub(pivot);
                int j=i*24+3*q;
                points[j]=v.x;
                points[j+1]=v.y;
                points[j+2]=v.z;
            }
            for(int j=0;j<24;j++)index[i*24+j]=24*i+3*BOX[j];
        }
        return new Mesh(points,index,List.copyOf(path));
    }

    private static OathSteel armament(OathForm.House house){
        Map<Integer,List<String>> manifest=new HashMap<>();
        for(int id=1;id<=OathForm.GIVE_GROUND;id++){
            if(id==19 && house!=OathForm.House.BASTION)continue;
            var form=new OathForm(house,id);
            var parts=new ArrayList<String>();
            for(int i=0;i<form.strokes();i++){
                var part=form.bone(i);
                if(part!=null && !parts.contains(part))parts.add(part);
            }
            if(!parts.isEmpty())manifest.put(id,parts);
        }
        return new OathSteel(house.model,manifest);
    }

    /** Register only the surfaces that can make damaging contact. */
    public OathSteel(String model,Map<Integer,List<String>> manifest){
        this("overhaul",model,id->"m"+id,manifest);
    }

    /** Named clips can share the same swept-metal sampler. */
    public OathSteel(String folder,String model,java.util.function.IntFunction<String> clipName,
                     Map<Integer,List<String>> manifest) {
        String asset=folder+"/"+model;
        var list=resource("models/entity/"+asset+".geo.json")
            .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        var pivots=new HashMap<String,Vector3f>();
        var parents=new HashMap<String,String>();
        var bones=new HashMap<String,JsonObject>();
        for(var item:list){
            var b=item.getAsJsonObject();
            var key=b.get("name").getAsString();
            pivots.put(key,vec(b.get("pivot")));
            if(b.has("parent"))parents.put(key,b.get("parent").getAsString());
            bones.put(key,b);
        }
        var anim=resource("animations/entity/"+asset+".animation.json").getAsJsonObject("animations");
        for(var entry:manifest.entrySet()){
            int id=entry.getKey();
            var tracks=anim.getAsJsonObject("animation."+model+"."+clipName.apply(id)).getAsJsonObject("bones");
            Map<String,Track> clip=new HashMap<>();
            for(String name:entry.getValue()){
                var chain=new ArrayList<String>();
                for(String node=name;node!=null;node=parents.get(node)){
                    chain.add(0,node);
                    if(clip.containsKey(node))continue;
                    var initial=new Vector3f(pivots.get(node));
                    if(parents.containsKey(node))initial.sub(pivots.get(parents.get(node)));
                    var track=tracks.getAsJsonObject(node);
                    clip.put(node,new Track(initial,Track.read(track,"position",false),Track.read(track,"rotation",true)));
                }
                metal.computeIfAbsent(name,k->mesh(bones.get(k),pivots.get(k),chain));
            }
            clips.put(id,Map.copyOf(clip));
        }
        striking.putAll(metal);
        if(folder.equals("overhaul") && model.startsWith("oathbound_")){
            // The haft can be put aside in the barracks. It shares the
            // fighting wrist's rigid frame, including the warning cue.
            if(metal.containsKey("sword") && bones.containsKey("haft")){
                assemble("sword",bones,anim,"sword","haft");
                metal.put("sword",striking.get("sword"));
            }
            for(String name:metal.keySet()){
                switch(name){
                    case "edge" -> assemble(name,bones,anim,"sword","haft","edge","pommel");
                    case "board" -> assemble(name,bones,anim,"off","board");
                    case "sword","pommel" -> assemble(name,bones,anim,"sword","haft","pommel");
                }
            }
        }
    }

    /** The edge identifies a cue point, not the whole weapon. On the four
     * knight rigs the fighting hand, grip, quillons, haft and blade form
     * one rigid assembly. A shield blow never turns on the resting sword,
     * nor does a pommel blow activate the trailing blade. Keep the original
     * cue mesh separate. Fail on a rig change instead of drifting off pose. */
    private void assemble(String group,Map<String,JsonObject> bones,JsonObject animations,
                          String hand,String... fixed){
        JsonObject joined=new JsonObject();
        var boxes=new com.google.gson.JsonArray();
        joined.add("cubes",boxes);
        var pivot=vec(bones.get(hand).get("pivot"));
        boxes.addAll(bones.get(hand).getAsJsonArray("cubes"));
        for(var part:fixed){
            var b=bones.get(part);
            if(b==null)continue;
            if(!b.get("parent").getAsString().equals(hand) || !pivot.equals(vec(b.get("pivot"))) || b.has("rotation"))
                throw new IllegalStateException("Not rigid on "+hand+": "+part);
            for(var e:animations.entrySet()){
                var t=e.getValue().getAsJsonObject().getAsJsonObject("bones");
                if(t!=null && t.has(part))throw new IllegalStateException(e.getKey()+" moves "+part);
            }
            boxes.addAll(b.getAsJsonArray("cubes"));
        }
        striking.put(group,mesh(joined,pivot,metal.get(group).lineage));
    }

    static OathSteel forHouse(OathForm.House house){return ARMORY.computeIfAbsent(house,OathSteel::armament);}

    Matrix4f joint(OathForm form,int i,float yaw,float seconds){
        return joint(form.move(),form.bone(i),yaw,seconds);
    }

    Matrix4f joint(int clip,String group,float yaw,float seconds){
        var basis=new Matrix4f().rotateY((180-yaw)*DEG).scale(1F/16);
        var tracks=clips.get(clip);
        for(String name:metal.get(group).lineage)tracks.get(name).apply(basis,seconds);
        return basis;
    }

    /** Low leading corner for the small ground reactions under the blade.
     * This sample never participates in collision or damage. */
    Vec3 leading(OathForm form,int stroke,float yaw,float time) {
        return leading(form.move(),form.bone(stroke),yaw,time);
    }

    public Vec3 leading(int clip,String part,float yaw,float time) {
        var m=joint(clip,part,yaw,time);
        var metalPoints=metal.get(part).vertices;
        Vector3f best=new Vector3f();
        float score=Float.NEGATIVE_INFINITY;
        for(int i=0;i<metalPoints.length;i+=3){
            var p=m.transformPosition(metalPoints[i],metalPoints[i+1],metalPoints[i+2],new Vector3f());
            float s=p.x*p.x+p.z*p.z-1.35F*p.y;
            if(s>score){best.set(p);score=s;}
        }
        return new Vec3(best.x,best.y,best.z);
    }

    /** One tick, with the actual wall-constrained displacement. Keep the
     * previous world origin as a double until after subtracting the target. */
    BladeSweep sweep(OathForm form,int tell,int stroke,int age,float yaw,Vec3 delta) {
        int start=form.start(tell,stroke);
        if(age<=start || age>start+form.span())throw new IllegalArgumentException("Outside a stroke");
        return sweep(form.move(),form.bone(stroke),yaw,form.time(age-1,tell),form.time(age,tell),delta);
    }

    public BladeSweep sweep(int clip,String group,float yaw,float before,float after,Vec3 delta) {
        Mesh mesh=striking.get(group);
        var poses=new ArrayList<Matrix4f>(13);
        for(int sample=0;sample<=12;sample++){
            float u=sample/12F;
            Matrix4f m=joint(clip,group,yaw,before+u*(after-before));
            m.translateLocal((float)delta.x*u,(float)delta.y*u,(float)delta.z*u);
            poses.add(m);
        }
        return new BladeSweep(mesh.vertices,mesh.quads,poses,9);
    }
}
