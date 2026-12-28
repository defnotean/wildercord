package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.WINDOWS;
import static dev.wildercord.world.sites.oathhold.TwinWindows.*;
import static org.junit.jupiter.api.Assertions.*;

class TwinWindowsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theSistersCanBeMetInEitherOrderButNeedOneAnother(){
        for(int i=0;i<3;i++){
            assertEquals(i,fold(i,true));
            assertEquals(i,light(i));
            assertEquals(i,remember(i,2));
        }
        assertEquals(3,light(3));
        int n=fold(WILLA|BRYN,true);
        assertTrue(blue(n));
        assertFalse(lit(n));
        assertTrue(lit(light(n)));
        assertFalse(blue(fold(light(n),false)));
        var follow=new MarinerChart.Pin(WINDOWS,-1);
        assertEquals(0,follow.index(BRYN));
        assertEquals(1,follow.index(WILLA));
        assertEquals(2,follow.index(WILLA|BRYN));
        assertEquals(3,follow.index(n));
        assertEquals(FOLD,follow.place(3).local());
        assertEquals(LIGHT,follow.place(n).local());
    }

    private CourtRoll.Host friend(int school){
        return new CourtRoll.Host(school,school%21,2+school,new UUID(4,school),
            new BlockPos(-20-school*48,119,257+school),Long.MIN_VALUE);
    }
    @Test void theAddressBookAndTheAnswersSurviveEveryColourChange(){
        int n=light(fold(3,true));
        var all=new ArrayList<CourtRoll.Host>();
        for(int i=0;i<16;i++)all.add(friend(i));
        assertNull(find(n,List.of()));
        assertNull(next(n,List.of()));
        assertEquals(all.getLast(),find(n,all));
        for(int i=0;i<16;i++){
            var h=all.get(i);
            n=choose(n,i);
            assertEquals(h,find(n,all));
            assertEquals(all.get((i+1)%16),next(n,all));
            assertEquals(i,answers(n));
            assertFalse(heard(n,i));
            n=remember(n,i);
            n=fold(n,(i&1)==0);
            assertEquals(h,find(n,all));
            assertEquals(n,remember(n,i));
            assertTrue(heard(n,i));
            assertTrue(lit(n));
            assertEquals(i+1,answers(n));
            assertEquals((i+1)+" / 16",WINDOWS.tally(n));
            for(boolean away:new boolean[]{true,false}){
                long ink=StreetGuide.windows(n,h,away);
                assertEquals(n,(int)ink);
                var stop=WINDOWS.stop(3,ink);
                assertTrue(stop.hint().length()<=165 && stop.done(),stop.hint());
                assertEquals(away,stop.hint().contains("home"));
            }
        }
        assertEquals(n,choose(n,16));
        assertEquals(n,remember(n,-1));
        assertEquals(n,remember(n,16));
        assertFalse(heard(n,16));
        assertFalse(heard(n,-1));
    }
    @Test void arrivalHasItsOwnImmutableReturnAddress(){
        var guest=friend(9);
        var city=new BlockPos(-9740,93,6881);
        var seat=new CranePassage.Seat(city,guest);
        var codec=CranePassage.Seat.CODEC;
        var saved=codec.encodeStart(JsonOps.INSTANCE,seat).getOrThrow();
        var ticket=codec.parse(JsonOps.INSTANCE,saved).getOrThrow();
        assertEquals(seat,ticket);
        assertEquals(city.offset(LIGHT).above(),ticket.east());
        assertTrue(CranePassage.near(guest,Vec3.atCenterOf(guest.gate())));
        assertTrue(CranePassage.near(guest,Vec3.atCenterOf(guest.gate().east(94))));
        assertFalse(CranePassage.near(guest,Vec3.atCenterOf(guest.gate().east(125))));
        assertFalse(CranePassage.near(guest,Vec3.atCenterOf(guest.gate().below(32))));
    }
    @Test void aChangeOfAddressCannotEraseAnOldWish(){
        var list=LampLetters.EMPTY;
        var messages=new HashSet<String>();
        for(int i=0;i<=20;i++)for(boolean blue:new boolean[]{true,false}){
            var f=new LampLetters.Fold(i%16,i,35+i,blue);
            assertTrue(messages.add(f.letter()) && messages.add(f.answer()));
            assertTrue(f.letter().length()<150 && f.answer().length()<155);
            list=list.add(f);
            assertSame(list,list.add(f));
            assertEquals(blue,(list.memories()&1<<f.school())!=0);
        }
        assertEquals(32,list.letters().size());
        var codec=LampLetters.CODEC;
        assertEquals(list,codec.parse(JsonOps.INSTANCE,codec.encodeStart(JsonOps.INSTANCE,list).getOrThrow()).getOrThrow());
        for(int i=0;i<32;i++){
            var letter=list.letters().get(i);
            var page=list.turn(i+LampLetters.FIRST);
            assertTrue(page.words().getString().contains(letter.name()));
            var answer=list.turn(page.menu().getFirst().next());
            assertTrue(answer.words().getString().contains(letter.answer()));
            assertEquals(page.words(),list.turn(answer.menu().getFirst().next()).words());
        }
    }
    @Test void everyNeighbourHasAnotherStoryAfterTheLighting(){
        var lines=new HashSet<String>();
        for(var f:LanternFamily.ALL){
            var v=CraneVoice.voice(f);
            assertTrue(lines.add(v.call()));
            assertTrue(lines.add(v.why()));
            assertTrue(lines.add(v.later()));
            assertTrue(lines.add(CraneVoice.key(f)));
        }
    }
}
