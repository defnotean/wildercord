package dev.wildercord.aura.world;

import dev.wildercord.cooking.SchoolDish;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SharedPlateTest {
    @Test void theDishAndThePartSurviveLongClocksAndReleaseTheHands(){
        for(var d:SchoolDish.ALL)for(long start:new long[]{0,513,2_147_483_660L})for(boolean guest:new boolean[]{true,false}){
            long pose=SharedPlate.show(d,start,guest);
            assertEquals(start,SharedPlate.begin(pose));
            assertEquals(guest,SharedPlate.other(pose));
            assertNull(SharedPlate.dish(pose,start-1));
            for(long t=start;t<start+SharedPlate.LENGTH;t++)assertSame(d,SharedPlate.dish(pose,t));
            assertNull(SharedPlate.dish(pose,start+SharedPlate.LENGTH));
        }
        assertNull(SharedPlate.dish(0,0));
        assertNull(SharedPlate.dish(31,0));
        var lines=new HashSet<String>();
        for(var seat:SectCast.ROLL)assertTrue(lines.add(SharedPlate.remark(seat)));
    }
    @Test void oneGainPerPersonAndDayAndOtherGiftsRemainOpen(){
        var memory=new Friendship.Memory("spring",8,0,5,0,0,0,0,0,0);
        var first=memory.share(Friendship.Part.KITCHEN,5,11,0);
        assertEquals(1,first.gifts());
        assertEquals(13,first.affinity());
        assertTrue(first.available(Friendship.Part.MEAL,11));
        assertSame(first,first.share(Friendship.Part.KITCHEN,5,11,0));
        assertEquals(18,first.share(Friendship.Part.KITCHEN,5,12,0).affinity());
        assertEquals(0,SharedPlate.strength(true,false));
        assertEquals(0,SharedPlate.strength(false,true));
        assertEquals(100,SharedPlate.strength(true,true));
    }
}
