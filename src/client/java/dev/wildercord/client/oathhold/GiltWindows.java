package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Three rooms at different walking levels. Both pins in the masonry
 * have to be present, even while moving between two loaded chunks. */
enum GiltWindows {
    KEY(-276,270,9,13,10,-4,6,0,0,2,-2),
    DOLPHIN(346,-29,6,16,9,-2,3,0,2,3,0),
    BOOK(-34,-451,6,13,6,0,5,-2,0,5,3);
    private static final GiltWindows[] ALL=values();
    private final int x,z,rx,ry,rz,x1,y1,z1,x2,y2,z2;
    GiltWindows(int x,int z,int rx,int ry,int rz,int x1,int y1,int z1,int x2,int y2,int z2){
        this.x=x;this.z=z;this.rx=rx;this.ry=ry;this.rz=rz;this.x1=x1;this.y1=y1;this.z1=z1;
        this.x2=x2;this.y2=y2;this.z2=z2;
    }
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        LanternStreet.submit(ctx,mc,home,mat);
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double dx=eye.x-home.getX(),dz=eye.z-home.getZ();
        for(var w:ALL){
            if(abs(dx-w.x)>67 || abs(dz-w.z)>67)continue;
            var at=home.offset(w.x,0,w.z);
            double x=at.getX()+.5,y=at.getY(),z=at.getZ()+.5;
            double dist=eye.distanceToSqr(x,y+5,z);
            if(dist>67*67 || !camera.cullFrustum.isVisible(
                new AABB(x-w.rx,y,z-w.rz,x+w.rx,y+w.ry,z+w.rz)))continue;
            var level=mc.level;
            var a=at.offset(w.x1,w.y1,w.z1);var b=at.offset(w.x2,w.y2,w.z2);
            var pin=Blocks.CHISELED_COPPER.waxed().weathered();
            if(!level.hasChunkAt(a) || !level.hasChunkAt(b) ||
                !level.getBlockState(a).is(pin) || !level.getBlockState(b).is(pin))continue;
            double t=level.getGameTime()-1+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            boolean night=Playbill.night(level.getOverworldClockTime());
            int detail=dist<19*19?2:dist<38*38?1:0;
            int chamber=w==KEY && dist<18*18 && eye.y>y+5.75?ChimneyRooms.room(mc,at):0;
            int carving=w==DOLPHIN?dev.wildercord.world.sites.oathhold.RopeDogs.book(mc.player).carving():0;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.preserveFaces();d.stallLight(night);
                w.show(d,t,detail);
                if(carving!=0)FirstAboard.show(d,carving,detail);
                if(chamber!=0)ChimneyRooms.show(d,t,chamber,dist<10*10?2:0);
            });
            stack.popPose();
        }
    }
    void show(FairPaint d,double t,int k){
        switch(this){
            case KEY->{d.push(0,0,0).yaw(-PI*.5);HotelSign.show(d,t,k);d.pop();}
            case DOLPHIN->BrassDolphin.show(d,t,k);
            case BOOK->{d.push(0,0,.5).yaw(PI*.5);PaperStair.show(d,t,k);d.pop();}
        }
    }
}
