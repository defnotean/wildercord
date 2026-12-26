package dev.wildercord.world.sites.oathhold;

import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShipyardTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    /** A mast top, lantern or dome touching its support only on a
     * diagonal can look like a separate object at water level. */
    static void together(String name,CivicPlan p){
        var bounds=p.bounds();
        var blocks=new HashSet<BlockPos>();
        for(int x=bounds[0];x<=bounds[2];x++)for(int z=bounds[1];z<=bounds[3];z++){
            for(int y=CivicPlan.BASE;y<=CivicPlan.HIGH;y++){
                var block=p.at(x,y,z);
                if(block!=null && !block.isAir())blocks.add(new BlockPos(x,y,z));
            }
        }
        var open=new ArrayDeque<BlockPos>();
        var first=blocks.iterator().next();
        blocks.remove(first);
        open.add(first);
        Direction[] sides=Direction.values();
        while(!open.isEmpty()){
            var b=open.remove();
            for(var side:sides){
                var step=b.relative(side);
                if(blocks.remove(step))open.add(step);
            }
        }
        assertTrue(blocks.isEmpty(),()->name+" has "+blocks.size()+" loose blocks, including "+blocks.iterator().next());
    }

    @Test void ships(){
        for(var f:ShipRegister.values())together(f.name,ImperialFleet.plan(f));
    }

    @Test void lights(){
        for(var t:HarborSignal.values())together(t.title,HarborLights.plan(t));
    }
}
