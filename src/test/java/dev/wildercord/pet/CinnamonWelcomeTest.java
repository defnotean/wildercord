package dev.wildercord.pet;

import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.pet.CinnamonWelcome.Want.*;
import static org.junit.jupiter.api.Assertions.*;

final class CinnamonWelcomeTest {
    private static final UUID DOG=new UUID(44,26),ME=new UUID(51,3),THEM=new UUID(71,89);
    private static final Vec3 HERE=new Vec3(21.5,84,-5.5);
    private static LifeHistory note(LifeHistory h,UUID who,LifeHistory.Event what,String detail,long now){
        return h.learn(DOG,new LifeHistory.Memory(who,LifeHistory.NONE,what,detail,BlockPos.ZERO,now,0));
    }
    @Test void asksForSomethingThisOwnerActuallyShared(){
        var h=note(LifeHistory.EMPTY,ME,SHARED,"cinnamon.pet",500);
        assertEquals(QUIET,CinnamonWelcome.remembers(h,ME));
        h=note(h,THEM,TRAINED,"cinnamon.toy",1000);
        assertEquals(QUIET,CinnamonWelcome.remembers(h,ME));
        assertEquals(TOY,CinnamonWelcome.remembers(h,THEM));
        h=note(h,ME,TRAINED,"cinnamon.toy",2400);
        assertEquals(TOY,CinnamonWelcome.remembers(h,ME));
        h=note(h,ME,SHARED,"moss.blanket",4000);
        h=note(h,ME,LOST_FISH,"the_pond",5500);
        assertEquals(BLANKET,CinnamonWelcome.remembers(h,ME));
        assertEquals(TOY,CinnamonWelcome.remembers(h,THEM));
        assertNotEquals(CinnamonWelcome.invitation(BLANKET),CinnamonWelcome.invitation(QUIET));
        assertNotEquals(CinnamonWelcome.invitation(TOY),CinnamonWelcome.invitation(QUIET));
        assertEquals(NONE,CinnamonWelcome.remembers(h,new UUID(83,90)));
    }
    @Test void anotherPersonsGameOrUnrelatedTrickCannotBeClaimed(){
        var h=note(LifeHistory.EMPTY,ME,TRAINED,"another.toy",2400);
        h=note(h,ME,REVEALED,"cinnamon.pet",3500);
        h=note(h,THEM,SHARED,"moss.blanket",4800);
        assertEquals(NONE,CinnamonWelcome.remembers(h,ME));
        assertEquals(BLANKET,CinnamonWelcome.remembers(h,THEM));
    }
    @Test void onlyOffersOnceAfterARealNapAndAnApproachWithinSight(){
        var ask=new CinnamonWelcome();
        assertFalse(ask.near(ME,HERE,120,3,true,true));
        assertFalse(ask.near(ME,HERE,130,144,false,false));
        assertFalse(ask.near(ME,HERE,290,3,true,true));
        assertFalse(ask.near(ME,HERE,310,144,false,false));
        assertFalse(ask.near(ME,HERE,520,3,false,true));
        assertFalse(ask.near(ME,HERE,550,196,false,false));
        assertFalse(ask.near(ME,HERE,806,4,true,false));
        assertTrue(ask.near(ME,HERE,814,4,true,true));
        assertFalse(ask.near(ME,HERE,840,4,true,true));
        assertFalse(ask.near(ME,HERE,1190,4,true,true));
    }
    @Test void aDifferentKeeperPlaceOrClockInvalidatesWait(){
        var ask=new CinnamonWelcome();
        assertFalse(ask.near(ME,HERE,0,169,false,false));
        assertFalse(ask.near(THEM,HERE,256,2,true,true));
        assertFalse(ask.near(ME,HERE,288,144,false,false));
        assertFalse(ask.near(ME,HERE.add(2,0,0),588,2,true,true));
        assertFalse(ask.near(ME,HERE,611,144,false,false));
        assertFalse(ask.near(ME,HERE,588,2,true,true));
        assertFalse(ask.near(ME,HERE,790,144,false,false));
        ask.forget();
        assertFalse(ask.near(ME,HERE,1100,4,true,true));
    }
    @Test void quietCompanyTakesTwoStillSecondsWithinReach(){
        var ask=new CinnamonWelcome();
        assertFalse(ask.settle(22,HERE,true));
        assertFalse(ask.settle(61,HERE,true));
        assertFalse(ask.settle(62,HERE,false));
        assertFalse(ask.settle(103,HERE,true));
        assertFalse(ask.settle(142,HERE.add(.4,0,0),true));
        assertFalse(ask.settle(172,HERE.add(.45,0,0),true));
        assertTrue(ask.settle(182,HERE.add(.5,0,0),true));
    }
}
