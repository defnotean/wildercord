package dev.wildercord.world.sites.oathhold;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.SpareRod.*;

class SpareRodTest {
    @org.junit.jupiter.api.BeforeAll static void setup(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    final UUID player=new UUID(1412,1729), other=new UUID(1821,1325);
    final SpareRod open=seek(player,8225,120,FishBasket.NEW);

    @Test void talkFollowsTheActualCastAndThePersonWhoCaughtSomething(){
        var s=open.accept(8440,300).stage(OUT,440).fish(8,680);
        assertTrue(StillWater.where(s).contains("current"));
        var wet=s.reel(2,902,80);
        assertTrue(StillWater.where(wet).contains("rings"));
        assertEquals(6,StillWater.catches(wet,wet.basket()).menu().size());
        assertTrue(StillWater.catches(wet,wet.basket()).menu().stream().anyMatch(c->c.next()==StillWater.SHARE));
        assertTrue(StillWater.where(wet.note(THEIR_FISH)).contains("dip"));
        assertTrue(StillWater.where(wet.stage(FIRE,1282)).contains("oil"));
        assertTrue(StillWater.where(wet.stage(EAT,1584)).contains("crisp"));
        assertEquals("",StillWater.where(wet.stage(FINISHED,1955)));
    }
    @Test void dialogueKeepsOnlyTheActivityThatWasAlreadyInHand(){
        var trip=open.accept(8277,167);
        for(int step=FIND;step<=REFUSED;step++){
            var at=trip.stage(step,237);
            assertEquals(step==FISH || step==FIRE || step==EAT,at.beside(player));
            assertFalse(at.beside(other));
        }
    }
    @Test void asksOnceThenLeavesAndNeverTransfersAnInvitation(){
        assertTrue(open.own(player,8225));
        assertFalse(open.own(other,8225));
        assertFalse(open.own(player,8125));
        assertFalse(open.own(player,12400));
        assertEquals(PARTED,open.clock(8460,390).phase());
        assertEquals(PARTED,open.stage(OFFER,325).clock(10077,1000).phase());
        assertFalse(evening(11050));
        assertTrue(evening(24000*52+8213));
    }
    @Test void promisesUseTheCalendarButYouHaveToActuallyWaitToMissMe(){
        var promise=open.arrange(8400,172);
        assertSame(promise,promise.clock(31700,13000));
        assertEquals(PARTED,promise.clock(72000,13441).phase());
        var at=promise.clock(32401,13441);
        assertEquals(WAIT,at.phase());
        assertEquals(PARTED,at.clock(72000,17003).phase());
        var waited=at.note(HERE).clock(35000,15332);
        assertEquals(MISSED,waited.phase());
        assertSame(waited,waited.clock(8200,15555));
        assertFalse(waited.own(player,33500));
    }
    @Test void paymentAndFoodFollowTheirActualCustodian(){
        var s=open.accept(8440,300).stage(OUT,440).fish(8,680);
        var gift=s.basket().giveRod();
        assertFalse(gift.spare());
        assertSame(gift,gift.giveRod());
        var empty=s.pack(gift).reel(0,906,78);
        assertEquals(0,empty.basket().raw());
        assertTrue(empty.mark(LOSS));
        var wet=empty.reel(2,1200,43).reel(1,1440,47);
        assertEquals(2,wet.basket().raw());
        assertEquals(2,wet.basket().landings());
        assertEquals(3,wet.casts());
        var bag=wet.basket().add(1,false);
        assertEquals(2,bag.landings());
        assertEquals(3,bag.raw());
        assertEquals(bag,bag.take(false));
        var hot=bag.toast().loaf();
        assertSame(hot,hot.loaf().toast());
        assertEquals(0,hot.raw());
        assertEquals(3,hot.hot());
        assertEquals(1,hot.bread());
        var after=hot.take(false).take(true);
        assertEquals(1,after.meals());
        assertEquals(0,after.bread());
        assertEquals(2,after.hot());
        assertEquals(0,after.take(false).take(false).take(false).hot());
        assertFalse(after.spare());
        assertEquals(2,after.landings());
    }
    @Test void findingEachOtherAgainDoesNotCountAsTimeSpentCooking(){
        var outward=open.accept(8300,206).stage(OUT,320);
        var continued=outward.within(628);
        assertSame(continued,continued.clock(9600,917));
        assertEquals(HOME,outward.clock(9600,917).phase());
        assertEquals(HOME,continued.clock(9700,90).phase());
        var supper=continued.stage(FIRE,720);
        assertEquals(720,supper.within(761).changed());
        assertEquals(HOME,supper.clock(15300,800).phase());
    }
    @Test void aSingleCompanionCanKeepYourTimeAndSilenceIsRespected(){
        var room=Knock.Space.CLEAR;
        assertTrue(room.welcomes(9901));
        var with=room.reserving(9901,player,2000);
        assertTrue(with.free(9950,player));
        assertFalse(with.free(9950,other));
        assertFalse(with.welcomes(12000));
        assertTrue(with.welcomes(14901));
        assertFalse(new Knock.Space(Knock.NEVER,0,other,0).welcomes(710101));
    }
}
