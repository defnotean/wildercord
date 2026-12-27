package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Rainfish;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public final class RainfishView extends EntityRenderer<Rainfish,RainfishView.View> {
    public static final class View extends EntityRenderState {
        boolean storm,guest,cutting;
        float time,heading,tilt,bank;
    }
    private static final Identifier SKIN=Wildercord.id("textures/entity/aura/haze.png");

    public RainfishView(EntityRendererProvider.Context ctx){super(ctx);}
    @Override public View createRenderState(){return new View();}

    @Override public void extractRenderState(Rainfish mount,View state,float partial){
        super.extractRenderState(mount,state,partial);
        state.time=mount.tickCount+partial;
        state.heading=mount.getYRot(partial);
        state.tilt=mount.getXRot(partial);
        state.bank=mount.bank();
        state.storm=mount.storm();
        state.guest=mount.keeper();
        state.cutting=mount.slip();
    }
    @Override public void submit(View state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        float yaw=state.heading,t=state.time,bank=state.bank,tilt=state.tilt;
        boolean storm=state.storm,guest=state.guest,cutting=state.cutting;
        boolean close=state.distanceToCameraSq<72*72;
        // The silk has separate faces. Cull the inward one before it
        // can write a second depth or shade a fold from behind.
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(SKIN),(pose,buffer)->{
            var d=new FairPaint(pose,buffer,true);
            d.push(0,1.149,0).yaw(Math.toRadians(-yaw)).tip(Math.toRadians(.72*tilt))
                .lean(-bank*.26);
            d.push(0,-1.149,0);
            Raindrop.swim(d,t,bank,storm,close,guest,cutting);
            d.pop();d.pop();
        });
        if(guest)Guests.passenger(stack,collector,yaw,t,tilt);
    }
}
