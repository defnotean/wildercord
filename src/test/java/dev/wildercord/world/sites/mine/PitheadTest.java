package dev.wildercord.world.sites.mine;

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

final class PitheadTest {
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
        plan(p->Pithead.vault(p,42,true),17,68,29,0,66);
        plan(Pithead::lab,21,63,21,0,62);
        plan(Pithead::memorial,11,29,17,0,26);
        plan(Pithead::delve,17,40,26,0,38);
        plan(Pithead::pit,15,29,34,0,27);
        plan(Pithead::claim,25,26,25,0,25);
        plan(Pithead::guild,33,35,27,0,32);
        plan(Pithead::basalt,19,26,21,0,25);
    }

    @Test void oldStartsKeepTheLowVentAndNeverDecorateTheShaft(){
        var positions=new java.util.HashSet<BlockPos>();
        var p=new Stonework((x,y,z,state)->positions.add(new BlockPos(x,y,z)),
            (x,y,z,state)->positions.add(new BlockPos(x,y,z)));
        Pithead.vault(p,70,false);
        assertTrue(positions.isEmpty());
        Pithead.vault(p,70,true);
        for(int i=1;i<=72;i++)assertFalse(positions.contains(new BlockPos(8,i,5)));
        for(int i=1;i<=3;i++)for(int x=7;x<=9;x++)assertFalse(positions.contains(new BlockPos(x,i,13)));
    }
}
