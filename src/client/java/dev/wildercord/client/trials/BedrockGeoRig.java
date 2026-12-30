package dev.wildercord.client.trials;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.aura.world.PracticeAdjustment;
import dev.wildercord.client.compat.RenderCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads Bedrock .geo.json geometry (bones, pivots, rotated/inflated cubes, 6-face UVs)
 * and .animation.json keyframe clips, sampling smooth ZYX bone transforms with zero per-frame allocations.
 */
public final class BedrockGeoRig {
	private static final String[] FACE_ORDER = {"north", "south", "east", "west", "up", "down"};

	private static final class BakedQuad {
		final float x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3;
		final float u0, v0, u1, v1;
		final float nx, ny, nz;
		final int channel;

		BakedQuad(Vector3f[] v, float u0, float v0, float u1, float v1, Vector3f n, int channel) {
			this.channel = channel;
			this.x0 = v[0].x; this.y0 = v[0].y; this.z0 = v[0].z;
			this.x1 = v[1].x; this.y1 = v[1].y; this.z1 = v[1].z;
			this.x2 = v[2].x; this.y2 = v[2].y; this.z2 = v[2].z;
			this.x3 = v[3].x; this.y3 = v[3].y; this.z3 = v[3].z;
			this.u0 = u0; this.v0 = v0; this.u1 = u1; this.v1 = v1;
			this.nx = n.x; this.ny = n.y; this.nz = n.z;
		}
	}

	private static final class BoneNode {
		final int index;
		final String name;
		final float relPivotX, relPivotY, relPivotZ;
		final BakedQuad[] quads;
		final List<BoneNode> children = new ArrayList<>();

		BoneNode(int index, String name, float relPivotX, float relPivotY, float relPivotZ, BakedQuad[] quads) {
			this.index = index;
			this.name = name;
			this.relPivotX = relPivotX;
			this.relPivotY = relPivotY;
			this.relPivotZ = relPivotZ;
			this.quads = quads;
		}
	}

	private record Track(float[] times, float[] values) {
		void sample(float t, float[] out, int outOffset) {
			if (times.length == 0) {
				out[outOffset] = 0.0F;
				out[outOffset + 1] = 0.0F;
				out[outOffset + 2] = 0.0F;
				return;
			}
			if (times.length == 1 || t <= times[0]) {
				out[outOffset] = values[0];
				out[outOffset + 1] = values[1];
				out[outOffset + 2] = values[2];
				return;
			}
			int last = times.length - 1;
			if (t >= times[last]) {
				int base = last * 3;
				out[outOffset] = values[base];
				out[outOffset + 1] = values[base + 1];
				out[outOffset + 2] = values[base + 2];
				return;
			}
			int lo = 0;
			int hi = last;
			while (lo + 1 < hi) {
				int mid = (lo + hi) >>> 1;
				if (times[mid] <= t) lo = mid;
				else hi = mid;
			}
			float span = times[hi] - times[lo];
			float alpha = span > 1.0e-6F ? (t - times[lo]) / span : 0.0F;
			int i0 = lo * 3;
			int i1 = hi * 3;
			out[outOffset] = Mth.lerp(alpha, values[i0], values[i1]);
			out[outOffset + 1] = Mth.lerp(alpha, values[i0 + 1], values[i1 + 1]);
			out[outOffset + 2] = Mth.lerp(alpha, values[i0 + 2], values[i1 + 2]);
		}

		void sampleQuat(float t, Quaternionf out, Quaternionf q0, Quaternionf q1) {
			if (times.length == 0) {
				out.identity();
				return;
			}
			if (times.length == 1 || t <= times[0]) {
				out.rotationZYX(values[2] * Mth.DEG_TO_RAD, values[1] * Mth.DEG_TO_RAD, values[0] * Mth.DEG_TO_RAD);
				return;
			}
			int last = times.length - 1;
			if (t >= times[last]) {
				int base = last * 3;
				out.rotationZYX(values[base + 2] * Mth.DEG_TO_RAD, values[base + 1] * Mth.DEG_TO_RAD, values[base] * Mth.DEG_TO_RAD);
				return;
			}
			int lo = 0;
			int hi = last;
			while (lo + 1 < hi) {
				int mid = (lo + hi) >>> 1;
				if (times[mid] <= t) lo = mid;
				else hi = mid;
			}
			float span = times[hi] - times[lo];
			float alpha = span > 1.0e-6F ? (t - times[lo]) / span : 0.0F;
			int i0 = lo * 3;
			int i1 = hi * 3;
			q0.rotationZYX(values[i0 + 2] * Mth.DEG_TO_RAD, values[i0 + 1] * Mth.DEG_TO_RAD, values[i0] * Mth.DEG_TO_RAD);
			q1.rotationZYX(values[i1 + 2] * Mth.DEG_TO_RAD, values[i1 + 1] * Mth.DEG_TO_RAD, values[i1] * Mth.DEG_TO_RAD);
			out.set(q0).slerp(q1, alpha);
		}
	}

	private static final class CommonWalks {
        static final JsonObject TRACKS=readJson(dev.wildercord.Wildercord.id(
            "animations/entity/folk/city_baker.animation.json")).getAsJsonObject("animations");
    }

	private record Clip(float length, boolean loop, Track[] rotTracks, Track[] posTracks, int correction) {
        Clip(float length,boolean loop,Track[] rotations,Track[] positions){this(length,loop,rotations,positions,0);}
		void sample(float timeSec, Quaternionf[] quatOut, float[] posOut, float weight, boolean blend,
					float[] tmpVec, Quaternionf qSample, Quaternionf q0, Quaternionf q1) {
			float t = loop && length > 0.0F ? (timeSec % length + length) % length : Mth.clamp(timeSec, 0.0F, length);
			for (int i = 0; i < rotTracks.length; i++) {
				int o = i * 3;
				if (rotTracks[i] != null) {
					rotTracks[i].sampleQuat(t, qSample, q0, q1);
					if (!blend) {
						quatOut[i].set(qSample);
					} else {
						quatOut[i].slerp(qSample, weight);
					}
				}
				if (posTracks[i] != null) {
					posTracks[i].sample(t, tmpVec, 0);
					posOut[o] += tmpVec[0] * weight;
					posOut[o + 1] += tmpVec[1] * weight;
					posOut[o + 2] += tmpVec[2] * weight;
				}
			}
		}
	}

