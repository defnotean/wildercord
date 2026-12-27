package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.world.sites.oathhold.HourCoach;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Ari's visit lives in the same seat as his companion. No second
 * postmaster or tickets can be saved with a departing passenger. */
public final class LastCar extends EntityRenderer<HourCoach,LastCar.View> {
    public static final class View extends EntityRenderState {
        int guest;
        float time;
    }
    private BedrockGeoRig courier;
    private static final Identifier COAT=Wildercord.id("textures/entity/folk/dawn_ari.png");

    public LastCar(EntityRendererProvider.Context ctx){super(ctx);}
    @Override public View createRenderState(){return new View();}
    @Override public void extractRenderState(HourCoach seat,View state,float partial){
        super.extractRenderState(seat,state,partial);
        state.guest=seat.guest();
        state.time=(seat.level().getGameTime()-seat.firstTick()+partial)/20F;
    }

    @Override public void submit(View state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        if(state.guest==0)return;
        if(courier==null)courier=BedrockGeoRig.load(Wildercord.id("models/entity/folk/dawn_ari.geo.json"),
            Wildercord.id("animations/entity/folk/dawn_ari.animation.json"),false);
        String letter=state.guest==2?"animation.dawn_ari.bell":"animation.dawn_ari.quiet";
        float time=state.time;
        int light=state.lightCoords;
        var rig=courier;
        stack.pushPose();
        stack.translate(1.055,.047,0);
        RenderCompat.rotateDegrees(stack,Axis.YP,90);
        float k=.927F/16;
        stack.scale(k,k,k);
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(COAT),
            (pose,buffer)->rig.resident("animation.dawn_ari.idle",time,letter,time,1,0,0,"",0,
                pose,buffer,light,OverlayTexture.NO_OVERLAY,-1));
        stack.popPose();
    }
}
