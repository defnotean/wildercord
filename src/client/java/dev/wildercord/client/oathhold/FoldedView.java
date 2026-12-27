package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.PaperLaunch;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import static java.lang.Math.*;

public final class FoldedView extends EntityRenderer<PaperLaunch,FoldedView.View> {
    public static final class View extends EntityRenderState {
        float t,yaw,left,right,rock;
        int ink,oars;
    }
    private static final Identifier SKIN=Wildercord.id("textures/entity/aura/haze.png");
    public FoldedView(EntityRendererProvider.Context ctx){super(ctx);shadowRadius=.78F;}
    @Override public View createRenderState(){return new View();}

    @Override public void extractRenderState(PaperLaunch b,View v,float partial){
        super.extractRenderState(b,v,partial);
        v.t=b.tickCount+partial;
        v.yaw=b.getYRot(partial);
        v.left=b.getRowingTime(0,partial);
        v.right=b.getRowingTime(1,partial);
        v.rock=b.getBubbleAngle(partial);
        v.oars=b.oars();
        v.ink=b.night()?0xe61145:Enamel.BLUE;
    }
    @Override public void submit(View v,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        float t=v.t,yaw=v.yaw,left=v.left,right=v.right,rock=v.rock;
        int ink=v.ink,oars=v.oars;
        boolean fine=v.distanceToCameraSq<32*32;
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(SKIN),(pose,buffer)->{
            var d=new FairPaint(pose,buffer,true);
            d.push(0,.048+.021*sin(t*.124),0).yaw(toRadians(90-yaw)).tip(toRadians(rock)+.016*sin(t*.154));
            RescuePaper.boat(d,t,ink,fine,oars,left,right,true);
            d.pop();
        });
    }
}
