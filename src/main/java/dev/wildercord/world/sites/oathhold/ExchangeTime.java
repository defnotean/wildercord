package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import dev.wildercord.ServerState;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A pair of clocks, one above each door. Only four saved vanilla
 * displays per city, no ticking blocks or edits of generated masonry.
 * The short hand counts from six at game dawn. */
enum ExchangeTime {
    NORTH_HOUR(-1,false), NORTH_MINUTE(-1,true), SOUTH_HOUR(1,false), SOUTH_MINUTE(1,true);

    private static final Map<BlockDisplay,Motion> LIVE=new HashMap<>();
    private static final String TAG="wildercord.exchange.dial.";
    final int side;
    final boolean minute;
    final String mark;

    ExchangeTime(int side,boolean minute){
        this.side=side;
        this.minute=minute;
        mark=TAG+name();
    }

    float rotation(long time){
        long ticks=minute?Math.floorMod(time,1000):Math.floorMod(time,12000)+6000;
        return (float)(-side*2*Math.PI*ticks/(minute?1000:12000));
    }

    Transformation hand(long time){
        float size=minute?.68F:1.28F,reach=minute?9.45F:6.15F;
        var turn=new Quaternionf().rotationZ(rotation(time));
        var base=turn.transform(new Vector3f(-size/2,-1.35F,-.24F));
        return new Transformation(base,turn,new Vector3f(size,reach+1.35F,.48F),new Quaternionf());
    }

    static void place(OathholdCanvas c){
        for(var arm:values()){
            double z=563.5+arm.side*(arm.minute?26.63:25.98);
            if(!c.inClip(0,54,(int)Math.floor(z)))continue;
            var entity=EntityTypes.BLOCK_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
            if(entity==null)continue;
            entity.snapTo(c.wx(0)+.5,c.wy(54)+.5,c.originZ()+z,0,0);
            entity.addTag(arm.mark);
            entity.setBlockState((arm.minute?Blocks.SMOOTH_QUARTZ:Blocks.GOLD_BLOCK).defaultBlockState());
            entity.setViewRange(3);
            entity.setBrightnessOverride(Brightness.FULL_BRIGHT);
            entity.setTransformation(arm.hand(0));
            c.level().addFreshEntity(entity);
        }
    }

    static void init(){
        ServerState.resetOnStop(LIVE);
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(!(entity instanceof BlockDisplay hand) || entity.entityTags().isEmpty())return;
            for(var arm:values())if(entity.entityTags().contains(arm.mark)){
                Motion motion=new Motion(arm);
                LIVE.put(hand,motion);
                motion.move(hand,level.getOverworldClockTime());
                break;
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity,level)->{
            if(entity instanceof BlockDisplay && !LIVE.isEmpty())LIVE.remove(entity);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(LIVE.isEmpty() || server.getTickCount()%10!=0)return;
            for(var e:LIVE.entrySet()){
                var display=e.getKey();
                if(!display.isRemoved())e.getValue().move(display,display.level().getOverworldClockTime());
            }
        });
    }

    private static final class Motion {
        private final ExchangeTime arm;
        private long shown=Long.MIN_VALUE;
        Motion(ExchangeTime arm){this.arm=arm;}
        void move(BlockDisplay panel,long clock){
            if(clock==shown)return;
            boolean walking=shown!=Long.MIN_VALUE && clock>shown && clock-shown<=20;
            panel.setTransformationInterpolationDuration(walking?10:0);
            panel.setTransformationInterpolationDelay(0);
            panel.setTransformation(arm.hand(clock));
            if(arm==SOUTH_HOUR && walking && Math.floorDiv(shown,1000)!=Math.floorDiv(clock,1000)){
                ServerLevel level=(ServerLevel)panel.level();
                level.playSound(null,panel.getX(),panel.getY()-47,panel.getZ(),SoundEvents.BELL_BLOCK,
                    SoundSource.BLOCKS,2.5F,Math.floorMod(clock,6000)<20?.62F:.9F);
            }
            shown=clock;
        }
    }
}
