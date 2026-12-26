package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import dev.wildercord.ServerState;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The wheel turns around the axle of the mill. Draw all parts about
 * one pivot so a chunk boundary can't cut it in half. Only send changes
 * when the mill has an audience. A saved and reloaded wheel finds its
 * phase again from the world clock. */
final class MillWheel {
    private MillWheel(){}
    private static final String TAG="wildercord.race.";
    static final int X=11,Y=5,Z=-1,COUNT=44,PERIOD=320;
    private static final int STEP=10;
    private record Hub(ServerLevel level,BlockPos pivot,GateRoad side){}
    private static final Map<Hub,Map<Integer,BlockDisplay>> RUNNING=new HashMap<>();

    static Transformation pose(GateRoad side,int i,long tick){
        if(i<0 || i>=COUNT)throw new IllegalArgumentException("wheel part");
        // Local +z points along the axle towards the outer bearing.
        float yaw=(float)Math.atan2(-side.face.getStepZ(),side.face.getStepX());
        float turn=(float)(Math.PI*2*(Math.floorMod(tick,PERIOD)/(double)PERIOD+side.ordinal()*.036));
        boolean spoke=i<8,blade=i>=32;
        float phase=turn+(float)Math.PI*(spoke?(i%4)*.25F:((i-8)%12)/6F);
        var rotation=new Quaternionf().rotationY(yaw).rotateZ(phase);
        float w=spoke?10.68F:blade?.34F:2.94F;
        float h=spoke?.54F:blade?1.48F:.55F;
        float d=blade?4.6F:spoke?.51F:.62F;
        float offset=spoke?0:blade?5.71F:5.14F;
        float z=blade?0:(spoke?i<4:i<20)?-1.8F:1.8F;
        var corner=rotation.transform(new Vector3f(-w/2,offset-h/2,z-d/2));
        return new Transformation(corner,rotation,new Vector3f(w,h,d),new Quaternionf());
    }

    private static Block timber(int i){
        if(i<8)return Blocks.STRIPPED_DARK_OAK_LOG;
        if(i<32)return i%3==0?Blocks.STRIPPED_OAK_LOG:Blocks.STRIPPED_SPRUCE_LOG;
        return Blocks.DARK_OAK_PLANKS;
    }

    static void place(OathholdCanvas c,WillowBank q){
        int x=q.x(X,Z),z=q.z(X,Z);
        if(!c.inClip(x,Y,z))return;
        for(int i=0;i<COUNT;i++){
            var part=EntityTypes.BLOCK_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
            if(part==null)continue;
            part.snapTo(c.wx(x)+.5,c.wy(Y)+.5,c.wz(z)+.5,0,0);
            part.addTag(TAG+q.side().ordinal()+"."+i);
            part.setBlockState(timber(i).defaultBlockState());
            part.setBrightnessOverride(new net.minecraft.util.Brightness(8,15));
            part.setViewRange(2F);
            part.setTransformation(pose(q.side(),i,0));
            c.level().addFreshEntity(part);
        }
    }

    static void init(){
        ServerState.resetOnStop(RUNNING);
        ServerEntityEvents.ENTITY_LOAD.register((e,level)->{
            if(e instanceof BlockDisplay part)track(level,part,true);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,level)->{
            if(e instanceof BlockDisplay part && !RUNNING.isEmpty())track(level,part,false);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(!RUNNING.isEmpty() && server.getTickCount()%STEP==0)RUNNING.forEach(MillWheel::turn);
        });
    }

    private static void track(ServerLevel level,BlockDisplay part,boolean add){
        for(String name:part.entityTags()){
            if(!name.startsWith(TAG))continue;
            for(var r:GateRoad.values())for(int i=0;i<COUNT;i++){
                if(!name.equals(TAG+r.ordinal()+"."+i))continue;
                var key=new Hub(level,part.blockPosition(),r);
                if(add)RUNNING.computeIfAbsent(key,k->new HashMap<>()).put(i,part);
                else {
                    var wheel=RUNNING.get(key);
                    if(wheel!=null && wheel.remove(i,part) && wheel.isEmpty())RUNNING.remove(key);
                }
                return;
            }
        }
    }

    private static void turn(Hub hub,Map<Integer,BlockDisplay> wheel){
        var level=hub.level();
        var p=hub.pivot();
        boolean close=false;
        for(var player:level.players()){
            if(p.closerToCenterThan(player.position(),112)){close=true;break;}
        }
        if(!close)return;
        long t=level.getGameTime();
        for(var link:wheel.entrySet()){
            var part=link.getValue();
            if(part.isRemoved())continue;
            part.setTransformationInterpolationDuration(STEP);
            part.setTransformationInterpolationDelay(0);
            part.setTransformation(pose(hub.side(),link.getKey(),t+STEP));
        }
        level.sendParticles(ParticleTypes.SPLASH,p.getX()+.5,p.getY()-Y+.15,p.getZ()+.5,17,1.18,.24,1.18,.12);
    }
}
