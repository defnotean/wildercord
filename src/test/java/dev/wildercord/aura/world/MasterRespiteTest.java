package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MasterRespiteTest {
    @Test void proximityRequiresTheSameFloorAndRealDistance(){
        assertTrue(MasterRespite.close(0,0));
        assertTrue(MasterRespite.close(4.9*4.9,0));
        assertTrue(MasterRespite.close(3.3,1.8));
        assertFalse(MasterRespite.close(3.4,-1.81));
        assertFalse(MasterRespite.close(4.91*4.91,0));
        assertFalse(MasterRespite.close(-1,0));
        assertFalse(MasterRespite.close(Double.NaN,1));
        assertFalse(MasterRespite.close(1,Double.NaN));
    }

    @Test void theSameContactFreeDodgeCannotRestoreAnEntireWound(){
        var fight=new MasterRespite();
        double before=0,after=0;
        for(int tick=0;tick<=117;tick++){
            before+=MastersRules.regen(11000,tick);
            after+=fight.recover(tick,0,11000,tick%43==0);
        }
        assertEquals(478.5,before,1.e-4);
        assertEquals(0,after);
    }

    @Test void fullRecoveryRateRequiresThreeSecondsAfterTheLastContestedBeat(){
        var fight=new MasterRespite();
        for(int tick=1;tick<=480;tick++)assertEquals(0,fight.recover(tick,1,5500,true));
        for(int tick=481;tick<540;tick++)assertEquals(0,fight.recover(tick,1,5500,false));
        assertEquals(4.125,fight.recover(540,1,5500,false),1.e-5);
        assertEquals(4.125,fight.recover(541,1,5500,false),1.e-5);
        assertEquals(0,fight.recover(542,1,5500,true));
        assertEquals(0,fight.recover(601,1,5500,false));
        assertEquals(4.125,fight.recover(602,1,5500,false),1.e-5);
    }

    @Test void anArrowThatGetsThroughStillRestartsTheClockAtLongRange(){
        var fight=new MasterRespite();
        assertEquals(0,fight.recover(14,14,5500,true));
        assertEquals(0,fight.recover(82,46,5500,false));
        assertEquals(0,fight.recover(105,46,5500,false));
        assertEquals(4.125,fight.recover(106,46,5500,false),1.e-5);
        assertEquals(0,fight.recover(107,108,5500,false));
        assertEquals(0,fight.recover(108,46,Float.NaN,false));
    }

    @Test void restoringOneMasterCannotDisturbTheOther(){
        var one=new MasterRespite();
        var other=new MasterRespite();
        assertEquals(0,one.recover(991,100,2200,true));
        assertEquals(1.65,other.recover(991,100,2200,false),1.e-5);
        assertEquals(0,one.recover(37,1,2200,false));
        assertEquals(0,one.recover(96,1,2200,false));
        assertEquals(1.65,one.recover(97,1,2200,false),1.e-5);
    }
}
