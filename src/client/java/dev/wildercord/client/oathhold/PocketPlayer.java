package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.sites.oathhold.LastVerse;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A palm-sized wooden guide. Point with the whole toy, including
 * the nose and the leading pennant. It stays this side of obstacles.
 * The client can see no more than the owner's own tracked entities. */
final class PocketPlayer {
    private PocketPlayer(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var p=mc.player;
        int n=LastVerse.player(p);
        if(n<0 || p.isInvisible() || p.isSpectator() || p.isSleeping() || p.isPassenger() || !p.isAlive())return;
        var level=mc.level;
        var eye=ctx.levelState().cameraRenderState.pos;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var foot=p.getPosition(f);
        if(eye.distanceToSqr(foot)>1024)return;
        double t=level.getGameTime()+(double)f;
        var target=level.getEntity(LastVerse.eyes(p));
        var from=foot.add(0,p.getEyeHeight()-.23,0);
        double yaw=toRadians(p.getViewYRot(f));
        boolean point=target instanceof SectMember && target.isAlive() && !target.isInvisibleTo(p);
        Vec3 look=point?target.getPosition(f).add(0,1.3,0).subtract(from):
            new Vec3(-sin(yaw-.741),0,cos(yaw-.741));
        if(look.lengthSqr()<.07)return;
        var dir=look.normalize();
        double reach=point?min(1.994,look.length()*.466):1.188;
        var end=from.add(dir.scale(reach));
        var hit=level.clip(new ClipContext(from,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        if(hit.getType()!=HitResult.Type.MISS)reach=min(reach,from.distanceTo(hit.getLocation())-.34);
        if(reach<.658)return;
        var at=from.add(dir.scale(reach)).add(0,-.335+.071*sin(t*.12),0);
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(at.x-eye.x,at.y-eye.y,at.z-eye.z);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
            var d=new FairPaint(pose,out,true);
            d.preserveFaces();
            d.push(0,0,0).yaw(atan2(-dir.z,dir.x)+(point?0:.138*sin(t*.074)))
                .lean(asin(clamp(dir.y,-1.,1.))*.49+.051*cos(t*.157)).scale(.196);
            ClockworkCast.act(d,n,t,1);
            rim(d,-.021,.556,.113,.016,GOLD,12);
            turn(d,12,ClockworkCast.lacquer(n),-.101,0,-.083,.534,.028,.532,.04,0);
            if(point){
                double a=.081*sin(.372*t);
                for(int i=0;i<2;i++)for(int s:new int[]{-1,1})
                    rod(d,i==0?HONEY:SILK,.092,.722+a+.383*i,.029+s*.219,0,.944+a+.383*i,.029,0);
            }
            d.pop();
        });
        stack.popPose();
    }
}
