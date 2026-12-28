package dev.wildercord.client.oathhold;

import static dev.wildercord.world.sites.oathhold.SilkRiver.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** The permanent fastenings carry the lights. A visitor in an older
 * world, or one turning the corner before the other bank loads, sees
 * nothing suspended in mid-air. The two pins can cross chunk borders. */
final class LanternStreet {
    private LanternStreet(){}
    private static final int ROPE=0xb01926, RED=0xff4729, DARK=0x63232a, HONEY=0xff8527;

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.z-home.getZ()-Z)>54 || eye.x<home.getX()+WEST-54 || eye.x>home.getX()+WEST+3*PITCH+54)return;
        var level=mc.level;
        var role=dev.wildercord.world.sites.oathhold.Understudy.role(mc.player);
        double t=level.getGameTime()-1+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(int i=0;i<COUNT;i++){
            var at=home.offset(WEST+i*PITCH,0,Z);
            double x=at.getX()+.5,y=at.getY(),z=at.getZ()+.5;
            double dist=eye.distanceToSqr(x,y+4,z);
            if(dist>54*54 || !camera.cullFrustum.isVisible(new AABB(x-8.35,y,z-2.5,x+6.51,y+8.5,z+3.59)))continue;
            var a=at.offset(-3,1,-2);var b=at.above(8);
            var pin=Blocks.CHISELED_COPPER.waxed().weathered();
            if(!level.hasChunkAt(a) || !level.hasChunkAt(b) ||
                !level.getBlockState(a).is(pin) || !level.getBlockState(b).is(pin))continue;
            var stall=home.offset(shop(i),1,-34);
            boolean trading=level.hasChunkAt(stall) && level.getBlockState(stall).is(pin)
                && level.getBlockState(stall.above(3)).is(Blocks.OCHRE_FROGLIGHT);
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            int scene=i,k=dist<13*13?2:dist<25*25?1:0;
            var guest=k==0?null:GuestShadow.pose(mc,scene,role,x,y,z,
                mc.getDeltaTracker().getGameTimeDeltaPartialTick(false),t);
            boolean cue=role.stage() && role.screen()==scene && !mc.player.isSpectator();
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.preserveFaces();
                show(d,scene,t,k,guest);
                if(cue && k>0)GuestShadow.cue(d,scene,t,guest);
                if(trading){
                    d.push(shop(scene)-WEST-PITCH*scene,0,2.5).yaw(PI);
                    PaperGoods.show(d,scene,t,k);
                    d.pop();
                }
            });
            stack.popPose();
        }
    }
    static void show(FairPaint d,int scene,double t,int k){
        show(d,scene,t,k,null);
    }
    static void show(FairPaint d,int scene,double t,int k,GuestShadow.Pose guest){
        glow(d);
        double phase=t+scene*67;
        WillowScreen.show(d,scene,phase,k,guest);
        if(k>0)tiles(d,scene);
        double y=5.421-.203*(scene%2)+.043*sin(.039*phase);
        double sway=sin(phase*.036)*.058;
        double angle=(scene==3?PI-.39:-.537)+sway;
        double z=.33+.057*sin(phase*.045);
        d.push(0,y,z).yaw(angle).lean(.043*sin(phase*.053)).tip(sway);
        FishLantern.shape(d,scene,phase,k);
        var a=d.pos(-.882,.897,0);
        var b=d.pos(.676,.696,0);
        for(int s:new int[]{-1,1}){
            double radius=s<0?.121:.1;
            turnRing(d,s<0?-.882:.676,s<0?.858:.667,0,radius);
        }
        d.pop();
        double s=scene==3?-1:1;
        if(k==0){
            d.thread(a,d.pos(-s*.763,8,0),.034,GOLD);
            d.thread(b,d.pos(s*.613,8,.309),.034,GOLD);
        }else{
            cable(d,a,d.pos(-s*.763,8,0));
            cable(d,b,d.pos(s*.613,8,.309));
        }
        curtain(d,phase,k);
    }
    private static void cable(FairPaint d,Vector3f a,Vector3f b){
        double dx=b.x-a.x,dy=b.y-a.y,dz=b.z-a.z;
        double length=hypot(hypot(dx,dz),dy);
        d.push(a.x,a.y,a.z).yaw(atan2(dx,dz)).tip(atan2(hypot(dx,dz),dy));
        int n=max(3,(int)round(length/.19));
        double pitch=length/n;
        for(int j=0;j<n;j++){
            d.push(0,(j+.5)*pitch,0).yaw(j%2==0?.27:1.843);
            for(int i:new int[]{-1,1}){
                d.box(.051*i,0,0,.031,pitch+.049,.047,GOLD);
                d.box(0,i*(pitch*.5+.019),0,.116,.036,.048,CANDLE);
            }
            d.pop();
        }
        d.pop();
    }
    private static void turnRing(FairPaint d,double x,double y,double z,double r){
        d.push(x,y,z);
        rim(d,0,r,.132,.035,GOLD,9);
        d.pop();
    }
    private static void curtain(FairPaint d,double t,int k){
        // Loose silk cords from the outside pair of rafters. Gold
        // cash coins keep the folds from rolling up in the wind.
        for(int side:new int[]{-1,1}){
            double z=side>0?1.962:-1.102;
            double v=side>0?6.463:6.797;
            double x0=0,y0=7.932;
            for(int dir:new int[]{-1,1}){
                x0=0;y0=7.932;
                for(int i=1;i<=8;i++){
                    double x=i*.75*dir;
                    double y=v+(7.932-v)*pow((8-i)/8.,2);
                    d.line(x0,y0,z,x,y,z,.034,ROPE);
                    if(k>0 && i<8 && i>=3){
                        if(i==5){
                            lantern(d,x,y,z,t+dir*61);
                        }else if(k>1 || i%2==0){
                            d.line(x,y,z,x,y-.225,z,.017,GOLD);
                            d.push(x,y-.269,z).yaw(.73+.462*sin(.059*t+i*side)).tip(PI/2);
                            turn(d,9,GOLD,-.027,.047,-.027,.127,.027,.127,.027,.047,-.027,.047);
                            d.pop();
                        }
                    }
                    x0=x;y0=y;
                }
            }
        }
    }
    private static void lantern(FairPaint d,double x,double y,double z,double t){
        d.push(x,y,z).lean(.098*sin(t*.049));
        turn(d,8,DARK,-.265,.136,-.16,.131,-.151,.042,0,.041);
        turn(d,8,RED,-.783,.158,-.512,.331,-.237,.154);
        turn(d,8,HONEY,-.593,.29,-.519,.348,-.449,.305);
        rim(d,-.753,.181,.06,.033,GOLD,8);
        rim(d,-.246,.171,.073,.023,GOLD,8);
        tassel(d,ROPE,0,-.752,0,.512,.087*sin(t*.085));
        d.pop();
    }
    private static void tiles(FairPaint d,int scene){
        for(int j=scene==0?-5:-6;j<=(scene==3?3:5);j++){
            for(int side:new int[]{1,-1}){
                double z=.5+1.457*side;
                d.patch(j,1.008,z,1,.254,0x27345a);
                d.patch(j,1.012,z+.124*side,1,.038,0xce8738);
                d.push(j,1.012,z).yaw(PI/4);
                d.patch(0,0,0,.159,.159,0xfaba54);
                d.pop();
            }
            if(j%3==0){
                d.push(j,1.009,.5).yaw(PI/4);
                d.patch(0,0,0,.324,.324,0xdc8c38);
                d.patch(0,.003,0,.199,.199,0x334161);
                for(int s:new int[]{-1,1}){
                    d.patch(.231*s,0,0,.076,.074,0xfeb248);
                    d.patch(0,0,.231*s,.074,.076,0xfeb248);
                }
                d.pop();
            }
        }
    }
}
