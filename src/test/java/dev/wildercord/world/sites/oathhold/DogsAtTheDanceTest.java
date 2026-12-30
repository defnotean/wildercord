package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.LifeHistory.Memory;
import dev.wildercord.folk.Speech;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.DogAtTheDance.*;
import static org.junit.jupiter.api.Assertions.*;

class DogsAtTheDanceTest {
    private final UUID dancer=new UUID(44,12),owner=new UUID(44,2),
        animal=new UUID(44,3),body=new UUID(44,4),another=new UUID(13,22);
    @Test void makeRoomBeforeTheBowWithoutDriftingOffTheMark(){
        for(boolean offered:new boolean[]{false,true}){
            double start=.992;
            for(int tick=-5;tick<=123;tick++){
                var stride=DancersBow.stepBack(start,.626,offered,tick);
                assertTrue(stride>=0 && stride<=.104);
                if(tick<1 || tick>17)assertEquals(0,stride);
                start+=stride;
                assertEquals(0,DancersBow.stepBack(2.31,1.87,offered,tick));
            }
            assertEquals(offered?1.8021:1.9711,start,.001);
        }
    }
    @Test void onlyTheLatestVisitCanPromptOneReturnGreeting(){
        var first=new Memory(animal,owner,SHARED,WATCH,BlockPos.ZERO,140,0);
        var second=new Memory(animal,owner,SHARED,NEAR,BlockPos.ZERO,18150,0);
        var diary=LifeHistory.EMPTY.learn(dancer,first);
        assertFalse(canCall(diary,first,18139));
        assertTrue(canCall(diary,first,18140));
        diary=diary.learn(dancer,second);
        assertFalse(canCall(diary,first,18151));
        assertFalse(canCall(diary,second,18151));
        assertTrue(canCall(diary,second,36150));
        var decline=new Memory(animal,owner,MET,SPACE,BlockPos.ZERO,18500,0);
        assertFalse(canCall(diary.learn(dancer,decline),second,48811));
        var reply=new Memory(animal,owner,INVITED,CALL,BlockPos.ZERO,36151,0);
        assertFalse(canCall(diary.learn(dancer,reply),second,47000));
        var different=new Memory(animal,another,MET,SPACE,BlockPos.ZERO,18500,0);
        assertTrue(canCall(diary.learn(dancer,different),second,47000));
    }
    @Test void answeringRequiresTheAnimalYouActuallyIntroduced(){
        Question ask=new Question(dancer,owner,body,animal,200,74);
        assertTrue(ask.live(dancer,owner,body,animal,290,74));
        assertFalse(ask.live(another,owner,body,animal,290,74));
        assertFalse(ask.live(dancer,another,body,animal,290,74));
        assertFalse(ask.live(dancer,owner,another,animal,290,74));
        assertFalse(ask.live(dancer,owner,body,another,290,74));
        assertFalse(ask.live(dancer,owner,body,animal,199,74));
        assertFalse(ask.live(dancer,owner,body,animal,201+FolkTalk.TIMEOUT,74));
        assertFalse(ask.live(dancer,owner,body,animal,202,75));
    }
    @Test void aNewBodyMayVisitAgainButCannotCarryAnOldOfferOrChangeTheKeeper(){
        var journal=LifeHistory.EMPTY;
        assertEquals(Before.NEW,before(journal,animal,owner));
        journal=journal.learn(dancer,new Memory(animal,owner,SHARED,WATCH,BlockPos.ZERO,52,0));
        assertEquals(Before.SHOES,before(journal,animal,owner));
        assertEquals(Before.NEW,before(journal,animal,another));
        assertEquals(Before.NEW,before(journal,another,owner));
        journal=journal.learn(dancer,new Memory(animal,owner,SHARED,NEAR,BlockPos.ZERO,350,0));
        assertEquals(Before.PALM,before(journal,animal,owner));
        journal=journal.learn(dancer,new Memory(animal,owner,RETURN,AGAIN,BlockPos.ZERO,24000,0));
        assertEquals(Before.BOTH,before(journal,animal,owner));
        journal=journal.learn(dancer,new Memory(animal,owner,MET,SPACE,BlockPos.ZERO,24500,0));
        assertEquals(Before.ROOM,before(journal,animal,owner));
        journal=journal.learn(dancer,new Memory(animal,another,SHARED,NEAR,BlockPos.ZERO,26000,0));
        assertEquals(Before.ROOM,before(journal,animal,owner));
        assertEquals(Before.PALM,before(journal,animal,another));
    }
    @Test void onePerformerAllSeventeenLinesAndNoVoiceSwaps(){
        var words=new HashSet<String>();
        assertEquals("Remi Pick",DancersBow.REMI.title());
        assertEquals(17,RemiLine.values().length);
        for(var line:RemiLine.values()){
            assertTrue(words.add(line.words));
            var take=Speech.get(line.key());
            assertNotNull(take,line.key());
            assertEquals("Remi Pick",take.speaker());
            assertEquals(line.words,take.words());
            assertEquals(line.key(),RemiLine.recording(line.say()));
            for(var part:Mummer.ALL)assertEquals(part==DancersBow.REMI,MasqueTalk.voice(part,take.key()));
        }
    }
    @Test void oneBowAcrossThePackedClockWrapAndNoLateRepeat(){
        for(boolean hand:new boolean[]{false,true})for(double y:new double[]{6,8,9,11,14,15.5,33}){
            long start=(1L<<21)-11;
            int mark=DancersBow.pack(start,hand,y);
            assertTrue(mark>0 && mark<(1<<24));
            assertEquals(hand, (mark&1)!=0);
            assertTrue(DancersBow.y(mark)>=7 && DancersBow.y(mark)<=18);
            if(!hand)assertEquals(10.84,DancersBow.y(mark));
            assertEquals(0,DancersBow.bow(mark,start-1));
            assertEquals(0,DancersBow.reach(mark,start));
            assertEquals(1,DancersBow.bow(mark,start+28));
            assertEquals(1,DancersBow.reach(mark,start+78));
            assertEquals(0,DancersBow.bow(mark,start+109));
            assertEquals(0,DancersBow.reach(mark,start+360));
            assertEquals(0,DancersBow.bow(0,start+50));
        }
    }
}
