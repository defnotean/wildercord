package dev.wildercord.aura.world;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;

/**
 * Same stations, edges and faces on both sides of the connection. The
 * hammering, fluting and forks are in the model, not a radius attached to
 * the tip. All positions are in pixels in the sword hand's frame.
 */
public final class SwordMesh {
    /** 512px atlas, sixteen 32px swatches including the five training metals and woods. */
    public static final int MATERIALS=16;
    public static final Map<String,SwordMesh> SCHOOL=read("master_blades",true);
    private static final class Exercise {
        private static final Map<String,SwordMesh> ARMS=read("disciple_blades",false);
    }

    public static SwordMesh practice(int school,int grade){
        return Exercise.ARMS.get(MastersRules.schoolId(school)+"/"+Math.clamp(grade,0,3));
    }

    private static final class Road {
        private static final Map<String,SwordMesh> ARMS=read("road_arms",false);
    }
    static SwordMesh road(String id){return Road.ARMS.get(id);}

    private final int row;
    private final float[] points;
    private final int[] faces;
    private final int[] weapon;
    private final float reach;
    private final float[] counterweight;
    private final float[] spine;

    /** Return a point on the bent centerline at a distance from the
     * grip. The supplied length is radial, not the station along -Z. */
    public org.joml.Vector3f centerline(float distance){
        if(spine.length<4)return new org.joml.Vector3f(0,0,-distance);
        for(int i=2;i<spine.length;i+=2){
            float z=spine[i-2],y=spine[i-1];
            float dz=spine[i]-z,dy=spine[i+1]-y;
            if(spine[i]*spine[i]+spine[i+1]*spine[i+1]<distance*distance && i+2<spine.length)continue;
            float a=dz*dz+dy*dy,b=y*dy+z*dz,c=z*z+y*y-distance*distance;
            float t=Math.clamp((-b+(float)Math.sqrt(Math.max(0,b*b-a*c)))/a,0,1);
            return new org.joml.Vector3f(0,-y-dy*t,-z-dz*t);
        }
        throw new IllegalStateException("Incomplete blade");
    }

