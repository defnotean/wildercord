package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.WatchLights;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The child's invoice over the guild door. The two pennants belong to
 * different watches. Matching the log to either witness lights that crew's
 * lamp here as well as on the water. No client story state of its own. */
final class GuildRelief {
    private GuildRelief(){}
    private static final int CLOTH=0xffedbf, DEEP=0x132954;
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=home.getX()+136.5,y=home.getY(),z=home.getZ()+80;
        if(abs(eye.x-x)>21 || eye.z>z+2 || eye.z<z-36 || eye.y<y || eye.y>y+40 ||
            !camera.cullFrustum.isVisible(new AABB(x-10,y+15,z-2,x+10,y+38,z+2)))return;
        var level=mc.level;
        var wall=home.offset(136,17,80);
        if(!level.hasChunkAt(wall) || !level.getBlockState(wall.south(2)).is(QUARTZ_BRICKS))return;
        // The original quartz wall has room for a shallow carved plaque.
        // New halls have the actual raised mosaic and only need its trim.
        boolean old=!level.getBlockState(wall.north().above(17)).is(OCHRE_FROGLIGHT);
        if(old && (!level.getBlockState(wall.south()).isAir() ||
            !level.getBlockState(wall.south(2).above(16)).is(QUARTZ_BRICKS)))return;
        for(int i=0;i<6;i++){
            var sail=wall.offset(i%2==0?-5:5,i/2*6,0);
            if(!level.hasChunkAt(sail))return;
            if(old){
                if(!level.getBlockState(sail.south()).isAir() ||
                    !level.getBlockState(sail.south(2)).is(QUARTZ_BRICKS))return;
            }else if(!level.getBlockState(sail).is(net.minecraft.tags.BlockTags.WOOL))return;
        }
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z+(old?1.67:0)-eye.z);
        int record=WatchLights.record(mc.player);
        double now=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.faceLight(true);
            d.stallLight(night);
            draw(d,record,now,night,old);
        });
        stack.popPose();
    }

    private static void draw(FairPaint d,int record,double now,boolean night,boolean old){
        if(old){
            d.box(0,24.79,.215,18.42,19.4,.246,DEEP);
            d.box(0,34,.081,18.47,.398,.234,GOLD);
            d.box(0,15.36,.081,18.47,.398,.234,GOLD);
            d.box(0,33.49,-.126,3.701,.796,.43,COPPER);
            d.box(0,32.97,-.126,4.44,.301,.47,GOLD);
            d.box(0,24.8,-.08,.157,16.32,.284,COPPER);
            d.box(0,16.52,-.085,.661,.92,.503,CLOTH);
        }
        int complete=WatchLights.lit(record);
        for(int i=0;i<6;i++){
            int s=i%2==0?-1:1;
            int hue=WatchFleet.GLASS[i];
            d.push(0,16+6*(i/2),0);
            if(old){
                d.box(5*s,.571,.024,5.51,.69,.195,OXIDE);
                d.box(5*s,1.5,.024,6.605,1.079,.191,tone(hue,191));
                d.box(5*s,3.65,.023,.285,4.104,.199,COPPER);
                for(int a=0;a<2;a++){
                    d.box((4-a)*s,3.51-a*.51,.019,.944,2.932-a*.92,.21,hue);
                    d.box((6+a)*s,3.51-a*.51,.019,.94,2.932-a*.92,.21,CLOTH);
                }
            }
            // Five separate rolled blankets in each hold. The bright edge
            // of the binding stays visible from the request boards.
            for(int k=3;k<=7;k++){
                d.box(k*s,1.493,-.109,.834,.752,.22,brighten(hue,(k%2)*42));
                d.box(k*s,1.494,-.236,.115,.747,.051,CLOTH);
                d.box(k*s,1.582,-.249,.836,.071,.056,tone(hue,117));
            }
            d.box(5*s,.853,-.151,5.68,.159,.317,GOLD);
            d.line(2*s,1.96,-.154,5*s,5.612,-.154,.057,GOLD);
            d.line(5*s,5.612,-.154,8*s,1.96,-.154,.057,GOLD);
            d.box(5*s,5.416,-.021,.173,.611,.19,COPPER);
            for(int j=0;j<2;j++){
                if(!WatchLights.met(record,i+1+6*j))continue;
                int direction=j==0?-1:1;
                d.box(5*s+direction*.531,5.466,-.132,1.046,.443,.129,j==0?CLOTH:hue);
            }
            // The ledger mark and lamp can be read independently.
            if(WatchLights.read(record,i))d.box(5*s,.427,-.082,1.296,.288,.182,CLOTH);
            boolean lit=(complete&1<<i)!=0;
            d.push(s*7.88,2.7,-.28);
            d.box(0,-.828,.203,.167,.68,.452,COPPER);
            d.box(0,-.566,0,.964,.145,.744,GOLD);
            d.box(0,.509,0,1.014,.168,.802,COPPER);
            d.box(0,.693,0,.486,.203,.353,GOLD);
            d.box(0,-.027,0,.728,.956,.535,lit?hue:DEEP);
            if(lit){
                d.lit(LightCoordsUtil.FULL_BRIGHT);
                d.box(0,-.032,-.274,.454,.681+.073*sin(now*.13+i),.093,CLOTH);
                d.stallLight(night);
            }
            d.pop();
            d.pop();
        }
    }
}
