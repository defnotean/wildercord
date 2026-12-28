package dev.wildercord.pet;

import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectCast;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RuskDeliveryTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theLastStrideSlowsDownWithinReach(){
        for(double speed:new double[]{.0,.045,.104,.209,.52}){
            for(double gap:new double[]{.91,1.452,1.518,1.55,1.626,1.69}){
                double glide=RuskDelivery.glide(gap,speed);
                assertTrue(glide>=0 && glide<1);
                assertTrue(gap-glide*speed>=Math.min(1.518,gap));
                if(speed>0 && gap>1.518)assertTrue(glide>0);
            }
        }
    }
    @Test void theRecipientCanStepAwayWhileThePupRaisesHisHead(){
        var hand=new RuskDelivery.Handoff(66000);
        assertFalse(hand.live(65999));
        for(int i=0;i<8;i++)assertFalse(hand.watch(true));
        assertFalse(hand.watch(false));
        for(int i=0;i<8;i++)assertFalse(hand.watch(true));
        assertTrue(hand.watch(true));
        assertTrue(hand.ready());
        assertTrue(hand.live(66219));
        assertFalse(hand.live(66220));
    }

    @Test void twentyOneDifferentAnswersAndOneBondPerDay(){
        var words=new HashSet<String>();
        for(var a:SectCast.values()){
            String hello=RuskDelivery.answer(a,true);
            assertTrue(words.add(hello));
            assertTrue(hello.length()<=48,hello);
            assertNotEquals(hello,RuskDelivery.answer(a,false));
        }
        assertEquals(21,words.size());
        var tag=Friendship.Part.RUSK;
        assertEquals(24,tag.ordinal());
        var yesterday=new Friendship.Memory("gate").share(Friendship.Part.STORY,8,640,0)
            .share(Friendship.Part.WISH,3,640,0);
        var today=yesterday.share(tag,2,640,0);
        assertSame(today,today.share(tag,2,640,0));
        assertEquals(13,today.affinity());
        assertTrue(today.shared(Friendship.Part.WISH));
        assertTrue(today.available(Friendship.Part.MEAL,640));
        assertTrue(today.available(Friendship.Part.KITCHEN,640));
        assertEquals(15,today.share(tag,2,641,0).affinity());
    }
}
