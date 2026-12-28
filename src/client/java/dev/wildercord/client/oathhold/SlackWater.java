package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.KnotBook;
import dev.wildercord.world.sites.oathhold.ReturnCord;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** A short lamp line laid along the diver's own path. The lights
 * travel towards the last breath. Water, walls and other scenery
 * still occlude it. The guide turns independently of the camera. */
final class SlackWater {
    private SlackWater(){}
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var diver=mc.player;
        var view=ReturnCord.see(diver);
        if(view==null || view.turns().size()<2 || !diver.isUnderWater())return;
        var eye=c.levelState().cameraRenderState;
        if(eye.pos.distanceToSqr(diver.position())>13*13)return;
        var origin=view.turns().getLast();
        int n=KnotBook.read(diver);
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(origin.getX()+.5-eye.pos.x,origin.getY()+.291-eye.pos.y,origin.getZ()+.5-eye.pos.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            draw(new FairPaint(pose,ink,true),view,n,t);
        });
        stack.popPose();
    }
    static void draw(FairPaint d,ReturnCord.Light path,int n,double t){
        var a=path.turns();
        if(a.size()<2)return;
        var start=a.getLast();
        boolean north=KnotBook.raised(n,-1),twin=KnotBook.both(n);
        int body=north?JADE:HONEY,thread=north?PEACOCK:BRASS;
        glow(d);
        int lead=max(0,a.size()-4);
        var to=a.get(lead);
        var tail=a.get(lead+1);
        for(int i=a.size()-2;i>=0;i--){
            var at=a.get(i);
            var v=Vec3.atLowerCornerOf(at.subtract(start));
            var b=Vec3.atLowerCornerOf(a.get(i+1).subtract(start));
            var end=i==a.size()-2?v.lerp(b,.236):b;
            // Leave the swimmer's eye free of near-plane geometry.
            rod(d,thread,.018,v.x,v.y,v.z,end.x,end.y,end.z);
            double pulse=t*.069+(18-i)*.397;
            var move=v.lerp(end,1-(pulse-floor(pulse)));
            rod(d,body,.028,move.x,move.y,move.z,move.x*.813+v.x*.187,
                move.y*.813+v.y*.187,move.z*.813+v.z*.187);
            d.push(v.x,v.y,v.z).yaw(t*.039+i).lean(.785);
            d.box(0,0,0,.069,.069,.069,(i&1)==0?LIGHT:body);
            d.pop();
            if(i==0 && path.shore()){
                oval(d,GOLD,v.x,v.y+.16,v.z,.18,.141,.18,9);
                oval(d,LIGHT,v.x,v.y+.272,v.z,.117,.129,.117,8);
            }
        }
        double u=.323+.288*cos(t*.119);
        var mid=Vec3.atLowerCornerOf(to.subtract(start)).lerp(Vec3.atLowerCornerOf(tail.subtract(start)),u);
        var aim=to.subtract(tail);
        d.push(mid.x,mid.y+.163+.037*sin(t*.146),mid.z)
            .yaw(atan2(aim.getX(),aim.getZ())).tip(-atan2(aim.getY(),hypot(aim.getX(),aim.getZ()))).scale(.097);
        RibbonRay.swim(d,north,t*1.36,twin,0);
        d.pop();
    }
}
