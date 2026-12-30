package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.FlyBook.*;
import static dev.wildercord.world.sites.oathhold.FlyWatch.decide;
import static dev.wildercord.world.sites.oathhold.RiverHand.*;
import static org.junit.jupiter.api.Assertions.*;

class FlyBookTest {
    @org.junit.jupiter.api.Test void aNudgeDoesNotEndAPrivateReplyOrAllowRemoteWork(){
        org.junit.jupiter.api.Assertions.assertTrue(FlyLesson.withinStep(true,.25*.25));
        org.junit.jupiter.api.Assertions.assertFalse(FlyLesson.withinStep(false,.25*.25));
        org.junit.jupiter.api.Assertions.assertFalse(FlyLesson.withinStep(true,.41*.41));
        org.junit.jupiter.api.Assertions.assertFalse(FlyLesson.withinStep(true,Double.NaN));
    }
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final UUID A=new UUID(1,2),B=new UUID(2,3),C=new UUID(3,4);
    private static <T> T copy(com.mojang.serialization.Codec<T> c,T item){
        return c.parse(JsonOps.INSTANCE,c.encodeStart(JsonOps.INSTANCE,item).getOrThrow()).getOrThrow();
    }
    @Test void returnOnFootBeforeTheLessonAndGoBackToOtherPlansAfterwards(){
        for(var story:FlyStory.ALL){
            long sky=FlyBend.opens(story.bend());
            for(boolean maker:new boolean[]{false,true}){
                var hand=story.actor(maker);
                assertFalse(FlyBend.reserved(hand,sky-361,null));
                assertTrue(FlyBend.reserved(hand,sky-360,null));
                assertTrue(FlyBend.reserved(hand,sky,null));
                assertTrue(FlyBend.reserved(hand,sky+FlyBend.HOURS-1,null));
                assertFalse(FlyBend.reserved(hand,sky+FlyBend.HOURS,null));
            }
            assertFalse(FlyBend.reserved(FlyPass.host(story.bend()),sky,null));
        }
    }
    @Test void theFlyTheBreadAndTheGullsHaveTheRightVoices(){
        for(int bend=0;bend<FlyStory.ALL.size();bend++)narrated(bend);
    }
    private void narrated(int bend){
        var story=FlyStory.ALL.get(bend);
        for(var line:FlyStory.Line.values())assertTrue(story.recorded(line),story.key(line));
        for(var line:FlyBank.Line.values()){
            var speech=dev.wildercord.folk.Speech.get(line.key(bend));
            assertNotNull(speech,line.key(bend));
            assertEquals(FlyPass.host(bend).name(),speech.speaker());
            assertEquals(line.words(bend),speech.words());
        }
    }

