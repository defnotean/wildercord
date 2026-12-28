package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.Quilt;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class CampGuestTest {
    @Test void everyRoleHasTwoDifferentResponsesAndCanRest(){
        var phrases=new HashSet<String>();
        for(var f:SectCast.ROLL){
            for(long side:new long[]{0,1}){
                var line=CampGuest.reply(f,new Quilt(1,1,side,0,0)).getString();
                assertTrue(phrases.add(line),line);
                assertTrue(line.length()<=103,line);
            }
            var m=new DiscipleLife(f,34);
            int before=m.rest();
            m.catchBreath(6);
            assertEquals(Math.min(100,before+6),m.rest());
            m.catchBreath(30000000);
            assertEquals(100,m.rest());
        }
        assertEquals(42,phrases.size());
    }
    @Test void campKeepsOldStampsAndPaysOncePerDay(){
        var camp=Friendship.Part.CAMP;
        assertEquals(18,camp.ordinal());
        var first=new Friendship.Memory("test").share(Friendship.Part.TURN,8,5,0).share(camp,2,5,0);
        assertEquals(10,first.affinity());
        assertTrue(first.shared(Friendship.Part.TURN));
        assertFalse(first.shared(Friendship.Part.MEAL));
        assertSame(first,first.share(camp,2,5,0));
        assertSame(first,first.share(camp,2,4,0));
        assertEquals(12,first.share(camp,2,6,0).affinity());
    }
}
