package dev.wildercord.folk;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.FiresideLine.*;
import static dev.wildercord.folk.FiresideLine.Result.*;
import static dev.wildercord.folk.FiresideLine.Spot.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class FiresideLineTest {
    @BeforeAll static void start(){net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}
    @Test void aCautiousObserverCanGraduateFromTheBackOfTheBank(){
        assertEquals(AT_HEEL,preference(44,71,5,0,0,55));
        assertEquals(EDGE,preference(44,71,13,0,3,55));
        assertEquals(EDGE,preference(62,60,4,0,0,55));
        assertEquals(PASS,preference(25,60,4,0,0,55));
        assertEquals(PASS,preference(81,10,4,12,0,55));
        assertEquals(PASS,preference(81,10,4,0,0,15));
        assertTrue(time(92,85)>time(4,51)+200);
    }
    @Test void aPatientObserverGivesTheSameCastAnotherChance(){
        assertFalse(waitAfterSlip(25,1,500));
        assertTrue(waitAfterSlip(61,1,500));
        assertFalse(waitAfterSlip(61,2,500));
        assertTrue(waitAfterSlip(98,2,500));
        assertFalse(waitAfterSlip(98,1,64));
        assertFalse(waitAfterSlip(98,3,500));
    }
    @Test void aFloatingBobberBrieflyAboveWaterCanStillBeWatched(){
        assertTrue(water(.8,true,false));assertTrue(water(.2,false,true));
        assertFalse(water(.68,false,true));assertFalse(water(.18,false,false));
    }
    @Test void anActualFishAndTheSameObservedBiteAreBothRequired(){
        assertEquals(WATCH,result(true,false,false,true,true,1,7,7));
        assertEquals(WATCH,result(true,false,false,true,false,Long.MAX_VALUE,7,7));
        assertEquals(CAUGHT,result(false,true,false,false,false,1,7,8));
        assertEquals(LEAVE,result(false,true,false,false,false,1,7,7));
        assertEquals(LEAVE,result(false,true,false,false,false,8,7,8));
        assertEquals(LEAVE,result(false,true,true,false,false,1,7,8));
        assertEquals(LEAVE,result(false,true,false,false,false,Long.MAX_VALUE,7,8));
        assertEquals(LEAVE,result(true,true,false,false,false,1,7,8));
        assertEquals(LEAVE,result(false,false,false,false,false,1,7,8));
    }
    @Test void onlyTheSameVisibleFloatRecoveringFromAnActualBiteMeansAMiss(){
        assertEquals(MISSED,result(true,false,false,true,false,1,40,40));
        assertEquals(LEAVE,result(true,false,false,false,false,1,40,40));
        assertEquals(WATCH,result(true,false,false,true,false,5,40,40));
        assertEquals(LEAVE,result(false,true,false,false,false,1,40,40));
    }
    @Test void invitationsRecallTheRightKeeperAndTheObservedOutcomeAtThatBank(){
        var dog=new UUID(76,1335);var owner=new UUID(31,941);
        var kitchen=GlobalPos.of(Level.OVERWORLD,new BlockPos(4,66,6));
        var bank=GlobalPos.of(Level.OVERWORLD,new BlockPos(4,66,2));
        var offer=new Fireside.Invitation(owner,Fireside.Want.BANK,kitchen,bank,210);
        var book=LifeHistory.EMPTY.learn(dog,new LifeHistory.Memory(owner,LifeHistory.NONE,
                LOST_FISH,"float_came_up",bank.pos(),17,0));
        assertTrue(hint(offer,book).contains("got away"));
        book=book.learn(dog,new LifeHistory.Memory(owner,LifeHistory.NONE,CATCH,"fish_at_our_feet",bank.pos(),90,0));
        assertTrue(hint(offer,book).contains("landed"));
        var other=new Fireside.Invitation(new UUID(14,15),Fireside.Want.BANK,kitchen,bank,210);
        assertEquals(Fireside.Want.BANK.hint,hint(other,book));
        var another=new Fireside.Invitation(owner,Fireside.Want.BANK,bank,kitchen,210);
        assertEquals(Fireside.Want.BANK.hint,hint(another,book));
        assertEquals(Fireside.Want.TURN.hint,hint(new Fireside.Invitation(owner,Fireside.Want.TURN,kitchen,bank,210),book));
    }
}
