package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CatInTheBasket.*;
import static org.junit.jupiter.api.Assertions.*;

final class CatErrandTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    private static final BlockPos HERE=new BlockPos(81,102,-156);
    private static final Vec3 FEET=Vec3.atBottomCenterOf(HERE);
    @Test void everyOutingHasItsOwnRequestExplanationSignalAndGesture(){
        var invite=new HashSet<String>();
        var reply=new HashSet<String>();
        var morning=new HashSet<String>();
        var skills=new HashSet<String>();
        var poses=new HashSet<CatGesture>();
        for(var cat:ALL){
            var habit=CatHabits.of(cat);
            assertTrue(invite.add(habit.invite()));
            assertTrue(reply.add(habit.answer()));
            assertTrue(morning.add(habit.dawn()));
            assertTrue(skills.add(habit.offer()));
            assertTrue(habit.action().contains(cat.name));
            assertTrue(habit.tell().contains(cat.name));
            assertTrue(poses.add(CatGesture.at(cat,CatGesture.start(cat,0,true),29.875)));
        }
    }
    @Test void switchingCatsOrArrivingLateNeverReplaysAnotherPassengersCue(){
        for(var cat:ALL){
            long now=230000000L;
            long stamp=CatGesture.start(cat,now,true);
            assertSame(CatGesture.STILL,CatGesture.at(cat,stamp,now-1));
            assertSame(CatGesture.STILL,CatGesture.at(cat,stamp,now+64));
            assertSame(CatGesture.STILL,CatGesture.at(at((cat.ordinal()+1)%8),stamp,now+32));
            assertEquals(0,CatGesture.at(cat,stamp,now).weight());
            assertEquals(.61,CatGesture.at(cat,CatGesture.start(cat,now,false),now+32).weight());
            for(int k=0;k<640;k++){
                var s=CatGesture.at(cat,stamp,now+k*.1);
                assertTrue(s.weight()>=0 && s.weight()<=1 && Math.abs(s.nod())<=.61);
                assertTrue(s.left()>=0 && s.right()>=0 && s.left()<=1 && s.right()<=1);
                assertTrue(Math.abs(s.lift())<.09 && Math.abs(s.yaw())<1);
                assertTrue(s.blink()>=0 && s.blink()<=1);
            }
        }
    }
    @Test void bobbinActuallyMakesThreeTugsAndSorrelAlternatesPaws(){
        long stamp=CatGesture.start(BOBBIN,3,true);
        int peaks=0;boolean down=true;
        for(int t=3;t<67;t++){
            boolean low=CatGesture.at(BOBBIN,stamp,t).right()<.68;
            if(down && !low)peaks++;
            down=low;
        }
        assertEquals(3,peaks);
        stamp=CatGesture.start(SORREL,0,true);
        assertTrue(CatGesture.at(SORREL,stamp,15).left()>.5);
        assertEquals(0,CatGesture.at(SORREL,stamp,15).right());
        assertTrue(CatGesture.at(SORREL,stamp,23).right()>.5);
        assertEquals(0,CatGesture.at(SORREL,stamp,23).left());
    }
    @Test void keeperHasToHearAboutAnActualWalkAndCanBeAskedForQuiet(){
        var old=CatKeeps.EMPTY;
        assertSame(old,old.share(PITH,true));
        var walk=old.walk(PITH,7,HERE,1);
        assertFalse(walk.get(PITH).told());
        var told=walk.share(PITH,false);
        assertTrue(told.get(PITH).told());
        assertFalse(told.get(PITH).learned());
        var open=told.share(PITH,true);
        assertTrue(open.get(PITH).learned());
        assertSame(open,open.share(PITH,true));
        assertSame(open,open.share(SPARK,true));
        assertEquals(told,open.share(PITH,false));
        assertSame(old,old.dawn(PITH,999));
        assertNull(old.get(PITH));
    }
    @Test void privateBookRemembersAtMostOneVisitEachDayAndNoDuplicateDawn(){
        var first=CatKeeps.EMPTY.walk(SKIP,18,HERE,2550).share(SKIP,true);
        assertSame(first,first.walk(SKIP,18,HERE.north(),3884));
        assertSame(first,first.walk(SKIP,17,HERE.north(),3884));
        assertSame(first,first.dawn(SKIP,18));
        assertSame(first,first.dawn(SPARK,19));
        var dawn=first.dawn(SKIP,19);
        assertFalse(dawn.get(SKIP).dawn());
        assertSame(dawn,dawn.dawn(SKIP,20));
        var again=dawn.walk(SKIP,19,HERE.north(),3884);
        assertTrue(again.get(SKIP).learned());
        assertTrue(again.get(SKIP).dawn());
        assertEquals(HERE.north(),again.get(SKIP).place());
        assertEquals(2,again.get(SKIP).outings());
        assertEquals(1,again.entries().size());
    }
    @Test void eightPrivateRecordsSurviveRepeatedNbtAndThousandsOfMoves(){
        var book=CatKeeps.EMPTY;
        for(int d=0;d<=1100;d++)for(var a:ALL)
            book=book.walk(a,d,HERE.east(d),d).share(a,a!=SKIP);
        for(int pass=0;pass<4;pass++){
            var encoded=CatKeeps.CODEC.encodeStart(NbtOps.INSTANCE,book).getOrThrow();
            assertTrue(encoded.toString().length()<1450);
            var next=CatKeeps.CODEC.parse(NbtOps.INSTANCE,encoded).getOrThrow();
            assertEquals(book,next);
            assertEquals(8,next.entries().size());
            for(var a:ALL){
                var e=next.get(a);
                assertEquals(999,e.outings());
                assertEquals(a!=SKIP,e.learned());
                assertEquals(HERE.east(1100),e.place());
            }
            book=next;
        }
        assertEquals(1,new CatKeeps(List.of(book.get(PITH),book.get(PITH))).entries().size());
        assertNull(CatKeeps.EMPTY.get(SKIP));
    }
    @Test void bellsRequireThreeSeparateStrokesInRhythm(){
        var a=new CatTake(BOBBIN,1,56);
        assertEquals(0,a.bells(0,56));
        assertEquals(1,a.bells(4,57));
        assertEquals(0,a.bells(5,58));
        assertEquals(0,a.bells(55,58));
        assertEquals(1,a.bells(69,72));
        assertEquals(2,a.bells(85,73));
        assertEquals(3,a.bells(120,74));
    }
    @Test void heldGlassDoesNotCountAnOldDrinkOrCarryOverAcrossAnOwnerSwitch(){
        var a=new CatTake(PITH,1,8);
        var b=new CatTake(PITH,1,19);
        assertFalse(a.sip(8));
        assertFalse(b.sip(19));
        assertTrue(a.sip(9));
        assertFalse(a.sip(9));
        assertFalse(b.sip(19));
        assertFalse(new CatTake(PITH,1,9).sip(9));
    }
    @Test void aRealWalkPrecedesRestAndMovingOrFallingRestartsThePause(){
        var t=new CatTake(SPARK,1,2000);
        assertEquals(0,t.feet(0,3999,FEET,true));
        assertEquals(0,t.feet(80,3999,FEET,true));
        assertEquals(0,t.feet(82,4001,FEET,true));
        assertEquals(0,t.feet(114,4001,FEET.add(3,0,0),true));
        assertEquals(0,t.feet(170,4001,FEET,false));
        assertEquals(0,t.feet(229,4001,FEET,true));
        assertEquals(2001,t.feet(230,4001,FEET,true));
    }
    @Test void aBusyBoardOrDistantClickNeverCounts(){
        var t=new CatTake(PLUM,1,0);
        assertNull(t.board(11,HERE,true,false));
        assertNull(t.board(32,HERE.north(),false,false));
        assertNull(t.board(48,HERE.north(6),false,true));
        assertNull(t.board(63,HERE.north(),false,true));
        assertNull(t.board(81,HERE,true,false));
        assertEquals(HERE,t.board(102,HERE.east(),false,true).place());
    }
    @Test void marginNeedsAPageTurnAndTwoSecondsAtThatSameLectern(){
        var t=new CatTake(MARGIN,1,0);
        assertEquals(0,t.read(0,55,3));
        assertEquals(0,t.read(48,55,3));
        assertEquals(0,t.read(56,55,4));
        assertEquals(0,t.read(99,56,4));
        assertEquals(0,t.read(101,56,3));
        assertEquals(0,t.read(140,56,3));
        assertEquals(4,t.read(141,56,3));
        assertEquals(0,t.read(145,-1,-1));
    }
    @Test void knotMustFollowAnActualNewFeatherFromFlightToGround(){
        var t=new CatTake(KNOT,1,8);
        assertFalse(t.dropped(8));
        assertTrue(t.dropped(9));
        t.feather(80,44,FEET.add(0,1,0));
        assertFalse(t.landed(90,45,FEET,true));
        assertFalse(t.landed(92,44,FEET,true));
        t.feather(97,58,FEET.add(0,1,0));
        assertFalse(t.landed(108,58,FEET,false));
        assertTrue(t.landed(109,58,FEET,true));
        assertFalse(t.landed(198,58,FEET,true));
    }
    @Test void skipWatchesOneBoatAndActuallyLands(){
        var t=new CatTake(SKIP,1,1000);
        assertEquals(0,t.dock(12,2200,70,FEET,true,false));
        assertEquals(0,t.dock(18,2740,71,FEET,true,false));
        assertEquals(0,t.dock(20,2790,-1,FEET,false,true));
        for(int leg=1;leg<=5;leg++)assertEquals(0,t.dock(20+leg*12,2790+leg*500,93,
            FEET.add(leg*5,0,0),true,false));
        assertEquals(0,t.dock(82,5290,93,FEET.add(26,0,0),false,false));
        assertEquals(0,t.dock(84,5290,-1,FEET.add(26,0,0),true,true));
        assertEquals(0,t.dock(88,5290,-1,FEET.add(27,0,0),false,false));
        assertEquals(2000,t.dock(92,5290,-1,FEET.add(27,0,0),false,true));
    }
    @Test void sorrelNeedsBothThePlacedCropAndTheAcceptedUse(){
        var t=new CatTake(SORREL,1,9);
        assertFalse(t.sprouted(9,10,true));
        t.seed(11,HERE,10);
        assertFalse(t.sprouted(12,10,true));
        assertFalse(t.sprouted(19,11,false));
        assertFalse(t.sprouted(28,11,true));
        t.seed(33,HERE,11);
        assertTrue(t.sprouted(37,12,true));
        assertNull(t.anchor());
    }
    @Test void rearWarningsRespectTheActualHorizontalFacing(){
        assertTrue(BasketWatch.behind(new Vec3(0,.1,1),new Vec3(0,0,-3)));
        assertFalse(BasketWatch.behind(new Vec3(0,0,1),new Vec3(0,0,1)));
        assertFalse(BasketWatch.behind(new Vec3(1,0,0),new Vec3(0,0,2)));
        assertFalse(BasketWatch.behind(Vec3.ZERO,Vec3.ZERO));
    }
}