	private final List<BoneNode> roots;
	private final int headIndex;
    private boolean schoolFrame;
    private PracticeAdjustment practice;
    private float civicShoulder,civicHip,civicEyes=3.23F;
    /** Height of the eye line above the neck on this particular cut. */
    public float civicEyes(){return civicEyes;}
    /** Distance in model units from the centre to the actual civic sleeve socket. */
    public float civicShoulder(){return civicShoulder;}
    private FencerFit.Pose fitted;
	private String carried;
	private int palette;
	private final int boneCount;
	private final Map<String, Clip> clips;
	private final Quaternionf[] quatBuffer;
	private final float[] posBuffer;
	private final float[] scratchVec = new float[3];
	private final Quaternionf scratchSample = new Quaternionf();
	private final Quaternionf scratchQ0 = new Quaternionf();
	private final Quaternionf scratchQ1 = new Quaternionf();
	private final PoseStack scratchStack = new PoseStack();
	private String lastBaseClip;
	private float lastBaseSec = Float.NaN;
	private String lastActionClip;
	private float lastActionSec = Float.NaN;
	private float lastActionWeight = Float.NaN;
    public record From(String base,float age,String clip,float sec,float weight,float amount){}
    private From lastFrom;
    private Quaternionf[] outgoing;
    private float[] shift;

	private BedrockGeoRig(List<BoneNode> roots, int boneCount, Map<String, Clip> clips, int headIndex) {
		this.headIndex = headIndex;
		this.roots = roots;
		this.boneCount = boneCount;
		this.clips = clips;
		this.quatBuffer = new Quaternionf[boneCount];
		for (int i = 0; i < boneCount; i++) {
			this.quatBuffer[i] = new Quaternionf();
		}
		this.posBuffer = new float[boneCount * 3];
	}

	public static BedrockGeoRig load(Identifier geoId, Identifier animId) {
		return load(geoId, animId, false);
	}

	/** Keep the skeleton and large cloth panels for distant crowds. Trim,
	 * stitching and separate locks need no vertices beyond the near court. */
	public static BedrockGeoRig load(Identifier geoId, Identifier animId, boolean distant) {
		return bake(readJson(geoId), animId.getPath(), readJson(animId).getAsJsonObject("animations"), distant);
	}

