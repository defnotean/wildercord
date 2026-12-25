package dev.wildercord.client.auraworld;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/** The same forge pattern held by a player, attached at the rig's socket.
 * Only the bevels and inlaid stones take the extra aura pass. */
record MasterBlade(ModelPart weapon, ModelPart edge, float[] bounds) {
    private static final Identifier ATLAS=Wildercord.id("textures/entity/master_rig/armory.png");
    private static final UvMapping DIRECT=new UvMapping() {
        @Override public float getU(float u) { return u; }
        @Override public float getV(float v) { return v; }
    };

    static final Map<String,MasterBlade> ARSENAL=read();

    private static Map<String,MasterBlade> read() {
        var models=new HashMap<String,MasterBlade>();
        try(var in=MasterBlade.class.getResourceAsStream("/assets/wildercord/rigs/master_blades.json")) {
            if(in==null) throw new IllegalStateException("Missing school weapons");
            var data=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var entry : data.entrySet()) {
                var obj=entry.getValue().getAsJsonObject();
                int v=obj.get("row").getAsInt()*32;
                var solid=CubeListBuilder.create();
                var glow=CubeListBuilder.create();
                float[] bounds=new float[obj.getAsJsonArray("boxes").size()*6];
                int i=0;
                for(var box : obj.getAsJsonArray("boxes")) {
                    var b=box.getAsJsonArray();
                    int mat=b.get(0).getAsInt();
                    float x=b.get(1).getAsFloat(), y=b.get(2).getAsFloat(), z=b.get(3).getAsFloat();
                    float w=b.get(4).getAsFloat(), h=b.get(5).getAsFloat(), d=b.get(6).getAsFloat();
                    bounds[i++]=x+w*.5F;
                    bounds[i++]=-z-d*.5F;
                    bounds[i++]=-y-h*.5F;
                    bounds[i++]=w*.5F;
                    bounds[i++]=d*.5F;
                    bounds[i++]=h*.5F;
                    solid.texOffs(mat*32+2,v+2).addBox(x,y,z,w,h,d);
                    if(mat>=4) glow.texOffs(mat*32+2,v+2).addBox(x,y,z,w,h,d);
                }
                var mesh=new MeshDefinition();
                mesh.getRoot().addOrReplaceChild("blade",solid,PartPose.ZERO);
                mesh.getRoot().addOrReplaceChild("glow",glow,PartPose.ZERO);
                var root=LayerDefinition.create(mesh,256,512).bakeRoot();
                models.put(entry.getKey(),new MasterBlade(root.getChild("blade"),root.getChild("glow"),bounds));
            }
        } catch(Exception problem) {
            Wildercord.LOGGER.error("Using the rig sword, school weapons failed to load",problem);
            return Map.of();
        }
        return Map.copyOf(models);
    }

    /** Lowest point of every forged box in model pixels. The armature
     * carries the weapon along -Z. Offset is local to the palm. */
    float lowest(Matrix4f m) {
        float lowest=Float.MAX_VALUE;
        float x=m.m01(),y=m.m11(),z=m.m21();
        for(int i=0;i<bounds.length;i+=6) {
            float h=x*bounds[i]+y*bounds[i+1]+z*bounds[i+2]
                -Math.abs(x)*bounds[i+3]-Math.abs(y)*bounds[i+4]-Math.abs(z)*bounds[i+5];
            lowest=Math.min(lowest,h);
        }
        return m.m31()+lowest;
    }

    /** Keep the palm fixed and pitch the socket up just far enough for
     * ground contact. Solve after motion blending and follow-through so
     * a long blade cannot sink during the recovery either. */
    Matrix4f contact(Matrix4f grip) {
        if(grip.m31()>=26 || grip.m21()<=0 || lowest(grip)>=.08F) return grip;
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
        stack.pushPose();
        stack.mulPose(joint);
        dev.wildercord.client.compat.RenderCompat.rotateDegrees(stack,Axis.XP,90);
        stack.scale(16,-16,16);
        var type=order==1?RenderTypes.eyes(ATLAS)
            :(color>>>24)==255?RenderTypes.entityCutout(ATLAS):RenderTypes.entityTranslucent(ATLAS);
        collector.order(order).submitModelPart(order==1?edge:weapon,stack,type,light,overlay,DIRECT,color,0);
        stack.popPose();
    }
}
