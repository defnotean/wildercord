package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FigIslandTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}


    @Test void anIslandInTheMoat(){
        var p=plan();
        var b=p.bounds();
        assertTrue(b[0]>=X-41 && b[1]>=Z-42 && b[2]<=X+41 && b[3]<=Z+37,java.util.Arrays.toString(b));
        assertTrue(p.at(MOOR_X,DECK,MOOR_Z).is(SEA_LANTERN));
        assertTrue(p.at(TREE_X,DECK+1,TREE_Z).is(LODESTONE));
        assertTrue(p.at(MOOR_X-3,DECK+1,MOOR_Z).is(LODESTONE));
        for(int k=1;k<=4;k++){
            assertTrue(p.at(KEEPER_X,DECK+k,KEEPER_Z).isAir());
            assertTrue(p.at(MOOR_X,DECK+k,MOOR_Z).isAir());
        }
        int clear=0,water=0,harvest=0,bulk=0;
        for(int x=b[0];x<=b[2];x++)for(int z=b[1];z<=b[3];z++)for(int y=43;y<=CivicPlan.HIGH;y++){
            var here=p.at(x,y,z);
            if(here==null)continue;
            if(here.isAir()){clear++;continue;}
            bulk++;
            if(here.is(WHEAT) || here.is(CARROTS))harvest++;
            if(here.is(WATER)){
                water++;
                for(var dir:Direction.values()){
                    if(dir==Direction.UP)continue;
                    var near=p.at(x+dir.getStepX(),y+dir.getStepY(),z+dir.getStepZ());
                    String at=x+","+y+","+z+" leak "+dir+" "+near;
                    assertTrue(near!=null && (near.is(WATER) || near.isSolidRender() || near.is(FARMLAND)),at);
                }
            }
        }
        System.out.println(java.util.Arrays.toString(b)+" island "+bulk+" dry clearance "+clear+" fills "+water+" crops "+harvest);
        assertEquals(16,harvest);
        assertTrue(water>195 && bulk>22500);
    }
}
