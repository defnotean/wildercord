package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Lane;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Draw stock only on an intact counter, in a loaded street. A lost wall
 * removes its half of the decoration. No chunk tickets or tile entities. */
public final class LaneView {
    private LaneView(){}
    private static final Identifier BLANK=Wildercord.id("textures/entity/aura/haze.png");

    private static boolean present(Level level,BlockPos pos,int side){
        return level.hasChunkAt(pos) && level.getBlockState(pos).is(Blocks.CHISELED_TUFF_BRICKS)
            && level.getBlockState(pos.offset(-side,0,0)).is(Blocks.DYED_TERRACOTTA.yellow());
    }

    private static Lane opposite(Level level,BlockPos origin,Lane l){
        if(l.side()<0)return null;
        for(var other:Lane.block(Lane.center(l.x())+48,Lane.center(l.z()))){
            if(other.side()<0 && abs(l.z()-other.z())<=2 &&
                    present(level,origin.offset(other.x(1),2,other.z()),-1))return other;
        }
        return null;
    }

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var o=play.origin();
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        if(eye.y<o.getY()-32 || eye.y>o.getY()+48)return;
        int cx=Lane.center((int)floor(eye.x)-o.getX());
        int cz=Lane.center((int)floor(eye.z)-o.getZ());
        double time=level.getGameTime()%95200+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        for(int a=cx-48;a<=cx+48;a+=48)for(int b=cz-48;b<=cz+48;b+=48)for(var l:Lane.block(a,b)){
            double x=o.getX()+l.x(1)+.5,y=o.getY()+3,z=o.getZ()+l.z()+.5;
            double dist=eye.distanceToSqr(x,y+2,z);
            if(dist>2304 || (eye.x-x)*l.side() < -6)continue;
            if(!camera.cullFrustum.isVisible(new AABB(x-2.7,y-1,z-5,x+(l.side()>0?8:2.7),y+10,z+5))
                 || !present(level,o.offset(l.x(1),2,l.z()),l.side()))continue;
            var other=opposite(level,o,l);
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(BLANK),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                d.push(0,0,0).yaw(l.side()*PI/2);
                double t=time+(l.x()+l.z())*11;
                if(dist<625)LaneStock.goods(d,l,t);
                LaneSigns.street(d,l,other,t,dist<900);
                d.pop();
            });
            stack.popPose();
        }
    }
}
