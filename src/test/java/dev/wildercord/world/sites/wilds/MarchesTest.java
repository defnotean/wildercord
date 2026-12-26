package dev.wildercord.world.sites.wilds;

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

final class MarchesTest {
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
        for(int[] d:new int[][]{{1,0},{0,1},{-1,0},{0,-1}})
            plan(p->Marches.sunrise(p,d),19,29,19,0,24);
        plan(Marches::iron,25,35,15,0,31);
        plan(Marches::rime,23,34,23,0,31);
        plan(Marches::village,24,24,24,0,22);
        plan(NightRoad::venom,23,39,23,6,34);
        plan(NightRoad::crescent,15,52,15,0,49);
        plan(NightRoad::scarab,21,30,21,0,28);
        plan(p->NightRoad.echo(p,true),17,26,17,0,24);
        plan(p->NightRoad.echo(p,false),17,10,17,0,8);
        plan(p->NightRoad.ember(p,true),19,34,19,0,33);
        plan(p->NightRoad.ember(p,false),19,18,19,0,17);
    }

    @Test void daylightColumnAndSealAreClearOnAllFourOrientations(){
        for(int[] d:new int[][]{{1,0},{0,1},{-1,0},{0,-1}}){
            var drawn=new java.util.HashSet<BlockPos>();
            var p=new Stonework((x,y,z,state)->drawn.add(new BlockPos(x,y,z)),(u,v,w,state)->fail());
            Marches.sunrise(p,d);
            for(int i=5;i<29;i++)assertFalse(drawn.contains(new BlockPos(9+8*d[0],i,9+8*d[1])));
            for(int i=1;i<=3;i++)for(int j=-1;j<=1;j++)
                assertFalse(drawn.contains(new BlockPos(9+6*d[0]+j*d[1],i,9+6*d[1]+j*d[0])));
        }
    }
}
