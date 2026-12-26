package dev.wildercord.client.oathhold;

import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.world.sites.oathhold.WorkshopDay;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import static dev.wildercord.world.sites.oathhold.OuterWorkshop.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Draw only on a built court and only with the server's shared clock. */
public final class WorkshopView {
    private WorkshopView(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");

    private static boolean open(ClientLevel level,BlockPos pos){
        return level.hasChunkAt(pos) && level.getBlockState(pos).is(Blocks.GILDED_BLACKSTONE);
    }

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var day=WorkshopDay.current(mc.player);
        if(day==null)return;
        var camera=context.levelState().cameraRenderState;
        Vec3 cam=camera.pos;
        var origin=day.origin();
        long tick=level.getGameTime();
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double wind=tick%14400+f;
        boolean night=Playbill.night(Math.floorMod(level.getOverworldClockTime(),24000));
        var stack=context.poseStack();
        for(var q:SITES){
            double x=origin.getX()+q.x(0)+.5,y=origin.getY(),z=origin.getZ()+q.z(0)+.5;
            double distance=cam.distanceToSqr(x,y+12,z);
            if(distance>14400)continue;
            if(!camera.cullFrustum.isVisible(new net.minecraft.world.phys.AABB(x-18,y,z-18,x+18,y+40,z+18)))continue;
            if(!open(level,origin.offset(q.x(4),1,q.z(14))))continue;
            stack.pushPose();
            stack.translate(x-cam.x,y-cam.y,z-cam.z);
            RenderCompat.rotateDegrees(stack,Axis.YP,-q.face().toYRot());
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                boolean near=distance<3600;
                switch(q){
                    case BELLHOUSE -> SisterBell.draw(d,wind,tick-day.bell()+f,near);
                    case GLASSHOUSE -> {if(near)RootGarden.draw(d,wind,tick-day.blossom()+f);}
                    case BREADHOUSE -> WhiteSails.draw(d,wind,tick-day.flour()+f,near);
                    case WEIGHHOUSE -> PayScales.draw(d,day,tick,f,near);
                }
            });
            stack.popPose();
        }
    }
}