	static BedrockGeoRig bake(JsonObject geoRoot, String path, JsonObject animRoot, boolean distant) {
		JsonObject geom = geoRoot.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
		JsonObject desc = geom.getAsJsonObject("description");
		float texW = desc.get("texture_width").getAsFloat();
		float texH = desc.get("texture_height").getAsFloat();

		Map<String, float[]> rawPivots = new LinkedHashMap<>();
		Map<String, String> parents = new LinkedHashMap<>();
		Map<String, BakedQuad[]> boneQuads = new LinkedHashMap<>();
		List<String> order = new ArrayList<>();

		for (JsonElement el : geom.getAsJsonArray("bones")) {
			JsonObject b = el.getAsJsonObject();
			String name = b.get("name").getAsString();
			order.add(name);
			if (b.has("parent") && !b.get("parent").isJsonNull()) {
				parents.put(name, b.get("parent").getAsString());
			}
			float[] piv = vec3(b.get("pivot"));
			rawPivots.put(name, piv);
			List<BakedQuad> quads = new ArrayList<>();
			if (b.has("cubes")) {
				for (JsonElement ce : b.getAsJsonArray("cubes")) {
					JsonObject cube = ce.getAsJsonObject();
					if (distant) {
						if (name.startsWith("fine_") || name.equals("blink")) continue;
						float[] s = vec3(cube.get("size"));
						float area = s[0] * s[1] + s[1] * s[2] + s[0] * s[2];
						if (area < 21 && !cube.has("wildercord_sections") && !name.equals("head") && !name.equals("mouth") && !name.startsWith("reed_")) continue;
					}
					bakeCube(cube, piv, texW, texH, quads);
				}
			}
			boneQuads.put(name, quads.toArray(BakedQuad[]::new));
		}

		Map<String, Integer> indices = new HashMap<>();
		Map<String, BoneNode> nodes = new LinkedHashMap<>();
		List<BoneNode> roots = new ArrayList<>();
		for (int i = 0; i < order.size(); i++) {
			String name = order.get(i);
			indices.put(name, i);
			float[] piv = rawPivots.get(name);
			String parent = parents.get(name);
			float[] pPiv = parent != null ? rawPivots.getOrDefault(parent, new float[3]) : new float[3];
			BoneNode node = new BoneNode(i, name, piv[0] - pPiv[0], piv[1] - pPiv[1], piv[2] - pPiv[2], boneQuads.get(name));
			nodes.put(name, node);
		}
		for (String name : order) {
			BoneNode node = nodes.get(name);
			String parent = parents.get(name);
			if (parent != null && nodes.containsKey(parent)) {
				nodes.get(parent).children.add(node);
			} else {
				roots.add(node);
			}
		}

		// Off-duty actions belong to the same armature. A book or
        // cup at a counter uses the seated arm tracks with the hips
        // and legs left on their standing base.
        if(path.startsWith("animations/entity/folk/") && indices.containsKey("grip_right")
                && indices.containsKey("grip_left") && indices.containsKey("fore_left")){
            String prefix="animation."+path.substring(path.lastIndexOf('/')+1)
                .replace(".animation.json","")+".";
            if(!animRoot.has(prefix+"sleep") && (prefix.startsWith("animation.sill_") || prefix.startsWith("animation.dawn_"))){
                for(String motion:List.of("sleep","lunch","drink","study","arrange","attend","consider","guide")){
                    var relative=CommonWalks.TRACKS.get("animation.city_baker."+motion);
                    if(relative!=null && !animRoot.has(prefix+motion))animRoot.add(prefix+motion,relative);
                }
            }
        }
        Map<String, Clip> clips = new HashMap<>();
		for (var entry : animRoot.entrySet()) {
			JsonObject aObj = entry.getValue().getAsJsonObject();
			float length = aObj.has("animation_length") ? aObj.get("animation_length").getAsFloat() : 1.0F;
			boolean loop = aObj.has("loop") && aObj.get("loop").isJsonPrimitive() && aObj.get("loop").getAsJsonPrimitive().isBoolean()
				&& aObj.get("loop").getAsBoolean();
			Track[] rotTracks = new Track[order.size()];
			Track[] posTracks = new Track[order.size()];
			if (aObj.has("bones")) {
				for (var be : aObj.getAsJsonObject("bones").entrySet()) {
					Integer idx = indices.get(be.getKey());
					if (idx == null) continue;
					JsonObject bObj = be.getValue().getAsJsonObject();
					if (bObj.has("rotation")) rotTracks[idx] = parseTrack(bObj.getAsJsonObject("rotation"));
					if (bObj.has("position")) posTracks[idx] = parseTrack(bObj.getAsJsonObject("position"));
				}
			}
			clips.put(entry.getKey(), new Clip(length, loop, rotTracks, posTracks));
            String clip=entry.getKey();
            // Each correction is an alias onto the original form's
            // tracks. No duplicate keyframes or extra skin are loaded.
            if(clip.contains(".form_") && indices.containsKey("kit_steel"))
                for(int step=1;step<=PracticeAdjustment.variants();step++)
                    clips.putIfAbsent(PracticeAdjustment.clip(clip,step),new Clip(length,loop,rotTracks,posTracks,step));
            if(clip.endsWith(".lunch") || clip.endsWith(".study") || clip.endsWith(".drink")){
                var arms=rotTracks.clone();
                for(int j=0;j<arms.length;j++){
                    String bone=order.get(j);
                    if(bone.equals("root") || bone.equals("hem") || bone.startsWith("shin_") ||
                            bone.startsWith("foot_") || bone.startsWith("leg_"))arms[j]=null;
                }
                clips.put(clip+"_standing",new Clip(length,loop,arms,new Track[arms.length]));
            }
		}
		var mesh=new BedrockGeoRig(roots, order.size(), clips, indices.getOrDefault("head", -1));
        if(path.startsWith("animations/entity/folk/city_") && indices.containsKey("body")
                && Math.abs(rawPivots.get("body")[1]-14.18F)<.001F && indices.containsKey("arm_right")
                && indices.containsKey("leg_right") && indices.containsKey("shin_right")){
            // The four sailors have different shoulder spans. Read the actual
            // cut once, then retain it for all procedural occupations.
            mesh.civicShoulder=Math.abs(rawPivots.get("arm_right")[0]);
            mesh.civicHip=Math.abs(rawPivots.get("leg_right")[0]);
            // Use the baked whites. Workshop faces can be half the usual scale.
            var eye=boneQuads.get("still_eyes");
            if(eye!=null && eye.length>0 && mesh.headIndex>=0){
                float bottom=Float.POSITIVE_INFINITY,top=Float.NEGATIVE_INFINITY;
                for(var q:eye){
                    bottom=Math.min(bottom,Math.min(Math.min(q.y0,q.y1),Math.min(q.y2,q.y3)));
                    top=Math.max(top,Math.max(Math.max(q.y0,q.y1),Math.max(q.y2,q.y3)));
                }
                mesh.civicEyes=(bottom+top)*.5F+rawPivots.get("still_eyes")[1]-rawPivots.get("head")[1];
            }
        }
        mesh.schoolFrame=mesh.civicShoulder==0 && !path.startsWith("animations/entity/folk/sill_")
            && !path.startsWith("animations/entity/folk/road_") && indices.containsKey("body") && indices.containsKey("hand_right") && indices.containsKey("shin_left")
            && Math.abs(rawPivots.get("body")[1]-14.18F)<.001F;
        if(mesh.schoolFrame && indices.containsKey("kit_steel") && boneQuads.containsKey("foot_left")){
            float toe=0;
            for(var q:boneQuads.get("foot_left"))
                toe=Math.max(toe,-Math.min(Math.min(q.z0,q.z1),Math.min(q.z2,q.z3)));
            mesh.practice=PracticeAdjustment.bind(path,indices,rawPivots,toe);
        }
        return mesh;
	}

	private static Track parseTrack(JsonObject obj) {
		List<Map.Entry<Float, float[]>> keys = new ArrayList<>();
		for (var e : obj.entrySet()) {
			float t = Float.parseFloat(e.getKey());
			float[] v = vec3(e.getValue());
			keys.add(Map.entry(t, v));
		}
		keys.sort(Map.Entry.comparingByKey());
		float[] times = new float[keys.size()];
		float[] values = new float[keys.size() * 3];
		for (int i = 0; i < keys.size(); i++) {
			times[i] = keys.get(i).getKey();
			float[] v = keys.get(i).getValue();
			values[i * 3] = v[0];
			values[i * 3 + 1] = v[1];
			values[i * 3 + 2] = v[2];
		}
		return new Track(times, values);
	}

    /** A ring of eight vertices at either end of a piece of cloth, flesh
     * or armour. This is baked once at load like a cube. Even a diagonal
     * seam, a tilted cuff or an offset knee has real side and back faces.
     * The ordinary six-face box in the file is a compatibility envelope. */
    private static Vector3f[] section(JsonElement element,float x,float y,float z) {
        var a=element.getAsJsonArray();
        if(a.size()!=7)throw new IllegalArgumentException("Invalid section");
        x+=a.get(0).getAsFloat();
        z+=a.get(1).getAsFloat();
        float w=a.get(2).getAsFloat()/2,h=a.get(3).getAsFloat()/2;
        float r=a.get(4).getAsFloat(),rise=a.get(5).getAsFloat(),fall=a.get(6).getAsFloat();
        if(!(w>r && h>r && r>0 && Float.isFinite(x+y+z+w+h+rise+fall)))
            throw new IllegalArgumentException("Invalid section dimensions");
        Vector3f[] rim={v(w-r,0,-h),v(r-w,0,-h),v(-w,0,r-h),v(-w,0,h-r),
                       v(r-w,0,h),v(w-r,0,h),v(w,0,h-r),v(w,0,r-h)};
        for(var p:rim)p.add(x,y+rise*p.x+fall*p.z,z);
        return rim;
    }

