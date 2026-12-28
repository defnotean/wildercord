package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.PostHouse;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** The post and the trough belong to the same square. Each roof has
 * its own socket, so a missing or ungenerated neighbour is harmless. */
final class PostalCounter {
    private PostalCounter(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos city,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.y-city.getY())>82)return;
        for(var h:PostHouse.ALL){
            if(abs(eye.x-city.getX()-h.x(0,0))>112 || abs(eye.z-city.getZ()-h.z(0,0))>112)continue;
            var world=mc.level;
            boolean night=Playbill.night(world.getOverworldClockTime());
            double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            for(int s:SIDE){
                boolean desk=s>0;
                int u=desk?14:-12;
                var base=city.offset(h.local(u,1,0));
                double x=base.getX()+.5,y=base.getY(),z=base.getZ()+.5;
                double dist=eye.distanceToSqr(x,y+3,z);
                if(dist>96*96 || !camera.cullFrustum.isVisible(new AABB(x-9,y,z-9,x+9,y+9,z+9)))continue;
                int span=desk?3:2;
                if(!world.hasChunkAt(base) || !world.hasChunkAt(city.offset(h.local(u-span,5,-2))) ||
                    !world.hasChunkAt(city.offset(h.local(u+span,5,2))) ||
                    !world.getBlockState(base.above(5)).is(Blocks.OCHRE_FROGLIGHT) ||
                    !world.getBlockState(city.offset(h.local(u-span,5,-2))).is(Blocks.DARK_OAK_WOOD))continue;
                var stack=ctx.poseStack();
                stack.pushPose();
                stack.translate(x-eye.x,y-eye.y,z-eye.z);
                int detail=dist<27*27?2:dist<54*54?1:0;
                var book=dev.wildercord.world.sites.oathhold.FirstPost.read(mc.player);
                ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                    var d=new FairPaint(pose,out);
                    d.push(0,0,0).yaw(h.gate.angle()+PI);
                    draw(d,h,desk,t,detail,night);
                    if(desk)MorningPress.show(d,h,book,t,detail,false);
                    d.pop();
                });
                if(desk && (detail>0 || book.proof(h)!=0))
                    ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(MorningPress.WAX),(pose,out)->{
                        var d=new FairPaint(pose,out);
                        d.push(0,0,0).yaw(h.gate.angle()+PI);
                        MorningPress.show(d,h,book,t,detail,true);
                        d.pop();
                    });
                stack.popPose();
            }
            if(h==PostHouse.SUN){
                var base=city.offset(h.local(0,1,0));
                if(eye.distanceToSqr(base.getX(),base.getY(),base.getZ())>58*58 || !world.hasChunkAt(base) ||
                    !world.getBlockState(base.below()).is(Blocks.OCHRE_FROGLIGHT))continue;
                var stack=ctx.poseStack();
                stack.pushPose();
                stack.translate(base.getX()+.5-eye.x,base.getY()-eye.y,base.getZ()+.5-eye.z);
                ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                    var d=new FairPaint(pose,out);
                    d.stallLight(night);
                    HighDrapes.compass(d,HighBadges.livery(h.gate.face()),.012);
                });
                stack.popPose();
            }
        }
    }
    static void draw(FairPaint d,PostHouse h,boolean desk,double t,int lod,boolean night){
        d.preserveFaces();
        d.stallLight(night);
        var cloth=HighBadges.livery(h.gate.face());
        int dye=desk?cloth.dye():switch(h){
            case SUN -> 0x203574;
            case SILK -> 0x057461;
            case LION -> 0x4d223f;
            case BELL -> 0x086e94;
        };
        RelayCanopy.draw(d,h,dye,desk,lod,t,night);
        if(desk)EnvelopeRack.draw(d,h,dye,lod,t,night);
        else OatCart.draw(d,h,dye,lod,t,night);
    }
}
