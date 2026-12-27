package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class PilotsTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}


    private void stair(FairDay fair,int x,int y,int z,int n, Direction heading){
        var lot=fair.plan();
        int u=heading.getStepX(),w=heading.getStepZ();
        for(int i=0;i<n;i++)for(int j=-1;j<=1;j++){
            int a=x+u*i+w*j,b=y+i,c=z+w*i-u*j;
            String at=fair+" "+a+","+b+","+c;
            var state=lot.at(a,b,c);
            assertTrue(state!=null && state.getBlock() instanceof StairBlock,at+" "+state);
            assertEquals(heading,state.getValue(StairBlock.FACING),at);
            for(int k=1;k<=2;k++){
                var above=lot.at(a,b+k,c);
                assertTrue(above==null || above.isAir(),at+" "+above);
            }
        }
    }

    private static void checkHull(FairDay f,int threshold){
        var lot=f.plan();
        int held=0;
        for(int x=-21;x<=21;x++)for(int z=-21;z<=21;z++)for(int y=0;y<=42;y++){
            var block=lot.at(x,y,z);
            if(block==null || !block.is(WATER))continue;
            held++;
            for(var d:Direction.values()){
                if(d==Direction.UP)continue;
                var neighbour=lot.at(x+d.getStepX(),y+d.getStepY(),z+d.getStepZ());
                if(neighbour!=null && (neighbour.is(WATER) || neighbour.isSolid()))continue;
                fail(f+" leak "+x+","+y+","+z+" "+d+" "+neighbour);
            }
        }
        System.out.println(f+" holds "+held+" water blocks");
        assertTrue(held>=threshold);
    }

    @Test void bothTanksAreClosed(){
        checkHull(REEF,2000);
        checkHull(FairDay.BELL,470);
    }
    @Test void clearStairs(){
        for(int s:new int[]{-1,1}){
            stair(REEF,s*10,1,19,11,Direction.NORTH);
            stair(REEF,s*16,12,5,11,Direction.NORTH);
            stair(FairDay.BELL,s*11,1,16,6,Direction.NORTH);
        }
        stair(KOI,-12,1,21,8,Direction.NORTH);
        stair(KOI,-4,9,10,10,Direction.EAST);
        for(int j=0;j<12;j++)stair(SHELL,Windward.bend(j),j+1,20-j,1,Direction.NORTH);
    }
    @Test void witnessesAndWindows(){
        for(var fair:new FairDay[]{SHELL,REEF,FairDay.BELL,KOI}){
            var p=fair.plan();
            var b=p.bounds();
            assertTrue(b[0]>=-21 && b[1]>=-21 && b[2]<=21 && b[3]<=21,
                fair+" "+java.util.Arrays.toString(b));
            assertTrue(p.at(0,fair.markerHeight()-1,0).is(fair.markerBlock()));
            for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
                assertNotNull(p.at(s*4,0,t*6));
                for(int j=1;j<=3;j++)for(int k=6;k<=8;k++){
                    var at=p.at(s*4,j,t*k);
                    assertTrue(at==null || at.isAir(),fair+" "+s+","+j+","+k*t+" "+at);
                }
            }
        }
    }
}
