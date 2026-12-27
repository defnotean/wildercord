package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.Daybreak;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;


/** The signal is common to crews on both ships. Lit windows, the call
 * record and the votive display follow an individual viewer's journey. */
public final class SeaWatch {
    private SeaWatch(){}
    private static final Identifier BLANK=Wildercord.id("textures/entity/aura/haze.png");
    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var bill=Playbill.watching(mc.player);
        boolean night=Playbill.night(level.getOverworldClockTime());
        double now=(double)level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        InnerRoads.follow(context,mc,bill==null?null:bill.origin(),BLANK,now,night);
        if(bill==null)return;
        InnerRoads.street(context,mc,bill.origin(),BLANK,now,night);
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        var o=bill.origin();
        if(eye.x<o.getX()+638 || abs(eye.z-o.getZ())>127)return;
        double t=level.getGameTime()%9090000+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int pages=Daybreak.pages(mc.player);
        double age=level.getGameTime()-Daybreak.wag(mc.player)+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var cushion=o.offset(923,2,4);
        boolean home=!dev.wildercord.pet.RuskBond.onRoad(mc.player);
        boolean dog=level.hasChunkAt(cushion) && level.getBlockState(cushion).is(Blocks.CHISELED_QUARTZ_BLOCK);
        for(int i=0;i<2;i++){
            boolean hall=i==0;
            var mark=hall?o.offset(766,23,0):o.offset(920,7,-7);
            double x=mark.getX()+.5,y=o.getY(),z=o.getZ()+.5;
            double r=eye.distanceToSqr(x,y+(hall?16:5),z);
            var box=hall?new AABB(x-12,y+2,z-27,x+12,y+32,z+27):
                new AABB(x-13,y+2,z-10,x+13,y+12,z+7);
            if(r>(hall?116*116:69*69) || !camera.cullFrustum.isVisible(box)
                    || !level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN))continue;
            double northwest=x-eye.x,across=eye.z-z;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(northwest,y-eye.y,-across);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(BLANK),(pose,ink)->{
                var d=new FairPaint(pose,ink);
                d.stallLight(night);
                if(hall){
                    d.push(0,0,0).yaw(-PI/2);
                    SignalFlags.hall(d,t,pages,northwest,r<56*56);
                    d.pop();
                }else if(across>-8){
                    WakeLights.show(d,t,pages,r<32*32);
                    if(dog && r<32*32)Rusk.sit(d,t,age,(pages&Daybreak.PATCH)!=0,home);
                }
            });
            stack.popPose();
        }
    }
}
