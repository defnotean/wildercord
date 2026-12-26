package dev.wildercord.aura.world;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.aura.world.Friendship.*;

class FriendshipTest {
    @Test void oneVisitorTwoClassmatesSeparateChoicesAndDifferentRisks(){
        var old=Friendship.EMPTY;
        var medal=old.find("one").accept(1).accept(2);
        assertEquals(1,medal.request());
        var a=medal.share(Part.STORY,11,0,0).share(Part.MEAL,9,0,0).share(Part.PRACTICE,19,0,3);
        var b=old.find("two").accept(2).share(Part.HELP,21,0,0);
        var journal=old.with(a).with(b);
        assertEquals(0,old.find("one").affinity());
        assertEquals(21,journal.find("two").affinity());
        assertEquals(2,journal.find("two").request());
        assertEquals(39,journal.find("one").affinity());
        assertEquals(3,a.defences());
        assertEquals(Tie.FRIEND,a.bond());
        assertEquals(Tie.FAMILIAR,b.bond());
        assertSame(a,a.share(Part.PRACTICE,19,0,3));
        assertSame(a,a.share(Part.PRACTICE,19,-1,3));
        assertSame(a,a.share(Part.STORY,11,5,0));
        var c=a.share(Part.MEAL,9,1,0).share(Part.PRACTICE,19,1,3);
        assertEquals(6,c.defences());
        assertEquals(2,c.gifts());
        assertEquals(Tie.CLOSE,c.bond());
        var d=c.share(Part.HELP,21,1,0).share(Part.PACK,0,2,0);
        assertEquals(Tie.KIN,d.bond());
        assertSame(d,d.share(Part.HELP,21,31,0));
        assertSame(d,d.share(Part.PACK,0,31,0));
        var written=Memory.CODEC.encodeStart(JsonOps.INSTANCE,d).getOrThrow();
        assertEquals(d,Memory.CODEC.parse(JsonOps.INSTANCE,written).getOrThrow());
    }

    @Test void boundLongLivedSaves(){
        Friendship set=Friendship.EMPTY;
        for(int i=0;i<LIMIT+24;i++)set=set.with(new Memory("pupil"+i));
        assertEquals(LIMIT,set.entries().size());
        assertEquals("pupil24",set.entries().getFirst().home());
        var promoted=set.with(set.entries().getFirst().accept(2));
        assertEquals(2,promoted.entries().getLast().request());
        assertEquals(LIMIT,promoted.entries().size());
    }

    @Test void oneToOneFavorsAndLaterConversations()throws Exception{
        var lang=JsonParser.parseString(Files.readString(Path.of(
            "src/main/resources/assets/wildercord/lang/en_us.json"))).getAsJsonObject();
        var phrases=new HashSet<String>();
        for(var who:SectCast.ROLL){
            for(String group:new String[]{"a","b","thanks_a","thanks_b","walk","trust","inscription"}){
                String key="sect.wildercord.company."+group+"."+who.rig();
                assertTrue(lang.has(key),key);
                assertTrue(phrases.add(lang.get(key).getAsString()));
            }
        }
        assertEquals(147,phrases.size());
        for(var issue:SectDay.Incident.values()){
            if(issue==SectDay.Incident.NONE)continue;
            for(String group:new String[]{"repair","problem"})
                assertTrue(lang.has("sect.wildercord.company."+group+"."+issue.name().toLowerCase(java.util.Locale.ROOT)));
        }
    }

    @Test void eachResidentOffersTwoDifferentChoices(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        for(var who:SectCast.ROLL){
            var request=SectVisits.request(who);
            assertNotSame(request.item(1),request.item(2));
            assertSame(request.a(),request.item(1));
            assertSame(request.b(),request.item(2));
            assertNotNull(request.meal());
        }
    }

    @Test void everyPupilCanSafelyFenceAVisitor(){
        for(int id=0;id<16;id++)for(int seat=0;seat<16;seat++){
            var who=SectCast.at(seat);
            int rank=DiscipleForm.of(who).grade(DiscipleLife.initial(who));
            var f=new RoadForm.Figure(RoadForm.Kind.TEACHER,id,rank,seat);
            assertEquals(who.height,f.scale());
            for(int i=0;i<3;i++){
                var form=new RoadForm(f,f.decide(seat+i,i==1,i==2,false),1+rank,false,0);
                assertTrue(form.launch>=14);
                for(int t=0;t<=form.length;t++){
                    var step=form.sample(t);
                    assertEquals(0,step.z(true),1e-6);
                    assertEquals(0,step.x(true),1e-6);
                    assertTrue(f.weapon().lowest(form.frame(t,false).weapon())>=-.01F);
                }
            }
        }
    }
}
