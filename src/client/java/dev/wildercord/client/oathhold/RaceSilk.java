package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.LongRound;
import dev.wildercord.world.sites.oathhold.Wayfarer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.function.Consumer;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Only the carrier sees the winged packet and silk standards.
 * Outside the city, a runner wearing the thread keeps the colours. */
final class RaceSilk {
    private RaceSilk(){}
    private static final int[] TIMES={-1,1};
    private static final int AQUA=0x16eddb;
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var level=mc.level;
        float p=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=level.getGameTime()+p;
        for(var who:level.players()){
            int n=Wayfarer.worn(who);
            if(n==0 || who.isInvisible() || who.isSpectator() || !who.isAlive())continue;
            if(who==mc.player && mc.options.getCameraType().isFirstPerson())continue;
            var point=who.getPosition(p);
            if(point.distanceToSqr(eye.pos)>34*34 || !eye.cullFrustum.isVisible(who.getBoundingBox().inflate(2.3)))continue;
            var vel=who.getPosition(1).subtract(who.getPosition(0));
            double speed=min(1,vel.horizontalDistance()*3.27);
            double dir=speed<.20?-toRadians(Mth.rotLerp(p,who.yBodyRotO,who.yBodyRot)):atan2(vel.x,vel.z);
            draw(c,mat,point.subtract(eye.pos),d->{
                d.push(0,.836,0).yaw(dir);
                tags(d,t+who.getId(),n,speed);
                d.pop();
            });
        }
        var stripe=LongRound.goal(mc.player);
        if(stripe==null || level.dimension()!=Level.OVERWORLD || !stripe.closerToCenterThan(eye.pos,82)
            || !eye.cullFrustum.isVisible(new AABB(stripe).inflate(6))
            || !level.hasChunkAt(stripe) || !level.getBlockState(stripe).is(Blocks.CHISELED_QUARTZ_BLOCK))return;
        boolean across=level.hasChunkAt(stripe.north(3)) && level.getBlockState(stripe.north(3)).is(Blocks.OCHRE_FROGLIGHT);
        draw(c,mat,Vec3.atBottomCenterOf(stripe.above()).subtract(eye.pos),d->{
            d.push(0,0,0).yaw(across?PI/2:0);
            pennants(d,t);
            d.pop();
        });
    }

    private static void draw(LevelRenderContext c,Identifier mat,Vec3 at,Consumer<FairPaint> render){
        var s=c.poseStack();
        s.pushPose();
        s.translate(at.x,at.y,at.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(s,RenderTypes.entityCutout(mat),(pose,ink)->
            render.accept(new FairPaint(pose,ink)));
        s.popPose();
    }
    private static void tags(FairPaint d,double t,int n,double speed){
        for(int s:TIMES){
            int ink=s>0?AQUA:n==7?GOLD:n>=3?0x6181ff:SNOWCAP;
            double x=s*.191,z=-.17,y=0;
            oval(d,GOLD,x,y,z,.062,.055,.057,5);
            for(int i=1;i<=12;i++){
                double q=i/12.;
                double u=s*(.191+.106*q+.125*q*sin(t*.247+3*s-q*5));
                double v=-q*(.583-.317*speed)+q*(.058+.101*speed)*sin(q*8-t*.327+s);
                double w=-.17-q*(.212+1.791*speed);
                beam(d,i==10?CANDLE:ink,(1-q*.65)*.084,.021,x,y,z,u,v,w);
                x=u;y=v;z=w;
            }
            if(speed>.46 && n>=3)for(int i=0;i<4;i++){
                double q=(t*.06+i*.25)%1;
                d.box(x+.06*cos(t*.22+i),y+.052*sin(t*.14+i),z-.63*q,.043*(1-q),.038,.103*(1-q),i==0?CANDLE:ink);
            }
        }
    }
    private static void pennants(FairPaint d,double t){
        for(int s:TIMES){
            d.push(s*3.11,0,0);
            turn(d,8,GOLD,0,.234,.16,.239,.28,.123,.44,.081);
            for(int k:TIMES){
                double x=0,y=.43,z=0;
                int colour=k>0?AQUA:GOLD;
                for(int i=1;i<=18;i++){
                    double q=i/18.;
                    double theta=k*PI*.5+q*5.271-t*.115;
                    double u=q*(.917*s+.561*cos(theta)),v=.43+q*3.25;
                    double w=q*.452*sin(theta);
                    beam(d,i==14?SNOWCAP:colour,.162-q*.081,.068,x,y,z,u,v,w);
                    x=u;y=v;z=w;
                }
                glint(d,x,y,z,.184,colour);
            }
            d.pop();
        }
        d.push(0,3.52+.196*sin(t*.163),0).lean(.08*cos(t*.17));
        d.box(0,0,0,.895,.613,.37,OXIDE);
        d.box(0,0,0,.907,.627,.317,COPPER);
        d.box(0,.001,0,.162,.648,.409,SILK);
        d.box(0,.067,0,.942,.137,.398,SILK);
        for(int s:TIMES){
            d.push(s*.434,.106,0).lean(s*(.282+.231*sin(t*.342)));
            for(int k=0;k<4;k++){
                double h=.812-.26*k;
                plume(d,k==0?AQUA:SNOWCAP,GOLD,0,0,0,s*(.894-.087*k),h,0,.353,s*.361,true);
            }
            d.pop();
            oval(d,CORAL,0,.061,s*.221,.143,.143,.047,8);
        }
        d.pop();
    }
}
