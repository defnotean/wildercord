package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.EchoWhale;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public final class WakeView extends EntityRenderer<EchoWhale,WakeView.View> {
    public static final class View extends EntityRenderState {
        boolean deep;
        float time,heading,stroke;
    }
    private static final Identifier SKIN=Wildercord.id("textures/entity/aura/haze.png");

    public WakeView(EntityRendererProvider.Context ctx){super(ctx);}
    @Override public View createRenderState(){return new View();}

    @Override public void extractRenderState(EchoWhale seat,View state,float partial){
        super.extractRenderState(seat,state,partial);
        state.deep=seat.deep();
        state.time=seat.tickCount+partial;
        state.heading=seat.getYRot(partial);
        state.stroke=seat.effort();
    }

    @Override public void submit(View state,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        float yaw=state.heading,t=state.time,effort=state.stroke;
        boolean deep=state.deep;
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(SKIN),(pose,buffer)->{
            var d=new FairPaint(pose,buffer);
            d.push(0,.415,0).yaw(Math.toRadians(-90-yaw)).scale(.18);
            LastLight.swim(d,t,effort,deep,true,true);
            d.pop();
        });
    }
}
