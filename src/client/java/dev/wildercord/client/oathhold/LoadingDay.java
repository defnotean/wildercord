package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;

final class LoadingDay {
    private LoadingDay(){}
    static void submit(LevelRenderContext context,Minecraft mc,BlockPos home,Identifier atlas){
        var eye=context.levelState().cameraRenderState;
        double u=eye.pos.x-home.getX(),v=eye.pos.z-home.getZ();
        if(u<528 || u>750 || abs(v)>196)return;
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean evening=Playbill.night(mc.level.getOverworldClockTime());
        int orders=PilotBook.notes(mc.player);
        long wake=PilotBook.last(mc.player);
        long proof=dev.wildercord.lore.Postbag.record(mc.player);
        for(var a:Manifest.ALL){
            double x=home.getX()+a.x+.5,y=home.getY(),z=home.getZ()+a.pier+.5;
            double dist=eye.pos.distanceToSqr(x,y+4,z+7*a.side);
            if(dist>63*63 || !eye.cullFrustum.isVisible(new AABB(x-11,y-1,z-19,x+11,y+16,z+19)))continue;
            var key=home.offset(a.key());
            if(!mc.level.hasChunkAt(key) || !mc.level.getBlockState(key).is(Blocks.GLAZED_TERRACOTTA.lime()))continue;
            var pose=context.poseStack();
            int detail=dist<21*21?2:dist<37*37?1:0;
            pose.pushPose();
            pose.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(pose,RenderTypes.entityCutoutCull(atlas),(m,ink)->{
                var d=new FairPaint(m,ink,true);
                d.stallLight(evening);
                d.push(0,0,0).yaw(a.side>0?0:PI);
                Lighter.lift(d,a,t,detail,orders,wake);
                station(d,a,t,detail,orders,proof,wake);
                d.pop();
            });
            if(detail>0 && (eye.pos.z-z)*a.side<4.37){
                boolean free=a.paid(orders),sail=a.sent(orders),gold=a.green(t);
                boolean wait=sail && PilotBook.passed(a,wake,t)<38;
                String keyText=free?"Open locker":wait?"Loading":sail?a.proof.earned(proof)?"Collect pay":"Course":gold?"Release":"Wait";
                int yaw=a.side>0?180:0;
                BirdsongWalk.label(context,mc,0,6.523,-3.642,yaw,a.ship,3.621F,.037F,0xffffcb);
                if(detail==2){
                    BirdsongWalk.label(context,mc,0,5.869,-3.628,yaw,sail?a.boss:a.cargo,3.141F,.027F,a.edge);
                    BirdsongWalk.label(context,mc,0,2.556,-4.346,yaw,keyText,.814F,.0137F,gold || sail?0xfff565:0xfff8df);
                }
            }
            pose.popPose();
        }
    }
    static void station(FairPaint d,Manifest a,double t,int detail,int n,long proof,long wake){
        int c=a.paint,g=a.edge,ink=tone(c,86);
        boolean sent=a.sent(n),paid=a.paid(n);
        double age=PilotBook.passed(a,wake,t);
        boolean green=sent?age>38 && a.proof.earned(proof):a.green(t);
        double roll=sent?-min(max(age,0),34)*.213:t*.023;
        for(int s:SIDE){
            rod(d,GOLD,.059,s*1.976,8,4,s*1.634,6.758,4);
            rod(d,COPPER,.046,s*1.644,6.741,4,s*1.264,5.948,4);
            d.push(s*2.927,5.413,5.486).yaw(PI);
            WingShop.gear(d,.794,roll*s,9,COPPER,GOLD,detail);
            d.pop();
            d.push(s*2.833,4.789,5.438).yaw(-s*PI*.5);
            d.box(0,.44,0,1.425,1.483,.239,ink);
            d.box(0,.44,.112,1.368,1.391,.148,g);
            d.box(0,.44,.161,1.29,1.29,.164,c);
            d.push(0,.019,.388).scale(.552);
            Lighter.prow(d,a,detail,t);
            d.pop();d.pop();
        }
        d.push(0,6.516,3.823).yaw(PI);
        WingShop.plate(d,4.34,.952,paid?GOLD:g,ink);
        d.pop();
        d.push(0,5.869,3.818).yaw(PI);
        WingShop.plate(d,3.558,.516,RUSSET,STEEL);
        d.pop();
        d.push(0,2.557,4.49).yaw(PI);
        WingShop.plate(d,.979,.401,green?CANDLE:JADE,LEAD);
        d.pop();
        // The pointer and skiff share exactly the same phase. Even when
        // the water disappears under the lip of the dock the timing reads.
        int colour=green?LIGHT:sent?MOSS:CORAL;
        double pointer=sent?0:a.boat(t)*.349;
        d.box(0,3.174,5,3.589,.213,.326,OXIDE);
        d.box(0,3.229,4.806,1.114,.226,.126,BRASS);
        d.box(0,3.07,4.71,1.061,.072,.089,GOLD);
        for(int s:SIDE){
            d.box(s*1.424,2.624,4.776,.25,.827,.321,BRASS);
            if(detail>0){
                d.push(1.015*s,2.608,4.39);
                WingShop.gear(d,.361,roll*s,7,BRASS,g,1);
                d.pop();
            }
            d.box(.563*s,3.268,4.88,.084,.368,.564,GOLD);
            d.box(1.707*s,3.296,5,.221,.506,.29,COPPER);
        }
        glow(d);
        d.box(pointer,3.306,4.664,.24,.232,.239,colour);
        d.box(pointer,3.491,4.68,.12,.291,.115,colour);
        if(green)for(int s:SIDE){
            d.box(.47*s,2.48,4.419,.054,.944,.161,LIGHT);
            glint(d,.714*s,3.418+.111*cos(t*.31),4.488,.162,GOLD);
        }
        if(detail==0)return;
        if(paid){
            d.push(0,3.773,5).yaw(PI);
            d.box(0,0,0,.701,.669,.557,INDIGO);
            d.box(0,.119,0,.767,.118,.663,JADE);
            d.box(0,.082,.322,.143,.265,.086,CANDLE);d.pop();
        }else if(sent){
            d.push(0,3.913,5).yaw(PI);
            Lighter.prow(d,a,detail,t);d.pop();
        }
    }
}
