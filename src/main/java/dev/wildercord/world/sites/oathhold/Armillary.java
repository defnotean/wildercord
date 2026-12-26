package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import dev.wildercord.ServerState;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static dev.wildercord.world.sites.oathhold.RoseWalk.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.GOLD;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.MINT;

/** Two precessing brass circles around a quartz axle. The eight stones
 * on the outer circle match the eight colored shutters at ground level. */
final class Armillary {
    private Armillary(){}
    static final int COUNT=52,HEIGHT=Y+9,STEP=8;
    private static final String TAG="wildercord.rose.";
    private static final Map<String,Integer> SLOTS=new HashMap<>();
    private static final Map<BlockDisplay,Integer> LIVE=new HashMap<>();
    static {
        for(int i=0;i<COUNT;i++)SLOTS.put(TAG+i,i);
    }

    static Transformation pose(int i,long tick){
        if(i<0 || i>=COUNT)throw new IllegalArgumentException("glass "+i);
        boolean outer=i<24 || i>=40 && i<48;
        boolean stone=i>=40;
        int n=stone?(outer?8:4):(outer?24:16);
        int slot=i-(stone?(outer?40:48):(outer?0:24));
        float radius=outer?4.72F:3.14F;
        int period=outer?720:480;
        float turn=(float)(Math.TAU*Math.floorMod(tick,period)/period);
        // Positive yaw opposes a nearly horizontal circle's local spin.
        // Compound the rotations so the stones pass above each ray.
        float phase=(float)(slot*Math.TAU/n)-turn;
        var q=new Quaternionf().rotationY(outer?turn:-turn).rotateX(outer?1.28F:-.56F).rotateZ(phase);
        float w=stone?.77F:(float)(2*radius*Math.tan(Math.PI/n))+.052F;
        float h=stone?.87F:.23F;
        float d=stone?.77F:.29F;
        var corner=q.transform(new Vector3f(-w/2,radius-h/2,-d/2));
        return new Transformation(corner,q,new Vector3f(w,h,d),new Quaternionf());
    }

    private static Block mineral(int i){
        if(i>=48)return i%2==0?Blocks.SEA_LANTERN:Blocks.GOLD_BLOCK;
        if(i>=40)return StarGarden.lens(i-40);
        return i<24?GOLD:MINT;
    }

    static void place(OathholdCanvas c){
        if(!c.inClip(X,HEIGHT,Z))return;
        for(int i=0;i<COUNT;i++){
            var orb=EntityTypes.BLOCK_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
            if(orb==null)continue;
            orb.snapTo(c.wx(X)+.5,c.wy(HEIGHT)+.5,c.wz(Z)+.5,0,0);
            orb.addTag(TAG+i);
            orb.setBlockState(mineral(i).defaultBlockState());
            orb.setBrightnessOverride(new net.minecraft.util.Brightness(i>=40?15:12,15));
            orb.setViewRange(1.88F);
            orb.setTransformation(pose(i,0));
            c.level().addFreshEntity(orb);
        }
    }

    static void init(){
        ServerState.resetOnStop(LIVE);
        ServerEntityEvents.ENTITY_LOAD.register((e,level)->{
            if(!(e instanceof BlockDisplay orb))return;
            for(String tag:orb.entityTags()){
                var slot=SLOTS.get(tag);
                if(slot==null)continue;
                LIVE.put(orb,slot);
                orb.setTransformationInterpolationDuration(0);
                orb.setTransformation(pose(slot,level.getGameTime()));
                break;
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((e,level)->{
            if(e instanceof BlockDisplay orb && !LIVE.isEmpty())LIVE.remove(orb);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(LIVE.isEmpty() || server.getTickCount()%STEP!=0)return;
            BlockPos last=null;
            boolean near=false;
            for(var entry:LIVE.entrySet()){
                var orb=entry.getKey();
                if(orb.isRemoved())continue;
                if(!orb.blockPosition().equals(last)){
                    last=orb.blockPosition();
                    near=false;
                    for(var p:orb.level().players())if(last.closerToCenterThan(p.position(),96)){near=true;break;}
                }
                if(!near)continue;
                orb.setTransformationInterpolationDuration(STEP);
                orb.setTransformationInterpolationDelay(0);
                orb.setTransformation(pose(entry.getValue(),orb.level().getGameTime()+STEP));
            }
        });
    }
}
