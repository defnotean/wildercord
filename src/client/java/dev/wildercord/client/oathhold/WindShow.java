package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.FirstLaugh;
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
import static dev.wildercord.world.sites.oathhold.WindStreet.*;


/** Keep both houses on the same wind clock. The lifting tackle,
 * signal bell and two lines can be seen from outside the street. */
public final class WindShow {
    private WindShow(){}
    private static final Identifier TEXTURE=Wildercord.id("textures/entity/aura/haze.png");

    private static void personal(LevelRenderContext context,Minecraft mc,net.minecraft.client.multiplayer.ClientLevel level){
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double time=level.getGameTime()%36000+partial;
        for(var player:level.players()){
            var reel=KitePose.of(player,partial);
            if(reel==null || player.isInvisibleTo(mc.player))continue;
            long flight=FirstLaugh.flight(player);
            double age=level.getGameTime()-abs(flight)+1+partial;
            if(age<0 || age>320)continue;
            var origin=player.getPosition(partial);
            var delta=origin.subtract(eye);
            if(delta.lengthSqr()>64*64 ||
                    !camera.cullFrustum.isVisible(player.getBoundingBox().inflate(5,6,5)))continue;
            double height=2.15+1.186*span(age,0,12,299,320);
            double angle=-toRadians(net.minecraft.util.Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot));
            boolean close=delta.lengthSqr()<27*27;
            boolean dark=Playbill.night(level.getOverworldClockTime());
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(delta.x,delta.y,delta.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(TEXTURE),(pose,ink)->{
                var d=new FairPaint(pose,ink);
                d.stallLight(dark);
                d.push(0,0,0).yaw(angle+PI);
                CarpStreamers.carried(d,time,reel,height,close);
                d.pop();
            });
            stack.popPose();
        }
    }

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || mc.player==null)return;
        personal(context,mc,level);
        if(level.dimension()!=Level.OVERWORLD)return;
        var bill=Playbill.watching(mc.player);
        if(bill==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        boolean station=eye.z<bill.origin().getZ();
        var root=bill.origin().offset(X,0,station?N:S);
        double x=eye.x-root.getX()-.5,y=eye.y-root.getY(),z=eye.z-root.getZ()-.5;
        if(abs(z)>99 || abs(x)>105 || abs(y-16)>77)return;
        if(!camera.cullFrustum.isVisible(new AABB(root).move(-10,21,-3).inflate(18,25,31)))return;
        var main=station?root.offset(-3,12,-16):root.offset(-6,22,-15);
        var other=station?root.offset(-1,28,-19):root.offset(-6,8,-15);
        boolean seen=level.hasChunkAt(main) && level.getBlockState(main).is(Blocks.SEA_LANTERN);
        boolean aux=level.hasChunkAt(other) && level.getBlockState(other).is(Blocks.SEA_LANTERN);
        if(!seen && !aux)return;
        var key=station?root.offset(-7,2,-8):root.offset(3,17,-11);
        boolean handle=level.hasChunkAt(key) && level.getBlockState(key).is(Blocks.LODESTONE);
        double t=level.getGameTime()%36000+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean late=Playbill.night(level.getOverworldClockTime());
        boolean close=abs(z+10)<46 && abs(x+8)<42 && y<44;
        int memory=FirstLaugh.pages(mc.player);
        double age=level.getGameTime()-FirstLaugh.tug(mc.player)+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double pull=age<0?1:step(age,0,39);
        double lift=FirstLaugh.raised(memory)?pull:1-pull;
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(-x,-y,-z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(TEXTURE),(pose,ink)->{
            var d=new FairPaint(pose,ink);
            d.stallLight(late);
            d.push(0,0,0).yaw(-PI/2);
            if(station){
                if(aux)RescueBoat.bell(d,t);
                if(seen){
                    RescueBoat.launch(d,t,close,lift);
                    if(close)RescueBoat.stores(d,t,handle,lift);
                }
            }else{
                if(seen){
                    CarpStreamers.fly(d,t,close);
                    if((memory&FirstLaugh.FLY)!=0)ChalkWings.banner(d,t,age<0 || (memory&FirstLaugh.GIFT)!=0?180:age,
                        (memory&FirstLaugh.JOKE)!=0);
                    if(close)PaperShop.balcony(d,t,handle);
                }
                if(aux && close)PaperShop.stall(d,t);
            }
            d.pop();
        });
        stack.popPose();
    }
}
