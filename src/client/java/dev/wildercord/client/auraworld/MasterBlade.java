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
record MasterBlade(ModelPart weapon, ModelPart edge) {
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
                for(var box : obj.getAsJsonArray("boxes")) {
                    var b=box.getAsJsonArray();
                    int mat=b.get(0).getAsInt();
                    float x=b.get(1).getAsFloat(), y=b.get(2).getAsFloat(), z=b.get(3).getAsFloat();
                    float w=b.get(4).getAsFloat(), h=b.get(5).getAsFloat(), d=b.get(6).getAsFloat();
                    solid.texOffs(mat*32+2,v+2).addBox(x,y,z,w,h,d);
                    if(mat>=4) glow.texOffs(mat*32+2,v+2).addBox(x,y,z,w,h,d);
                }
                var mesh=new MeshDefinition();
                mesh.getRoot().addOrReplaceChild("blade",solid,PartPose.ZERO);
                mesh.getRoot().addOrReplaceChild("glow",glow,PartPose.ZERO);
                var root=LayerDefinition.create(mesh,256,512).bakeRoot();
                models.put(entry.getKey(),new MasterBlade(root.getChild("blade"),root.getChild("glow")));
            }
        } catch(Exception problem) {
            Wildercord.LOGGER.error("Using the rig sword, school weapons failed to load",problem);
            return Map.of();
        }
        return Map.copyOf(models);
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
