package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.FairDay;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class FairEvening {
    private FairEvening(){}
    private static final Identifier MAT=Wildercord.id("textures/entity/aura/haze.png");
    private static final FairDay[] SHOWS={FairDay.WHEEL,FairDay.ROOKERY,FairDay.KETTLE,FairDay.KILNS};

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || level.dimension()!=Level.OVERWORLD || mc.player==null)return;
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        var home=play.origin();
        for(var fair:SHOWS){
            double x=home.getX()+fair.x+.5,y=home.getY(),z=home.getZ()+fair.z+.5;
            double dist=eye.distanceToSqr(x,y+20,z);
            if(dist>195*195 || !camera.cullFrustum.isVisible(new AABB(x-22,y,z-22,x+22,y+69,z+22)))continue;
            int height=switch(fair){case ROOKERY->37;case KETTLE->14;case KILNS->19;default->23;};
            var marker=home.offset(fair.x,height,fair.z);
            var expected=switch(fair){case KILNS->Blocks.BRICKS;case KETTLE->Blocks.OCHRE_FROGLIGHT;default->Blocks.SEA_LANTERN;};
            if(!level.hasChunkAt(marker) || !level.getBlockState(marker).is(expected))continue;
            boolean dark=Playbill.night(level.getOverworldClockTime());
            double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(MAT),(pose,buffer)->{
                var d=new FairPaint(pose,buffer);
                d.stallLight(dark);
                if(fair==FairDay.WHEEL)ShowWheel.draw(d,t,dist<80*80,dark);
                else if(fair==FairDay.ROOKERY)BlackBirds.post(d,t,dist<80*80);
                else if(fair==FairDay.KETTLE)CopperMoth.boil(d,t,dist<80*80,dark);
                else TeaSmoke.pots(d,t,dist<80*80,dark);
            });
            stack.popPose();
        }
    }
}
