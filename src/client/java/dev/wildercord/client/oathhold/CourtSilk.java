package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.AudienceHall;
import dev.wildercord.world.sites.oathhold.CourtRoll;
import dev.wildercord.world.sites.oathhold.Petition;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The stone and timber are shared. The braid, lit votives, decision
 * and wax impression reflect only the reader's own progress. */
final class CourtSilk {
    private CourtSilk(){}
    private static final int[] SIDES={-1,1};
    private static final int PARCHMENT=0xffe2ab, INK=0x25223a, SCARLET=0xe03344;

    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier texture,double t,boolean night){
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        if(abs(eye.x-home.getX())>99 || abs(eye.z-home.getZ()+89)>117)return;
        var roll=CourtRoll.of(mc.player);
        var level=mc.level;
        SealOffice.submit(c,mc,home,texture,t,night,roll);
        for(var q:Petition.ALL){
            var block=home.offset(AudienceHall.desk(q),17,q.z);
            double x=block.getX()+.5,y=block.getY()+1,z=block.getZ()+.5;
            double distance=eye.distanceToSqr(x,y+2,z);
            if(distance>82*82 || !cam.cullFrustum.isVisible(new AABB(x-3,y-1,z-3,x+3,y+5,z+3)))continue;
            // Old or partially generated halls have no gilt desk.
            if(!level.getChunkSource().hasChunk(block.getX()>>4,block.getZ()>>4)
                || !level.getBlockState(block).is(Blocks.GILDED_BLACKSTONE))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(texture),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                d.push(0,0,0).yaw(-q.side*PI*.5);
                canopy(d,q,roll,t,distance<23*23?2:distance<44*44?1:0);
                d.pop();
            });
            stack.popPose();
        }
    }

    static void canopy(FairPaint d,Petition q,CourtRoll roll,double t,int detail){
        boolean promised=roll.offered(q),filed=roll.filed(q);
        double wave=t*.052+q.road.slot;
        int dye=q.road.colour;
        var lead=q.road.tokens.get(roll.drill(q)?1:0);
        d.box(0,3.619,-.224,4.03,.078,.09,GOLD);
        for(int s:SIDES){
            boolean lesson=s*q.side<0;
            var school=q.road.tokens.get(lesson?1:0);
            boolean preferred=promised && lead==school,lit=roll.heard(q,lesson);
            double drop=preferred?1.959:promised?1.273:1.683;
            d.push(.869*s,3.58,-.214).scale(1.419);
            HouseCloth.hang(d,school,t,drop,promised && !preferred?144:251,detail,preferred && filed);
            d.pop();
            d.box(1.657*s,3.818,-.224,.048,.36,.055,GOLD);
            d.box(1.692*s,.085,.327,.313,.223,.343,COPPER);
            d.box(1.692*s,.285,.327,.163,.38,.175,PARCHMENT);
            if(lit){
                d.push(1.692*s,.458,.327).lean(.14*cos(wave*4));
                turn(d,5,CANDLE,0,.02,.074,.087,.253+.058*cos(wave*3),0);
                d.pop();
            }
            if(detail>0){
                // Loose cords under the cornice, each fixed to both posts.
                for(int i=0;i<8;i++){
                    double u=i*.125,v=u+.125;
                    rod(d,school.rgb,.044,s*1.95*u,3.986+.48*(u*u-u)*3,.298,
                        s*1.95*v,3.986+.48*(v*v-v)*3,.298);
                }
                for(int i=0;i<3;i++){
                    double a=(i+1)*.25;
                    tassel(d,i%2==0?GOLD:school.rgb,1.95*s*a,3.986+.48*(a*a-a)*3,.302,
                        .27+.079*i,.122*sin(wave+i));
                }
            }
        }
        if(detail==0)return;
        d.push(0,.074,.11).yaw(-.09);
        d.box(0,0,0,1.114,.104,.622,tone(dye,86));
        for(int s:SIDES){
            d.push(0,.103,0).lean(-.119*s);
            d.box(.251*s,0,0,.525,.066,.602,PARCHMENT);
            for(int k=-1;k<=2;k++)d.box(.274*s,.038,k*.092-.05,k==2?.263:.38,.012,.022,INK);
            d.pop();
        }
        d.pop();
        if(promised){
            d.push(.894,.049,.077).yaw(.126).scale(.071);
            CourtTools.object(d,q,t,lead.rgb,detail);
            d.pop();
        }
        if(roll.delivered(q)){
            d.push(-.91,.092,.039).tip(.179);
            d.box(0,0,0,.525,.181,.436,PARCHMENT);
            d.box(0,0,0,.118,.196,.461,SCARLET);
            if(filed)rim(d,.121,.127,.049,.013,GOLD,8);
            d.pop();
        }
        d.push(0,3.71,.364);
        if(filed)sun(d,.31,10);
        else{
            d.lean(PI*.25);
            d.box(0,0,0,.396,.396,.106,GOLD);
            d.box(0,0,0,.27,.27,.143,roll.both(q)?CANDLE:dye);
        }
        d.pop();
    }

    /** A small folded badge, opposite the brass bird. Stay out of the
     * sword's path and soften the trailing ends while a pupil walks. */
    static void badge(FairPaint d,CourtRoll roll,CourtRoll.Host host,double t,double up,double speed,int detail){
        var q=host.petition();
        var seal=q.road.tokens.get(roll.drill(q)?1:0);
        d.push(.236,up*.623,-.194).lean(-.147).tip(-.202*sin(t*.217)*speed).scale(.176);
        d.box(0,.17,0,.41,.427,.194,INK);
        HouseCloth.hang(d,seal,t,1.517,247,detail>0?1:0,roll.filed(q));
        d.pop();
    }
}
