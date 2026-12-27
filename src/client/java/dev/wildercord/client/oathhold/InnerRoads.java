package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The stationary markers are part of the new streets. Never put a
 * crew over empty water in a city that predates their landing. */
final class InnerRoads {
    private InnerRoads(){}
    private static boolean installed(Minecraft mc,BlockPos p,Block b){
        return mc.level.hasChunkAt(p) && mc.level.getBlockState(p).is(b);
    }
    private static boolean seen(LevelRenderContext c,double x,double y,double z,double w,double h,double r){
        var camera=c.levelState().cameraRenderState;
        return camera.pos.distanceToSqr(x,y,z)<r*r &&
            camera.cullFrustum.isVisible(new AABB(x-w,y-h,z-w,x+w,y+h,z+w));
    }
    private static void model(LevelRenderContext c,Identifier ink,double x,double y,double z,boolean night,
                              Consumer<FairPaint> draw){
        var a=c.levelState().cameraRenderState.pos;
        var p=c.poseStack();
        p.pushPose();
        p.translate(x-a.x,y-a.y,z-a.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(p,RenderTypes.entityCutout(ink),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            draw.accept(d);
        });
        p.popPose();
    }

    static void street(LevelRenderContext c,Minecraft mc,BlockPos town,Identifier ink,double t,boolean night){
        var a=c.levelState().cameraRenderState.pos;
        double x=town.getX()+.5,y=town.getY(),z=town.getZ()+.5;
        if(a.x<x+746 || a.x>x+1096 || abs(a.z-z)>240)return;
        int n=SoundingBook.log(mc.player);
        long bell=SoundingBook.bell(mc.player);
        for(int s:BOTH){
            double centre=z+84*s;
            var rig=town.offset(s<0?939:938,s<0?11:24,84*s);
            boolean house=installed(mc,rig,Blocks.SEA_LANTERN);
            if(house && s<0 && seen(c,x+939,y+18.5,centre,7,8,163)){
                boolean fine=a.distanceToSqr(x+939,y+18.5,centre)<65*65;
                model(c,ink,x+939,y+18.5,centre,night,d->{
                    d.yaw(-PI/2);
                    GlassSignal.rotate(d,t,fine,night);
                });
            }
            if(house && s>0 && seen(c,x+911,y+9,centre,5,16,163)){
                boolean fine=a.distanceToSqr(x+911,y+8,centre)<55*55;
                model(c,ink,x+911,y,centre,night,d->{
                    d.yaw(-PI/2);
                    DivingBell.lift(d,t,fine,night);
                });
            }
            var key=town.offset(LostSoundings.key(s,false));
            boolean inner=installed(mc,key,LostSoundings.control(s));
            boolean outer=installed(mc,town.offset(LostSoundings.key(s,true)),LostSoundings.control(s));
            if(inner || outer)channel(c,mc,town,ink,t,s,night);
            if(inner)station(c,mc,key,ink,t,s,n,bell,false,night);
            if(outer)station(c,mc,town.offset(LostSoundings.key(s,true)),ink,t,s,n,bell,true,night);
        }
        if(a.y<y+19 && a.x<x+958 && abs(a.z-z)<153){
            for(var f:LostSoundings.FINDS){
                var m=town.offset(f.at());
                double X=m.getX()+.5,Y=m.getY()+1,Z=m.getZ()+.5;
                if(!seen(c,X,Y,Z,2,4,37) || !installed(mc,m,Blocks.PEARLESCENT_FROGLIGHT))continue;
                model(c,ink,X,Y,Z,night,d->TideFlight.pearl(d,t+f.z(),f.side(),(n&f.mask())!=0,night));
            }
        }
    }

    private static void channel(LevelRenderContext c,Minecraft mc,BlockPos town,Identifier ink,double t,int s,boolean night){
        double x=town.getX()+.5,y=town.getY(),z=town.getZ()+.5;
        var a=c.levelState().cameraRenderState.pos;
        var boat=LanternCutter.course(s,t);
        double bx=x+boat.x(),bz=z+boat.z();
        if(seen(c,bx,y+7.5,bz,10,10,142) && mc.level.hasChunkAt(BlockPos.containing(bx,y,bz))){
            boolean close=a.distanceToSqr(bx,y+4,bz)<52*52;
            model(c,ink,bx,y,bz,night,d->{
                d.yaw(boat.yaw());
                LanternCutter.wake(d,t,close);
                d.lean(boat.heel());
                LanternCutter.boat(d,s,t,close,night);
            });
        }
        if(seen(c,x+904,y,z+s*99,24,7,111) && mc.level.hasChunkAt(town.offset(904,0,s*99))){
            boolean close=a.distanceToSqr(x+904,y,z+s*99)<48*48;
            model(c,ink,x+904,y,z+s*99,night,d->TideFlight.play(d,t,s,close,night));
        }
        if(seen(c,x+862,y+12,z+s*83,27,14,105))
            model(c,ink,x+862,y,z+s*83,night,d->TideFlight.birds(d,t,s));
    }

