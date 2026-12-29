package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuardDetailTest {
    @Test void neverReadThroughRockOrFollowATrailForever(){
        assertTrue(GuardDetail.within(114,39,115,1296));
        assertFalse(GuardDetail.within(114,38,115,1));
        assertFalse(GuardDetail.within(115,97,115,1));
        assertFalse(GuardDetail.within(114,108,115,1296.01));
        assertFalse(GuardDetail.within(114,129,134,1));
        assertFalse(GuardDetail.fresh(100,99,1,true,false));
        assertFalse(GuardDetail.fresh(100,99,1,false,true));
        assertFalse(GuardDetail.fresh(100,99,1444.001,true,true));
        assertFalse(GuardDetail.fresh(99,100,1,true,true));
        assertTrue(GuardDetail.fresh(100,99,1444,true,true));
    }
}
