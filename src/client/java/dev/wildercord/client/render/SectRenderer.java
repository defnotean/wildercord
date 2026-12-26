package dev.wildercord.client.render;

import dev.wildercord.aura.world.SectMember;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** Vanilla supplies shadows, labels and light. The resident layer owns the costume. */
public final class SectRenderer extends MobRenderer<SectMember,HumanoidRenderState,HumanoidModel<HumanoidRenderState>> {
    public SectRenderer(EntityRendererProvider.Context context){
        super(context,new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),.37F);
    }

    @Override public HumanoidRenderState createRenderState(){return new HumanoidRenderState();}

    @Override public Identifier getTextureLocation(HumanoidRenderState v){
        return dev.wildercord.Wildercord.id("textures/entity/folk/novice.png");
    }
}
