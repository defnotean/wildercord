package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.FeatherPass;
import dev.wildercord.world.sites.oathhold.FestivalStage;
import dev.wildercord.world.sites.oathhold.SunTroupe;
import org.joml.Vector3f;
import dev.wildercord.world.sites.oathhold.FeatherGame;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** One shared clock, two cooperating bodies. A citizen can stop for
 * conversation without leaving half a suspended lion behind them. */
final class FeatherShow {
    private FeatherShow(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos city,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.z-city.getZ()-268)>63 || abs(eye.x-city.getX())>101)return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var l=mc.level;
        double t=l.getGameTime()+(double)partial;
        for(int side:SIDE){
            boolean west=side<0;
            var at=city.offset(40*side,2,268);
            double x=at.getX()+.5,y=at.getY(),z=at.getZ()+.5,dist=eye.distanceToSqr(x,y+3,z);
            if(dist>61*61 || !camera.cullFrustum.isVisible(new AABB(x-7,y,z-10,x+7,y+13,z+10)))continue;
            var check=city.offset(FestivalStage.copper(west,0));
            if(!l.hasChunkAt(check) || !l.getBlockState(check).is(Blocks.CHISELED_COPPER.waxed().unaffected()))continue;
            int lod=dist<21*21?2:dist<36*36?1:0;
            boolean night=Playbill.night(l.getOverworldClockTime());
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                banners(d,west,t,lod);
            });
            stack.popPose();
            var pair=l.getEntitiesOfClass(OathholdCitizen.class,new AABB(at).inflate(6,2.5,7),
                a->a.performer()!=null && a.performer().west()==west &&
                    (a.performer().kicker() || a.performer().inside()) && a.lighting() && a.isAlive() && !a.isInvisible());
            if(pair.size()!=2)continue;
            var one=pair.getFirst();
            int first=one.performer().id()==FestivalStage.actor(west,0)?0:1;
            var head=pair.get(first).getPosition(partial);
            var last=pair.get(1-first).getPosition(partial);
            var dir=head.subtract(last);
            double gap=dir.horizontalDistance();
            if(west && (gap<1.092 || gap>2.397 || abs(dir.y)>.324))continue;
            stack.pushPose();
            if(west)stack.translate(head.x-eye.x,head.y-eye.y,head.z-eye.z);
            else stack.translate(x-eye.x,y-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                if(west){
                    d.push(0,0,0).yaw(atan2(-dir.x,-dir.z)).scale(.0625);
                    NewYearLion.paint(d,t,gap*16,lod);
                    d.pop();
                }else flight(d,t,lod);
            });
            stack.popPose();
        }
    }

    static void bells(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var p=mc.player;
        long start=FeatherGame.step(p);
        if(start<0 || mc.getCameraEntity()!=p)return;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double dt=p.level().getGameTime()-start+(double)f;
        if(dt<0 || dt>32 || p.isInvisible())return;
        var eye=ctx.levelState().cameraRenderState.pos;
        var foot=p.getPosition(f);
        boolean red=FeatherGame.sun(FeatherGame.flags(p));
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(foot.x-eye.x,foot.y-eye.y,foot.z-eye.z);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            glow(d);
            for(int j=0;j<10;j++){
                double a=dt*.11+j*PI/5;
                double r=.416+.044*dt;
                d.push(r*cos(a),.11+dt*.022+.092*sin(a+dt*.3),r*sin(a))
                    .yaw(-a).tip(.311+.729*sin(.166*dt+a)).scale(.052*span(dt,0,6,19,32));
                cuff(d,red?VERMILION:SKY);
                d.pop();
            }
        });
        stack.popPose();
    }
    static void cuff(FairPaint d,int ink){
        rim(d,2.764,.841,.759,.282,ink,6);
        turn(d,8,HONEY,-.594,1.777,-.281,1.631,1.484,1.251,2.172,.212);
        rim(d,-.463,1.836,.439,.281,GOLD,8);
        oval(d,ink,0,-.824,0,.781,.837,.763,6);
    }

    static void bird(FairPaint d,double t,int detail){
        int n=detail==0?5:8;
        turn(d,n,HONEY,-.531,.351,.114,1.187,1.143,.886,1.465,.497);
        rim(d,.332,1.259,.434,.117,CLARET,n);
        for(int j=0;j<5;j++){
            d.push(0,1.2,0).yaw(j*PI*.4).tip(.227+.186*sin(t*.172+j));
            double h=(j&1)==1?4.113:5.15;
            plume(d,j==2?CORAL:j%2==0?SKY:JADE,SNOWCAP,0,0,0,1.23,h,.711,
                .682,.494,detail>0);
            if(detail>0)d.box(1.004,h*.851,.682,.877,.583,.479,HONEY);
            d.pop();
        }
    }
    static void flight(FairPaint d,double t,int lod){
        var arc=FeatherPass.at(t);
        var p=arc.position().add(-40.5,-2,-268.5);
        var v=arc.velocity();
        double factor=min(1,arc.tick()/5);
        if(lod>0){
            for(int i=1;i<9;i++){
                var q=FeatherPass.at(t-i*.259).position().add(-40.5,-2,-268.5);
                double r=.075-i*.006;
                d.box(q.x,q.y,q.z,r,r,r,i<5?CANDLE:JADE);
            }
        }
        d.push(p.x,p.y,p.z).yaw(atan2(-v.x,-v.z)).tip(.347+factor*.826+v.y*1.893)
            .yaw(.384*t).scale(lod==0?.149:.101);
        bird(d,t,lod);
        d.pop();
        if(arc.tick()<5){
            double u=arc.tick()/5,r=.491*u+.077;
            var a=arc.from().add(-40.5,-2,-268.5);
            for(int j=0;j<7;j++){
                double b=j*2*PI/7;
                d.push(a.x+r*cos(b),a.y+u*.259,a.z+r*sin(b)).lean(PI/4).scale(.061*(1-u));
                d.box(0,0,0,1,1,1.184,j%2==0?HONEY:SNOWCAP);
                d.pop();
            }
        }
    }
    static void banners(FairPaint d,boolean west,double t,int detail){
        int ink=west?CLARET:PEACOCK,edge=west?FIRE:JADE;
        int side=west?-1:1;
        if(west){
            var cue=FestivalStage.next(true,(long)floor(t)-4);
            double ring=span(t,cue.time()-9,cue.time(),cue.time()+1,cue.time()+4);
            d.push(-4,.012,cue.row()).scale(.38+.047*ring);
            rim(d,0,.886,.055,.071,ring>.75?CANDLE:BRASS,10);
            d.pop();
        }
        for(int k:SIDE){
            d.push(2.5*side,3.843,6.755*k);
            // Cloth cutouts and little weights hang over the aprons.
            d.push(0,.658,0).tip(.118*sin(t*.098+k));
            for(int i=-4;i<=4;i++){
                double y=.197*cos(i*PI*.25)-.033*abs(i);
                d.box(.504*i,y+.081,0,.513,1.397,.079,i==0?edge:ink);
                d.box(.504*i,y-.622,0,.522,.101,.093,HONEY);
                if(detail>0){
                    d.box(.505*i,y-.74-.081*cos(t*.155+i),0,.094,.303,.09,i%2==0?HONEY:SILK);
                    d.push(.502*i,y-.119,0).lean(.785);
                    d.box(0,0,0,.181,.181,.096,i%2==0?edge:CANDLE);
                    d.pop();
                }
            }
            d.pop();d.pop();
            if(detail>0)for(int j:SIDE){
                d.push((j<0?0:5)*side,5.849,6.532*k).scale(.254).tip(.123*sin(t*.077+k+j));
                turn(d,8,edge,-2.068,.821,-1.337,1.399,1.31,1.398,2,.821);
                rim(d,-2.13,.937,.293,.122,HONEY,8);
                rim(d,1.891,.937,.293,.122,HONEY,8);
                tassel(d,ink,0,-2.291,0,2.716,.392*cos(t*.261+k));
                d.pop();
            }
            if(detail==0)continue;
            d.push(2.11*side,1.031,7*k).scale(.117);
            if(west){
                d.push(0,3.106,0);
                FeatherPlayers.drum(d,3.137,detail);d.pop();
                if(detail==2)for(int i:SIDE)rod(d,BRASS,.376,-2.318*i,6.237,1.528,3.169*i,5.981,-2.655);
            }else{
                turn(d,9,COPPER,0,2.213,2.784,3.422,2.852,2.769);
                for(int i=-1;i<=1;i++){
                    d.push(i*1.636,1.962,.621*i).lean(-i*.421);
                    bird(d,t+i,1);
                    d.pop();
                }
            }
            d.pop();
        }
    }
}
