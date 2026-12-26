package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** A level submission can trail the wearer's interpolated position by a
 * frame. The bridle belongs to the same transform as the hand. */
public final class KiteLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final Identifier CLOTH=Wildercord.id("textures/entity/aura/haze.png");
    public KiteLayer(RenderLayerParent<AvatarRenderState,PlayerModel> parent){super(parent);}

    @Override public void submit(PoseStack stack,SubmitNodeCollector nodes,int light,
            AvatarRenderState state,float yaw,float pitch){
        var f=((KitePose.Access)state).wildercord$kite();
        if(f==null || state.isInvisible || state.isSpectator || state.distanceToCameraSq>4096)return;
        float now=state.ageInTicks;
        boolean detailed=state.distanceToCameraSq<729;
        stack.pushPose();
        stack.translate(0,1.5,0);
        stack.scale(-1,-1,1);
        nodes.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(CLOTH),(pose,buffer)->{
            var d=new FairPaint(pose,buffer);
            d.lit(light);
            CarpStreamers.carried(d,now,f,f.height(),detailed);
        });
        stack.popPose();
    }
}
