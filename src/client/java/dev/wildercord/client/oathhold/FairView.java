package dev.wildercord.client.oathhold;

import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.world.sites.oathhold.FairPitch;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** All decoration is local to an existing window, footlight or mooring.
 * No chunk requests, simulation entities or block entities for the rig. */
public final class FairView {
    private FairView(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");

    private static boolean open(ClientLevel level,BlockPos pos){
        return level.hasChunkAt(pos) && level.getBlockState(pos).is(Blocks.GILDED_BLACKSTONE);
    }

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var camera=context.levelState().cameraRenderState;
        Vec3 cam=camera.pos;
        var origin=play.origin();
        long tick=level.getGameTime();
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double wind=tick%9600+f;
        long clock=Math.floorMod(level.getOverworldClockTime(),24000);
        var stack=context.poseStack();
        for(var q:FairPitch.ROWS){
            boolean stage=q.stage();
            double x=origin.getX()+q.x(0,0)+.5,y=origin.getY(),z=origin.getZ()+q.z(0,0)+.5;
            double distance=cam.distanceToSqr(x,y+6,z);
            if(distance>(stage?5184:3136))continue;
            if(!camera.cullFrustum.isVisible(new net.minecraft.world.phys.AABB(x-19,y,z-19,x+19,y+19,z+19)))continue;
            int u=stage?0:-12,v=stage?7:10;
            if(!open(level,origin.offset(q.x(u,v),stage?2:1,q.z(u,v))))continue;
            stack.pushPose();
            stack.translate(x-cam.x,y-cam.y,z-cam.z);
            RenderCompat.rotateDegrees(stack,Axis.YP,-q.face().toYRot());
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
                var paint=new FairPaint(pose,out);
                MarketWindow.bunting(paint,q,wind);
                if(stage){
                    long reply=play.since(q.east(),tick);
                    Theatre.show(paint,q.east(),Playbill.phase(q.east(),tick)+f,reply<0?-1:reply+f);
                }else{
                    paint.stallLight(Playbill.night(clock));
                    MarketWindow.draw(paint,q,wind,distance<1089);
                }
            });
            stack.popPose();
        }
        for(int side=-1;side<=1;side+=2){
            boolean east=side>0;
            var marker=origin.offset(side*202,2,202);
            double x=marker.getX()+.5,y=origin.getY(),z=marker.getZ()+.5;
            if(cam.distanceToSqr(x,y+20,z)>14400 || !open(level,marker))continue;
            if(!camera.cullFrustum.isVisible(new net.minecraft.world.phys.AABB(
                east?x-74:x-13,y+2,z-70,east?x+13:x+74,y+81,z+13)))continue;
            long ascent=play.ascent(east,tick);
            stack.pushPose();
            stack.translate(x-cam.x,y-cam.y,z-cam.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->
                SkyLanterns.draw(new FairPaint(pose,out),east,wind,clock,ascent<0?-1:ascent+f));
            stack.popPose();
        }
    }
}
