package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import java.util.HashMap;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

final class ParallaxTest {
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void plan(Consumer<Stonework> draw,int x,int y,int z,int margin,int skyline){
        var built=new HashMap<BlockPos,Block>();
        var p=new Stonework((u,v,w,state)->{
            assertTrue(u>=-margin&&u<x+margin&&v>=0&&v<y&&w>=-margin&&w<z+margin,()->"outside "+u+","+v+","+w);
            built.put(new BlockPos(u,v,w),state.getBlock());
        },(u,v,w,state)->assertTrue(u>=-margin&&u<x+margin&&w>=-margin&&w<z+margin));
        draw.accept(p);
        assertTrue(built.values().stream().distinct().count()>9);
        assertTrue(built.entrySet().stream().anyMatch(e->e.getKey().getY()>=skyline && e.getValue()!=AIR));
    }

    @Test void newSilhouettesStayInsideTheirOwningPieces(){
        plan(Parallax::furnace,42,24,80,0,23);
        plan(Parallax::orrery,42,73,76,0,72);
    }

    @Test void dieClearsTheCausewayAndAllThreeGates(){
        var cells=new HashMap<BlockPos,Block>();
        var p=new Stonework((u,v,w,state)->cells.put(new BlockPos(u,v,w),state.getBlock()),(u,v,w,state)->fail());
        Parallax.furnace(p);
        assertEquals(HONEYCOMB_BLOCK,cells.get(new BlockPos(20,8,0)));
        for(int x=17;x<=23;x++)for(int y=2;y<5;y++)for(int z=0;z<=10;z++)
            assertFalse(cells.containsKey(new BlockPos(x,y,z)));
        for(int x=18;x<=22;x++)for(int y=2;y<=5;y++){
            assertFalse(cells.containsKey(new BlockPos(x,y,36)));
            assertFalse(cells.containsKey(new BlockPos(34,y,x+42)));
        }
    }

    @Test void sightlineFromTheMapStaysOpen(){
        Parallax.orrery(new Stonework((u,v,w,state)->{
            if(w>=60 && Math.abs(u-20)<=1)fail("telescope "+u+","+v+","+w);
            if(w>=47&&v<=13&&Math.hypot(u-20,w-60)<13)fail("star map");
        },(u,v,w,state)->fail()));
    }
}
