package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class RoadBookTest {
    @BeforeAll static void before(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final Path BASE=Path.of("src/main/resources/assets/wildercord");

    @Test void oneAddressForEveryWorkshopAndTwoReplies() throws Exception {
        var lang=JsonParser.parseString(Files.readString(BASE.resolve("lang/en_us.json"))).getAsJsonObject();
        var roles=new HashSet<String>();
        for(var role:RoadHand.values())assertTrue(roles.add(role.id));
        for(var role:LocalFolk.values())if(role!=LocalFolk.NONE)assertTrue(roles.add(role.id));
        for(var role:HarborPerson.values())assertTrue(roles.add(role.id));
        var seen=new HashSet<String>();
        for(int c=0;c<RoadBook.LINES_COUNT;c++){
            assertTrue(lang.has("road.wildercord.circle."+c));
            for(int n=0;n<RoadBook.length(c);n++){
                var s=RoadBook.at(c,n);
                assertSame(s,s.next().before());
                assertSame(s,s.before().next());
                assertTrue(seen.add(s.role()));
                for(String key:List.of("name","place","hello","ask","a","b","received_a","received_b","later")){
                    assertTrue(lang.has(s.label(key)),s.label(key));
                    assertFalse(lang.get(s.label(key)).getAsString().isBlank());
                }
                assertNotEquals(lang.get(s.label("a")),lang.get(s.label("b")));
                assertNotEquals(lang.get(s.label("received_a")),lang.get(s.label("received_b")));
            }
        }
        assertEquals(33,seen.size());
        assertEquals(roles,seen);
    }

    @Test void onlyAddressedRecipientCanDeliverOnce(){
        for(boolean alternate:new boolean[]{false,true}){
            RoadBook state=RoadBook.EMPTY;
            for(int c=0;c<RoadBook.LINES_COUNT;c++){
                assertFalse(state.complete(c));
                for(int n=0;n<RoadBook.length(c);n++){
                    var s=RoadBook.at(c,n);
                    assertSame(state,state.giveTo(s.next()));
                    state=state.begin(s,alternate);
                    assertSame(state,state.begin(s,!alternate));
                    assertEquals(alternate,state.second(s));
                    assertSame(state,state.giveTo(s));
                    assertTrue(state.pending(s));
                    assertFalse(state.complete(c));
                    state=state.giveTo(s.next());
                    assertTrue(state.arrived(s));
                    assertFalse(state.pending(s));
                    assertSame(state,state.giveTo(s.next()));
                    assertSame(state,state.begin(s,!alternate));
                    assertEquals(n+1,state.count(c));
                }
                assertTrue(state.complete(c));
            }
            assertEquals((1L<<33)-1,state.delivered());
            assertEquals(alternate?state.delivered():0,state.reply());
            var saved=RoadBook.CODEC.encodeStart(JsonOps.INSTANCE,state).getOrThrow();
            assertEquals(state,RoadBook.CODEC.parse(JsonOps.INSTANCE,saved).getOrThrow());
        }
    }

    @Test void oldNamesAndProfessionOnlyVillagersDoNotAcquireARoadTag(){
        assertNull(RoadHand.tagged(Set.of("wildercord.site_resident","Miller",RoadHand.RUNESMITH.tag)));
        var dyes=new HashSet<Integer>();
        for(int i=0;i<1024;i++)dyes.add(RoadHand.dyes(new UUID(0,i)));
        assertEquals(1024,dyes.size());
        for(var role:RoadHand.values()){
            if(role!=RoadHand.RUNESMITH)assertSame(role,RoadHand.tagged(Set.of(role.tag)));
        }
    }

    @Test void workClipsFitTheCostumeAndTheTask() throws Exception {
        var distinct=new HashSet<String>();
        for(var role:RoadHand.values()){
            String id=role.rig;
            String model=Files.readString(BASE.resolve("models/entity/folk/"+id+".geo.json"));
            assertTrue(distinct.add(model.replace(id,"")));
            assertTrue(Files.size(BASE.resolve("textures/entity/folk/"+id+".png"))>1200);
            var clips=JsonParser.parseString(Files.readString(BASE.resolve("animations/entity/folk/"+id+".animation.json")))
                .getAsJsonObject().getAsJsonObject("animations");
            for(String name:List.of("idle","walk","work","talk","greet","sleep")){
                var clip=clips.getAsJsonObject("animation."+id+"."+name);
                assertNotNull(clip,id+" "+name);
                if(name.equals("work"))assertEquals(role.duration,clip.get("animation_length").getAsFloat(),.002F,id);
            }
        }
    }
}
