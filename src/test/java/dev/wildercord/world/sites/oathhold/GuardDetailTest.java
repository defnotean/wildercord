package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuardDetailTest {
    @Test void aCrowdWarningIsBoundToOneLightRescueSweep(){
        assertTrue(GuardDetail.collateral(true,13,13,3.24,1,false));
        assertFalse(GuardDetail.collateral(false,13,13,1,1,false));
        assertFalse(GuardDetail.collateral(true,13,14,1,1,false));
        assertFalse(GuardDetail.collateral(true,13,13,3.25,1,false));
        assertFalse(GuardDetail.collateral(true,13,13,1,1.52F,false));
        assertFalse(GuardDetail.collateral(true,13,13,1,1,true));
        assertEquals(GuardDetail.Contact.WARNING,GuardDetail.response(false,false,true,false,false,5,2405));
        assertEquals(GuardDetail.Contact.IGNORE,GuardDetail.response(false,false,true,true,false,2405,2405));
        assertEquals(GuardDetail.Contact.ASSAULT,GuardDetail.response(false,false,true,false,false,2405,2422));
        assertEquals(GuardDetail.Contact.ASSAULT,GuardDetail.response(false,false,true,false,true,5,2601));
        assertEquals(GuardDetail.Contact.ASSAULT,GuardDetail.response(false,false,false,false,false,5,2601));
        assertEquals(GuardDetail.Contact.IGNORE,GuardDetail.response(true,false,false,false,false,5,2601));
        assertEquals(GuardDetail.Contact.DEFENCE,GuardDetail.response(false,true,false,false,false,5,2601));
        assertEquals(GuardDetail.Contact.ASSAULT,GuardDetail.response(false,true,false,false,true,5,2601));
    }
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