    @Test void twelvePeopleHaveTheirOwnStoriesAndTheOtherHundredAndSixteenKeepTheirServices(){
        var who=new HashSet<String>();var keys=new HashSet<String>();var words=new HashSet<String>();
        var titles=new HashSet<String>();
        for(int k=0;k<4;k++){
            var episode=FlyStory.ALL.get(k);
            assertEquals(k,episode.bend());
            assertEquals(21,episode.scene().size());
            assertTrue(titles.add(episode.name(FLOAT)));
            assertTrue(titles.add(episode.name(SINK)));
            for(var line:FlyStory.Line.values()){
                var actor=episode.actor(line);
                assertTrue(FlyStory.teaches(actor));
                who.add(actor.name());assertTrue(keys.add(episode.key(line)));assertTrue(words.add(episode.words(line)));
                assertSame(actor,get(actor.id()));
            }
            var witness=FlyPass.host(k);
            assertEquals(11,witness.station());
            assertTrue(who.add(witness.name()));assertEquals(Job.BAIT,witness.job());
            for(var line:FlyBank.Line.values()){
                assertTrue(keys.add(line.key(k)));assertTrue(words.add(line.words(k)));
            }
        }
        assertEquals(12,who.size());
        assertEquals(104,keys.size());
        assertEquals(116,ALL.stream().filter(f->!FlyStory.teaches(f) && f.station()!=11).count());
        for(var person:ALL)for(int n=40;n<=60;n++)assertEquals(255,SailBook.accept(255,person,n));
    }
    @Test void marksAndLowRailAreClearInTheActualRotatedTowerPlans(){
        for(var home:List.of(new BlockPos(-200,171,299),new BlockPos(9523,-7,-5000))){
            for(int k=0;k<4;k++){
                var story=FlyStory.ALL.get(k);
                var start=offset(home,k,0,0,0);
                var plan=CanalTurn.tower(k);
                var site=FlyBend.at(story.actor(false),offset(home,k,0,1,20));
                assertEquals(site,FlyBend.at(story.actor(true),offset(home,k,12,1,20)));
                assertEquals(site,FlyBend.at(FlyPass.host(k),offset(home,k,-4,1,40)));
                assertEquals(offset(home,k,12,1,20),site.tierPost());
                assertEquals(offset(home,k,-4,1,40),site.outerPost());
                assertEquals(2*FlyTurn.REACH,site.mark(true).distanceTo(site.mark(false)),.00001);
                for(var at:List.of(site.mark(true),site.mark(false),site.observer(),site.point(0,19,0))){
                    var q=BlockPos.containing(at).subtract(start);
                    assertNotNull(plan.at(q.getX(),0,q.getZ()));
                    for(int y=1;y<=2;y++){
                        var b=plan.at(q.getX(),y,q.getZ());
                        assertTrue(b==null || b.isAir(),()->q+" blocked by "+b);
                    }
                }
                assertTrue(site.onBank(site.observer()));
                assertTrue(site.testing(site.point(0,11,-1)));
                assertFalse(site.testing(site.point(8,11,-1)));
                assertFalse(site.testing(site.point(0,1,-1)));
                assertFalse(site.testing(site.point(0,19,-1)));
                assertFalse(site.onBank(site.mark(true)));
                long opens=FlyBend.opens(k)-48000;
                assertTrue(FlyBend.hour(k,opens));
                assertFalse(FlyBend.hour(k,opens-1));
                assertFalse(FlyBend.hour(k,opens+FlyBend.HOURS));
            }
        }
    }
    @Test void autonomousPatternReflectsTasteTrustAndWeather(){
        for(int bend=0;bend<4;bend++){
            assertEquals(SINK,prefer(bend,87,15,-20,true));
            assertEquals(FLOAT,prefer(bend,15,87,19,false));
        }
        assertEquals(FLOAT,prefer(0,50,50,10,false));
        assertEquals(SINK,prefer(0,50,50,10,true));
        assertEquals(SINK,prefer(2,50,50,0,false));
        assertEquals(FLOAT,prefer(2,50,50,17,false));
    }
    @Test void physicalStagesSurviveDelayedVisitsAndTheWeekComesAfterTheWaterTrial(){
        for(int pattern:new int[]{FLOAT,SINK})for(int review:new int[]{PENDING,EMPTY,MISSED,CAUGHT}){
            var promise=new FlyBook(3,A,B,pattern,PROMISED,-2,PENDING);
            assertEquals(promise,copy(CODEC,promise));
            assertTrue(promise.together(3,A,B));assertFalse(promise.together(3,B,A));
            assertSame(promise,promise.change(TRIED,7,DISPLAY));
            assertSame(promise,promise.change(TIED,-3,PENDING));
            var knot=promise.change(TIED,1,PENDING);
            assertEquals(2,knot.due());assertEquals(knot,copy(CODEC,knot));
            assertSame(knot,knot.change(TRIED,1,DISPLAY));assertSame(knot,knot.change(TRIED,5,CAUGHT));
            var tray=knot.change(TRIED,9,DISPLAY);
            assertEquals(tray,copy(CODEC,tray));assertEquals(16,tray.due());
            assertSame(tray,tray.change(REUNION,15,review));
            var after=tray.change(REUNION,16,review);
            assertEquals(after,copy(CODEC,after));assertEquals(review==0?DISPLAY:review,after.result());
            assertFalse(after.ready(193));assertSame(after,after.change(REUNION,523,CAUGHT));
        }
    }
    @Test void aDippingFloatNeedsTheSameVisiblePatchOfWater(){
        for(int i=0;i<FlyStory.ALL.size();i++){
            var bend=new FlyBend(i,net.minecraft.core.BlockPos.ZERO);
            var surface=bend.point(1,8,-1.125);
            var hook=surface.add(0,-.86,0);
            assertTrue(FlyWatch.visibleDip(bend,surface,hook));
            assertFalse(FlyWatch.visibleDip(bend,surface.add(1,0,0),hook));
            assertFalse(FlyWatch.visibleDip(bend,surface,surface.add(0,.1,0)));
            assertFalse(FlyWatch.visibleDip(bend,surface,surface.add(0,-2,0)));
            var outside=bend.point(1,29,-1.125);
            assertFalse(FlyWatch.visibleDip(bend,outside,outside.add(0,-.86,0)));
        }
    }
    @Test void aGuaranteedFishCannotBeEarnedByChangingHooksOrByLeaving(){
        assertEquals(-1,decide(true,false,true,false,false,1,3,4));
        assertEquals(-1,decide(false,false,false,false,false,1,3,4));
        assertEquals(-1,decide(false,true,false,false,false,0,3,4));
        assertEquals(PENDING,decide(false,true,false,true,true,0,3,3));
        assertEquals(MISSED,decide(false,true,false,true,false,1,3,3));
        assertEquals(MISSED,decide(false,false,true,false,false,1,3,3));
        assertEquals(EMPTY,decide(false,false,true,false,false,4,3,4));
        assertEquals(EMPTY,decide(false,false,true,false,false,Long.MAX_VALUE,3,3));
        assertEquals(CAUGHT,decide(false,false,true,false,false,1,3,4));
    }
    @Test void theCarrierKeepsTheObservationUntilAChoiceAtTheOriginalDoor(){
        var order=new FlyOrder(A,C,FlyOrder.ROD,PENDING,false);
        assertFalse(order.owns(B));assertTrue(order.owns(A));
        assertSame(order,order.report(DISPLAY));
        var introduced=new FlyPass(Level.OVERWORLD,0,BlockPos.ZERO,B,99,FLOAT,NONE,PENDING);
        assertFalse(introduced.open(98));assertTrue(introduced.open(99));assertTrue(introduced.open(105));
        assertFalse(introduced.open(106));assertSame(introduced,introduced.signed(B,CAUGHT));
        assertSame(introduced,introduced.signed(C,DISPLAY));
        var carried=introduced.signed(C,MISSED);
        assertFalse(carried.open(100));assertFalse(carried.equals(introduced));
        assertEquals(carried,copy(FlyPass.CODEC,carried));
        assertSame(carried,carried.signed(A,CAUGHT));assertEquals(PENDING,order.report());
        var handed=order.notice().report(carried.result());
        assertTrue(handed.told());assertEquals(MISSED,handed.report());
        assertSame(handed,handed.report(CAUGHT));assertEquals(handed,copy(FlyOrder.CODEC,handed));
    }
}
