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

final class UnderwatchTest {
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
        for(int h:new int[]{32,36})plan(p->Underwatch.spinner(p,h),45,71,68,0,h+34);
        for(int h:new int[]{36,41})plan(p->Underwatch.coil(p,h),49,81,64,0,h+39);
        for(int h:new int[]{8,17,26})plan(p->Underwatch.wyrm(p,h),41,63,68,0,h+33);
    }

    @Test void descentIsContinuousAndTheWaterRemainsDeep(){
        var built=new HashMap<BlockPos,Block>();
        var p=new Stonework((u,v,w,state)->built.put(new BlockPos(u,v,w),state.getBlock()),(u,v,w,state)->{});
        for(boolean mine:new boolean[]{true,false})for(int top=mine?32:36;top<=(mine?36:41);top++){
            built.clear();
            if(mine)Underwatch.spinner(p,top);
            else Underwatch.coil(p,top);
            int x=mine?22:24,z=mine?7:8;
            for(int h=4;h<top;h++){
                assertSame(LADDER,built.get(new BlockPos(x,h,z-3)));
                assertNotSame(AIR,built.getOrDefault(new BlockPos(x,h,z-4),AIR));
                assertSame(AIR,built.get(new BlockPos(x,h,z-2)));
            }
            for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)for(int h=1;h<=3;h++)
                assertFalse(built.containsKey(new BlockPos(x+a,h,z+b)));
            for(int h=top;h<top+2;h++)for(int b=0;b<z-2;b++)
                assertSame(AIR,built.getOrDefault(new BlockPos(x,h,b),AIR));
        }
    }

    @Test void fullRangeOfGlacierSlopesStaysClear(){
        for(int h=8;h<=26;h++){
            int t=h;
            var p=new Stonework((x,y,z,state)->{
                if(Math.abs(x-20)>1 || z>24)return;
                double ground=t-1+(4-t)*Math.max(0,z-2)/22.0;
                assertTrue(y<ground || y>ground+3 || state.is(AIR),x+","+y+","+z+",top="+t);
            },(u,v,w,state)->{});
            Underwatch.wyrm(p,t);
        }
    }
}
