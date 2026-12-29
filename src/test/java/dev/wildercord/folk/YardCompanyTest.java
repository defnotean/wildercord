package dev.wildercord.folk;

import com.mojang.serialization.JsonOps;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.AnimalDay.Action.*;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class YardCompanyTest {
    private final UUID animal=new UUID(381,9),owner=new UUID(233,3),rider=new UUID(894,51);

    @Test void noTransferOfPermissionByBorrowingAMount(){
        assertTrue(YardCompany.familiar(owner,rider,owner));
        assertFalse(YardCompany.familiar(owner,rider,rider));
        assertTrue(YardCompany.familiar(LifeHistory.NONE,rider,rider));
        assertFalse(YardCompany.familiar(LifeHistory.NONE,LifeHistory.NONE,LifeHistory.NONE));
        assertFalse(YardCompany.familiar(LifeHistory.NONE,rider,owner));
        var pending=new YardCompany.Invitation(owner,STALK,Vec3.ZERO,95);
        assertFalse(pending.valid(rider,60));
        assertTrue(pending.valid(owner,95));
        assertFalse(pending.valid(owner,96));
    }

    @Test void preferencesWearinessAndFearChangeTheResponse(){
        assertEquals(CHASE,YardCompany.game(Kindred.HOUND,63,24,32,70,6,4,0,false));
        assertEquals(WAIT,YardCompany.game(Kindred.HOUND,25,24,32,70,6,4,0,false));
        assertEquals(CHASE,YardCompany.game(Kindred.HOUND,25,24,32,70,15,12,0,false));
        assertEquals(STALK,YardCompany.game(Kindred.CAT,37,43,22,70,0,0,0,false));
        assertEquals(WAIT,YardCompany.game(Kindred.CAT,37,43,22,23,0,0,0,false));
        assertEquals(WAIT,YardCompany.game(Kindred.MOUNT,71,15,12,80,6,4,0,false));
        assertEquals(IN_HAND,YardCompany.game(Kindred.MOUNT,71,15,12,80,6,4,0,true));
        assertEquals(WAIT,YardCompany.game(Kindred.MOUNT,71,15,12,80,6,4,11,true));
        for(var kind:Kindred.values())if(!kind.companion())
            assertEquals(WAIT,YardCompany.game(kind,96,96,96,90,14,20,0,true));
    }

    @Test void gettingToTheSamePlaceByAccidentDoesNotCompleteTheLesson(){
        assertFalse(YardCompany.halted(1,4.2,1.8,24));
        assertFalse(YardCompany.halted(8,1.2,2.2,18));
        assertFalse(YardCompany.halted(8,5,2.2,11));
        assertFalse(YardCompany.halted(8,5,3,24));
        assertTrue(YardCompany.halted(5.2,4,2,12));
        assertFalse(YardCompany.caught(0,4,1,40));
        assertFalse(YardCompany.caught(4,0,1,40));
        assertFalse(YardCompany.caught(4,4,4,40));
        assertFalse(YardCompany.caught(4,4,1,4));
        assertTrue(YardCompany.caught(4,4,2,18));
    }

    @Test void aCalmCompanionReturnsToAFamiliarNeighbourAndRespectsTheBreak(){
        var start=LifeHistory.EMPTY;
        var first=start.toward(animal,owner,1033);
        var next=start.learn(animal,new LifeHistory.Memory(owner,LifeHistory.NONE,SHARED,
            "brushed_necks",new BlockPos(4,8,12),1033,0));
        var ops=JsonOps.INSTANCE;
        var restored=LifeHistory.CODEC.parse(ops,LifeHistory.CODEC.encodeStart(ops,next).getOrThrow()).getOrThrow();
        var bond=restored.toward(animal,owner,5030);
        assertTrue(BarnVisit.preference(bond)>BarnVisit.preference(first));
        long last=restored.last(owner,SHARED).when();
        assertFalse(BarnVisit.interested(88,89,bond,last,last+4199));
        assertTrue(BarnVisit.interested(35,89,bond,last,last+4200));
        assertFalse(BarnVisit.interested(88,6,bond,last,last+4200));
        var alarm=restored.learn(animal,new LifeHistory.Memory(owner,LifeHistory.NONE,HARM,
                "hurt",new BlockPos(4,8,12),5542,0));
        var hurt=alarm.toward(animal,owner,5542);
        assertFalse(BarnVisit.interested(91,92,hurt,last,5542));
        assertTrue(BarnVisit.preference(hurt)<BarnVisit.preference(bond));
    }
}
