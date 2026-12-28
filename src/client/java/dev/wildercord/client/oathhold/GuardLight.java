package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.LionShield;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** A shield call is short. The seven figures rise along the
 * ground away from the player so the reticle stays clear. */
final class GuardLight {
    private GuardLight(){}
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var p=mc.player;
        int n=LionShield.book(p);
        if(!LionShield.active(n))return;
        var eye=c.levelState().cameraRenderState.pos;
        float dt=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double elapsed=mc.level.getGameTime()+dt-LionShield.ready(p)+LionShield.REST;
        Vec3 at=p.getPosition(dt);
        if(elapsed<0 || elapsed>28 || at.distanceToSqr(eye)>36*36)return;
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(at.x-eye.x,at.y-eye.y,at.z-eye.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            flash(new FairPaint(pose,ink,true),LionShield.kin(n)?1:-1,elapsed);
        });
        stack.popPose();
    }
    static void flash(FairPaint d,int s,double ticks){
        glow(d);d.preserveFaces();
        int edge=Trapper.crest(s);
        double f=(ticks+.05)/28.1;
        double h=sin(f*PI),radius=1.107+(s<0?1.5:4.67)*(1-pow(1-f,3));
        for(int j=0;j<7;j++){
            double scale=(.121+.126*h)*(.19+.81*h);
            d.push(0,.187+.5*h,0).yaw(2*PI*j/7+s*.849*f);
            d.push(0,0,radius).yaw(PI).scale(scale);
            Trapper.lion(d,s,ticks,true,0);
            shard(d,edge,LIGHT,0,-.34,0,0,-2.173,0,.642,.207,false);
            d.pop();
            for(int i=0;i<3;i++){
                d.push(0,0,0).yaw(.17+.181*i);
                glint(d,.071*sin(i+ticks*.142),h*(.113+.324*cos(i+j)),radius-.19*i,.139*h,i==0?LIGHT:edge);
                d.pop();
            }
            d.pop();
        }
    }
}
