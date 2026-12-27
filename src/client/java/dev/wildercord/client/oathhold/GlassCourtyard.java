package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.Playbill;
import static dev.wildercord.world.sites.oathhold.GlassCourts.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

final class GlassCourtyard {
    private GlassCourtyard(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier paint){
        if(abs(home.getX()-c.levelState().cameraRenderState.pos.x)>305)return;
        court(c,mc,home,paint,true);
        court(c,mc,home,paint,false);
    }

    private static void court(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier paint,boolean forge){
        var camera=c.levelState().cameraRenderState;
        var eye=camera.pos;
        var level=mc.level;
        var centre=home.offset(forge?KILN_X:ATLAS_X,0,forge?KILN_Z:ATLAS_Z);
        double x=centre.getX()+.5,y=centre.getY(),z=centre.getZ()+.5;
        double dist=eye.distanceToSqr(x,y+14,z);
        if(dist>177*177 || !camera.cullFrustum.isVisible(new AABB(x-20,y,z-20,x+20,y+33,z+20)))return;
        var marker=forge?centre.offset(3,CHIMNEY,2):centre.above(DOME);
        if(!level.hasChunkAt(marker) || !level.getBlockState(marker).is(Blocks.SEA_LANTERN))return;
        boolean night=Playbill.night(level.getOverworldClockTime());
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean fine=dist<51*51;
        int bits=dev.wildercord.world.sites.oathhold.SeventhPane.ink(mc.player);
        int stage=dev.wildercord.world.sites.oathhold.SeventhPane.stage(bits);
        int lights=dev.wildercord.world.sites.oathhold.SeventhPane.lamps(bits);
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(paint),(pose,buffer)->{
            var d=new FairPaint(pose,buffer,true);
            d.stallLight(night);
            d.yaw(forge?PI:-PI*.5);
            if(forge)BlowingHouse.draw(d,t,fine,night,stage);
            else LamplightAtlas.draw(d,t,fine,night,lights);
        });
        stack.popPose();
    }
}
