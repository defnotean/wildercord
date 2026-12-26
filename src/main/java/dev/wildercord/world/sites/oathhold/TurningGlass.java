package dev.wildercord.world.sites.oathhold;

import com.mojang.math.Transformation;
import dev.wildercord.ServerState;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.HarborSignal.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Four shutters around a stationary light. One amber face passes on
 * the mole, two pale ones on the north head. Elapsed game ticks
 * drive both drums even in a world where daylight is fixed. */
enum TurningGlass {
    SUN(WEST,0,true), COPPER(WEST,1,false), BRONZE(WEST,2,false), BRASS(WEST,3,false),
    HARE(EAST,0,true), SEA(EAST,1,false), MOON(EAST,2,true), TIDE(EAST,3,false);

    private static final Map<BlockDisplay,TurningGlass> LIVE=new HashMap<>();
    private final String tag="wildercord.beacon."+name();
    final HarborSignal tower;
    final int slot;
    final boolean bright;

    TurningGlass(HarborSignal tower,int slot,boolean bright){
        this.tower=tower;
        this.slot=slot;
        this.bright=bright;
    }

    int period(){return tower==WEST?240:304;}

    Transformation lens(long ticks){
        float angle=(float)((slot*.25+tower.turn*Math.floorMod(ticks,period())/(double)period())*Math.TAU);
        float width=bright?6.5F:6.9F;
        var turn=new Quaternionf().rotationY(angle);
        var base=turn.transform(new Vector3f(-width/2,-3.43F,5.1F));
        return new Transformation(base,turn,new Vector3f(width,7.86F,.52F),new Quaternionf());
    }

    private Block tile(){
        if(bright)return tower==WEST?Blocks.OCHRE_FROGLIGHT:Blocks.SEA_LANTERN;
        return tower==WEST?Blocks.POLISHED_BLACKSTONE_BRICKS:Blocks.DARK_PRISMARINE;
    }

    static void place(OathholdCanvas c,HarborSignal l){
        int y=l.top()+16;
        if(!c.inClip(l.x,y,l.z))return;
        for(var part:values()){
            if(part.tower!=l)continue;
            var panel=EntityTypes.BLOCK_DISPLAY.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
            if(panel==null)continue;
            panel.snapTo(c.wx(l.x)+.5,c.wy(y)+.5,c.wz(l.z)+.5,0,0);
            panel.addTag(part.tag);
            panel.setBlockState(part.tile().defaultBlockState());
            panel.setViewRange(3);
            if(part.bright)panel.setBrightnessOverride(Brightness.FULL_BRIGHT);
            panel.setTransformation(part.lens(0));
            c.level().addFreshEntity(panel);
        }
    }

    static void init(){
        ServerState.resetOnStop(LIVE);
        ServerEntityEvents.ENTITY_LOAD.register((entity,level)->{
            if(!(entity instanceof BlockDisplay panel) || entity.entityTags().isEmpty())return;
            for(var part:values())if(entity.entityTags().contains(part.tag)){
                LIVE.put(panel,part);
                panel.setTransformationInterpolationDuration(0);
                panel.setTransformation(part.lens(level.getGameTime()));
                break;
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity,level)->{
            if(entity instanceof BlockDisplay && !LIVE.isEmpty())LIVE.remove(entity);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if(LIVE.isEmpty() || server.getTickCount()%8!=0)return;
            for(var e:LIVE.entrySet()){
                var panel=e.getKey();
                if(panel.isRemoved())continue;
                panel.setTransformationInterpolationDuration(8);
                panel.setTransformationInterpolationDelay(0);
                panel.setTransformation(e.getValue().lens(panel.level().getGameTime()));
            }
        });
    }
}
