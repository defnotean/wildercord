package dev.wildercord.client.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WatchFleetTest {
    @Test void doesNotLeadTheHelmsmanPastHome(){
        var home=new BlockPos(-92,173,0);
        for(int i=-64;i<=64;i++){
            var c=new Vec3(-91.5+i*.071,69,.5-i*.095);
            var bird=WatchFleet.perch(c,home);
            var delta=bird.subtract(c);
            assertTrue(delta.horizontalDistance()<=3.4300001);
            assertEquals(0,delta.x*.095+delta.z*.071,1e-10);
            assertTrue(delta.x*i<=0 && delta.z*i>=0);
            if(Math.abs(i)<=28){
                assertEquals(-91.5,bird.x,1e-8);
                assertEquals(.5,bird.z,1e-8);
            }
            if(i==0)assertTrue(delta.y>2.53);
        }
    }
}
