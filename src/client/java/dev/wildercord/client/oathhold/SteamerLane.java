package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.world.sites.oathhold.EightLadles.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import dev.wildercord.world.sites.oathhold.BootCat;

/** One draw per visible fixture. Both ends must still exist in loaded
 * chunks, so a former warehouse or an ungenerated alley gets no signs. */
final class SteamerLane {
    private SteamerLane(){}
    private static final int[] SEATS={508,509,510,516,517,518,519}, FLOWERS={506,512,521,530};
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos h,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.x-h.getX()-518)>92 || abs(eye.z-h.getZ()-ROAD)>85 ||
            abs(eye.y-h.getY()-6)>72)return;
        var l=mc.level;
        double t=l.getGameTime()-1+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var green=Blocks.CHISELED_COPPER.waxed().oxidized();
        var pin=Blocks.CHISELED_COPPER.waxed().exposed();
        var base=Blocks.CUT_COPPER.waxed().oxidized();
        var foot=h.offset(VISTA,3,-37);
        var farFoot=foot.south(10);
        double hx=foot.getX(),hy=h.getY(),hz=foot.getZ()+5.5;
        double fromFrame=eye.distanceToSqr(hx,hy+4.5,hz);
        if(eye.x<hx && fromFrame<49*49 &&
            camera.cullFrustum.isVisible(new AABB(hx-.5,hy+2,hz-5.5,hx,hy+7,hz+5.5)) &&
            l.hasChunkAt(foot) && l.hasChunkAt(farFoot) &&
            l.getBlockState(foot).is(green) && l.getBlockState(farFoot).is(green) &&
            l.getBlockState(foot.above(3)).is(Blocks.OCHRE_FROGLIGHT) &&
            l.getBlockState(farFoot.above(3)).is(Blocks.OCHRE_FROGLIGHT)){
            var stack=ctx.poseStack();
            stack.pushPose();stack.translate(hx-eye.x,hy-eye.y,hz-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();
                d.push(0,0,0).yaw(-PI/2);
                PaintedHarbour.paint(d,t,fromFrame<22*22?1:0);
                d.pop();
            });
            stack.popPose();
        }
        var cat=BootCat.at(t);
        double cx=h.getX()+cat.x(),cy=hy+2,cz=h.getZ()+cat.z();
        double near=eye.distanceToSqr(cx,cy+.5,cz);
        var hook=h.offset(COOK,9,-34);
        var air=BlockPos.containing(cx,cy,cz);
        if(near<27*27 && camera.cullFrustum.isVisible(new AABB(cx-.81,cy,cz-.81,cx+.81,cy+1.24,cz+.81)) &&
                l.hasChunkAt(hook) && l.hasChunkAt(hook.south(5)) && l.hasChunkAt(air) &&
                l.getBlockState(hook).is(green) && l.getBlockState(hook.south(5)).is(green) &&
                l.getBlockState(air).isAir() && l.getBlockState(air.below()).isSolid()){
            var stack=ctx.poseStack();
            stack.pushPose();stack.translate(cx-eye.x,cy-eye.y,cz-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();
                MackerelCat.pet(d,cat,t,near<12*12?1:0);
            });
            stack.popPose();
        }
        var order=dev.wildercord.world.sites.oathhold.TouchKitchen.order(mc.player);
        for(int i=0;i<19;i++){
            boolean seat=i>=12,pot=i>=8 && i<12,over=i<5;
            int x=i==0?COOK:i<5?line(i-1):i==5?509:i==6?520:i==7?527:pot?FLOWERS[i-8]:SEATS[i-12];
            int z=over?ROAD:seat || pot?BENCH:i==7?-34:BAR;
            double wx=h.getX()+x+(i==6?1:.5),wz=h.getZ()+z+(over?0:.5);
            double height=h.getY();
            double dist=eye.distanceToSqr(wx,height+(over?8:4),wz);
            int range=i==0?73:i<5?49:seat?22:38;
            if(dist>range*range)continue;
            double w=over?1.73:i==5?4:seat?.668:pot?1.4:2.631, r=over?3.28:seat?.83:2.65;
            double hi=seat?2.884:over?13.4:pot?7.636:7.508;
            if(!camera.cullFrustum.isVisible(new AABB(wx-w,height+(over?4.5:1.9),wz-r,wx+w,height+hi,wz+r)))continue;
            var a=over?h.offset(x,i==0?9:8,-34):h.offset(x,2,z);
            var b=over?a.south(5):i==5?a.above(3).west(3).north():i==6?a.east(2):i==7?a.east():pot?a.above():a.below();
            if(!l.hasChunkAt(a) || !l.hasChunkAt(b))continue;
            var at=l.getBlockState(a);
            var far=l.getBlockState(b);
            if(over?(!at.is(green) || !far.is(green)):
                i==5?(!at.is(pin) || !far.is(Blocks.WOOL.cyan())):
                i==6 || i==7?(!at.is(green) || !far.is(Blocks.OCHRE_FROGLIGHT)):
                pot?(!at.is(i==8?pin:base) || !far.is(Blocks.FLOWERING_AZALEA_LEAVES)):
                (!at.is(Blocks.DARK_OAK_SLAB) || !far.is(Blocks.TUFF_BRICKS)))continue;
            var stack=ctx.poseStack();
            stack.pushPose();stack.translate(wx-eye.x,height-eye.y,wz-eye.z);
            int index=i,k=dist<12*12?2:dist<25*25?1:0;
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();show(d,index,t,k);
                if(index==5 && k>0)JuneBoard.place(d,order,t);
            });
            stack.popPose();
        }
        for(int start=START;start<=END;start+=5){
            var a=h.offset(start,1,ROAD);
            if(!l.hasChunkAt(a.north()) || !l.hasChunkAt(a.south()) || !l.getBlockState(a).is(Blocks.OCHRE_FROGLIGHT)
                || !l.getBlockState(a.north()).is(pin) || !l.getBlockState(a.south()).is(pin))continue;
            double x=a.getX()+.5,y=a.getY()-1,z=a.getZ()+.5;
            double dist=eye.distanceToSqr(x+2,y+2,z);
            if(dist>34*34 || !camera.cullFrustum.isVisible(new AABB(x-.5,y+1.975,z-1.6,x+4.5,y+2.183,z+1.6)))continue;
            int span=1;
            while(span<5 && start+span<=END && l.hasChunkAt(a.east(span))
                    && l.getBlockState(a.east(span)).is(Blocks.DEEPSLATE_BRICKS))span++;
            int len=span;
            var stack=ctx.poseStack();
            stack.pushPose();stack.translate(x-eye.x,y-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();
                for(int j=0;j<len;j++){
                    d.push(j,0,0);
                    ShellHouse.channel(d,j==0,dist<14*14?1:0);
                    d.pop();
                }
            });
            stack.popPose();
        }
    }
    static void show(FairPaint d,int i,double t,int k){
        d.push(0,0,0);
        if(i<5){
            d.yaw(-PI/2);
            if(i==0){
                d.push(0,.558,0);CoralLamp.hung(d,t,k);d.pop();
            }
            else CoralLamp.cord(d,i-1,t,k);
        }else if(i==5 || i==6)ShellHouse.counter(d,i==5,t,k);
        else if(i==7){
            d.push(-1,0,0).yaw(PI);
            BambooWork.catchBox(d,t,k);d.pop();
            d.push(1,0,0).yaw(PI);
            BambooWork.catchBox(d,t,k);d.pop();
        }else if(i<12){
            d.yaw(PI);
            ShellHouse.pot(d,t,i-8,k);
            d.push(-.28,0,-.398);
            ShellHouse.drape(d,t+i*34,k);d.pop();
        }else{
            d.yaw(PI);
            ShellHouse.stool(d,i,t,k);
        }
        d.pop();
    }
}
