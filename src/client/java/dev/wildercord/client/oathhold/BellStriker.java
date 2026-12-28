package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BellHouse;
import dev.wildercord.world.sites.oathhold.BellMould;
import dev.wildercord.world.sites.oathhold.FifthBell;
import dev.wildercord.world.sites.oathhold.GateLivery;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Only the inward face of the winding drum carries a play. Put it
 * on the original axle and build toward the viewer. Local +z points
 * into the city on all eight bridges. */
final class BellStriker {
    private BellStriker(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos origin,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double dy=origin.getY()+29.5-eye.y;
        if(abs(dy)>32)return;
        for(var g:GateLivery.ALL){
            var at=origin.offset(BellMould.face(g));
            double dx=at.getX()+.5-eye.x,dz=at.getZ()+.5-eye.z;
            double dist=dx*dx+dz*dz+dy*dy;
            if(dist>48*48 || dx*g.face().getStepX()+dz*g.face().getStepZ()<.26)continue;
            if(!camera.cullFrustum.isVisible(new AABB(at).inflate(6,6,6)))continue;
            var world=mc.level;
            var axle=origin.offset(BellMould.axle(g));
            if(!world.hasChunkAt(at) || !world.hasChunkAt(axle) ||
                !world.getBlockState(at).is(Blocks.GOLD_BLOCK) || !world.getBlockState(axle).is(Blocks.POLISHED_ANDESITE))continue;
            int lod=dist<16*16?2:dist<30*30?1:0;
            double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            int score=FifthBell.score(mc.player);
            long turn=FifthBell.turn(mc.player);
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(dx,dy,dz);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.preserveFaces();
                d.push(0,0,0).yaw(PI+g.angle());
                wheel(d,lod,t,score,turn);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void wheel(FairPaint d,int lod,double t,int n,long turn){
        var b=turn<0?BellMould.WREN:BellMould.ALL.get((int)(turn&3));
        double age=FifthBell.age(turn,t,b.slot);
        double show=age>=0 && age<FifthBell.ACT?age:-1;
        double rise=lift(show);
        if(rise>.002)trestle(d,lod,rise);
        // The hoist first comes out past the old stone axle. The whole
        // mechanism returns to the gold block before accepting another turn.
        d.push(0,rise,advance(show));
        BellClockwork.dial(d,lod,t,n,b,show);
        BellTableau.play(d,lod,t,n,b,show);
        d.pop();
    }
    static double lift(double age){
        return 2.328*(step(age,6,31)-step(age,117,142));
    }
    static double advance(double age){
        return .724*(step(age,0,8)-step(age,140,148));
    }
    private static void trestle(FairPaint d,int lod,double rise){
        // The four struts have fixed length. Their brass ends slide
        // towards one another on two horizontal tracks.
        double floor=-3.373,reach=sqrt(2.69*2.69-rise*rise)*.5;
        for(int s:SIDE){
            double x=s*1.762;
            d.box(x,floor,.331,3.116,.157,.503,OXIDE);
            d.box(x,floor,.612,3.044,.056,.063,HONEY);
            for(int k:SIDE){
                double start=x+k*reach,finish=x-k*reach,z=.543+k*.117;
                rod(d,k==s?BRASS:RIM,.153,start,floor,z,finish,floor+rise,z);
                if(lod>0){
                    rod(d,GOLD,.036,start,floor,z+.085,finish,floor+rise,z+.085);
                    d.box(start,floor,.729,.23,.168,.177,COPPER);
                    d.box(finish,floor+rise,.74,.247,.168,.249,HONEY);
                }
            }
            d.push(x,floor+.5*rise,.812);
            BellClockwork.plate(d,OXIDE,0,.19,.391,8);
            BellClockwork.plate(d,BRASS,.027,.134,.026,8);
            d.pop();
        }
    }
    static void wax(FairPaint d,BellHouse h,double t,int score,long blow){
        var b=BellMould.ALL.get(h.ordinal());
        double age=FifthBell.age(blow,t,b.slot),since=b.since(t);
        int light=b.active(score)?JADE:b.started(score)?h.silk:since<53?LIGHT:RIM;
        d.push(0,1.147,0).yaw(PI*.5);
        double heat=min(1,since/5)*max(0,min(1,(53-since)/8));
        for(int i=0;i<12;i++){
            d.push(0,.227,0).yaw(i*PI/6);
            d.box(0,.018,.343,.132,.047,.079,light);
            if(heat>0 && !b.started(score)){
                double q=.081+.128*(.5+.5*sin(i*2.48+t*.369));
                d.box(0,heat*q+.067,.374,.038,heat*q,.04,i%2==0?FIRE:HONEY);
            }
            d.pop();
        }
        if(age>=0 && age<57 || !b.started(score) && heat>0){
            double p=b.started(score)?age/57:since/53;
            d.push(0,.73+.51*p+.056*sin(t*.22),0).yaw(.21*sin(t*.122)).scale(.36*min(1,min(10*p,(1-p)*10)));
            BellBadge.face(d,h,0);
            d.pop();
        }
        d.pop();
    }
}
