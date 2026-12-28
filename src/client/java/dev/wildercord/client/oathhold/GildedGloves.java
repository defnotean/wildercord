package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.client.auraworld.RiverKnight;
import dev.wildercord.client.fx.MagicQuality;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** The salvage windows, two public drawing floors and the short
 * thread that shows which enemy the player can answer in the wild. */
final class GildedGloves {
    private GildedGloves(){}
    static void thread(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var g=SlippingSteel.open(mc.player);
        if(g==null || MagicQuality.bladeTrails==MagicQuality.Trails.OFF)return;
        var who=mc.level.getEntity(g.foe());
        if(who==null || !who.isAlive() || who.isInvisibleTo(mc.player) || mc.player.distanceToSqr(who)>144)return;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double dt=mc.level.getGameTime()-g.began()+partial;
        if(dt<0 || dt>=44)return;
        var camera=ctx.levelState().cameraRenderState;
        var offset=who.getPosition(partial).subtract(camera.pos);
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(offset.x,offset.y+who.getBbHeight()*.678,offset.z);
        double radius=who.getBbWidth()*.55+.29;
        boolean simple=MagicQuality.reducedFlash || MagicQuality.others==MagicQuality.Level.MINIMAL;
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.preserveFaces();
            hitch(d,g.color(),dt,radius,simple);
        });
        stack.popPose();
    }
    static void hitch(FairPaint d,int color,double age,double r,boolean simple){
        double u=span(age,-1,4,37,44);
        int dye=color==SecondHand.RED?0xff5844:HONEY;
        for(int s:SIDE){
            double base=s*PI*.5+age*(simple?.072:.136);
            int count=simple?8:16;
            for(int j=0;j<count;j++){
                double a=base-2.68*j/count;
                double b=base-2.68*(j+1)/count;
                double y=.157*cos(a-age*.13)+.103*sin(a*4);
                double v=.157*cos(b-age*.13)+.103*sin(b*4);
                rod(d,j<2?LIGHT:j%4==0?BRASS:dye,u*(.049-.033*j/count),
                    r*sin(a),y,r*cos(a),r*sin(b),v,r*cos(b));
                if(j==0 && !simple)glint(d,r*sin(a),y,r*cos(a),.132*u,LIGHT);
            }
        }
    }

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double dx=eye.x-home.getX(),dz=eye.z-home.getZ();
        if(abs(eye.y-home.getY())>71)return;
        boolean shop=abs(dx-34)<54 && abs(dz-78)<57;
        boolean slips=abs(dx-RailLesson.X)<65 && abs(abs(dz)-RailLesson.Z)<71;
        if(!slips && !shop)return;
        var world=mc.level;
        var book=FerryKnot.book(mc.player);
        long tick=world.getGameTime()-1;
        float partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=tick+(double)partial;
        var stack=ctx.poseStack();
        boolean night=Playbill.night(world.getOverworldClockTime());
        var style=RenderTypes.entityCutoutCull(mat);
        if(shop){
            var center=home.offset(34,1,78);
            if(!world.hasChunkAt(center) || !world.getBlockState(center.offset(0,0,-2)).is(Blocks.CHISELED_RESIN_BRICKS) ||
                !world.getBlockState(center.offset(0,0,2)).is(Blocks.CHISELED_RESIN_BRICKS))return;
            if(!camera.cullFrustum.isVisible(new AABB(center).inflate(5,11,12)))return;
            double dist=eye.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(center));
            int detail=dist<15*15?2:dist<29*29?1:0;
            stack.pushPose();
            stack.translate(center.getX()+.5-eye.x,center.getY()+.5-eye.y,center.getZ()+.5-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,style,(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.preserveFaces();
                d.stallLight(night);
                d.push(0,0,0).yaw(-PI*.5);
                CurioWindows.show(d,t,book,detail);
                d.pop();
            });
            stack.popPose();
            return;
        }
        boolean quiet=MagicQuality.reducedFlash || MagicQuality.others==MagicQuality.Level.MINIMAL;
        var playing=FerryKnot.round(mc.player);
        for(int s:SIDE){
            var pos=RailLesson.print(home,s);
            double x=pos.getX()+.5,y=pos.getY()+1,z=pos.getZ()+.5;
            double dist=eye.distanceToSqr(x,y+2,z);
            if(dist>62*62 || !camera.cullFrustum.isVisible(new AABB(x-6,y,z-12,x+6,y+9,z+12)) ||
                !world.hasChunkAt(pos) || !world.getBlockState(pos).is(Blocks.CHISELED_COPPER.waxed().weathered()) ||
                !world.getBlockState(pos.offset(0,0,s)).is(Blocks.GOLD_BLOCK))continue;
            var frame=RailLesson.frame(s,tick);
            var here=playing!=null && playing.side()==s && home.equals(playing.home())?playing:null;
            int detail=dist<19*19?2:dist<32*32?1:0;
            float age=frame.age()+partial;
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            stack.scale(s,1,s);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,style,(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.preserveFaces();
                d.stallLight(night);
                Counterweights.draw(d,frame.form(),age,t,here,book,detail,quiet);
            });
            RiverKnight.submit(stack,ctx.submitNodeCollector(),frame.form(),age,detail);
            stack.popPose();
        }
    }
}