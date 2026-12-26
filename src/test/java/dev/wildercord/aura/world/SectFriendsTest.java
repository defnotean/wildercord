package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SectFriendsTest {
    @Test void preferAShortWalkForBothFriends(){
        long near=SectExchange.cost(2,1,0,0,5,0);
        long far=SectExchange.cost(16,20,0,0,5,0);
        assertTrue(near<far);
        assertTrue(near<SectExchange.cost(5,0,0,0,5,0));
        assertEquals(near,SectExchange.cost(2,1,5,0,0,0));
        assertEquals(-1,SectExchange.period(2380));
        assertEquals(0,SectExchange.period(3000));
    }

    @Test void aRealConversationCountsAtBothEndsOnlyOnce(){
        var a=new SectFriends(SectCast.ANGLER,302);
        var b=new SectFriends(SectCast.RINGER,302);
        int old=a.affinity(SectCast.RINGER);
        assertEquals(old,b.affinity(SectCast.ANGLER));
        assertTrue(SectFriends.exchange(a,b,1,6));
        assertFalse(SectFriends.exchange(b,a,1,6));
        assertEquals(old+6,a.affinity(SectCast.RINGER));
        assertEquals(old+6,b.affinity(SectCast.ANGLER));
        assertEquals(SectCast.RINGER,a.latest());
        assertEquals(1,b.meetings(SectCast.ANGLER));
        for(int day=2;day<=25;day++)assertTrue(SectFriends.exchange(b,a,day,7));
        assertEquals(100,a.affinity(SectCast.RINGER));
        assertEquals(SectFriends.Tie.KIN,b.tie(SectCast.ANGLER));
        assertEquals(SectCast.ANGLER,b.dearest());
        assertEquals(SectCast.RINGER,a.dearest());
    }

    @Test void aQuarrelHasToBeRepaired(){
        for(var who:SectCast.ROLL){
            var peer=who.friend();
            var list=new SectFriends(who,-8041);
            int base=list.affinity(peer);
            assertTrue(base>=39);
            assertTrue(list.resolve(peer,21,false));
            assertEquals(base-3,list.affinity(peer));
            assertFalse(list.resolve(peer,21,false));
            assertTrue(list.resolve(peer,21,true));
            assertFalse(list.resolve(peer,21,true));
            assertEquals(base+2,list.affinity(peer));
        }
    }

    @Test void everyCampusDealsEightDifferentIncidentsPerCycle(){
        var orders=new HashSet<String>();
        for(int home=-80;home<=80;home++){
            var incidents=new java.util.LinkedHashSet<SectDay.Incident>();
            for(int day=0;day<8;day++){
                var event=SectDay.incident(day*24000L,home);
                assertTrue(incidents.add(event));
                assertEquals(event,SectDay.incident(day*24000L+18000,home));
            }
            orders.add(incidents.toString());
        }
        assertTrue(orders.size()>30);
    }

    @Test void everySpeakerHasTheirOwnExchange() throws Exception {
        var file=Path.of("src/main/resources/assets/wildercord/lang/en_us.json");
        var dictionary=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var voices=new HashSet<String>();
        var keys=new java.util.ArrayList<String>();
        for(var who:SectCast.ROLL)keys.add("pair."+who.rig());
        for(var event:SectDay.Incident.values())if(event!=SectDay.Incident.NONE)
            keys.add("episode."+event.name().toLowerCase(Locale.ROOT));
        for(String name:new String[]{"quiet","quarrel","confide","news2","news3","news4","news5","news6"})keys.add("pair."+name);
        for(String key:keys)for(int i=0;i<4;i++){
            String id="sect.wildercord.live."+key+"."+i;
            assertTrue(dictionary.has(id),id);
            var words=dictionary.get(id).getAsString();
            assertTrue(words.length()<=56 && !words.isBlank(),id);
            if(i==0)assertTrue(voices.add(words),id);
        }
    }
}
