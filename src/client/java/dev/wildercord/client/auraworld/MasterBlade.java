package dev.wildercord.client.auraworld;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.wildercord.Wildercord;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A forged sword in the hand's local frame. A blade runs down -Z, the
 * cutting edge is on the Y axis and the bevel comes out of the X axis.
 * Lengths and the contact solver both use model pixels (16 per block). */
record MasterBlade(float[] weapon, float[] edge, float[] points, float reach) {
    private static final Identifier ATLAS=Wildercord.id("textures/entity/master_rig/armory.png");
    private static final int QUAD=4*5+3;
    static final Map<String,MasterBlade> ARSENAL=read();

    private static Map<String,MasterBlade> read() {
        var models=new HashMap<String,MasterBlade>();
        try(var in=MasterBlade.class.getResourceAsStream("/assets/wildercord/rigs/master_blades.json")) {
            if(in==null) throw new IllegalStateException("Missing school weapons");
            var data=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var entry : data.entrySet()) models.put(entry.getKey(),bake(entry.getValue().getAsJsonObject()));
        } catch(Exception problem) {
            Wildercord.LOGGER.error("Using the rig sword, school weapons failed to load",problem);
            return Map.of();
        }
        return Map.copyOf(models);
    }

    /** Bake both passes once. The second pass lights the runes, jewels
     * and hot steel, leaving the dark faces and leather intact. */
    private static MasterBlade bake(JsonObject obj) {
        int row=obj.get("row").getAsInt();
        var source=obj.getAsJsonArray("points");
        var triangles=obj.getAsJsonArray("faces");
        float[] xyz=new float[source.size()*3];
        float reach=0;
        for(int i=0;i<source.size();i++) {
            var p=source.get(i).getAsJsonArray();
            xyz[3*i]=p.get(2).getAsFloat();
            xyz[3*i+1]=-p.get(0).getAsFloat();
            xyz[3*i+2]=-p.get(1).getAsFloat();
            reach=Math.max(reach,-xyz[3*i+2]);
        }
        var skin=new float[triangles.size()*QUAD];
        var hot=new float[skin.length];
        int count=0,lit=0;
        var across=new Vector3f();
        var along=new Vector3f();
        for(var face : triangles) {
            var f=face.getAsJsonArray();
            int material=f.get(0).getAsInt();
            int base=count;
            for(int c=0;c<4;c++) {
                int id=f.get(c+1).getAsInt()*3;
                skin[count++]=xyz[id];
                skin[count++]=xyz[id+1];
                skin[count++]=xyz[id+2];
                skin[count++]=(material*32+(c==1 || c==2?30.5F:1.5F))/512;
                skin[count++]=(row*32+(c<=1?30.5F:1.5F))/512;
            }
            across.set(skin[base+5]-skin[base],skin[base+6]-skin[base+1],skin[base+7]-skin[base+2]);
            along.set(skin[base+15]-skin[base],skin[base+16]-skin[base+1],skin[base+17]-skin[base+2]);
            across.cross(along);
            if(across.lengthSquared()<1E-12F) {
                count=base;
                continue;
            }
            across.normalize();
            skin[count++]=across.x;
            skin[count++]=across.y;
            skin[count++]=across.z;
            if(material>=8) {
                System.arraycopy(skin,base,hot,lit,QUAD);
                lit+=QUAD;
            }
        }
        return new MasterBlade(Arrays.copyOf(skin,count),Arrays.copyOf(hot,lit),xyz,reach);
    }

    /** Actual supporting vertex, including quillons, fragments and the
     * two off-centre points of the Echo fork. */
    float lowest(Matrix4f m) {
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
    Matrix4f contact(Matrix4f grip) {
        if(grip.m31()>=reach+1 || grip.m21()<=0 || lowest(grip)>=.08F) return grip;
        float x=-grip.m20(),z=-grip.m22();
        // A vertical pile driver otherwise flips from one side to the
        // other when the wrist crosses the nadir. Bias it forward there.
        float side=(float)Math.hypot(x,z);
        if(side<.42F) z-=(.42F-side)*1.45F;
        float length=(float)Math.hypot(x,z);
        if(length<.01F) { z=-1; x=0; length=1; }
        float ax=-z/length, az=x/length;
        float lo=0,hi=1.98F;
        var transform=new Matrix4f();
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

    void submit(PoseStack stack,SubmitNodeCollector collector,Matrix4f joint,int order,int color,int light,int overlay) {
        if((color>>>24)<4 || Math.abs(joint.determinant3x3())<1E-6F) return;
        var type=order==1?RenderTypes.eyes(ATLAS)
            :(color>>>24)==255?RenderTypes.entityCutout(ATLAS):RenderTypes.entityTranslucent(ATLAS);
        boolean mirror=stack.last().pose().determinant3x3()*joint.determinant3x3()<0;
        collector.order(order).submitCustomGeometry(stack,type,(pose,buffer)->
            emit(order==1?edge:weapon,pose,buffer,joint,mirror,color,light,overlay));
    }

    private static void emit(float[] data,PoseStack.Pose pose,VertexConsumer buffer,Matrix4f joint,
                             boolean mirror,int color,int light,int overlay) {
        var vertex=new Vector3f();
        var normal=new Vector3f();
        var transform=joint.normal(new Matrix3f());
        for(int q=0;q<data.length;q+=QUAD) {
            normal.set(data[q+20],data[q+21],data[q+22]);
            transform.transform(normal).normalize();
            for(int c=0;c<4;c++) {
                int k=q+5*(mirror?3-c:c);
                joint.transformPosition(data[k],data[k+1],data[k+2],vertex);
                buffer.addVertex(pose,vertex.x,vertex.y,vertex.z).setColor(color)
                    .setUv(data[k+3],data[k+4]).setOverlay(overlay).setLight(light)
                    .setNormal(pose,normal.x,normal.y,normal.z);
            }
        }
    }
}
