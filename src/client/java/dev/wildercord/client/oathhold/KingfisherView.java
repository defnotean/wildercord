package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.RescueWing;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import static java.lang.Math.*;

public final class KingfisherView extends EntityRenderer<RescueWing,KingfisherView.View> {
    public static final class View extends EntityRenderState {
        double time;
        float heading,pitch,roll,open;
        int finish;
    }
    private static final Identifier SKIN=Wildercord.id("textures/entity/aura/haze.png");
    public KingfisherView(EntityRendererProvider.Context context){super(context);}
    @Override public View createRenderState(){return new View();}
    @Override public void extractRenderState(RescueWing boat,View v,float part){
        super.extractRenderState(boat,v,part);
        v.time=(double)boat.level().getGameTime()+(boat.level().tickRateManager().runsNormally()?part:0);
        v.heading=boat.getYRot(part);
        v.pitch=boat.getXRot(part);
        v.roll=boat.bank(part);
        v.open=boat.spread(part);
        v.finish=boat.colour();
    }
    @Override public void submit(View v,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        double t=v.time,open=v.open,yaw=v.heading,pitch=v.pitch,roll=v.roll;
        int finish=v.finish;
        boolean fine=v.distanceToCameraSq<36*36;
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(SKIN),(pose,buffer)->{
            var d=new FairPaint(pose,buffer);
            d.push(0,.557,0).yaw(toRadians(-yaw)).tip(toRadians(pitch)).lean(toRadians(roll));
            d.push(0,-.557,0);
            FeatherBoat.draw(d,t,open,roll,finish,fine);
            d.pop();
            d.pop();
        });
    }
}
