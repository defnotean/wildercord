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

final class FrontispieceTest {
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
        plan(Frontispiece::archive,41,63,92,1,62);
        plan(Frontispiece::maze,31,51,43,0,50);
    }

    @Test void quillsRemainInsideTheCourtAndTheMainStairRemainsPlayable(){
        var p=new Stonework((x,y,z,state)->{
            assertTrue(x>=0 && x<41 && z>=-8 && z<92);
            if(z<6 || z>29 || x<19 || x>21)return;
            int tread=31-z;
            if(y>=tread && y<tread+3)assertTrue(state.isAir());
        },(x,y,z,state)->assertTrue(x>=0 && x<41 && z>=-8 && z<92));
        Frontispiece.archive(p);
    }

    @Test void pathsDoNotCoverTheGuardsCachesOrSeal(){
        var built=new HashMap<BlockPos,Block>();
        var p=new Stonework((u,v,w,state)->built.put(new BlockPos(u,v,w),state.getBlock()),(u,v,w,state)->{});
        Frontispiece.maze(p);
        for(int[] gate:new int[][]{{8,18},{22,18},{15,28},{4,20},{26,20},{12,39},{18,39},{15,37}})
            for(int y=1;y<=2;y++)assertSame(AIR,built.getOrDefault(new BlockPos(gate[0],y,gate[1]),AIR));
        for(int x=13;x<=17;x++){
            for(int y=1;y<=4;y++)assertFalse(built.containsKey(new BlockPos(x,y,32)));
            for(int y=5;y<=9;y++)assertNotSame(AIR,built.getOrDefault(new BlockPos(x,y,32),AIR));
        }
    }
}
