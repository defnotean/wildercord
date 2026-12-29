package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.OpenHouses;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

final class WindowStreet {
    private WindowStreet(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos origin,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=eye.x-origin.getX(),z=eye.z-origin.getZ(),y=eye.y-origin.getY();
        if(abs(x)>231 || z< -41 || z>232 || y< -12 || y>26)return;
        var level=mc.level;
        double t=level.getGameTime()+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        var gifts=dev.wildercord.world.sites.oathhold.SmallKindnesses.list(mc.player);
        var copper=Blocks.CHISELED_COPPER.waxed();
        var hinge=copper.exposed();
        var frame=copper.oxidized();
        var hook=copper.weathered();
        for(var f:OpenHouses.ALL){
            double dx=x-f.east(0),dz=(z-f.south(0))*f.face();
            // Skip the houses on the far side of a complete block.
            if(dz< -9 || dz>29 || abs(dx)>41)continue;
            double h=(y-3.6)*(y-3.6)+(dz-1.3)*(dz-1.3);
            double sign=h+pow(dx-3*f.face(),2),bay=h+pow(dx+3*f.face(),2);
            if(sign>37*37 && bay>26*26)continue;
            double cx=origin.getX()+f.east(0),cz=origin.getZ()+f.south(1.23);
            var bounds=new AABB(cx-5.68,origin.getY()+.9,cz-2,cx+5.68,origin.getY()+6.35,cz+2);
            if(!camera.cullFrustum.isVisible(bounds))continue;
            var post=origin.offset(f.x(3),5,f.z(1));
            boolean mark=sign<37*37 && level.hasChunkAt(post) && level.getBlockState(post).is(hook)
                && level.getBlockState(post.below()).isAir();
            var sill=origin.offset(f.x(-3),1,f.z(0));
            var bar=origin.offset(f.x(-3),4,f.z(1));
            boolean counter=bay<26*26 && level.hasChunkAt(sill) && level.hasChunkAt(bar) &&
                level.getBlockState(sill).is(hinge) && level.getBlockState(bar).is(frame) &&
                level.getBlockState(sill.above()).isAir();
            if(!counter && !mark)continue;
            var beam=origin.offset(f.x(0),5,f.z(1));
            boolean wheel=counter && gifts.complete(f.id()/2) && level.hasChunkAt(beam) &&
                level.getBlockState(beam).is(copper.unaffected());
            double time=f.clock(t);
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(-dx,-y,f.south(0)-z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();
                d.stallLight(night);
                d.push(0,0,0).yaw(f.north()?PI:0);
                if(counter)counter(d,f,time,bay<11*11?2:bay<18*18?1:0);
                if(wheel)WindowFavours.wheel(d,f,time,bay<12*12?1:0);
                if(mark)SignMaker.hang(d,f,time,sign<13*13?2:sign<20*20?1:0);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void counter(FairPaint d,OpenHouses h,double t,int k){
        ShopFrame.window(d,h,t,k);
        if(k>0)SmallGoods.show(d,h,t,k-1);
    }
}
