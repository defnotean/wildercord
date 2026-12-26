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

final class VigilTest {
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
        for(int i=0;i<3;i++){
            int k=i;
            plan(p->Vigil.monolith(p,k),19,28,19,0,27);
            plan(p->Vigil.standard(p,k),31,32,31,0,31);
        }
        plan(Vigil::fox,11,19,11,0,18);
        plan(Vigil::crossed,41,31,55,0,30);
        plan(Escapement::crypt,27,37,35,0,36);
        plan(Escapement::tower,23,57,23,0,56);
    }

    @Test void relicsAndGatesOwnTheirOwnSpace(){
        for(int i=0;i<3;i++){
            var built=new HashMap<BlockPos,Block>();
            var p=new Stonework((u,v,w,state)->built.put(new BlockPos(u,v,w),state.getBlock()),(u,v,w,state)->{});
            Vigil.monolith(p,i);
            for(int z=6;z<=11;z++)for(int y=1;y<=2;y++)
                assertSame(AIR,built.getOrDefault(new BlockPos(9,y,z),AIR),"draw at "+y+","+z);
            assertFalse(built.containsKey(new BlockPos(9,1,9)));
            built.clear();
            Vigil.standard(p,i);
            for(int y=1;y<=2;y++)assertSame(AIR,built.getOrDefault(new BlockPos(18,y,18),AIR));
            built.clear();
            Vigil.fox(p);
            for(int x:new int[]{4,6})for(int y=1;y<=2;y++)
                assertSame(AIR,built.getOrDefault(new BlockPos(x,y,7),AIR));
            built.clear();
            Vigil.crossed(p);
            for(int x=19;x<=21;x++)for(int z:new int[]{15,24})for(int y=1;y<=3;y++)
                assertSame(AIR,built.getOrDefault(new BlockPos(x,y,z),AIR));
        }
    }
}