    private static void station(LevelRenderContext c,Minecraft mc,BlockPos p,Identifier ink,double t,int s,
                                int n,long bell,boolean outer,boolean night){
        double x=p.getX()+.5,y=p.getY()+1,z=p.getZ()+.5;
        if(!seen(c,x,y,z,2,3,79))return;
        var a=c.levelState().cameraRenderState.pos;
        double dist=a.distanceToSqr(x,y,z);
        int mark=(s>0?2:0)+(outer?1:0);
        double age=(bell&3)==mark?t-(bell>>2):1000;
        model(c,ink,x,y,z,night,d->{
            d.push(0,0,0).yaw(-PI/2);
            DivingBell.call(d,s,n,age,dist<23*23,night);
            d.pop();
        });
        if(dist>12*12 || abs(a.x-x)<.437)return;
        boolean paid=SoundingBook.settled(n,s);
        int found=SoundingBook.count(n,s);
        String what=paid?"Take air":found==3?"Give back":found>0?found+" of 3":"Dive";
        var pose=c.poseStack();
        pose.pushPose();
        pose.translate(x-a.x,y-a.y,z-a.z);
        BirdsongWalk.label(c,mc,0,-.491,.531,a.x>x?90:-90,what,.841F,.021F,0xfff7bd);
        pose.popPose();
    }

    /** A pocket-sized guide leads the swimmer, then circles the spot.
     * It is never spawned as an entity and only appears in actual water. */
    static void follow(LevelRenderContext c,Minecraft mc,BlockPos town,Identifier ink,double t,boolean night){
        var p=mc.player;
        if(!p.isAlive() || p.isSpectator() || !p.isInWater() && !p.isPassenger())return;
        int n=SoundingBook.log(p);
        var target=SoundingBook.bearing(p);
        int s=1;
        boolean nearby=false;
        if(town!=null && (n&192)!=0){
            var here=p.blockPosition().subtract(town);
            int u=here.getX(),v=here.getZ();
            if(u>=858 && u<=926 && abs(v)>=22 && abs(v)<109 && here.getY()<=2){
                s=v<0?-1:1;
                if((n&LostSoundings.shore(s))!=0 && !SoundingBook.settled(n,s)){
                    var f=SoundingBook.nearest(n,s,here);
                    target=town.offset(f!=null?f.at():SoundingBook.pier(s,here));
                    nearby=true;
                }
            }
        }
        if(target==null)return;
        var at=p.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        double dx=target.getX()+.5-at.x,dz=target.getZ()+.5-at.z;
        double far=hypot(dx,dz);
        double spin=far<3?t*.052:atan2(dx,dz);
        double lead=far<3?1.631:min(far-.5,4.311+.461*sin(t*.047));
        double drift=far<3?0:.571*sin(t*.063);
        double x=at.x+sin(spin)*lead+cos(spin)*drift;
        double z=at.z+cos(spin)*lead-sin(spin)*drift;
        double sy=nearby?Math.clamp((target.getY()+.54-at.y)*.464,-1.126,1.21):-.41;
        double y=at.y+sy+.18*cos(.15*t);
        if(p.isPassenger())y-=.859;
        if(!seen(c,x,y,z,3,2,42))return;
        var centre=BlockPos.containing(x,y,z);
        if(!wet(mc,centre)){
            if(wet(mc,centre.below()))y-=1;
            else if(wet(mc,centre.above()))y+=1;
            else return;
        }
        int side=s;
        model(c,ink,x,y,z,night,d->{
            d.yaw(spin+(far<3?PI*.5:.137*cos(t*.061))).tip(-sy*.179).lean(.166*cos(t*.063));
            d.scale(.249);
            SpottedRay.ray(d,t*1.243,true,night,side);
        });
    }
    private static boolean wet(Minecraft mc,BlockPos p){
        return mc.level.hasChunkAt(p) && mc.level.getFluidState(p).is(FluidTags.WATER) &&
            mc.level.getBlockState(p).getCollisionShape(mc.level,p).isEmpty();
    }
}
