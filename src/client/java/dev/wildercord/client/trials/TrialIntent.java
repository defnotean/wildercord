package dev.wildercord.client.trials;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.presentation.SafeColourRules;
import dev.wildercord.trials.TrialStroke;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** The player sees one pass of the real release while the physical body
 * is still loading. The brightest surface is the exact striking group. */
record TrialIntent(TrialStroke form,float yaw,float time,Vec3 offset,Vec3 preview,float action,int veil,int steel) {
    static TrialIntent extract(EntityRenderState state,Vec3 start,TrialStroke form,float yaw,float age,float stride,int limit){
        // The render state still lags a short lunge during network
        // interpolation. Plant the body on the authoritative path during
        // the strike, then let normal interpolation take over again.
        Vec3 forward=OathForm.direction(yaw).forward();
        Vec3 rest=start.subtract(state.x,state.y,state.z);
        float plant=Mth.clamp(Math.min(age/4,(form.through+5-age)/3),0,1);
        Vec3 shift=rest.add(forward.scale(form.travel(Math.min(limit,age),stride))).scale(plant);
        float action=form.recoil(age,limit);
        float t=Mth.clamp(age/form.tell,0,1);
        float later=Math.min(limit,form.future(age));
        Vec3 preview=rest.add(forward.scale(form.travel(later,stride)));
        float strength=Mth.clamp((t-.04F)*5,0,1)*Mth.clamp((1-t)*6,0,1);
        if(MagicQuality.reducedFlash)strength*=.73F;
        int rgb=MagicQuality.safeTelegraphs?SafeColourRules.safe(form.light):form.light;
        int veil=((int)(strength*33)<<24)|(rgb&0xffffff);
        int metal=((int)(strength*167)<<24)|((rgb|0x8cb8a6)&0xffffff);
        return new TrialIntent(form,yaw,form.time(later),shift,preview,action,veil,metal);
    }

    void draw(BedrockGeoRig rig,Identifier skin,PoseStack stack,SubmitNodeCollector collector){
        if((steel>>>24)<3)return;
        stack.pushPose();
        stack.translate(preview.x,preview.y,preview.z);
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        stack.scale(.0625F,.0625F,.0625F);
        collector.order(3).submitCustomGeometry(stack,RenderTypes.entityTranslucent(skin),
            (pose,out)->rig.intent(form.action(),time,pose,out,LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,veil,TrialStroke.EDGE,steel));
        stack.popPose();
    }
}
