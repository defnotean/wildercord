package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GamesRoad;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** One pass per approach. The sea lantern inside the arch is the
 * district marker. Don't paint a street on top of a pre-games city. */
final class ChampionsShow {
    private ChampionsShow(){}
    private static final GamesRoad[] ROADS=GamesRoad.values();
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier paint){
        var camera=c.levelState().cameraRenderState;
        var eye=camera.pos;
        var level=mc.level;
        double x=home.getX()+ORIGIN+.5,y=home.getY();
        if(abs(eye.x-x)>164 || abs(eye.y-y)>149 || abs(eye.z-home.getZ())>213)return;
        for(var r:ROADS){
            double z=home.getZ()+r.z(0)+.5;
            if(!camera.cullFrustum.isVisible(new AABB(x-42,y,z-19,x+57,y+29,z+19)))continue;
            double dist=eye.distanceToSqr(x,y+11,z);
            if(dist>155*155)continue;
            var crown=home.offset(ORIGIN,18,r.z(0));
            if(!level.hasChunkAt(crown) || !level.getBlockState(crown).is(Blocks.SEA_LANTERN))continue;
            boolean dark=Playbill.night(level.getOverworldClockTime());
            double time=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            boolean arch=camera.cullFrustum.isVisible(new AABB(x-5,y+3,z-19,x+5,y+27,z+19));
            boolean fine=dist<72*72;
            double u=r.side*(eye.z-z),v=-r.side*(eye.x-x);
            int stock=0;
            for(int i=0;i<8;i++){
                var box=r.row().get(i);
                var key=home.offset(r.x(box.v()),1,r.z(6*box.bank()));
                if(abs(v-box.v())<37 && abs(u-8*box.bank())<30 && abs(eye.y-y)<23 &&
                    camera.cullFrustum.isVisible(new AABB(key).inflate(5,12,6)) && level.hasChunkAt(key)
                    && level.getBlockState(key).is(box.trade()==Trade.DRUM?Blocks.NOTE_BLOCK:Blocks.BARREL))stock|=1<<i;
            }
            int orders=stock;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(paint),(pose,buffer)->{
                var d=new FairPaint(pose,buffer,true);
                d.stallLight(dark);
                d.push(0,0,0).yaw(-r.side*PI*.5);
                if(arch)GoldenBirds.draw(d,r.day(),time,fine,dark);
                if(dist<113*113)TwoColours.street(d,r,time,u,v,dark);
                if(dist<80*80){
                    if(abs(v-16)<41)TwoColours.ring(d,r.day(),time,dark);
                    if(abs(v+16)<41)TwoColours.court(d,r.day(),time);
                    for(int i=0;i<8;i++)if((orders&(1<<i))!=0){
                        var k=r.row().get(i);
                        d.push(8*k.bank(),0,k.v()).yaw(-k.bank()*PI*.5);
                        SupperStalls.shop(d,r.day(),k.trade(),time+13*i,abs(v-k.v())<19 && abs(u-8*k.bank())<18,dark);
                        d.pop();
                    }
                }
                d.pop();
            });
            stack.popPose();
        }
    }
}
