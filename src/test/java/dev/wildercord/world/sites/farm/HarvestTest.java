package dev.wildercord.world.sites.farm;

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

final class HarvestTest {
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void plan(Consumer<Stonework> draw,int x,int y,int z,int margin,int skyline){
        var built=new HashMap<BlockPos,Block>();
        var p=new Stonework((u,v,w,state)->{
            assertTrue(u>=-margin&&u<x+margin&&v>=0&&v<y&&w>=-margin&&w<z+margin,()->"outside "+u+","+v+","+w);
            built.put(new BlockPos(u,v,w),state.getBlock());
        },(u,v,w,state)->fail("piles not needed"));
        draw.accept(p);
        assertTrue(built.values().stream().distinct().count()>9);
        assertTrue(built.entrySet().stream().anyMatch(e->e.getKey().getY()>=skyline && e.getValue()!=AIR));
    }

    @Test void newSilhouettesStayInsideTheirOwningPieces(){
        plan(Harvest::windmill,23,28,23,0,26);
        plan(Harvest::apiary,19,26,19,5,24);
        plan(Harvest::herbalist,17,17,17,5,14);
        plan(Harvest::barn,21,27,25,8,26);
        plan(Harvest::fold,27,17,23,0,15);
        plan(Harvest::orchard,25,24,25,0,20);
        plan(Harvest::lastHarvest,23,29,23,0,26);
        plan(Harvest::toadstool,21,26,21,0,22);
    }
}
