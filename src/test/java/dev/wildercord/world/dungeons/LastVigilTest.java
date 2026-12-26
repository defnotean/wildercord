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

final class LastVigilTest {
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
        plan(LastVigil::wreath,51,41,59,0,40);
        plan(LastVigil::antlers,49,48,55,0,47);
        plan(LastVigil::mourning,45,48,51,0,47);
    }

    @Test void preserveTheSleepersAndCompleteTheApproach(){
        var built=new HashMap<BlockPos,Block>();
        var p=new Stonework((u,v,w,state)->built.put(new BlockPos(u,v,w),state.getBlock()),(u,v,w,state)->{});
        LastVigil.wreath(p);
        lane(built,25,8,26);
        assertFalse(built.containsKey(new BlockPos(28,9,4)));
        assertSame(OCHRE_FROGLIGHT,built.get(new BlockPos(25,25,9)));
        built.clear();
        LastVigil.antlers(p);
        lane(built,24,8,22);
        assertFalse(built.containsKey(new BlockPos(24,9,26)));
        assertSame(OCHRE_FROGLIGHT,built.get(new BlockPos(24,35,30)));
        built.clear();
        LastVigil.mourning(p);
        lane(built,22,6,28);
        for(int[] pt:BarrowFieldPiece.CANDLES)
            assertFalse(built.containsKey(new BlockPos(pt[0],pt[1],pt[2])));
        assertFalse(built.containsKey(new BlockPos(22,11,28)));
        assertSame(SEA_LANTERN,built.get(new BlockPos(39,20,4)));
    }

    private static void lane(HashMap<BlockPos,Block> built,int x,int floor,int bed){
        for(int z=0;z<=bed;z++)for(int y=floor+1;y<=floor+2;y++)
            assertSame(AIR,built.getOrDefault(new BlockPos(x,y,z),AIR),z+","+y);
        for(int z=bed-1;z<=bed+1;z++)for(int u=x-1;u<=x+1;u++)for(int y=floor+1;y<=floor+4;y++)
            assertSame(AIR,built.getOrDefault(new BlockPos(u,y,z),AIR));
    }
}
