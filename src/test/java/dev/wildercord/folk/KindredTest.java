package dev.wildercord.folk;

import com.mojang.serialization.JsonOps;
import dev.wildercord.pet.RuskBond;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.HoldGround.Response.*;
import static dev.wildercord.folk.Kindred.*;
import static org.junit.jupiter.api.Assertions.*;

class KindredTest {
    @org.junit.jupiter.api.BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    @Test void rosterIsExplicit(){
        var entries=Kindred.entries();
        assertEquals(109,entries.entrySet().stream().filter(r->r.getKey().startsWith("wildercord:") && r.getValue().knows()).count());
        assertEquals(90,entries.entrySet().stream().filter(r->r.getKey().startsWith("minecraft:") && r.getValue().knows()).count());
        assertEquals(4,entries.values().stream().filter(k->k==EXCLUDED).count());
        assertEquals(UNKNOWN,named("anothermod:wolf"));
        assertEquals(HOUND,named("minecraft:wolf"));
        assertEquals(CHAMPION,named("wildercord:mojito"));
        assertEquals(TEACHER,named("wildercord:sword_master"));
        assertEquals(PERSON,named("wildercord:sect_member"));
    }
    @Test void quietTimeAndRepeatedVisitsDoNotInventCare(){
        var id=new UUID(133,2342);
        var start=FamiliarGround.first(id,100);
        var a=start.at(8421);
        var b=start;
        for(int i=101;i<8422;i++)b=b.at(i);
        assertEquals(a,b);
        assertSame(a,a.at(17));
        assertEquals(0,a.at(48000).energy());
        assertTrue(a.food()<start.food());
        assertTrue(a.water()<start.water());
        assertTrue(a.bed().isEmpty() && a.grazing().isEmpty());
        assertTrue(a.landing().isEmpty());
        assertEquals(a,FamiliarGround.CODEC.parse(JsonOps.INSTANCE,
            FamiliarGround.CODEC.encodeStart(JsonOps.INSTANCE,a).getOrThrow()).getOrThrow());
        var j=FamiliarGround.CODEC.encodeStart(JsonOps.INSTANCE,a).getOrThrow();
        j.getAsJsonObject().addProperty("rides",1025);
        assertTrue(FamiliarGround.CODEC.parse(JsonOps.INSTANCE,j).error().isPresent());
    }
    @Test void itsOneDogAcrossBells(){
        var one=new UUID(17,51);
        assertEquals(RuskBond.friendOf(one),RuskBond.friendOf(new UUID(17,51)));
        assertNotEquals(RuskBond.friendOf(one),one);
        assertNotEquals(RuskBond.friendOf(one),RuskBond.friendOf(new UUID(17,52)));
    }
    @Test void boundariesDependOnFamiliarityAndFear(){
        assertFalse(AnimalDay.canTouch(4,20,19,13));
        assertFalse(AnimalDay.canTouch(0,0,80,0));
        assertTrue(AnimalDay.canTouch(4,0,80,6));
        assertTrue(AnimalDay.canTouch(8,5,51,14));
    }
    @Test void navigationCanStopJustShortOfTheStick(){
        assertTrue(AnimalDay.closeEnoughToStep(1.23*1.23,0,true,true));
        assertFalse(AnimalDay.closeEnoughToStep(1.23*1.23,0,true,false));
        assertFalse(AnimalDay.closeEnoughToStep(1.23*1.23,.7,true,true));
        assertFalse(AnimalDay.closeEnoughToStep(1.23*1.23,0,false,true));
        assertFalse(AnimalDay.closeEnoughToStep(5.8,0,true,true));
    }
    @Test void doNotCountTimeInFlightOrRestBesideAShelf(){
        assertFalse(AnimalDay.landed(AnimalDay.Action.PERCH,false,true));
        assertFalse(AnimalDay.landed(AnimalDay.Action.PERCH,true,false));
        assertTrue(AnimalDay.landed(AnimalDay.Action.PERCH,true,true));
        assertTrue(AnimalDay.landed(AnimalDay.Action.HUDDLE,true,false));
        assertTrue(AnimalDay.landed(AnimalDay.Action.BRING,false,false));
    }
    @Test void wornOutAnimalsCanSettleOutsideWithTheirKeeper(){
        assertTrue(AnimalDay.curl(CAT,true,1,36,false));
        assertTrue(AnimalDay.curl(HOUND,true,22,9,false));
        assertFalse(AnimalDay.curl(CAT,true,23,6,false));
        assertFalse(AnimalDay.curl(CAT,false,1,5,false));
        assertFalse(AnimalDay.curl(CAT,true,1,49,false));
        assertFalse(AnimalDay.curl(HOUND,true,1,9,true));
        assertFalse(AnimalDay.curl(MOUNT,true,0,4,false));
    }
    @Test void sameDangerDifferentAnswers(){
        assertEquals(REGROUP,HoldGround.decide(PACK,15,42,30,79,18,16,.33,true,true));
        assertEquals(BACK_AWAY,HoldGround.decide(PACK,15,42,30,79,18,16,.33,true,false));
        assertEquals(GUARD,HoldGround.decide(PACK,69,84,30,49,18,16,.74,true,true));
        assertEquals(CUT_ACROSS,HoldGround.decide(HUNTER,75,32,76,22,14,65,.88,false,true));
        assertEquals(STAND,HoldGround.decide(CHAMPION,75,32,76,22,14,65,.88,true,true));
        assertEquals(STAND,HoldGround.decide(PACK,75,32,19,22,4,65,.88,false,true));
    }
}
