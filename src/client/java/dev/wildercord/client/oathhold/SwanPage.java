package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SwanLine;
import dev.wildercord.world.sites.oathhold.CrossingBook;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import java.util.ArrayList;
import java.util.function.Consumer;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.SwanRide;
import dev.wildercord.world.sites.oathhold.SwanLine.Car;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.client.oathhold.SwanCoach.*;
import static dev.wildercord.client.oathhold.SwanIron.*;
import static dev.wildercord.client.oathhold.SwanLanding.*;

/** Cull against the loaded track and individual buildings first. Never
 * sample the level from deferred geometry, nor stand a crew on an
 * unbuilt or out-of-range section of the line. */
final class SwanPage {
    private SwanPage(){}
    private static final int[] TILES={-218,-198,-178,-156,-120,-95,-77,-58,58,77,95,120,156,178,198,218};
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier paint){
        var camera=c.levelState().cameraRenderState;
        var eye=camera.pos;
        var level=mc.level;
        double x=home.getX()+X+.5,y=home.getY(),z=home.getZ()+.5;
        double dx=eye.x-x,dy=eye.y-y,dz=eye.z-z;
        if(dx< -161 || dx>172 || abs(dz)>379 || abs(dy)>177)return;
        var fr=camera.cullFrustum;
        if(!fr.isVisible(new AABB(x-11,y,z-227,x+46,y+36,z+227)))return;
        boolean dark=Playbill.night(level.getOverworldClockTime());
        long now=level.getGameTime();
        float part=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double time=now+part,hour=level.getOverworldClockTime()+part;
        int ending=CrossingBook.ink(mc.player)&CrossingBook.ANSWER;
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        SwanRide own=mc.player.getVehicle() instanceof SwanRide chair?chair:null;
        for(int i=0;i<CARS;i++){
            var frame=sample(now-1,part,i);
            double u=frame.x()-X,v=frame.z();
            double dist=eye.distanceToSqr(x+u,y+17,z+v);
            boolean riding=own!=null && own.number()==i;
            if(!riding){
                if(dist>154*154 || !fr.isVisible(new AABB(x+u-9,y+12,z+v-9,x+u+9,y+23,z+v+9)))continue;
                var mark=home.offset(track(frame.from())+1,GUIDEWAY,clamp((int)round(v),-END,END));
                if(!level.hasChunkAt(mark))continue;
                if(!rail(level.getBlockState(mark)))continue;
            }
            Vec3 start=frame.point(home,0,0,0);
            // Network smoothing can put the camera a fraction of a
            // carriage behind the public clock. Keep the floor under
            // the player, including through the interpolated turns.
            double rotation=frame.angle();
            if(riding){
                rotation=-toRadians(own.getYRot(part));
                var pivot=new Car(frame.from(),frame.x(),frame.z(),rotation,frame.run());
                start=own.getPosition(part).add(start.subtract(pivot.seat(home,own.bench())));
            }
            stack.pushPose();
            stack.translate(start.x-x,start.y-y,start.z-z);
            dev.wildercord.client.compat.RenderCompat.rotateDegrees(stack,com.mojang.math.Axis.YP,(float)toDegrees(rotation));
            int number=i;
            double phase=phase(now-1)+part;
            if(riding || dist<85*85)Guests.tram(c,i,time,phase);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(paint),(pose,buffer)->{
                var d=new FairPaint(pose,buffer,true);
                d.stallLight(dark);
                SwanCoach.draw(d,number,frame,phase,riding || dist<67*67,ending);
            });
            stack.popPose();
        }
        var scene=new ArrayList<Consumer<FairPaint>>();
        double high=dx*dx+(dy-24)*(dy-24);
        for(int rib:RIBS){
            double dist=high+(rib-dz)*(rib-dz);
            if(dist>152*152 || !fr.isVisible(new AABB(x-10,y+6,z+rib-2,x+10,y+34,z+rib+2)))continue;
            var at=home.offset(X,28,rib);
            if(!level.hasChunkAt(at) || !level.getBlockState(at).is(Blocks.SEA_LANTERN))continue;
            scene.add(d->{
                d.push(0,0,rib);
                SwanIron.rib(d,dist<49*49,dz>rib?1:-1,dark);
                d.pop();
            });
        }
        for(int at=0;at<12;at++){
            int i=at,s=side(i),v=stop(i).z,u=8*s;
            double dist=eye.distanceToSqr(x+u,y+10,z+v);
            if(dist>80*80 || !fr.isVisible(new AABB(x+u-4,y,z+v-20,x+u+4,y+22,z+v+20)))continue;
            var post=home.offset(platform(i),Y,v);
            if(!level.hasChunkAt(post) || !level.getBlockState(post).is(Blocks.SEA_LANTERN))continue;
            int wait=in(now,i);
            scene.add(d->{
                d.push(u,0,v).yaw(s>0?PI:0);
                upper(d,i,wait,hour,dist<31*31);
                d.yaw(PI/2);
                booth(d,hour,i,wait,dist<31*31);
                d.pop();
            });
        }
        for(int s:SIDE)for(int k:SIDE){
            int wall=s*(k>0?135:s>0?112:105),front=-s*k;
            double distance=eye.distanceToSqr(x+28,y+10,z+wall);
            if((dz-wall)*front<0 || distance>85*85
                    || !fr.isVisible(new AABB(x+22,y+2,z+wall-3,x+34,y+18,z+wall+3)))continue;
            var mark=home.offset(518,10,wall+front);
            if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN))continue;
            scene.add(d->{
                d.push(28,10.053,wall).yaw(front<0?PI:0);
                ship(d,(s>0?2:0)+(k>0?1:0),time,distance<36*36);
                d.pop();
            });
        }

        if(abs(dx)<57 && abs(dy)<53 && abs(dz)<273){
            for(int s:SIDE){
                int u=9*s;
                for(int v:LEMONS){
                    double distance=eye.distanceToSqr(x+u,y+5,z+v);
                    if(distance>39*39 || !fr.isVisible(new AABB(x+u-4,y,z+v-4,x+u+4,y+10,z+v+4)))continue;
                    var mark=home.offset(X+u,3,v);
                    if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.STRIPPED_OAK_LOG))continue;
                    scene.add(d->{
                        d.push(u,0,v).yaw(-s*PI*.5);
                        tree(d,v,distance<22*22);
                        d.pop();
                    });
                }
                for(int v:LAMPS){
                    if(eye.distanceToSqr(x+s*6,y+6,z+v)>32*32
                            || !fr.isVisible(new AABB(x+s*6-3,y+4,z+v-2,x+s*6+3,y+8,z+v+2)))continue;
                    var mark=home.offset(X+s*6,7,v);
                    if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.GOLD_BLOCK))continue;
                    scene.add(d->{
                        d.push(s*6,0,v).yaw(-s*PI*.5);
                        lamp(d,time+v,dark);
                        d.pop();
                    });
                }
            }
            for(int v:CARTS){
                int s=cartSide(v),u=9*s;
                double dist=eye.distanceToSqr(x+u,y+3,z+v);
                if(dist>48*48 || !fr.isVisible(new AABB(x+u-4,y,z+v-3,x+u+4,y+7,z+v+3)))continue;
                var mark=home.offset(X+u,1,v);
                if(!level.hasChunkAt(mark) || !truck(level.getBlockState(mark)))continue;
                scene.add(d->{
                    d.push(u,0,v).yaw(-s*PI*.5);
                    cart(d,v,dist<23*23);
                    d.pop();
                });
            }
            for(int v:TILES){
                double dist=eye.distanceToSqr(x,y+1,z+v);
                if(dist>44*44 || !fr.isVisible(new AABB(x-5,y,z+v-5,x+5,y+2,z+v+5)))continue;
                var mark=home.offset(X-3,GUIDEWAY,clamp(v,-END,END));
                if(!level.hasChunkAt(mark) || !rail(level.getBlockState(mark)))continue;
                scene.add(d->{
                    d.push(0,1,v);
                    pavement(d,abs(v)==120?3.722:2.31,dist<25*25);
                    d.pop();
                });
            }
        }
        if(!scene.isEmpty())c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(paint),(pose,buffer)->{
            var d=new FairPaint(pose,buffer,true);
            d.stallLight(dark);
            for(var item:scene)item.accept(d);
        });
        stack.popPose();
    }
}
