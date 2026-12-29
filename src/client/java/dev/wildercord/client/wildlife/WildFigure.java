package dev.wildercord.client.wildlife;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.jspecify.annotations.Nullable;

/** Six field studies. Stay in the animal's own pose stack, keeping the vanilla
 * shadow, leash, upending, baby scale, death, hurt, and species scale hooks.
 * The second pass sees exactly the same immutable pose as the coat. */
final class WildFigure<M extends EntityModel<WildlifeRenderState>> extends RenderLayer<WildlifeRenderState,M> {
    enum Subject {
        STAG("lumen_stag"),
        HARE("rimehare"),
        HEDGE("thistle_hedgehog"),
        MOTH("glimmerwing"),
        FOX("cinderfox"),
        MOSS("mossback_tortoise");

        final String name;
        final Identifier original;

        Subject(String name) {
            this.name=name;
            original=WildlifeRenderers.texture(name.equals("glimmerwing")?name+"_moonlit":name);
        }
    }

    private final Subject subject;
    private final Identifier geo, animation;
    private final Identifier[] coat,lightMap;
    private @Nullable BedrockGeoRig mesh;
    private boolean failed;

    static <M extends EntityModel<WildlifeRenderState>> @Nullable WildFigure<M> select(
        RenderLayerParent<WildlifeRenderState,M> parent,Identifier texture) {
        // Use the species' actual coat. Ridgebacks share the stag model
        // with their wild cousins but have a saddle and their own UVs.
        for (var subject : Subject.values()) {
            if (subject.original.equals(texture)) return new WildFigure<>(parent,subject);
        }
        return null;
    }

    private WildFigure(RenderLayerParent<WildlifeRenderState,M> parent, Subject subject) {
        super(parent);
        this.subject=subject;
        String stem="entity/field/"+subject.name;
        geo=Wildercord.id("models/"+stem+".geo.json");
        animation=Wildercord.id("animations/"+stem+".animation.json");
        String[] suffix=subject==Subject.MOTH?new String[]{"","_rose","_amber"}:new String[]{""};
        coat=new Identifier[suffix.length];
        lightMap=new Identifier[suffix.length];
        for(int i=0;i<suffix.length;i++) {
            String path="textures/"+stem+suffix[i];
            coat[i]=Wildercord.id(path+".png");
            lightMap[i]=Wildercord.id(path+"_glow.png");
        }
    }

    boolean available(WildlifeRenderState state) {
        // Preserve vanilla's spectator translucency and team outlines.
        if(state.isInvisible || state.outlineColor!=0 || failed) return false;
        if(mesh==null) {
            try {
                var assets=Minecraft.getInstance().getResourceManager();
                for(var texture:coat) {
                    if(assets.getResource(texture).isEmpty())
                        throw new IllegalStateException("Missing field coat "+texture);
                }
                if(subject!=Subject.HEDGE)for(var texture:lightMap) {
                    if(assets.getResource(texture).isEmpty())
                        throw new IllegalStateException("Missing field glow "+texture);
                }
                mesh=BedrockGeoRig.load(geo,animation);
            } catch(RuntimeException missing) {
                // The original model, skin and eye layer remain registered.
                // Renderers are rebuilt on reload, so this is retried then.
                failed=true;
                Wildercord.LOGGER.warn("Cannot display field model {}, using wildlife skin",subject.name,missing);
                return false;
            }
        }
        return true;
    }

    static void frame(PoseStack stack) {
        stack.translate(0,1.501,0);
        stack.scale(-1F/16,-1F/16,1F/16);
    }

    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,
                                 WildlifeRenderState state,float yRot,float xRot) {
        if(!available(state) || mesh==null)return;
        var rig=mesh;
        var pose=new WildMotion(subject,state);
        int variant=Math.clamp(state.variant,0,coat.length-1);
        int overlay=LivingEntityRenderer.getOverlayCoords(state,0);
        int alpha=Math.clamp((int)(state.glow*255),0,255);
        stack.pushPose();
        try {
            // RenderLayer starts at vanilla's upside-down model origin.
            // Restore the animal's ground frame, in model pixels.
            frame(stack);
            collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(coat[variant]),
                (root,out)->rig.shape(pose,root,out,light,overlay,-1));
            if(subject!=Subject.HEDGE && alpha>=4)collector.order(1).submitCustomGeometry(stack,RenderTypes.eyes(lightMap[variant]),
                (root,out)->rig.shape(pose,root,out,LightCoordsUtil.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,(alpha<<24)|0xffffff));
        } finally {
            stack.popPose();
        }
    }
}
