package dev.wildercord.world.sites.water;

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

final class TidewaterTest {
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
        plan(Tidewater::nets,27,30,27,0,29);
        plan(Tidewater::launch,11,34,28,0,32);
        plan(Tidewater::kingfisher,19,28,18,0,26);
        plan(Tidewater::ice,17,27,17,0,24);
        plan(Tidewater::ribs,35,42,35,0,39);
        plan(Tidewater::light,13,43,13,0,41);
        plan(Tidewater::kippers,15,27,17,0,25);
        plan(Tidewater::shell,27,31,27,0,28);
    }

    @Test void changingRiverBanksAndDepths(){
        for(int sea=2;sea<=8;sea++){
            assertEquals(sea,WatermillPiece.river(sea));
            int hub=sea+4;
            plan(p->Tidewater.watermill(p,hub),15,29,15,0,26);
        }
        assertEquals(8,WatermillPiece.river(-100));
        assertEquals(8,WatermillPiece.river(30));
        for(int top=15;top<=22;top++){
            final int high=top;
            plan(p->Tidewater.chapel(p,high),17,high+1,17,0,high>=18?high:15);
        }
    }
}
