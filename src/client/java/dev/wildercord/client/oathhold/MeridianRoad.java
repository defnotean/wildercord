package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import static dev.wildercord.world.sites.oathhold.FeatherFair.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Look for the hardware before opening any part of the book fair.
 * Price of a distant view is one bird and a handful of chains. */
final class MeridianRoad {
    private MeridianRoad(){}
    private static final int STONE=0x344981, NIGHT=0x15234e, AMBER=0xe89233;

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos h,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.x-h.getX()-ROAD)>102 || abs(eye.z-h.getZ()-CART)>110 ||
                abs(eye.y-h.getY()-5)>96)return;
        var l=mc.level;
        double t=l.getGameTime()-1+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var green=Blocks.CHISELED_COPPER.waxed().oxidized();
        var hinge=Blocks.CHISELED_COPPER.waxed().exposed();
        for(int i=0;i<8;i++){
            boolean cart=i==0,cord=i>=4;
            var post=h.offset(cart?AXLE:cord?ROAD:492,0,cart?CART:cord?chain(i-4):stall(i-1));
            double x=post.getX()+.5,y=post.getY(),z=post.getZ()+.5;
            double r=cart?5:cord?8:4,b=cart?6:cord?1.6:4;
            double dist=eye.distanceToSqr(x,y+(cart?7:cord?8:2),z);
            if(dist>(cart?96*96:cord?71*71:41*41) ||
                !camera.cullFrustum.isVisible(new AABB(x-r,y+.87,z-b,x+r,y+(cart?13:cord?11:6),z+b)))continue;
            var left=cart?post.above(4):cord?post.offset(-7,9,0):post.above();
            var right=cart?post.offset(1,2,0):cord?post.offset(7,9,0):post.offset(1,4,0);
            if(!l.hasChunkAt(left) || !l.hasChunkAt(right)
                || !l.getBlockState(left).is(cord?green:hinge)
                || !l.getBlockState(right).is(cart || cord?green:Blocks.OCHRE_FROGLIGHT))continue;
            var stack=ctx.poseStack();
            stack.pushPose();stack.translate(x-eye.x,y-eye.y,z-eye.z);
            int prop=i,k=dist<16*16?2:dist<34*34?1:0;
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();
                if(cart)GreenCaravan.show(d,t,k);
                else if(cord)hanging(d,prop-4,t,k);
                else{
                    d.push(0,0,0).yaw(-PI/2);
                    FairBindings.booth(d,prop-1,t+prop*29,k);
                    d.pop();
                }
            });
            stack.popPose();
        }
        // Each diamond needs its own pin and both edges of the road.
        for(int j=FIRST+2;j<=LAST-2;j+=5){
            var at=h.offset(ROAD,0,j);
            if(!l.hasChunkAt(at) || !l.hasChunkAt(at.offset(-4,0,-2)) || !l.hasChunkAt(at.offset(4,0,2)))continue;
            var pin=l.getBlockState(at);
            if(!pin.is(green) && !pin.is(Blocks.OCHRE_FROGLIGHT)
                || !l.getBlockState(at.east(4)).is(hinge) || !l.getBlockState(at.west(4)).is(hinge))continue;
            double x=at.getX()+.5,y=at.getY()+1.011,z=at.getZ()+.5;
            if(eye.distanceToSqr(x,y,z)>50*50 || !camera.cullFrustum.isVisible(new AABB(x-3.5,y-.12,z-2.51,x+3.5,y+.21,z+2.51)))continue;
            var stack=ctx.poseStack();
            stack.pushPose();stack.translate(x-eye.x,y-eye.y,z-eye.z);
            boolean even=(j&1)==0;
            boolean far=eye.distanceToSqr(x,y,z)>21*21;
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                var d=new FairPaint(pose,out,true);
                d.preserveFaces();carpet(d,even,far);
            });
            stack.popPose();
        }
    }
    static void carpet(FairPaint d,boolean even,boolean far){
        glow(d);
        for(int s:new int[]{-1,1}){
            d.patch(s*3.219,0,0,.507,5,NIGHT);
            d.patch(s*3.456,.003,0,.074,5,GOLD);
            d.patch(s*2.968,.003,0,.059,5,AMBER);
            d.patch(s*.113,0,0,.043,5,GOLD);
            for(int j=-2;j<=2;j++){
                d.push(s*3.212,.005,j).yaw(PI/4);
                d.patch(0,0,0,.211,.211,j==0?CANDLE:GOLD);
                if(!far)d.patch(0,.002,0,.111,.111,NIGHT);
                d.pop();
            }
        }
        d.push(0,.003,0).yaw(PI/4);
        for(int s:new int[]{-1,1}){
            d.patch(s*1.731,0,0,.054,3.496,GOLD);
            d.patch(0,0,s*1.731,3.496,.054,GOLD);
            d.patch(s*.682,0,0,.035,1.371,AMBER);
            d.patch(0,0,s*.682,1.371,.035,AMBER);
        }
        d.patch(0,.001,0,1.322,1.322,even?STONE:NIGHT);
        d.pop();
        for(int j=0;j<8;j++){
            double r=j%2==0?1.687:.773;
            d.push(0,.008,0).yaw(j*.7853981634);
            d.panel(d.pos(0,0,.057),d.pos(-.138,0,.42),d.pos(0,0,r),d.pos(.139,0,.411),GOLD);
            d.pop();
        }
        d.push(0,.014,0).yaw(PI/4);
        d.patch(0,0,0,.316,.316,AMBER);
        d.patch(0,.002,0,.183,.183,CANDLE);
        d.pop();
    }
    private static double arch(double x){return 8.027+.029*x*x;}
    static void hanging(FairPaint d,int i,double t,int k){
        glow(d);
        double phase=t*.087+i*1.584;
        int links=k==2?52:k==1?24:12;
        for(int j=0;j<links;j++){
            double l=-7+14.*j/links,r=-7+14.*(j+1)/links;
            if(k==0){
                d.line(l,arch(l),0,r,arch(r),0,.037,GOLD);
                continue;
            }
            d.push((l+r)*.5,(arch(l)+arch(r))*.5,0)
                .lean(atan2(arch(r)-arch(l),r-l)).tip(j%2==0?.09:1.487);
            double a=.5*hypot(r-l,arch(r)-arch(l));
            if(k==2){
                for(int s:new int[]{-1,1}){
                    d.box(0,s*.067,0,2*a+.024,.041,.044,s==1?CANDLE:GOLD);
                    d.box(a*s,0,0,.053,.142,.047,COPPER);
                }
            }else d.box(0,0,0,2*a+.025,.071,.063,GOLD);
            d.pop();
        }
        for(int j=-7;j<=7;j++){
            if(j==0 || (i%2==0 && abs(j)==1))continue;
            double x=j*.876;
            double q=phase+j*.762;
            d.push(x,arch(x),0).tip(.11+.144*sin(q)).yaw(.201*sin(q*.75)).lean(.084*sin(q+.912));
            int c=FairBindings.cloth(i*3+j);
            d.box(0,-.168,0,.043,.331,.057,GOLD);
            d.box(0,-.666,0,.396,.806,.059,c);
            d.box(0,-.286,0,.417,.036,.074,CANDLE);
            if(k==2 || k==1 && j%2==0){
                d.box(0,-.655,0,.034,.502,.078,GOLD);
                for(int a:new int[]{-1,1})for(int s:new int[]{-1,1}){
                    d.push(.069*a,-.617+s*.089,0).lean(-a*.714);
                    d.box(0,0,0,.047,.152,.087,CANDLE);
                    d.pop();
                }
                d.box(0,-1.178,0,.045,.234,.045,GOLD);
                d.box(0,-1.237,0,.118,.149,.084,c);
            }
            d.pop();
        }
        if(i%2==0){
            d.box(0,7.729,0,.077,.683,.092,GOLD);
            d.push(0,6.461,0).yaw(.319*sin(phase*.27));
            d.push(0,0,0).tip(PI/2);
            int sides=k==0?14:32;
            rim(d,0,1.061,.113,.065,GOLD,sides);
            if(k>0)rim(d,0,.852,.084,.041,COPPER,27);
            d.pop();
            for(int j=0;j<(k==0?4:8);j++){
                d.push(0,0,0).lean(j*PI/4);
                d.box(0,.611,0,.046,.862,.086,GOLD);
                d.push(0,1.136,0).lean(PI/4);
                d.box(0,0,0,.193,.193,.162,CANDLE);
                d.pop();d.pop();
            }
            for(int s:new int[]{-1,1}){
                d.push(0,0,0).yaw(s<0?PI:0).lean(phase*.22*s);
                sun(d,.796,k==0?8:14);
                d.pop();
            }
            d.pop();
        }
    }
}