    private static void panel(List<BakedQuad> out,JsonObject uv,String side,float w,float h,
            float s,float t,float u,float v,Vector3f a,Vector3f b,Vector3f c,Vector3f d,Vector3f cheek) {
        if(!uv.has(side))return;
        var f=uv.getAsJsonObject(side);
        var p=vec2(f.get("uv"));
        var extent=vec2(f.get("uv_size"));
        // Use the two diagonals for the normal on twisted cloth panels.
        var normal=new Vector3f(c).sub(a).cross(new Vector3f(d).sub(b)).normalize();
        if(!normal.isFinite())throw new IllegalArgumentException("Collapsed section in "+side);
        if(cheek!=null)normal.lerp(cheek,.91F).normalize();
        out.add(new BakedQuad(new Vector3f[]{a,b,c,d},(p[0]+s*extent[0])/w,(p[1]+t*extent[1])/h,
            (p[0]+u*extent[0])/w,(p[1]+v*extent[1])/h,normal,
            f.has("wildercord_dye")?f.get("wildercord_dye").getAsInt():-1));
    }

    private static void carve(JsonObject c,float[] pivot,float texW,float texH,List<BakedQuad> out,
            float x,float low,float high,float z,Matrix3f turn,float[] center,JsonObject uv) {
        var rings=c.getAsJsonArray("wildercord_sections");
        var bottom=section(rings.get(0),x,low,z);
        var top=section(rings.get(1),x,high,z);
        for(var ring:new Vector3f[][]{bottom,top}){
            for(var p:ring){
                if(turn!=null)turn.transform(p.sub(center[0],center[1],center[2])).add(center[0],center[1],center[2]);
                p.sub(pivot[0],pivot[1],pivot[2]);
            }
        }
        String[] sides={"north","west","south","east"};
        boolean skin=c.has("wildercord_cheek") && c.get("wildercord_cheek").getAsBoolean();
        for(int i=0;i<8;i++){
            int j=(i+1)%8;
            // Keep the whole embroidery on the broad face. The chamfer
            // borrows a selvedge from the following flank.
            boolean edge=(i&1)!=0;
            Vector3f cheek=null;
            if(skin){
                // One nearly vertical light plane for each side, shared
                // through the cheek and chin. Preserve the under-chin cap.
                double theta=i*Math.PI/4;
                cheek=v((float)-Math.sin(theta),.073F,(float)-Math.cos(theta)).normalize();
                if(turn!=null)turn.transform(cheek);
            }
            panel(out,uv,sides[j/2],texW,texH,0,0,edge?.21F:1,1,top[i],bottom[i],bottom[j],top[j],cheek);
        }
        for(int i=1;i<=3;i++){
            int j=i+1;
            float from=i==1?0:i==2?.21F:.79F,to=i==1?.21F:i==2?.79F:1;
            panel(out,uv,"up",texW,texH,0,from,1,to,top[i],top[j],top[9-j&7],top[9-i&7],null);
            panel(out,uv,"down",texW,texH,0,1-to,1,1-from,bottom[j],bottom[i],bottom[9-i&7],bottom[9-j&7],null);
        }
    }

	private static void bakeCube(JsonObject c, float[] bonePivot, float texW, float texH, List<BakedQuad> out) {
		float[] origin = vec3(c.get("origin"));
		float[] size = vec3(c.get("size"));
		float inf = c.has("inflate") ? c.get("inflate").getAsFloat() : 0.0F;
		float x0 = origin[0] - inf;
		float y0 = origin[1] - inf;
		float z0 = origin[2] - inf;
		float x1 = origin[0] + size[0] + inf;
		float y1 = origin[1] + size[1] + inf;
		float z1 = origin[2] + size[2] + inf;

		Matrix3f cubeRot = null;
		float[] cPivot = null;
		if (c.has("rotation")) {
			float[] rot = vec3(c.get("rotation"));
			cPivot = c.has("pivot") ? vec3(c.get("pivot")) : new float[]{(x0 + x1) * 0.5F, (y0 + y1) * 0.5F, (z0 + z1) * 0.5F};
			Quaternionf q = new Quaternionf().rotationZYX(
				rot[2] * Mth.DEG_TO_RAD, rot[1] * Mth.DEG_TO_RAD, rot[0] * Mth.DEG_TO_RAD);
			cubeRot = new Matrix3f().rotation(q);
		}

		JsonObject uvObj = c.has("uv") && c.get("uv").isJsonObject() ? c.getAsJsonObject("uv") : null;
		if (uvObj == null) return;
        if(c.has("wildercord_sections")){
            carve(c,bonePivot,texW,texH,out,(x0+x1)*.5F,y0,y1,(z0+z1)*.5F,cubeRot,cPivot,uvObj);
            return;
        }

		for (String face : FACE_ORDER) {
			if (!uvObj.has(face)) continue;
			JsonObject fObj = uvObj.getAsJsonObject(face);
			float[] uv = vec2(fObj.get("uv"));
			float[] uvSize = vec2(fObj.get("uv_size"));
			float u0 = uv[0] / texW;
			float v0 = uv[1] / texH;
			float u1 = (uv[0] + uvSize[0]) / texW;
			float v1 = (uv[1] + uvSize[1]) / texH;

			Vector3f[] verts;
			Vector3f normal;
			switch (face) {
				case "north" -> {
					verts = new Vector3f[]{v(x1, y1, z0), v(x1, y0, z0), v(x0, y0, z0), v(x0, y1, z0)};
					normal = new Vector3f(0, 0, -1);
				}
				case "south" -> {
					verts = new Vector3f[]{v(x0, y1, z1), v(x0, y0, z1), v(x1, y0, z1), v(x1, y1, z1)};
					normal = new Vector3f(0, 0, 1);
				}
				case "east" -> {
					verts = new Vector3f[]{v(x1, y1, z1), v(x1, y0, z1), v(x1, y0, z0), v(x1, y1, z0)};
					normal = new Vector3f(1, 0, 0);
				}
				case "west" -> {
					verts = new Vector3f[]{v(x0, y1, z0), v(x0, y0, z0), v(x0, y0, z1), v(x0, y1, z1)};
					normal = new Vector3f(-1, 0, 0);
				}
				case "up" -> {
					verts = new Vector3f[]{v(x0, y1, z0), v(x0, y1, z1), v(x1, y1, z1), v(x1, y1, z0)};
					normal = new Vector3f(0, 1, 0);
				}
				default -> { // down
					verts = new Vector3f[]{v(x0, y0, z1), v(x0, y0, z0), v(x1, y0, z0), v(x1, y0, z1)};
					normal = new Vector3f(0, -1, 0);
				}
			}

			if (cubeRot != null) {
				for (Vector3f vert : verts) {
					vert.sub(cPivot[0], cPivot[1], cPivot[2]);
					cubeRot.transform(vert);
					vert.add(cPivot[0], cPivot[1], cPivot[2]);
				}
				cubeRot.transform(normal);
			}
			for (Vector3f vert : verts) {
				vert.sub(bonePivot[0], bonePivot[1], bonePivot[2]);
			}
			int channel = fObj.has("wildercord_dye") ? fObj.get("wildercord_dye").getAsInt() : -1;
			out.add(new BakedQuad(verts, u0, v0, u1, v1, normal, channel));
		}
	}

