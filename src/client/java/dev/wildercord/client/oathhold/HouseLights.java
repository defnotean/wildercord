package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.PupTrot;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Small-scale moving work mounted on the blockwork of the two houses.
 * Three marks keep loose fittings out of old streets or unloaded chunks. */
final class HouseLights {
    private HouseLights(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double dx=eye.x-home.getX(),dz=eye.z-home.getZ();
        if(abs(eye.y-home.getY()-6)>76)return;
        boolean kennel=abs(dx-16)<79 && abs(dz+27)<79;
        if(!kennel && (abs(dx-577)>=67 || abs(dz+274)>=67))return;
        var level=mc.level;
        var foot=kennel?home.offset(16,0,-27):home.offset(577,0,-274);
        double x=foot.getX()+.5,y=foot.getY(),z=foot.getZ()+.5;
        double dist=eye.distanceToSqr(x,y+5,z);
        if(dist>(kennel?79*79:67*67) || !camera.cullFrustum.isVisible(new AABB(x-7,y,z-10,x+13,y+16,z+11)))return;
        if(kennel){
            if(!level.hasChunkAt(foot.offset(3,1,0)) ||
                !level.getBlockState(foot.offset(3,1,0)).is(Blocks.CHISELED_COPPER.waxed().oxidized()) ||
                !level.getBlockState(foot.offset(3,5,0)).is(Blocks.CHISELED_COPPER.waxed().unaffected()))return;
        }else{
            var flag=Blocks.CHISELED_COPPER.waxed().exposed();
            if(!level.hasChunkAt(foot.offset(0,8,-7)) || !level.hasChunkAt(foot.offset(3,1,5)) ||
                !level.getBlockState(foot.offset(0,8,-7)).is(flag) || !level.getBlockState(foot.offset(3,1,5)).is(flag))return;
        }
        double t=level.getGameTime()-1+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        int detail=dist<19*19?2:dist<36*36?1:0;
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.preserveFaces();d.stallLight(night);
            if(kennel){
                d.push(0,0,0).yaw(PI*.5);
                FirstBellSign.show(d,t,t%320,detail);
                d.pop();
            }else BasketRope.show(d,t,detail);
            if(dist<47*47){
                HarbourPups.at(d,kennel?PupTrot.SLOOP:PupTrot.TEACAKE,t,detail);
                if(kennel)HarbourPups.at(d,PupTrot.PECAN,t,detail);
            }
        });
        stack.popPose();
    }
}
