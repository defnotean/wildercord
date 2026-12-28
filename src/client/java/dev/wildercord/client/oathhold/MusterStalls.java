package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.Outfit;
import dev.wildercord.world.sites.oathhold.ReedPassage;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Put the badge above eye level and repeat it on the pennants.
 * Attach the smaller fittings to the actual copper counter. */
final class MusterStalls {
    private MusterStalls(){}
    static void sail(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var p=mc.player;
        long since=ReedPassage.launched(p);
        if(since<0)return;
        double age=mc.level.getGameTime()-since+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if(age<0 || age>700 || mc.getCameraEntity()!=p)return;
        var eye=ctx.levelState().cameraRenderState.pos;
        var stack=ctx.poseStack();
        var play=Playbill.watching(p);
        var desk=play==null?null:play.origin().offset(Outfit.WAKE.desk());
        boolean atDesk=desk!=null && desk.closerToCenterThan(p.position(),6);
        // Lift the model out of its cradle on the outbound journey.
        double x=atDesk?desk.getX()+.5-2.139/16-p.getX():0;
        double y=atDesk?desk.getY()+1.013+4.314/16-p.getY():0;
        double z=atDesk?desk.getZ()+.5-p.getZ():0;
        stack.pushPose();
        stack.translate(p.getX()-eye.x,p.getY()-eye.y,p.getZ()-eye.z);
        double bearing=-toRadians(p.getYRot());
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(true);
            passage(d,age,bearing,atDesk,x,y,z);
        });
        stack.popPose();
    }
    static void passage(FairPaint d,double age,double bearing,boolean out,double x0,double y0,double z0){
        double f=out?clamp((age-21)/63.,0.,1.):clamp(age/84.,0.,1.),u=f*f*(3-2*f);
        double bow=PI*u;
        // A small brass tender runs the length of its own wake. The
        // water crests light up one after another as the launch draws near.
        d.push(0,1.123,0).yaw(bearing);
        for(int i=0;i<14;i++){
            double k=(i+.5)/14.,r=sin(k*PI);
            double x=.553-1.106*k;
            int c=k<u?HONEY:Outfit.WAKE.shade;
            d.push(x,.018*cos(age*.127-i*.65),1.207-.217*r).yaw(-.509*cos(k*PI));
            d.box(0,0,0,.056,.014,.024,c);
            d.pop();
        }
        d.pop();
        double across=.553-1.106*u,forward=1.207-.217*sin(bow);
        double tx=cos(bearing)*across+sin(bearing)*forward;
        double tz=cos(bearing)*forward-sin(bearing)*across;
        double ty=1.247+.042*sin(age*.183);
        double v=out?min(1,age/21.):1;
        v=v*v*(3-2*v);
        double turn=IEEEremainder(bearing+PI-.464*cos(bow)-.11,2*PI);
        d.push(x0+(tx-x0)*v,y0+(ty-y0)*v+.421*sin(PI*v),z0+(tz-z0)*v)
            .yaw(.11+turn*v).lean(.079*sin(.17*age)).tip(.054*cos(.164*age))
            .scale(out?.0625-.0385*v:.024*clamp(.08+age/10,0.,1.));
        tender(d,2,age);
        d.pop();
    }
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos city,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.x-city.getX()-136)>92 || abs(eye.z-city.getZ()-37)>76)return;
        for(var g:Outfit.ALL){
            var pos=city.offset(g.desk());
            double x=pos.getX()+.5,y=pos.getY(),z=pos.getZ()+.5;
            double dist=eye.distanceToSqr(x,y+3,z-2);
            if(dist>70*70 || !camera.cullFrustum.isVisible(new AABB(x-6,y,z-7,x+6,y+11,z+2)))continue;
            var l=mc.level;
            var support=pos.offset(-5,0,-2);
            if(!l.hasChunkAt(pos) || !l.hasChunkAt(support) ||
                    !l.getBlockState(pos).is(Blocks.CHISELED_COPPER.waxed().unaffected()) ||
                    !l.getBlockState(support).is(Blocks.POLISHED_TUFF))continue;
            var stack=ctx.poseStack();
            double t=l.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            boolean night=Playbill.night(l.getOverworldClockTime());
            int lod=dist<18*18?2:dist<38*38?1:0;
            boolean away=g==Outfit.WAKE && ReedPassage.launched(mc.player)>=0 &&
                pos.closerToCenterThan(mc.player.position(),6);
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                pitch(d,g,t,lod,away);
            });
            stack.popPose();
        }
    }
    static void pitch(FairPaint d,Outfit g,double t,int lod,boolean away){
        double height=g==Outfit.WAKE?5.631:g==Outfit.ROSE?5.483:6.212;
        for(int s:SIDE){
            // A hanging twist of striped bunting bridges the two corner posts.
            double x=s*4.927,y=5.74;
            for(int i=1;i<=10;i++){
                double u=i*.1;
                double end=s*(4.927-4.239*u);
                double next=yarn(height,u);
                rod(d,BRASS,.066,x,y,-3.671,end,next,-3.671);
                if(lod>0){
                    d.push(.5*(x+end),.5*(y+next),-3.673).tip(.185+.198*sin(u*9+t*.076));
                    shard(d,(i%3==0?g.light:i%2==0?g.dye:g.shade),GOLD,0,-.016,0,.065*s,
                        i%2==0?-.727:-.524,.029,.383,.071,lod==2);
                    d.pop();
                }
                x=end;y=next;
            }
            d.push(4.955*s,4.962,-2.588);
            rod(d,HONEY,.094,0,0,0,0,0,-1.637);
            d.push(0,-.267,-.765).yaw(PI*.5).tip(.061*sin(t*.11+s));
            d.box(0,-.936,0,1.119,1.861,.073,g.shade);
            d.box(0,-.969,.002,.861,1.913,.084,g.dye);
            for(int k:SIDE){
                d.push(0,0,0).yaw(k<0?PI:0);
                d.box(0,-1.612,.054,1.117,.067,.047,HONEY);
                if(lod>0){
                    d.push(0,-.833,.067).scale(.423);
                    crest(d,g,lod-1);
                    d.pop();
                }
                d.pop();
            }
            shard(d,g.shade,GOLD,0,-1.741,0,0,-2.447,.021,1.119,.073,false);
            d.pop();
            d.pop();
        }
        d.push(0,height,-3.723).yaw(PI).tip(.041*sin(t*.134));
        BellClockwork.plate(d,OXIDE,.027,1.365,.357,20);
        BellClockwork.plate(d,g.shade,.13,1.18,.141,20);
        BellClockwork.hoop(d,HONEY,.172,1.261,.113,20);
        if(lod>0)for(int i=0;i<16;i++){
            d.push(0,0,.243).lean(i*PI/8);
            d.box(0,1.205,0,.071,.073,.086,CANDLE);
            d.pop();
        }
        d.push(0,0,.239);
        crest(d,g,lod);
        d.pop();d.pop();
        if(lod==0)return;
        d.push(0,1.013,0).scale(.0625);
        d.box(0,.164,0,45.352,.322,12.483,g.shade);
        for(int s:SIDE)d.box(0,.369,s*5.797,42.381,.179,.621,g.light);
        switch(g){
            case WAKE -> {
                if(away)break;
                d.push(-2.139,4.314,0).yaw(.11).lean(.039*sin(.117*t));
                tender(d,lod,t);
                d.pop();
            }
            case DANDELION -> {
                for(int s:SIDE){
                    d.push(10.473*s,1.102,-.53).lean(.934*s);
                    PackRack.sword(d,.688,s==1?0xb6d9e3:0xf7dfb9,g,lod);
                    d.pop();
                }
                d.push(0,6.847,-3.857).tip(-PI/2+.338).scale(1.5);
                PackRack.shield(d,g,lod);
                d.pop();
            }
            case ROSE -> {
                for(int j=-1;j<=1;j++){
                    d.push(9.023*j,3.038+.195*j,j%2==0?-1.493:1.176).scale(1.483);
                    PackRack.jar(d,g,lod);
                    if(j==0)PackRack.steam(d,t,6.371);
                    else{
                        for(int k:SIDE)shard(d,k==1?CORAL:MOSS,g.light,
                            0,1.111,0,2.127*k,4.197-j*k,-.113,.993,.627,true);
                    }
                    d.pop();
                }
                d.push(-17.136,2.864,0).lean(1.571);
                turn(d,8,SILK,-3.327,1.053,-3.327,2.28,3.4,2.28,3.4,1.053);
                rim(d,0,2.403,.719,.279,g.dye,8);
                d.pop();
            }
        }
        d.pop();
    }
    private static double yarn(double end,double u){return 5.74+(end-5.74)*u-1.078*sin(u*PI);}
    private static void crest(FairPaint d,Outfit g,int lod){
        if(g==Outfit.WAKE){
            for(int s:SIDE){
                rod(d,HONEY,.118,.721*s,-.773,0,-.643*s,.653,0);
                shard(d,SNOWCAP,GOLD,-.31*s,.306,0,-.792*s,.791,0,.354,.113,lod>0);
            }
            stem(d,JADE,.89,5,-.963,-.104,.195,.025,-.37,-.362,.194,.242,
                .339,-.277,.197,.218,.943,.193,.183,.048);
            shard(d,g.light,HONEY,-.41,-.179,.229,.185,.978,.225,.703,.115,false);
        }else{
            int n=g==Outfit.ROSE?6:11;
            for(int k=0;k<n;k++){
                d.push(0,0,0).lean(k*2*PI/n);
                if(g==Outfit.ROSE){
                    oval(d,g.dye,0,.613,.119,.355,.425,.164,6);
                    shard(d,g.light,CORAL,0,.221,.218,.173,.771,.281,.33,.113,false);
                }else{
                    shard(d,k%2==0?SILK:HONEY,BRASS,0,.161,0,-.125,1.022,.152,.317,.113,lod==2);
                }
                d.pop();
            }
            BellClockwork.plate(d,g.light,.351,.366,.212,10);
            BellClockwork.hoop(d,GOLD,.383,.358,.085,10);
        }
    }
    static void tender(FairPaint d,int lod,double t){
        d.box(0,-3.281,0,15.713,1.771,5.386,OXIDE);
        for(int s:SIDE){
            stem(d,OXIDE,1.691,6,-15.342,4.151,s*.293,.37,-12.117,-.136,s*1.91,1.207,
                -7.172,-2.516,s*2.421,1.476,7.121,-2.545,s*2.433,1.528,14.437,.28,s*1.981,1.624,
                18.4,6.949,s*.236,.377);
            bend(d,HONEY,.582,-15,4.121,s*.66,-10,1.844,s*3.151,8.69,1.443,s*3.639,
                15.551,3.124,s*2.221,18.411,6.963,s*.362);
        }
        d.box(0,-.636,0,22.741,1.333,5.397,Outfit.WAKE.shade);
        d.box(-.721,8.622,0,.972,18.473,.813,COPPER);
        d.box(-.721,14.769,0,16.418,.639,.662,GOLD);
        for(int j=0;j<6;j++){
            double v=j/6.,q=(j+1)/6.;
            int ink=j==1 || j==4?SILK:Outfit.WAKE.dye;
            var a=d.pos(-7,14.614-v*10,-.783-2.722*sin(v*PI));
            var b=d.pos(6.144,14.614-v*10,-.783-2.722*sin(v*PI));
            var c=d.pos(6.144,14.614-q*10,-.783-2.722*sin(q*PI));
            var p=d.pos(-7,14.614-q*10,-.783-2.722*sin(q*PI));
            d.panel(a,b,c,p,ink);d.panel(p,c,b,a,ink);
        }
        PackRack.tail(d,Outfit.WAKE,-1,t,17.714,6.77,3.951,.351);
        if(lod==2)for(int s:SIDE){
            rod(d,SILK,.151,-.657,15.147,0,s*12.293,1.737,0);
            for(int i=-2;i<=2;i++)d.box(i*3.339,.111,s*4,.731,1.766,.524,HONEY);
        }
    }
}