	private static Vector3f v(float x, float y, float z) {
		return new Vector3f(x, y, z);
	}

	private static float[] vec2(JsonElement el) {
		var arr = el.getAsJsonArray();
		return new float[]{arr.get(0).getAsFloat(), arr.get(1).getAsFloat()};
	}

	private static float[] vec3(JsonElement el) {
		var arr = el.getAsJsonArray();
		return new float[]{arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat()};
	}

	private static JsonObject readJson(Identifier id) {
		try {
			var resOpt = Minecraft.getInstance().getResourceManager().getResource(id);
			if (resOpt.isPresent()) {
				try (InputStream in = resOpt.get().open();
					 var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
					return JsonParser.parseReader(reader).getAsJsonObject();
				}
			}
			String cp = "/assets/" + id.getNamespace() + "/" + id.getPath();
			try (InputStream in = BedrockGeoRig.class.getResourceAsStream(cp)) {
				if (in == null) {
					throw new IllegalStateException("Missing Bedrock asset: " + id);
				}
				try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
					return JsonParser.parseReader(reader).getAsJsonObject();
				}
			}
		} catch (Exception e) {
			Wildercord.LOGGER.error("Failed loading Bedrock asset {}", id, e);
			throw new IllegalStateException("Failed loading Bedrock asset " + id, e);
		}
	}

	/** Generated strike clips reach contact at one second. Retiming just
	 * the lead-in keeps the cut tied to a shortened or delayed server tell. */
	public static float strikeTime(float ageTicks, int tellTicks) {
		if (!Float.isFinite(ageTicks) || ageTicks <= 0) return 0;
		if (tellTicks <= 0) return ageTicks / 20F;
		return ageTicks < tellTicks ? ageTicks / tellTicks : 1 + (ageTicks - tellTicks) / 20F;
	}

	private void poseClip(String baseClip, float baseTimeSec, String actionClip, float actionTimeSec, float actionWeight) {

        poseClip(baseClip,baseTimeSec,actionClip,actionTimeSec,actionWeight,null);
    }

    private void poseClip(String baseClip, float baseTimeSec, String actionClip, float actionTimeSec,
                          float actionWeight, From from) {
		if (lastFrom==from && java.util.Objects.equals(lastBaseClip, baseClip)
				&& lastBaseSec == baseTimeSec
				&& java.util.Objects.equals(lastActionClip, actionClip)
				&& lastActionSec == actionTimeSec
				&& lastActionWeight == actionWeight) {
			return;
		}
        if(from!=null){
            // Allocate just once per participating mesh. Copy the outgoing
            // local pose before sampling into the shared skin/eye buffers.
            if(outgoing==null){
                outgoing=new Quaternionf[boneCount];
                for(int i=0;i<boneCount;i++)outgoing[i]=new Quaternionf();
                shift=new float[boneCount*3];
            }
            poseClip(from.base,from.age,from.clip,from.sec,from.weight);
            for(int i=0;i<boneCount;i++)outgoing[i].set(quatBuffer[i]);
            System.arraycopy(posBuffer,0,shift,0,shift.length);
        }
        lastFrom=from;
		lastBaseClip = baseClip;
		lastBaseSec = baseTimeSec;
		lastActionClip = actionClip;
		lastActionSec = actionTimeSec;
		lastActionWeight = actionWeight;
		for (int i = 0; i < boneCount; i++) {
			quatBuffer[i].identity();
		}
		java.util.Arrays.fill(posBuffer, 0.0F);
		Clip base = clips.get(baseClip);
		Clip action = actionClip != null ? clips.get(actionClip) : null;
		float wAct = action != null ? Mth.clamp(actionWeight, 0.0F, 1.0F) : 0.0F;
		float wBase = 1.0F - wAct;
		if (base != null && wBase > 0.001F) {
			base.sample(baseTimeSec, quatBuffer, posBuffer, wBase, false, scratchVec, scratchSample, scratchQ0, scratchQ1);
		}
		if (action != null && wAct > 0.001F) {
			// When base was skipped (wBase <= 0.001F), write action directly at full weight.
			action.sample(actionTimeSec, quatBuffer, posBuffer, wAct, base != null && wBase > 0.001F, scratchVec, scratchSample, scratchQ0, scratchQ1);
            if(action.correction>0 && practice!=null && action.length>0)
                practice.sample(quatBuffer,actionTimeSec/action.length,wAct,action.correction);
		}
        if(from!=null){
            for(int i=0;i<boneCount;i++)quatBuffer[i].slerp(outgoing[i],1-from.amount);
            for(int i=0;i<posBuffer.length;i++)posBuffer[i]=Mth.lerp(from.amount,shift[i],posBuffer[i]);
        }
	}

    /** A prop may leave its carrier to land on an authoritative mark.
     * The immutable correction is relative to its parent, in model pixels.
     * Apply it identically to the rendered geometry and its sockets.
     */
    public record Shift(String joint,float x,float y,float z)
            implements java.util.function.BiPredicate<String,PoseStack> {
        @Override public boolean test(String name,PoseStack stack) {
            if(joint.equals(name))stack.translate(x,y,z);
            return true;
        }
    }

    public synchronized void poseAndSubmit(
        String base,float age,String clip,float sec,float weight,From from,Shift extra,
        PoseStack.Pose rootPose,VertexConsumer consumer,int light,int overlay,int color
    ){
        var previous=shape;
        shape=extra;
        try{poseAndSubmit(base,age,clip,sec,weight,from,rootPose,consumer,light,overlay,color);}
        finally{shape=previous;}
    }

    public synchronized Matrix4f socket(String joint,String base,float age,String clip,
                                       float sec,float weight,Shift extra){
        var previous=shape;
        shape=extra;
        try{return socket(joint,base,age,clip,sec,weight);}
        finally{shape=previous;}
    }

    public synchronized void poseAndSubmit(
        String base,float age,String clip,float sec,float weight,From from,
        PoseStack.Pose rootPose,VertexConsumer consumer,int light,int overlay,int color
    ){
        poseClip(base,age,clip,sec,weight,from);
        scratchStack.last().pose().set(rootPose.pose());
        scratchStack.last().normal().set(rootPose.normal());
        boolean sleeping=clip!=null && clip.endsWith(".bunk");
        boolean eating=clip!=null && clip.endsWith(".mess");
        if(sleeping || eating || clip!=null && clip.endsWith(".relief"))
            carried=sleeping?"bunk":eating?"ration":"key_ring";
        try{submit(scratchStack,consumer,light,overlay,color);}
        finally{carried=null;}
    }

	public synchronized void poseAndSubmit(
		String baseClip, float baseTimeSec, String actionClip, float actionTimeSec, float actionWeight,
		PoseStack.Pose rootPose, VertexConsumer consumer, int light, int overlay, int color
	) {
		poseClip(baseClip, baseTimeSec, actionClip, actionTimeSec, actionWeight);
		scratchStack.last().pose().set(rootPose.pose());
		scratchStack.last().normal().set(rootPose.normal());
		submit(scratchStack, consumer, light, overlay, color);
	}

	public synchronized void poseAndSubmit(
		String baseClip, float baseTimeSec, String actionClip, float actionTimeSec, float actionWeight,
		PoseStack stack, VertexConsumer consumer, int light, int overlay, int color
	) {
		poseClip(baseClip, baseTimeSec, actionClip, actionTimeSec, actionWeight);
		submit(stack, consumer, light, overlay, color);
	}

	/** The pose used for the model is also the coordinate system for
	 * its held equipment. This samples only the ancestors of the wrist,
	 * independent of whether a previous frame was drawn at this time. */
	public synchronized Matrix4f socket(String name, String base, float time, String action, float seconds, float weight) {
        var pose=optionalSocket(name,base,time,action,seconds,weight);
        if(pose==null)throw new IllegalArgumentException("Missing equipment joint " + name + " in " + base);
        return pose;
    }

    /** Cosmetic details may be absent in a resource-pack replacement. */
    public synchronized @org.jspecify.annotations.Nullable Matrix4f optionalSocket(
            String name,String base,float time,String action,float seconds,float weight){
        poseClip(base,time,action,seconds,weight);
        var result=new Matrix4f();
		for (BoneNode root : roots) {
			if (toSocket(root, name, result)) return result;
		}
        return null;
	}

	private boolean toSocket(BoneNode node, String name, Matrix4f result) {
		boolean used = node.name.equals(name);
		if (!used) {
			for (BoneNode child : node.children) {
				if (toSocket(child, name, result)) {
					used = true;
					break;
				}
			}
		}
		if (used) {
			int off = node.index * 3;
			// The search unwinds from the wrist toward the root. Apply
			// the parent's rotation and then translation on the left.
			Quaternionf q = joints == null ? quatBuffer[node.index] : joints.getOrDefault(node.name, quatBuffer[node.index]);
			result.rotateLocal(q);
            if(shape instanceof Shift d && node.name.equals(d.joint))result.translateLocal(d.x,d.y,d.z);
			result.translateLocal(node.relPivotX + posBuffer[off], node.relPivotY + posBuffer[off + 1], node.relPivotZ + posBuffer[off + 2]);
		}
		return used;
	}

	/** Apply a resident's attention after animation sampling. Restore the
	 * cached head before another member of the same class shares the pose. */
	public synchronized void resident(
		String base, float time, String action, float seconds, float weight, float glance, float pitch, String kit, int shades,
		PoseStack.Pose root, VertexConsumer consumer, int light, int overlay, int color
	) {
		poseClip(base, time, action, seconds, weight);
		scratchStack.last().pose().set(root.pose());
		scratchStack.last().normal().set(root.normal());
		if (headIndex < 0) throw new IllegalStateException("Resident without a head");
		Quaternionf head = quatBuffer[headIndex];
		scratchSample.set(head);
		carried = kit;
		palette = shades;
		try {
			head.rotateY(-glance * Mth.DEG_TO_RAD).rotateX(-pitch * Mth.DEG_TO_RAD);
			submit(scratchStack, consumer, light, overlay, color);
		} finally {
			head.set(scratchSample);
			carried = null;
			palette = 0;
		}
	}

    private Map<String, Quaternionf> joints;
    private boolean performing;

    /** Read and draw from the very same layered pose. A performer
     * keeps walking, breathing and holding the current tool. Overrides
     * change only the named joints for this one submission. */
    public synchronized Matrix4f posedSocket(String name, Map<String,Quaternionf> local,
        String base,float time,String action,float seconds,float weight) {
        joints=local;
        try {
            return socket(name,base,time,action,seconds,weight);
        } finally {
            joints=null;
        }
    }
    public synchronized void carryingResident(Map<String,Quaternionf> local,
            String base,float time,String action,float seconds,float weight,float yaw,float pitch,String kit,int shades,
            PoseStack.Pose root,VertexConsumer consumer,int light,int overlay,
            java.util.function.BiPredicate<String,PoseStack> expression){
        var previous=shape;
        if(expression!=null)shape=expression;
        try {
            carryingResident(local,base,time,action,seconds,weight,yaw,pitch,kit,shades,root,consumer,light,overlay);
        } finally {
            shape=previous;
        }
    }
    public synchronized void carryingResident(Map<String,Quaternionf> local,
            String base,float time,String action,float seconds,float weight,float yaw,float pitch,String kit,int shades,
            PoseStack.Pose root,VertexConsumer consumer,int light,int overlay){
        joints=local;
        try {
            resident(base,time,action,seconds,weight,yaw,pitch,kit,shades,root,consumer,light,overlay,-1);
        } finally {
            joints=null;
        }
    }

    public synchronized void performance(Map<String,Quaternionf> local,
        String base,float time,String action,float seconds,float weight,String kit,int shades,
        PoseStack.Pose root,VertexConsumer consumer,int light,int overlay) {
        joints=local;
        performing=true;
        try {
            resident(base,time,action,seconds,weight,0,0,kit,shades,root,consumer,light,overlay,-1);
        } finally {
            joints=null;
            performing=false;
        }
    }

    private java.util.function.BiPredicate<String,PoseStack> shape;

    /** Bone-local wildlife transforms start at the joint. Returning false
     * omits the entire branch. Never retain a renderer or pose across draws. */
    public synchronized void shape(java.util.function.BiPredicate<String,PoseStack> transform,
            PoseStack.Pose root,VertexConsumer consumer,int light,int overlay,int tint) {
        shape=transform;
        try {
            articulated(null,null,0,root,consumer,light,overlay,tint);
        } finally {
            shape=null;
        }
    }

    /** Return an interrupted bout to its ordinary watch animation.
     * The outgoing rotations and offsets are already in the school
     * figure's proportions. Blend in that space exactly once. */
    public synchronized void settleSchool(Map<String,Quaternionf> rotations,String clip,float seconds,
            float blend,PoseStack.Pose root,VertexConsumer consumer,int light,int overlay,Drape drape){
        poseClip(clip,seconds,null,0,0);
        // settleBone edits the sampled clip in place. A paused redraw needs the original.
        lastBaseSec=Float.NaN;
        scratchStack.last().pose().set(root.pose());
        scratchStack.last().normal().set(root.normal());
        var from=schoolFrame?FencerFit.school(rotations):new FencerFit.Pose(rotations,Map.of());
        float amount=Math.clamp(blend,0,1);
        for(var bone:roots)settleBone(bone,from,amount);
        var previous=shape;
        shape=(name,stack)->{
            if(schoolFrame)drape.at(from,name,stack);
            return true;
        };
        carried="";
        try{submit(scratchStack,consumer,light,overlay,-1);}
        finally{shape=previous;carried=null;}
    }

    private void settleBone(BoneNode node,FencerFit.Pose from,float amount){
        var old=from.angles().get(node.name);
        var q=quatBuffer[node.index];
        if(old==null)q.slerp(scratchSample.identity(),1-amount);
        else q.slerp(old,1-amount);
        var shift=from.shifts().get(node.name);
        int off=node.index*3;
        posBuffer[off]=Mth.lerp(amount,shift==null?0:shift.x,posBuffer[off]);
        posBuffer[off+1]=Mth.lerp(amount,shift==null?0:shift.y,posBuffer[off+1]);
        posBuffer[off+2]=Mth.lerp(amount,shift==null?0:shift.z,posBuffer[off+2]);
        for(var child:node.children)settleBone(child,from,amount);
    }

    @FunctionalInterface public interface Drape {
        void at(FencerFit.Pose fitted,String joint,PoseStack stack);
    }

    /** A single school draw can gather loose cloth at the fitted pivot.
     * Leave the shared mesh and subsequent wearers unchanged. */
    public synchronized void articulated(
        Map<String,Quaternionf> rotations,String kit,int shades,
        PoseStack.Pose root,VertexConsumer consumer,int light,int overlay,int tint,Drape drape
    ) {
        var previous=shape;
        shape=(name,stack)->{
            if(schoolFrame && fitted!=null)drape.at(fitted,name,stack);
            return true;
        };
        try {
            articulated(rotations,kit,shades,root,consumer,light,overlay,tint);
        } finally {
            shape=previous;
        }
    }

    /** Shift the wood and steel down through the closed glove during
     * the opening draw. The glove remains at the solved wrist. */
    public synchronized void watchman(
        Map<String,Quaternionf> rotations,float slide,int shades,
        PoseStack.Pose root,VertexConsumer consumer,int light,int overlay
    ) {
        var previous=shape;
        if(slide>0){
            var offset=new org.joml.Vector3f(0,-slide,0).rotate(rotations.get("grip_right"));
            shape=(name,stack)->{
                if("grip_right".equals(name))stack.translate(offset.x,offset.y,offset.z);
                if("gauntlet_hold".equals(name))stack.translate(0,slide,0);
                return true;
            };
        }
        try{
            articulated(rotations,"guard",shades,root,consumer,light,overlay,-1);
        }finally{shape=previous;}
    }

    /** A solved pose has no residual translation from an idle clip.
     * Matrices belong to the immutable render snapshot. The clip cache
     * stays untouched when another fighter uses this mesh next. */
    public synchronized void articulated(
        Map<String, Quaternionf> rotations, String kit, int shades,
        PoseStack.Pose root, VertexConsumer consumer, int light, int overlay, int tint
    ) {
        poseClip("", 0, null, 0, 0);
        scratchStack.last().pose().set(root.pose());
        scratchStack.last().normal().set(root.normal());
        // WatchWeapon has already solved the city frame on both sides.
        // The shared jobs still express their marks in the old work frame.
        fitted=schoolFrame?FencerFit.school(rotations):
            civicShoulder>0 && !"guard".equals(kit)?FencerFit.civic(rotations,civicShoulder,civicHip):null;
        joints = fitted==null?rotations:fitted.angles();
        carried = kit;
        palette = shades;
        try {
            submit(scratchStack, consumer, light, overlay, tint);
        } finally {
            joints = null;
            fitted = null;
            carried = null;
            palette = 0;
        }
    }

	/** One projected strike. Keep the attacking surface legible through
	 * the fainter body without drawing the whole rig a second time. */
	public synchronized void intent(
		String clip, float seconds, PoseStack.Pose rootPose, VertexConsumer consumer,
		int light, int overlay, int tint, String strikingPart, int steel
	) {
		poseClip(clip, seconds, null, 0, 0);
		scratchStack.last().pose().set(rootPose.pose());
		scratchStack.last().normal().set(rootPose.normal());
		for (BoneNode root : roots) {
			drawBone(root, scratchStack, consumer, light, overlay, tint, strikingPart, steel);
		}
	}

	private void submit(PoseStack stack, VertexConsumer consumer, int light, int overlay, int color) {
		for (BoneNode root : roots) {
			drawBone(root, stack, consumer, light, overlay, color, null, 0);
		}
	}

    static boolean setBasketDown(String kit,String joint){
        return ("unarmed".equals(kit) || "bedside".equals(kit) || "talking_worker".equals(kit))
            && ("apples".equals(joint) || "loaves".equals(joint));
    }

	private void drawBone(BoneNode node, PoseStack stack, VertexConsumer consumer, int light, int overlay, int tint, String strikingPart, int steel) {
        // The guard has put down the lance, shield and packs. Keep
        // both gauntlets on the very same wrists the weapons used.
        boolean asleep="bunk".equals(carried);
        if(node.name.equals("guard_quilt") && !asleep)return;
        if(asleep && !(node.name.equals("root") || node.name.equals("mask") || node.name.equals("breast")
                || node.name.equals("guard_quilt")))return;
        if(node.name.equals("ration") && !"ration".equals(carried)
                || node.name.equals("key_ring") && !"key_ring".equals(carried))return;
        if((asleep || "ration".equals(carried) || "key_ring".equals(carried)) &&
                (node.name.equals("haft") || node.name.equals("board") || node.name.equals("edge")
                || node.name.equals("pommel")))return;
        // Holding a puppet pole uses both hands. Put work packs and
        // trays down without removing the hair, sash or cloak.
        boolean nearPole="festival_voice".equals(carried);
        if((nearPole || "festival".equals(carried)) && (node.name.equals("pack") ||
                node.name.startsWith("grip_") || node.name.equals("apples") || node.name.equals("loaves")))return;
        // The near face has separate eyelids, brows, pupils and lips.
        boolean handPose=nearPole || "expression_hands".equals(carried) || "talking_worker".equals(carried);
        if(handPose && node.name.startsWith("static_fingers_"))return;
        if((performing || "expression".equals(carried) || handPose) && ("fine_face".equals(node.name) || "blink".equals(node.name)
                || "mouth".equals(node.name) || "still_eyes".equals(node.name)))return;
        if("kit_line".equals(carried) && (node.name.equals("carried_net") || node.name.equals("cod")))return;
        // The occupied pillow carries its own folded quilt. Do not let
        // bent feet, sleeves or everyday equipment cut through the cloth.
        if("covered".equals(carried) && (node.name.startsWith("leg_") || node.name.startsWith("arm_")
                || node.name.equals("pack") || node.name.equals("cape") || node.name.equals("queue")
                || node.name.equals("apples") || node.name.equals("loaves") || node.name.equals("hem")
                || node.name.equals("fine_trim")))return;
        // A fruit basket and the bread tray are attached to both arms
        // from the torso. Put those down with the single-hand tools.
        if(setBasketDown(carried,node.name))return;
        if(("unarmed".equals(carried) || "talking_worker".equals(carried)) && node.name.startsWith("grip_"))return;
        if("bedside".equals(carried) && (node.name.startsWith("grip_") || node.name.equals("road_hat") || node.name.equals("pack")
                || node.name.equals("cape") || node.name.equals("queue")))return;
		if (carried != null && node.name.startsWith("kit_") && !node.name.equals(carried)
				&& !(node.name.equals("kit_cleaver") && carried.equals("kit_board"))
                && !(node.name.equals("kit_pen") && carried.equals("kit_brush"))
				&& !(node.name.equals("kit_spoon") && carried.equals("kit_pan"))) return;
		// Emissive attachments retain the scene light on faces and clothes.
		if (carried != null && node.name.startsWith("lit_")) light = 0xF000F0;
		int color = node.name.equals(strikingPart) || "sword".equals(strikingPart) && node.name.equals("haft") ? steel : tint;
		int off = node.index * 3;
		stack.pushPose();
		try {
			stack.translate(node.relPivotX + posBuffer[off], node.relPivotY + posBuffer[off + 1], node.relPivotZ + posBuffer[off + 2]);
            if(shape!=null && !shape.test(node.name,stack))return;
            if(fitted!=null){
                var shift=fitted.shifts().get(node.name);
                if(shift!=null)stack.translate(shift.x,shift.y,shift.z);
            }
			Quaternionf q = joints == null ? quatBuffer[node.index] : joints.getOrDefault(node.name, quatBuffer[node.index]);
			if (q.x != 0.0F || q.y != 0.0F || q.z != 0.0F || q.w != 1.0F) {
				RenderCompat.rotate(stack, q);
			}
			PoseStack.Pose pose = stack.last();
			if (!("covered".equals(carried) && node.name.equals("body")) && !(asleep && node.name.equals("breast"))) {
				for (BakedQuad quad : node.quads) {
					// Four equal bands of texels. A per-face channel selects
					// two bits without making a material or a draw per swatch.
					float dy = quad.channel < 0 ? 0 : ((palette >>> quad.channel) & 3) * .25F;
					consumer.addVertex(pose, quad.x0, quad.y0, quad.z0).setColor(color).setUv(quad.u0, quad.v0 + dy).setOverlay(overlay).setLight(light).setNormal(pose, quad.nx, quad.ny, quad.nz);
					consumer.addVertex(pose, quad.x1, quad.y1, quad.z1).setColor(color).setUv(quad.u0, quad.v1 + dy).setOverlay(overlay).setLight(light).setNormal(pose, quad.nx, quad.ny, quad.nz);
					consumer.addVertex(pose, quad.x2, quad.y2, quad.z2).setColor(color).setUv(quad.u1, quad.v1 + dy).setOverlay(overlay).setLight(light).setNormal(pose, quad.nx, quad.ny, quad.nz);
					consumer.addVertex(pose, quad.x3, quad.y3, quad.z3).setColor(color).setUv(quad.u1, quad.v0 + dy).setOverlay(overlay).setLight(light).setNormal(pose, quad.nx, quad.ny, quad.nz);
				}
			}
			for (BoneNode child : node.children) {
				drawBone(child, stack, consumer, light, overlay, tint, strikingPart, steel);
			}
		} finally {
			stack.popPose();
		}
	}
}
