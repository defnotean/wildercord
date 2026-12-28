package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.QuiltFire.*;

class CampfireTest {
    @Test void aViewerCanTellWhereTheLastPatchWasPut(){
        var at=new BlockPos(140,72,-266);
        var q=Vec3.atCenterOf(at);
        assertEquals(0,side(at,q.add(.2,0,1)));
        assertEquals(1,side(at,q.add(2,0,.65)));
        assertEquals(2,side(at,q.add(-1,0,-4)));
        assertEquals(3,side(at,q.add(-1,0,-.5)));
        for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){
            assertEquals(Math.abs(x)<=6 && Math.abs(z)<=6,overlaps(at,at.offset(x,0,z)));
            assertFalse(overlaps(at,at.offset(x,3,z)));
        }
    }
    @Test void doNotUseAnExpiredOrFutureFire(){
        var a=new Spread(null,310,Quilt.MASK,Quilt.MASK,1,0);
        assertTrue(a.cloth().wind());
        assertFalse(a.active(309));
        assertTrue(a.active(310));
        assertFalse(a.offer(310+OPEN-1));
        assertTrue(a.offer(310+OPEN));
        assertFalse(a.offer(311+OPEN));
        assertTrue(a.offer(310+OPEN+20));
        assertTrue(a.active(310+ROLL-1));
        assertFalse(a.active(310+ROLL));
        assertFalse(a.offer(3310+OPEN));
        assertEquals(210,QuiltFire.remaining(REST+45,45));
        assertEquals(0,QuiltFire.remaining(REST+45,43));
        assertEquals(1,QuiltFire.remaining(REST+45,REST+44));
        assertEquals(0,QuiltFire.remaining(REST+45,REST+45));
    }
}
