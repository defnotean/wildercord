package dev.wildercord.world.sites.ocean;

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

final class FleetTest {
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
        plan(Fleet::galleon,46,28,15,0,27);
        for(int h:new int[]{28,39,64}){
            plan(p->Fleet.tower(p,h-9,true),15,h+10,15,0,h+9);
            plan(p->Fleet.tower(p,h-9,false),15,h,15,0,h-1);
        }
        plan(p->Kiln.chimneys(p,p),27,20,27,0,15);
        plan(p->PearlGardens.sanctuary(p,p),49,18,49,0,17);
        plan(Leviathan::seat,65,28,65,0,27);
    }
}
