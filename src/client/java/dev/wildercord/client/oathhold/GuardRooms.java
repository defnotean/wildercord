package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GateQuarters;
import dev.wildercord.client.oathhold.HighBadges.Silk;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Only light the rooms at eye level. Before drawing fine work,
 * look for the cabinet, both lamp sockets and the high keystone.
 * This leaves earlier worlds and partial tower sections alone. */
final class GuardRooms {
    private GuardRooms(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos city,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double dx=eye.x-city.getX(),dz=eye.z-city.getZ(),dy=eye.y-city.getY();
        double along=max(abs(dx),abs(dz));
        if(dy< -3 || dy>46 || min(abs(dx),abs(dz))>59 ||
            min(abs(along-224),abs(along-960))>34)return;
        var level=mc.level;
        double partial=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long clock=level.getOverworldClockTime();
        boolean dark=Playbill.night(clock);
        double t=level.getGameTime()+partial;
        double sky=floorMod(clock,24000)+partial;
        for(var room:GateQuarters.ALL){
            int y=room.height();
            if(dy<y-2 || dy>y+9)continue;
            var origin=city.offset(room.local(0,0,0));
            double x=origin.getX()+.5,z=origin.getZ()+.5;
            double dist=eye.distanceToSqr(x,origin.getY()+2,z);
            if(dist>28*28 || !camera.cullFrustum.isVisible(
                    new AABB(x-9,origin.getY(),z-9,x+9,origin.getY()+7,z+9)))continue;
            var lower=city.offset(room.local(0,0,-8));
            var a=city.offset(room.local(-3,1,-7));
            var b=city.offset(room.local(3,1,-7));
            if(!level.hasChunkAt(lower) || !level.hasChunkAt(a) || !level.hasChunkAt(b)
                || !level.getBlockState(lower).is(room.backing())
                || !level.getBlockState(lower.above(5)).is(Blocks.CHISELED_QUARTZ_BLOCK)
                || !level.getBlockState(a).is(Blocks.OCHRE_FROGLIGHT)
                || !level.getBlockState(b).is(Blocks.OCHRE_FROGLIGHT))continue;
            int lod=dist<11*11?2:dist<18*18?1:0;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,origin.getY()-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.push(0,0,0).yaw(room.angle());
                draw(d,room,t,sky,dark,lod);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void draw(FairPaint d,GateQuarters q,double t,double sky,boolean dark,int lod){
        var m=HighBadges.livery(q.gate().face());
        d.preserveFaces();
        WatchCabinet.lamplight(d,dark);
        int rug=q.archive()?m.dye():q.gate().outer()?0x572840:0x113663;
        switch(q.floor()){
            case 0 -> WatchOffice.draw(d,q,m,rug,t,sky,dark,lod);
            case 1 -> WatchKitchen.draw(d,q,m,rug,t,dark,lod);
            case 2 -> WatchArms.draw(d,q,m,rug,t,dark,lod);
            case 3 -> Portcullis.draw(d,q,m,rug,t,dark,lod);
            case 4 -> WatchGlass.draw(d,q,m,rug,t,sky,dark,lod);
            default -> throw new IllegalArgumentException();
        }
    }

    /** A worsted runner with a doubled Greek key woven into the edge.
     * Work flat so the old floor and all its thresholds still work. */
    static void rug(FairPaint d,double x,double z,double w,double length,int cloth,int lod){
        d.push(x,.012,z);
        d.patch(0,0,0,w,length,tone(cloth,168));
        d.patch(0,.003,0,w-.109,length-.109,HONEY);
        d.patch(0,.006,0,w-.179,length-.179,tone(cloth,193));
        d.patch(0,.008,0,w-.401,length-.402,BRASS);
        d.patch(0,.011,0,w-.455,length-.456,tone(cloth,172));
        if(lod>0)for(int s:SIDE){
            for(int i=0;i<(int)floor((length-.4)/.38);i++){
                double u=(w*.5-.144)*s,v=.353-length*.5+.38*i;
                d.patch(u,.014,v,.031,.265,HONEY);
                d.patch(u+.03*s,.014,v-.124,.081,.025,HONEY);
                d.patch(u-.028*s,.014,v+.124,.081,.025,HONEY);
            }
            for(int i=0;i<w/.116-1;i++)
                d.patch(-w*.5+.116+i*.116,.001,(length*.5+.031)*s,.072,.091,i%2==0?HONEY:CANDLE);
        }
        d.pop();
    }
}
