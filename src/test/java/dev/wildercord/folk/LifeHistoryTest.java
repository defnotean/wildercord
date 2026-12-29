package dev.wildercord.folk;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.folk.LifeHistory.*;
import static dev.wildercord.folk.LifeHistory.Event.*;

class LifeHistoryTest {
    private static final UUID A=new UUID(3,11),B=new UUID(4,22),C=new UUID(8,2);
    private static Memory m(UUID other,Event event,long time){
        return new Memory(other,C,event,"door",new BlockPos(6,4,9),time,2);
    }
    @Test void lifeBeginsLazilyAndIsStableAcrossSaves(){
        var json=JsonOps.INSTANCE;
        assertEquals(EMPTY,LifeHistory.CODEC.parse(json,new com.google.gson.JsonObject()).getOrThrow());
        var stage=EMPTY.learn(A,m(B,PROMISE,1)).learn(A,m(B,KEPT,2160));
        assertEquals(0,stage.toward(A,B,2800).owed());
        assertTrue(stage.toward(A,B,2800).open());
        assertFalse(stage.toward(A,C,2800).open());
        assertSame(stage,stage.learn(A,m(B,KEPT,2161)));
        assertEquals(stage,LifeHistory.CODEC.parse(json,LifeHistory.CODEC.encodeStart(json,stage).getOrThrow()).getOrThrow());
        assertEquals(C,stage.last(B,KEPT).witness());
        assertEquals(2,stage.last(B,KEPT).cost());
    }
    @Test void aConfidentRivalCanBeRespectedAndDislikedAtTheSameTime(){
        var book=EMPTY.learn(A,m(B,RIVAL,1)).learn(A,m(B,RIVAL,1461));
        var tie=book.toward(A,B,1641);
        assertTrue(tie.respect()>10 && tie.affection()<0 && tie.resentment()>0);
        assertEquals(1,book.nature().changes().get(Temperament.Trait.PRIDE.ordinal()));
        var apology=book.learn(A,m(B,APOLOGY,3442)).toward(A,B,3669);
        assertTrue(apology.resentment()<tie.resentment());
        assertEquals(tie.loyalty(),apology.loyalty());
        assertNotEquals(EMPTY.toward(B,A,1641),tie);
    }
    @Test void ordinaryEncountersDoNotCrowdOutRescuesOrAStandingDebt(){
        var b=EMPTY.learn(A,m(B,RESCUE,10));
        for(int i=0;i<400;i++)b=b.learn(A,m(new UUID(30,i+10),MET,77111L*i));
        assertNotNull(b.last(B,RESCUE));
        assertTrue(b.toward(A,B,100).owed()>0);
        assertEquals(TIES,b.ties().size());assertEquals(STORIES,b.memories().size());
    }
    @Test void theDispositionDoesNotDependOnTheSkinOrTheOrderOfSpawning(){
        var signatures=new HashSet<String>();
        for(int i=0;i<1000;i++){
            StringBuilder id=new StringBuilder();
            for(var t:Temperament.Trait.values()){
                var who=new UUID(915,i);
                int n=Temperament.innate(who,t);
                assertEquals(n,Temperament.NEW.value(who,t));
                assertTrue(n>=0 && n<=100);
                id.append(n).append(',');
            }
            assertTrue(signatures.add(id.toString()));
        }
    }
}