    private static Map<String,SwordMesh> read(String file,boolean edgeOnly) {
        var models=new HashMap<String,SwordMesh>();
        try(var in=SwordMesh.class.getResourceAsStream("/assets/wildercord/rigs/"+file+".json")) {
            if(in==null) throw new IllegalStateException("Missing forged school weapons");
            var entries=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var entry:entries.entrySet()) models.put(entry.getKey(),new SwordMesh(entry.getValue().getAsJsonObject(),edgeOnly));
        } catch(IOException problem) {
            throw new IllegalStateException("Unable to read forged school weapons",problem);
        }
        return Map.copyOf(models);
    }

    private SwordMesh(JsonObject obj,boolean edgeOnly) {
        row=obj.get("row").getAsInt();
        var path=obj.getAsJsonArray("spine");
        spine=new float[path==null?0:2*path.size()];
        for(int i=0;i<spine.length;i++){
            spine[i]=path.get(i/2).getAsJsonArray().get(i%2).getAsFloat();
        }
        var source=obj.getAsJsonArray("points");
        points=new float[source.size()*3];
        float end=0;
        for(int i=0;i<source.size();i++) {
            var v=source.get(i).getAsJsonArray();
            points[3*i]=v.get(2).getAsFloat();
            points[3*i+1]=-v.get(0).getAsFloat();
            points[3*i+2]=-v.get(1).getAsFloat();
            end=Math.max(end,-points[3*i+2]);
        }
        reach=end;
        // Only the parts behind the palm outside the usual clearance
        // sphere can force a higher wrist. Include hanging silk and links.
        float[] rear=new float[points.length];
        int count=0;
        for(int i=0;i<points.length;i+=3) {
            float x=points[i],y=points[i+1],z=points[i+2];
            if(z<0 || x*x+y*y+z*z<10.5F*10.5F)continue;
            rear[count++]=x;
            rear[count++]=y;
            rear[count++]=z;
        }
        counterweight=java.util.Arrays.copyOf(rear,count);
        var quads=obj.getAsJsonArray("faces");
        faces=new int[quads.size()*5];
        int first=obj.get("steel").getAsInt(),after=obj.get("stop").getAsInt();
        if(first<0 || first>=after || after>quads.size() || reach<=0)
            throw new IllegalArgumentException("Invalid cutting edge on row "+row);
        // A master's ordinary cut is edge-first. Fittings and hanging
        // cloth still take part in ground clearance but cannot cut.
        // Road techniques and practice include haft and guard strikes.
        if(!edgeOnly){first=0;after=quads.size();}
        weapon=new int[(after-first)*4];
        for(int f=0;f<quads.size();f++) {
            var quad=quads.get(f).getAsJsonArray();
            for(int i=0;i<5;i++) faces[5*f+i]=quad.get(i).getAsInt();
            if(material(f)<0 || material(f)>=MATERIALS)throw new IllegalArgumentException("Unknown blade metal");
            if(f>=first && f<after)
                for(int i=0;i<4;i++)weapon[4*(f-first)+i]=faces[5*f+i+1]*3;
        }
    }

    public int row() { return row; }
    public int faceCount() { return faces.length/5; }
    public int material(int face) { return faces[face*5]; }
    public int point(int face,int corner) { return faces[face*5+corner+1]; }
    public float[] positions() { return points.clone(); }
    public float reach() { return reach; }

    /** The up direction is in the hand's frame. Keep the pommel clear
     * by raising the hand, preserving the already committed attack angle. */
    float wristFloor(org.joml.Vector3f up) {
        float floor=10.72F;
        for(int i=0;i<counterweight.length;i+=3) {
            float y=up.x*counterweight[i]+up.y*counterweight[i+1]+up.z*counterweight[i+2];
            floor=Math.max(floor,.22F-y);
        }
        return floor;
    }
    int[] weapon() { return weapon; }
    float[] vertices() { return points; }

    /** Supporting vertex including the pommel, guard and
     * two off-centre points of the Echo fork. */
    public float lowest(Matrix4f m) {
        float lowest=Float.MAX_VALUE;
        float x=m.m01(),y=m.m11(),z=m.m21();
        for(int i=0;i<points.length;i+=3) {
            lowest=Math.min(lowest,x*points[i]+y*points[i+1]+z*points[i+2]);
        }
        return m.m31()+lowest;
    }

    /** Keep the palm fixed and pitch the socket up just far enough for
     * ground contact. Solve after motion blending and follow-through so
     * a long blade cannot sink during the recovery either. */
    public Matrix4f contact(Matrix4f grip) {
        if(grip.m31()>=reach+1 || grip.m21()<=0 || lowest(grip)>=.08F) return grip;
        float x=-grip.m20(),z=-grip.m22();
        // A vertical pile driver otherwise flips from one side to the
        // other when the wrist crosses the nadir. Bias it forward there.
        float side=(float)Math.hypot(x,z);
        if(side<.42F) z-=(.42F-side)*1.45F;
        float length=(float)Math.hypot(x,z);
        if(length<.01F) { z=-1; x=0; length=1; }
        float ax=-z/length, az=x/length;
        // Test horizontal first. A low wrist and a heavy counterweight
        // can put the other end underground when pitching past horizontal.
        // Searching beyond it confuses a buried pommel with a buried tip
        // and flips the weapon upright in the middle of a hit.
        float forward=grip.m22()*ax-grip.m20()*az;
        float lo=0,hi=1.98F;
        var transform=new Matrix4f();
        if(counterweight.length>0) {
            float flat=(float)Math.atan2(grip.m21(),forward);
            // Some long, off-centre tools also need the outer tooth
            // raised beyond level. Only constrain a clear horizontal.
            if(flat<hi && lowest(tilt(grip,transform,flat,ax,az))>=.08F)hi=flat;
        }
        for(int i=0;i<11;i++) {
            float mid=(lo+hi)*.5F;
            tilt(grip,transform,mid,ax,az);
            if(lowest(transform)<.08F) lo=mid;
            else hi=mid;
        }
        return tilt(grip,transform,hi,ax,az);
    }

    private static Matrix4f tilt(Matrix4f grip,Matrix4f result,float turn,float ax,float az) {
        return result.rotation(turn,ax,0,az).mul(grip).setTranslation(grip.m30(),grip.m31(),grip.m32());
    }
}
