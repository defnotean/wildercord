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
import net.minecraft.world.entity.Mob;

/** The player sees one pass of the real release while the physical body
 * is still loading. The brightest surface is the exact striking group. */
record TrialIntent(TrialStroke form,float yaw,float time,double travel,int veil,int steel) {
    static @org.jspecify.annotations.Nullable TrialIntent extract(Mob boss,TrialStroke form,float yaw,float age,float stride){
        float t=Mth.clamp(age/form.tell,0,1);
        if(t<=.04F || t>=1)return null;
        float later=form.future(age);
        double drive=OathForm.direction(yaw).clear(boss,form.travel(later,stride));
        float strength=Mth.clamp((t-.04F)*5,0,1)*Mth.clamp((1-t)*6,0,1);
        if(MagicQuality.reducedFlash)strength*=.73F;
        int rgb=MagicQuality.safeTelegraphs?SafeColourRules.safe(form.light):form.light;
        int veil=((int)(strength*39)<<24)|(rgb&0xffffff);
        int metal=((int)(strength*184)<<24)|((rgb|0x8cb8a6)&0xffffff);
        return new TrialIntent(form,yaw,form.time(later),drive,veil,metal);
    }

    void draw(BedrockGeoRig rig,Identifier skin,PoseStack stack,SubmitNodeCollector collector){
        double rad=Math.toRadians(yaw);
        stack.pushPose();
        stack.translate(-Math.sin(rad)*travel,0,Math.cos(rad)*travel);
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        stack.scale(.0625F,.0625F,.0625F);
        collector.order(3).submitCustomGeometry(stack,RenderTypes.entityTranslucent(skin),
            (pose,out)->rig.intent(form.action(),time,pose,out,LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,veil,TrialStroke.EDGE,steel));
        stack.popPose();
    }
}
