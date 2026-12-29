package dev.wildercord.folk;

import com.mojang.serialization.JsonOps;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.Recall.Hello.*;
import static dev.wildercord.folk.HoldGround.Response.*;
import static dev.wildercord.folk.Kindred.*;
import static org.junit.jupiter.api.Assertions.*;

class RecallTest {
    private final UUID animal=new UUID(152,99),one=new UUID(27,84),two=new UUID(612,23);
    private LifeHistory write(LifeHistory book,UUID other,LifeHistory.Event event,String key,int tick,int cost){
        return book.learn(animal,new LifeHistory.Memory(other,LifeHistory.NONE,event,key,BlockPos.ZERO,tick,cost));
    }
    private LifeHistory reload(LifeHistory source){
        var ops=JsonOps.INSTANCE;
        var encoded=LifeHistory.CODEC.encodeStart(ops,source).getOrThrow();
        return LifeHistory.CODEC.parse(ops,encoded).getOrThrow();
    }
    @Test void greetingsBelongToThisVisitorAndThisLesson(){
        var hound=reload(write(LifeHistory.EMPTY,one,TRAINED,"waited_at_the_turn",50,0));
        assertEquals(TURN,Recall.hello(HOUND,hound,one,7000));
        assertEquals(PLAIN,Recall.hello(HOUND,hound,two,7000));
        assertEquals(PLAIN,Recall.hello(CAT,hound,one,7000));
        var horse=write(LifeHistory.EMPTY,one,TRIP,"ride_home",500,0);
        assertEquals(GATE,Recall.hello(MOUNT,horse,one,1900));
        assertEquals(HALT,Recall.hello(MOUNT,write(horse,one,TRAINED,"steps_in_hand",1800,0),one,1900));
        var cat=write(LifeHistory.EMPTY,one,TRAINED,"stalked_the_feather",100,0);
        assertEquals(SHELF,Recall.hello(CAT,cat,one,3000));
        cat=write(cat,one,HARM,"hurt",930,4);
        assertEquals(PLAIN,Recall.hello(CAT,cat,one,3000));
        cat=write(cat,two,APOLOGY,"gave_space",1023,0);
        assertEquals(PLAIN,Recall.hello(CAT,cat,one,3000));
        cat=reload(write(cat,one,APOLOGY,"gave_space",1350,0));
        assertEquals(SLOW,Recall.hello(CAT,cat,one,3000));
    }
    @Test void aLittleSpaceRequiresStillEmptyHandsAndAnActualStepAway(){
        assertFalse(Recall.Room.enough(3.9,4,2,true));
        assertFalse(Recall.Room.enough(1,3.9,3,true));
        assertFalse(Recall.Room.enough(2,5,.4,true));
        assertFalse(Recall.Room.enough(2,5,3,false));
        assertTrue(Recall.Room.enough(2,5,3,true));
    }
    @Test void onlyConsequentialBlowsAndSeenLossesChangeAFutureEncounter(){
        var hit=write(LifeHistory.EMPTY,one,HARM,"wounded",11,2);
        assertTrue(Recall.danger(hit,one,110,false).immediate());
        assertFalse(Recall.danger(hit,one,111,false).immediate());
        assertFalse(Recall.danger(hit,one,111,true).learned());
        hit=reload(write(hit,one,HARM,"shot",1350,3));
        assertTrue(Recall.danger(hit,one,1370,true).immediate());
        assertFalse(Recall.danger(hit,one,1370,true).learned());
        assertFalse(Recall.danger(hit,one,3060,false).learned());
        assertFalse(Recall.danger(hit,two,3060,true).learned());
        var risk=Recall.danger(hit,one,3060,true);
        assertTrue(risk.learned());assertTrue(risk.arrow());assertEquals(2,risk.strikes());
        assertEquals(CUT_ACROSS,risk.returnTo(PACK,79,26,49,27,16,.74,false));
        assertEquals(REGROUP,risk.returnTo(PACK,26,26,49,39,16,.74,true));
        assertEquals(BACK_AWAY,risk.returnTo(PACK,26,26,49,39,16,.74,false));
        assertEquals(STAND,risk.returnTo(TEACHER,79,22,41,14,4,1,true));
        assertFalse(Recall.danger(hit,one,50000,true).learned());
        assertEquals(1,hit.nature().changes().get(Temperament.Trait.CAUTION.ordinal()));
    }
    @Test void anAllyCanBeProtectedAfterADeathWithoutTreatingAllStrangersAsGuilty(){
        var gone=write(LifeHistory.EMPTY,two,LOSS,"nearby_fall",261,0);
        assertFalse(Recall.danger(gone,one,299,true).immediate());
        assertFalse(Recall.danger(gone,one,1999,true).learned());
        var alarm=reload(write(gone,one,FRIGHT,"saw_it",261,0));
        var risk=Recall.danger(alarm,one,1999,true);
        assertTrue(risk.learned());assertTrue(risk.sawLoss());
        assertEquals(GUARD,risk.returnTo(PACK,49,78,29,47,10,.72,true));
        assertNotEquals(GUARD,risk.returnTo(PACK,49,78,29,47,10,.72,false));
        assertFalse(Recall.danger(alarm,two,1999,true).learned());
    }
    @Test void oneResponseToAnOldIncidentSurvivesReloadAndANewWoundCanChangeIt(){
        var old=write(LifeHistory.EMPTY,one,HARM,"wounded",139,7);
        assertTrue(Recall.danger(old,one,738,true).learned());
        var reacted=reload(write(old,one,MET,"recognized_threat",762,0));
        assertFalse(Recall.danger(reacted,one,1823,true).learned());
        var current=write(reacted,one,HARM,"shot",2024,6);
        assertTrue(Recall.danger(current,one,3260,true).learned());
        assertFalse(Recall.danger(current,one,100,true).immediate());
    }
}
