package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.CampBook;
import dev.wildercord.world.sites.oathhold.WildCamp;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.Friendship.Part.*;
import static org.junit.jupiter.api.Assertions.*;

class LittlePromiseTest {
    @Test void aPersonalRequestAndASpecificAnswer(){
        var why=new HashSet<String>();
        var result=new HashSet<String>();
        var fire=new HashSet<String>();
        for(var who:SectCast.ROLL){
            var want=EnumSet.noneOf(WildCamp.class);
            assertTrue(why.add(LittlePromise.reason(who)));
            assertTrue(result.add(LittlePromise.answer(who)));
            assertTrue(fire.add(LittlePromise.here(who)));
            assertNotEquals(LittlePromise.answer(who),LittlePromise.here(who));
            for(int campus=-200;campus<=200;campus++){
                var c=LittlePromise.favourite(who,campus);
                want.add(c);
                var start=LittlePromise.ask(who,campus,CampBook.NEW,false);
                var b=new CampBook(64,List.of(),0,0);
                var find=LittlePromise.ask(who,campus,b,false);
                assertTrue(start.contains("Oathhold") && start.contains(LittlePromise.animal(c)));
                assertTrue(find.contains(c.study()) && find.length()<165);
                var got=new CampBook(127,List.of(),5,0);
                assertTrue(LittlePromise.ask(who,campus,got,false).contains("walk"));
                assertEquals(LittlePromise.answer(who),LittlePromise.ask(who,campus,got,true));
            }
            assertEquals(6,want.size());
        }
    }
    @Test void perspectives(){
        for(var who:SectCast.ROLL){
            var a=new SectFriends(who,23);
            var b=new SectFriends(who.friend(),23);
            assertEquals("",a.recall());
            assertTrue(SectFriends.exchange(a,b,15,5,who.rig()));
            assertEquals("heard."+who.rig()+".0",a.recall());
            assertEquals("heard."+who.rig()+".1",b.recall());
            assertFalse(SectFriends.exchange(b,a,15,4,"quiet"));
            assertEquals("heard."+who.rig()+".0",a.recall());
            assertTrue(SectFriends.exchange(b,a,16,-4,"quarrel"));
            assertEquals("heard.quarrel.1",a.recall());
            assertEquals("heard.quarrel.0",b.recall());
            assertTrue(SectFriends.exchange(a,b,17,4));
            assertEquals("",b.recall());
        }
    }
    @Test void supperCanReturnButALessonStaysLearned(){
        assertEquals(21,LANTERN.ordinal());
        var a=new Friendship.Memory("home").share(STARS,2,143,0);
        assertSame(a,a.share(STARS,2,143,0));
        var wish=a.share(WISH,7,143,0);
        assertEquals(9,wish.affinity());
        assertTrue(LittlePromise.tonight(wish,143));
        assertFalse(LittlePromise.tonight(wish,144));
        assertFalse(LittlePromise.tonight(wish.share(STARS,2,144,0),144));
        assertSame(wish,wish.share(WISH,7,144,0));
        assertTrue(wish.available(STARS,144));
        assertSame(wish,wish.share(STARS,2,142,0));
        assertFalse(new Friendship.Memory("other").shared(WISH));
        assertTrue(wish.shared(STARS) && wish.shared(WISH));
    }
}
