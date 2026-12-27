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

final class LaundryMorning {
    private LaundryMorning(){}
    static void submit(LevelRenderContext context,Minecraft mc,BlockPos home,Identifier atlas){
        var eye=context.levelState().cameraRenderState;
        double u=eye.pos.x-home.getX(),v=eye.pos.z-home.getZ();
        if(abs(max(abs(u),abs(v))-630)>90)return;
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean evening=Playbill.night(mc.level.getOverworldClockTime());
        int trust=NineLives.trust(mc.player);
        var guest=NineLives.pet(mc.player);
        for(var a:WashLane.ALL){
            double x=home.getX()+a.x()+.5,y=home.getY(),z=home.getZ()+a.z()+.5;
            double dist=eye.pos.distanceToSqr(x,y+4,z);
            if(dist>53*53 || !eye.cullFrustum.isVisible(new AABB(x-7,y+1,z-7,x+7,y+10,z+7)))continue;
            var key=home.offset(a.marker());
            if(!mc.level.hasChunkAt(key) || !mc.level.getBlockState(key).is(Blocks.CUT_COPPER.waxed().unaffected()))continue;
            var pose=context.poseStack();
            int detail=dist<17*17?2:dist<32*32?1:0;
            pose.pushPose();
            pose.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(pose,RenderTypes.entityCutoutCull(atlas),(m,ink)->{
                var d=new FairPaint(m,ink,true);
                d.stallLight(evening);
                d.push(0,0,0).yaw(-a.turn()*PI/2);
                WashLines.show(d,a,t,detail,guest,trust);
                if(detail>0)MarketPacks.shop(d,a,t,detail);
                d.pop();
            });
            if(a.cat() && detail==2){
                var cat=CatInTheBasket.at(a.district().ordinal());
                int s=a.hand();
                double front=(eye.pos.x-x)*a.facing().getStepX()+(eye.pos.z-z)*a.facing().getStepZ();
                boolean ready=NineLives.meal(trust,cat) && cat.low((long)t);
                String word=NineLives.knows(trust,cat)?cat.name:
                    ready?"Supper for "+cat.name:NineLives.meal(trust,cat)?"Wait for "+cat.name:cat.name;
                if(front>4.611)BirdsongWalk.label(context,mc,s*3,1.518,4.602,-a.turn()*90,
                    word,.933F,.017F,ready?0xfffe51:0xfff1c8);
                double side=(eye.pos.x-x)*a.facing().getStepZ()-(eye.pos.z-z)*a.facing().getStepX();
                if(side*s<2.424)BirdsongWalk.label(context,mc,s*4,1.532, -2.396, -90*a.turn()-90*s,
                    word,.897F,.0164F,ready?0xfffe51:0xfff1c8);
            }
            pose.popPose();
        }
    }
}
