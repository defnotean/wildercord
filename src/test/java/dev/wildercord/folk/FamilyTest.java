package dev.wildercord.folk;

import com.mojang.serialization.JsonOps;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class FamilyTest {
    private final UUID child=new UUID(10,1),a=new UUID(10,2),b=new UUID(10,3);
    private LifeHistory.Memory moment(UUID actor,UUID other,LifeHistory.Event event,String what,long tick){
        return new LifeHistory.Memory(actor,other,event,what,new BlockPos(-42,61,18),tick,0);
    }
    private LifeHistory parents(){
        return LifeHistory.EMPTY.learn(child,moment(a,b,BIRTH,"my_parent",17))
                .learn(child,moment(b,a,BIRTH,"my_parent",17));
    }
    @Test void childrenKeepTheirOwnNatureAndMeetTwoDistinctParents(){
        var birth=parents();
        assertEquals(Temperament.NEW,birth.nature());
        assertEquals(2,birth.ties().size());
        assertTrue(birth.raisedBy(a));
        assertTrue(birth.raisedBy(b));
        assertFalse(birth.raisedBy(child));
        assertTrue(birth.toward(child,a,200).warm());
        assertEquals(b,birth.last(a,BIRTH).witness());
        var family=LifeHistory.EMPTY.learn(a,moment(child,b,BIRTH,"my_child",17));
        assertFalse(family.raisedBy(child));
        var stranger=family.learn(a,moment(b,child,MET,"stood_guard",18));
        assertFalse(stranger.raisedBy(b));
        assertSame(birth,birth.learn(child,moment(a,b,BIRTH,"my_parent",19999)));
    }
    @Test void ordinaryEncountersDoNotDisplaceParentage(){
        var book=parents();
        for(int n=0;n<315;n++)
            book=book.learn(child,moment(new UUID(17,n),LifeHistory.NONE,MET,"crowd",5000L*n+19));
        var wire=LifeHistory.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        var restored=LifeHistory.CODEC.parse(JsonOps.INSTANCE,wire).getOrThrow();
        assertEquals(LifeHistory.STORIES,restored.memories().size());
        assertEquals(LifeHistory.TIES,restored.ties().size());
        assertTrue(restored.raisedBy(a) && restored.raisedBy(b));
        assertTrue(restored.toward(child,a,2_000_000).warm());
    }
    @Test void eitherParentCanShareButOneLoafIsEnoughForNow(){
        var household=parents();
        var fed=household.learn(child,moment(b,LifeHistory.NONE,FED,"family_loaf",668));
        assertFalse(FamilyTable.recentlyFed(household,1000));
        assertTrue(FamilyTable.recentlyFed(fed,668));
        assertTrue(FamilyTable.recentlyFed(fed,12667));
        assertFalse(FamilyTable.recentlyFed(fed,12668));
        assertTrue(FamilyTable.willing(household.toward(child,a,190),30,20,true));
        assertFalse(FamilyTable.willing(household.toward(child,a,190),30,20,false));
        assertTrue(FamilyTable.willing(household.toward(child,a,190),70,60,false));
        var wary=household.learn(child,moment(a,LifeHistory.NONE,HARM,"hurt",222));
        assertFalse(FamilyTable.willing(wary.toward(child,a,225),95,95,false));
    }
}
