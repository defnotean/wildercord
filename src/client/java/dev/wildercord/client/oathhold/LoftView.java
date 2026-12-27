package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.HighLetters;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.LostMail;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** Per-visitor delivery. There is no client-only target. A real slab on
 * the writing table receives both letters and passenger requests. */
public final class LoftView {
    private LoftView(){}
    private static final Identifier BLANK=Wildercord.id("textures/entity/aura/haze.png");
    private static final int[] SIDES={-1,1};

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        int card=HighLetters.letters(mc.player);
        long spell=HighLetters.flight(mc.player);
        double partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long ticks=level.getGameTime();
        double age=ticks%95200+partial;
        boolean night=Playbill.night(level.getOverworldClockTime());
        var center=play.origin();
        for(var garden:dev.wildercord.world.sites.oathhold.RoofGarden.all()){
            double x=center.getX()+garden.u()+.5,y=center.getY()+garden.base()+1,z=center.getZ()+garden.v()+.5;
            if(eye.distanceToSqr(x,y,z)>59*59)continue;
            var box=center.offset(garden.u(),garden.base(),garden.v());
            if(!camera.cullFrustum.isVisible(new AABB(x-3,y-1,z-2,x+3,y+6,z+2))
                    || !level.hasChunkAt(box) || !level.getBlockState(box).is(Blocks.CHISELED_TUFF_BRICKS)
                    || !level.getBlockState(box.offset(garden.turn(),0,0)).is(Blocks.DYED_TERRACOTTA.yellow()))continue;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(BLANK),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                d.push(0,0,0).yaw(-garden.turn()*PI*.5);
                LaneStock.goods(d,garden.lane(),age);
                RoofPennant.tent(d,garden.lane(),age);
                d.pop();
            });
            stack.popPose();
        }
        for(int k=0;k<LostMail.OFFICES.size();k++){
            final int i=k;
            var q=LostMail.OFFICES.get(i);
            int s=q.turn();
            var box=play.origin().offset(q.boxX(),q.boxY(),q.boxZ());
            double x=box.getX()+.5,y=box.getY(),z=box.getZ()+.5;
            double distance=eye.distanceToSqr(x,y+1,z);
            double elapsed=(spell&31)==i+1?ticks-(spell>>5)+partial:-1;
            boolean sent=elapsed>=0 && elapsed<dev.wildercord.world.sites.oathhold.PostFlight.END;
            if(distance>(sent?2601:729))continue;
            var limits=sent?new AABB(x-12,y-.1,z-11,x+12,y+23,z+11):new AABB(x-1,y-.1,z-1,x+1,y+2.4,z+1);
            if(!camera.cullFrustum.isVisible(limits) || !level.hasChunkAt(box)
                || !level.getBlockState(box).is(Blocks.DARK_OAK_SLAB)
                || !level.getBlockState(box.below()).is(Blocks.GILDED_BLACKSTONE))continue;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            double watch=(1-step(distance,6,22));
            double toward=clampAngle(atan2((x-eye.x)*s,(z-eye.z)*s)+.27);
            boolean seen=(card&1<<i)!=0;
            boolean done=HighLetters.delivered(card,i/4);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(BLANK),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                d.push(0,0,0).yaw(s>0?PI:0);
                coffer(d,seen,done,elapsed);
                d.push(0,.526,0);
                Pigeon.perch(d,i,age,watch,toward,sent?elapsed:-1,seen,done);
                d.pop();d.pop();
            });
            stack.popPose();
        }
    }

    private static double clampAngle(double t){return max(-.91,min(.91,t));}

    private static void coffer(FairPaint d,boolean seen,boolean done,double elapsed){
        int dark=0x321922,plate=0x875031;
        d.box(0,.25,0,1.012,.51,1.012,dark);
        for(int j=0;j<3;j++){
            d.box(0,.09+.163*j,0,1.022,.148,1.022,j==2?plate:j==1?0x593124:0x6f3921);
        }
        d.box(0,.49,0,1.061,.071,1.061,plate);
        for(int s:SIDES)for(int t:SIDES){
            d.box(s*.487,.24,t*.487,.083,.47,.085,OXIDE);
            for(int k=0;k<2;k++){
                d.box(s*.469,.086+.357*k,t*.469,.134,.148,.134,GOLD);
                d.box(s*.466,.086+.357*k,t*.544,.043,.053,.033,CANDLE);
            }
        }
        d.box(0,.275,.531,.474,.209,.057,GOLD);
        d.box(0,.28,.569,.394,.12,.033,0x16101c);
        d.box(0,.332,.586,.362,.023,.027,OXIDE);
        double length=(1-step(elapsed,0,6))*.19;
        if(!seen || elapsed>=0 && elapsed<6)d.box(0,.267,.559+length*.5,.31,.051,length+.11,0xffefc0);
        d.box(0,.223,.614,.087,.073,.038,done?0x2cd18f:seen?CANDLE:0xb9182b);
    }
}
