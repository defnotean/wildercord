package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.GarrisonRoll.Task.*;
import static org.junit.jupiter.api.Assertions.*;

class WatchReliefTest {
    private static final UUID A=new UUID(90,1),B=new UUID(90,2),C=new UUID(90,3);
    @Test void oneTeamPerIncidentWithNoGlobalLockOrVacancyLeak(){
        var team=WatchRelief.Pair.EMPTY;
        assertEquals(0,team.count());
        var a=team.join(A);
        assertSame(a,a.join(A));
        var both=a.join(B);
        assertEquals(2,both.count());
        assertSame(both,both.join(C));
        assertFalse(both.holds(C));
        var other=team.join(C);
        assertEquals(1,other.count());
        var firstGone=both.keep(B::equals);
        assertEquals(B,firstGone.first());
        assertEquals(1,firstGone.count());
        assertEquals(a,both.keep(A::equals));
        assertEquals(2,firstGone.join(C).count());
        assertSame(WatchRelief.Pair.EMPTY,both.keep(id->false));
    }
    @Test void hearingACrashIsNotPositiveIdentification(){
        assertFalse(WatchRelief.evidence(true,false,true));
        assertFalse(WatchRelief.evidence(true,false,false));
        assertFalse(WatchRelief.evidence(false,true,false));
        assertTrue(WatchRelief.evidence(true,true,false));
        assertTrue(WatchRelief.evidence(false,true,true));
        var trail=new WatchRelief.Trail(net.minecraft.world.phys.Vec3.ZERO,119);
        assertTrue(trail.live(118,31*31));
        assertFalse(trail.live(118,31*31+.3));
        assertFalse(trail.live(119,1));
    }
    @Test void onlyACurrentMissedHandoverDelaysTheMealAndSleepStillWins(){
        assertFalse(KnightBeat.absent(8200,0,0));
        assertFalse(KnightBeat.absent(8200,8070,55));
        assertTrue(KnightBeat.absent(8400,8070,55));
        var post=GarrisonRoll.ALL.get(5);
        long duty=post.mate(post.slot()+1).arrival();
        assertEquals(BRIEF,post.plan(duty+682,false,false));
        assertEquals(ROUND,KnightBeat.relief(post,duty+682,BRIEF,duty));
        assertEquals(BRIEF,KnightBeat.relief(post,duty+682,BRIEF,duty-24000));
        int meal=1288+post.number()*747%413;
        assertEquals(MEAL,post.plan(duty+meal,false,false));
        assertEquals(ROUND,KnightBeat.relief(post,duty+meal,MEAL,duty));
        assertEquals(MEAL,KnightBeat.relief(post,duty+meal+581,MEAL,duty));
        assertEquals(REST,KnightBeat.relief(post,duty+1378,REST,duty));
        assertEquals(TURN_IN,KnightBeat.relief(post,duty+1378,TURN_IN,duty));
    }
    @Test void openCallIsShortAndCannotSummonAThirdGuard(){
        var call=new WatchRelief.Call(A,B,C,104);
        assertFalse(call.live(103));
        assertTrue(call.live(104));
        assertTrue(call.live(167));
        assertFalse(call.live(168));
        for(int mask=0;mask<16;mask++){
            assertFalse(WatchRelief.admits(2,(mask&1)!=0,(mask&2)!=0,(mask&4)!=0,(mask&8)!=0));
        }
        assertTrue(WatchRelief.admits(1,true,true,false,false));
        assertFalse(WatchRelief.admits(1,false,false,false,false));
        assertTrue(WatchRelief.admits(1,false,false,true,false));
        assertFalse(WatchRelief.admits(1,false,true,true,false));
        assertTrue(WatchRelief.admits(1,false,true,false,true));
        assertTrue(WatchRelief.admits(0,false,false,false,false));
    }
    @Test void keepTheGateStaffedAndLeaveBarracksAndMealsAlone(){
        for(var duty:GarrisonRoll.Task.values()){
            if(duty!=BRIEF && !duty.station())assertFalse(WatchRelief.onDuty(duty,1,true,true));
        }
        assertTrue(WatchRelief.onDuty(POST,64,true,false));
        assertFalse(WatchRelief.onDuty(POST,65,true,true));
        assertFalse(WatchRelief.onDuty(POST,1,false,false));
        for(var duty:new GarrisonRoll.Task[]{ROUND,INSPECT,ESCORT}){
            assertTrue(WatchRelief.onDuty(duty,196,false,false));
            assertFalse(WatchRelief.onDuty(duty,197,false,false));
            assertTrue(WatchRelief.onDuty(duty,784,true,false));
            assertFalse(WatchRelief.onDuty(duty,785,true,false));
            assertTrue(WatchRelief.onDuty(duty,324,true,true));
            assertFalse(WatchRelief.onDuty(duty,325,true,true));
        }
        // The mixed-rank market fixture uses the two officers on Lists Road.
        for(int slot:new int[]{10,19}){
            var post=GarrisonRoll.ALL.get(slot);
            assertTrue(post.plan(2343,false,false).station(),post.name());
        }
    }
    @Test void aHandedOverPostStartsWalkingBeforeTheClockMoves(){
        for(var in:GarrisonRoll.ALL){
            if(in.training())continue;
            var out=in.mate(in.slot()-1);
            for(long shift:new long[]{in.arrival()-24000L,in.arrival(),in.arrival()+72000L}){
                long sky=shift+706;
                var receipt=new KnightBeat.Receipt(shift,501);
                var json=KnightBeat.Receipt.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE,receipt).getOrThrow();
                var restored=KnightBeat.Receipt.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,json).getOrThrow();
                assertEquals(receipt,restored);
                assertEquals(BRIEF,in.plan(sky,false,false),in.name());
                assertEquals(BRIEF,out.plan(sky,false,false),out.name());
                assertFalse(restored.current(in,sky,500));
                assertEquals(BRIEF,restored.resume(in,sky,529,BRIEF));
                assertEquals(ROUND,restored.resume(in,sky,530,BRIEF));
                assertEquals(BRIEF,restored.resume(out,sky,565,BRIEF));
                assertEquals(ROUND,restored.resume(out,sky,566,BRIEF));
                assertEquals(BRIEF,restored.resume(in,sky+in.span(),900,BRIEF));
                assertEquals(BRIEF,restored.resume(out,sky+24000,900,BRIEF));
                for(var duty:GarrisonRoll.Task.values())if(duty!=BRIEF)
                    assertEquals(duty,restored.resume(in,sky,900,duty));
            }
        }
    }
    @Test void noDistrictIgnoresALocalAttackDuringItsHandover(){
        for(var group:GarrisonRoll.GROUPS){
            var post=GarrisonRoll.ALL.get(group[0]);
            if(post.training())continue;
            for(int sky=0;sky<24000;sky++){
                boolean answered=false;
                for(var number:group){
                    var duty=GarrisonRoll.ALL.get(number).plan(sky,false,false);
                    if(WatchRelief.onDuty(duty,16,true,false)){answered=true;break;}
                }
                if(!answered)fail(post.district()+" at "+sky);
            }
        }
    }
    @Test void aLocalRescueCannotPullBothEndsOfTheWatchDownTheRoad(){
        for(var local:new GarrisonRoll.Task[]{POST,BRIEF}){
            assertTrue(WatchRelief.local(local));
            assertFalse(WatchRelief.onDuty(local,1,false,true));
            assertFalse(WatchRelief.onDuty(local,1,false,false));
            assertTrue(WatchRelief.onDuty(local,64,true,false));
            assertFalse(WatchRelief.onDuty(local,64.01,true,true));
        }
        assertFalse(WatchRelief.local(ROUND));
        var landing=WatchRelief.Reach.LANDING;
        var street=WatchRelief.Reach.STREET;
        assertTrue(landing.permits(64));
        assertFalse(landing.permits(64.01));
        assertTrue(street.permits(900));
        assertFalse(street.permits(900.01));
        assertTrue(landing.ticks<street.ticks);
        assertEquals(440,street.ticks);
    }
    private static LifeHistory note(LifeHistory h,LifeHistory.Event type,String text,long when){
        return h.learn(A,new LifeHistory.Memory(B,B,type,text,BlockPos.ZERO,when,0));
    }
    @Test void aHandoverSurvivesOtherTalkButCannotRepeatAfterArrivalOrStaleShifts(){
        var h=note(LifeHistory.EMPTY,REPORTED,"watch_bell",150);
        assertEquals(-1,KnightBeat.requested(h,200));
        h=note(h,MET,"watch_far",260);
        h=note(h,MET,"took_the_keys",334);
        assertEquals(-1,KnightBeat.requested(h,259));
        assertEquals(2,KnightBeat.requested(h,335));
        assertEquals(2,KnightBeat.requested(h,4460));
        assertEquals(-1,KnightBeat.requested(h,4461));
        h=note(h,RETURN,"checked_the_beat",419);
        assertEquals(-1,KnightBeat.requested(h,420));
        h=note(h,MET,"watch_inner",2100);
        assertEquals(3,KnightBeat.requested(h,2100));
    }
}
