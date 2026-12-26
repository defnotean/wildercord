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

final class TollTest {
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
        plan(Toll::shell,42,56,81,0,55);
        plan(Toll::belfry,31,61,70,0,60);
    }

    @Test void bothSwimsAndTheAirPocketsRemainOpen(){
        Toll.shell(new Stonework((x,y,z,state)->{
            if(x>=18&&x<=22&&z<=18&&y>=3&&y<=6)fail("mouth");
            if(x>=19&&x<=21&&y>=7&&y<=8&&(z==9||z==13||z>=16&&z<=18))fail("breath");
            if(y<=8&&Math.hypot(x-20,z-63)<15.5)fail("pit");
        },(x,y,z,state)->{}));
        Toll.belfry(new Stonework((x,y,z,state)->{
            if(x>=14&&x<=16&&z<=14&&y>=3&&y<=5)fail("tunnel");
            if(x>=14&&x<=16&&z>=12&&z<=14&&y>=6&&y<=10)fail("pool");
            if(z>=45 && z<=65 && x>6 && x<24 && y<=12)fail("vigil");
            if(x==15&&z==13&&y==20)fail("old bell");
        },(x,y,z,state)->{}));
    }

    @Test void theBellHasAFlaredRimAndAHollowBore(){
        var cells=new HashMap<BlockPos,Block>();
        Toll.belfry(new Stonework((x,y,z,state)->cells.put(new BlockPos(x,y,z),state.getBlock()),(x,y,z,state)->{}));
        assertTrue(cells.containsKey(new BlockPos(15,30,11)));
        for(int s:new int[]{-1,1}){
            assertTrue(cells.containsKey(new BlockPos(15+6*s,32,11)));
            assertTrue(cells.containsKey(new BlockPos(15+4*s,38,11)));
            for(int y=32;y<=41;y++)assertNull(cells.get(new BlockPos(15+2*s,y,11)));
        }
    }
}
