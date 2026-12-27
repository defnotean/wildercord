package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.client.oathhold.SandPaint.Mark;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.BirdsongWalk.label;
import static java.lang.Math.*;

/** Read the same card as the people on the floor. No floating text
 * on a city with no games, no targets or banners in a player's way. */
final class SandWatch {
    private SandWatch(){}
    private static int lane(int gate){return (gate&1)==1?0:gate==0?1:2;}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos origin,Identifier mat){
        var camera=c.levelState().cameraRenderState;
        var mid=origin.offset(SandFighter.X,0,0);
        var eye=camera.pos;
        double x=mid.getX()+.5,y=mid.getY(),z=mid.getZ()+.5;
        if(eye.distanceToSqr(x,y+11,z)>125*125 || !mc.level.hasChunkAt(mid)
                || !mc.level.getBlockState(mid).is(Blocks.GOLD_BLOCK)
                || !camera.cullFrustum.isVisible(new AABB(mid).inflate(56,29,56)))return;
        var live=mc.level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mid).inflate(35,4,35),a->a.fighter()!=null && a.isAlive());
        if(live.isEmpty())return;
        boolean dark=Playbill.night(mc.level.getOverworldClockTime());
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var marks=new Mark[3];
        for(var person:live){
            var card=person.exhibition();
            if(card!=null && marks[card.lane()]==null)marks[card.lane()]=Mark.of(card,t);
        }
        int silk=0,gates=0,circles=0;
        boolean close=eye.distanceToSqr(x,y+7,z)<51*51;
        for(int i=0;i<SandStand.ALL.size();i+=6){
            var p=SandStand.ALL.get(i+5).post();
            var there=origin.offset(p.lx(),22,p.lz());
            if(!mc.level.hasChunkAt(there) || !camera.cullFrustum.isVisible(new AABB(there).inflate(9)))continue;
            silk|=1<<(i/6);
        }
        for(int i=0;i<3;i++)if(marks[i]!=null){
            var place=mid.offset(0,1,SandCard.row(i));
            if(eye.distanceToSqr(x,y,z+SandCard.row(i))<63*63 &&
                camera.cullFrustum.isVisible(new AABB(place).inflate(8,2,8)))circles|=1<<i;
        }
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        for(int i=0;i<4;i++){
            int sx=i==1?-1:i==3?1:0,sz=i==0?-1:i==2?1:0;
            var gate=mid.offset(31*sx,12,31*sz);
            var marker=mid.offset(33*sx,14,33*sz);
            if(!mc.level.hasChunkAt(marker) || !mc.level.getBlockState(marker).is(Blocks.GOLD_BLOCK)
                    || !camera.cullFrustum.isVisible(new AABB(gate).inflate(11,6,11)))continue;
            gates|=1<<i;
            if(!gate.closerToCenterThan(eye,77) || sx*(eye.x-x)+sz*(eye.z-z)>29)continue;
            var mark=marks[lane(i)];
            for(int side=0;side<2;side++){
                int s=side==0?-1:1;
                String name=mark==null?(side==0?"Red corner":"Blue corner"):mark.bout().side(side).name;
                String house=mark==null?(side==0?"Take the lead":"On the reply"):
                    mark.bout().side(side).banner()+"   "+mark.score(side);
                label(c,mc,3.611*s,12.504,-29.981,i*90,name,4.036F,.111F,0xfff2b3);
                label(c,mc,3.611*s,11.498,-29.981,i*90,house,4.049F,.088F,
                    mark!=null && mark.score(side)==2?0xffff57:side==0?0xffc6a9:0x9beffd);
            }
        }
        final int curtains=silk,arches=gates,fields=circles;
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.stallLight(dark);
            for(int i=0;i<3;i++)if((fields&1<<i)!=0)SandPaint.draw(d,marks[i],t,close);
            for(int i=0;i<4;i++)if((arches&1<<i)!=0){
                d.push(0,0,0).yaw(i*PI*.5);
                GallerySilk.score(d,marks[lane(i)],t,close);
                d.pop();
            }
            for(int k=0;k<16;k++)if((curtains&1<<k)!=0){
                var stand=SandStand.ALL.get(k*6+5);
                var f=stand.favourite();
                double cheer=0;
                for(var q:marks)if(q!=null && q.bout().side(f.side())==f)cheer=q.pulse(f.side());
                GallerySilk.standard(d,stand,t,cheer,close);
            }
        });
        stack.popPose();
    }
}
