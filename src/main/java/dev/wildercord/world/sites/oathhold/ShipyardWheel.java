package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import dev.wildercord.ServerState;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.LeverBlock;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Two lever-operated timber cranes. All parts share a hub in the
 * same chunk as the handle. No inventory, physical block changes or
 * moving collision. The actual lever is the saved source of truth. */
final class ShipyardWheel {
    private ShipyardWheel(){}
    private static final String TAG="wildercord.yard.";
    private static final Map<BlockDisplay,Drive> WATCH=new HashMap<>();
    static final int WEST=624,EAST=752,Y=25,Z=232,CONTROL=232;
    static final int COUNT=11,TURNS=22;
    static int direction(int x){return x==WEST?1:-1;}

    static float climb(int step){
        float t=step/(float)TURNS;
        return t*t*(3-2*t);
    }

    static Transformation pose(int i,int dir,int step){
        float u=climb(step);
        if(i<4){
            var turn=new Quaternionf().rotationZ((float)((i*.25+dir*(2.5*u))*Math.PI));
            var start=turn.transform(new Vector3f(-9.22F,-.36F,-.57F));
            return new Transformation(start,turn,new Vector3f(18.44F,.72F,1.14F),new Quaternionf());
        }
        float x=dir*38F,z=8F,h=-4.45F+12*u;
        return switch(i){
            case 4,5 -> box(x+(i==4?-3.75F:3.75F),h+1.14F,z,.33F,15.1F-h,.33F);
            case 6 -> box(x,h,z,13,1.17F,3.1F);
            case 7 -> box(x,h+1,z,11,1.22F,2.34F);
            case 8,9 -> box(x+(i==8?-3.75F:3.75F),h-.17F,z,.67F,2.6F,3.55F);
            case 10 -> box(x,h-.33F,z,9,.35F,4);
            default -> throw new IllegalArgumentException("crane part");
        };
    }

    private static Transformation box(float x,float y,float z,float w,float h,float d){
        return new Transformation(new Vector3f(x-w/2,y,z-d/2),new Quaternionf(),new Vector3f(w,h,d),new Quaternionf());
    }

    private static Block material(int i,int dir){
        return switch(i){
            case 0,2 -> Blocks.STRIPPED_OAK_LOG;
            case 1,3 -> Blocks.STRIPPED_SPRUCE_LOG;
            case 4,5 -> Blocks.DARK_OAK_PLANKS;
            case 6 -> Blocks.STRIPPED_SPRUCE_LOG;
            case 7 -> dir>0?Blocks.OAK_PLANKS:Blocks.CUT_COPPER.waxed().unaffected();
            case 8,9 -> Blocks.IRON_BLOCK;
            default -> Blocks.SPRUCE_PLANKS;
        };
    }

    static void place(OathholdCanvas c){
        for(int x:new int[]{WEST,EAST}){
            if(!c.inClip(x,Y,Z))continue;
            int dir=direction(x);
            for(int i=0;i<COUNT;i++){
                var part=EntityTypes.BLOCK_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
                if(part==null)continue;
                part.snapTo(c.wx(x)+.5,c.wy(Y)+.5,c.wz(Z)+.5,0,0);
                part.addTag(TAG+dir+"."+i);
                part.setBlockState(material(i,dir).defaultBlockState());
                part.setViewRange(3.0F);
                // The anchor sits inside the axle, where sampled light is zero.
                part.setBrightnessOverride(new net.minecraft.util.Brightness(i<4?10:9,15));
                part.setTransformation(pose(i,dir,0));
                c.level().addFreshEntity(part);
            }
        }
    }

    static void init(){
        ServerState.resetOnStop(WATCH);
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(!(entity instanceof BlockDisplay part) || entity.entityTags().isEmpty())return;
            for(var name:entity.entityTags()){
                if(!name.startsWith(TAG))continue;
                for(int dir:new int[]{1,-1})for(int i=0;i<COUNT;i++)if(name.equals(TAG+dir+"."+i)){
                    WATCH.put(part,new Drive(dir,i));
                    return;
                }
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity,level)->{
            if(entity instanceof BlockDisplay && !WATCH.isEmpty())WATCH.remove(entity);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(WATCH.isEmpty() || server.getTickCount()%4!=0)return;
            for(var link:WATCH.entrySet()){
                var part=link.getKey();
                if(!part.isRemoved() && part.level() instanceof ServerLevel level)
                    link.getValue().update(level,part);
            }
        });
    }

    private static final class Drive {
        private final int dir,i;
        private int step=-1;
        Drive(int dir,int i){this.dir=dir;this.i=i;}

        void update(ServerLevel level,BlockDisplay part){
            var lever=part.blockPosition().offset(0,2-Y,CONTROL-Z);
            if(!level.hasChunkAt(lever))return;
            var state=level.getBlockState(lever);
            int target=state.is(Blocks.LEVER) && state.getValue(LeverBlock.POWERED)?TURNS:0;
            if(step==target)return;
            boolean moving=step!=-1;
            step=moving?step+Integer.signum(target-step):target;
            part.setTransformationInterpolationDuration(moving?4:0);
            part.setTransformationInterpolationDelay(0);
            part.setTransformation(pose(i,dir,step));
            if(i==0 && moving && (step%5==0 || step==target)){
                level.playSound(null,lever,step==target?SoundEvents.CHAIN_PLACE:SoundEvents.CHAIN_HIT,
                    SoundSource.BLOCKS,1.2F,.55F+.64F*climb(step));
            }
        }
    }
}
