package dev.wildercord.folk;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.wildercord.cooking.CookingRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.RoadTrail.*;
import static dev.wildercord.folk.RoadTrip.*;
import static org.junit.jupiter.api.Assertions.*;

final class RoadTrailTest {
    private static final UUID FRIEND=new UUID(7,13),HOST=new UUID(15,1);
    private static final String HERE="minecraft:overworld";
    private static final BlockPos FROM=new BlockPos(-390,72,11);

    @BeforeAll static void setup(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private RoadTrip route(Stop stop){
        var host=stop==Stop.INN || stop==Stop.WAGON?Optional.of(HOST):Optional.<UUID>empty();
        var trail=new RoadTrail(stop,FROM.east(12),host,Stage.WALK,230,FROM,false,false,"");
        return RoadTrip.begin(FRIEND,"courier",HERE,FROM,FROM.east(23),FROM.east(24),Place.FIRE,
                Activity.WALK,230,false).with(trail);
    }

    private void file(RoadTrip a){
        var encoded=RoadTrip.CODEC.encodeStart(JsonOps.INSTANCE,a).getOrThrow();
        var result=RoadTrip.CODEC.parse(JsonOps.INSTANCE,encoded).getOrThrow();
        assertEquals(a,result);
        assertTrue(result.fits("courier",HERE));
        assertFalse(result.fits("miller",HERE));
        assertFalse(result.fits("courier","minecraft:the_end"));
    }

    @Test void weatherCheckpointsAndPersonalInvitationsSurviveReload(){
        for(var stop:Stop.values()){
            var trip=route(stop);
            var r=trip.trail().orElseThrow();
            file(trip);
            assertFalse(r.passed());
            var roof=r.weather(Stage.SEEK,FROM.north(3),262);
            file(trip.with(roof));
            assertTrue(roof.wet());
            var resume=roof.stage(Stage.WALK,322).checkpoint();
            assertTrue(resume.passed() && resume.wet());
            assertEquals(r.host(),resume.host());
            file(trip.with(resume));
            var visit=trip.move(Leg.HERE,540).with(resume.stage(Stage.VISIT,540));
            file(visit);
            file(visit.with(resume.stage(Stage.WAIT,557)));
            var dinner=visit.with(resume.share("hearty_stew",750));
            file(dinner);
            file(dinner.move(Leg.BACK,880));
            assertFalse(visit.with(resume.share("invented_dish",750)).fits("courier",HERE));
            assertFalse(visit.with(r).fits("courier",HERE));
            assertFalse(trip.with(roof.weather(Stage.SEEK,FROM.west(80),301)).fits("courier",HERE));
            assertFalse(trip.with(r.stage(Stage.VISIT,250)).fits("courier",HERE));
        }
    }

    @Test void shortWalkSavesLoadWithoutAnyTrailAndKeepTheirOwnBounds(){
        var shortWalk=RoadTrip.begin(FRIEND,"courier",HERE,FROM,FROM.east(7),FROM.east(8),Place.SKY,
                Activity.WALK,10,false);
        var json=RoadTrip.CODEC.encodeStart(JsonOps.INSTANCE,shortWalk).getOrThrow().getAsJsonObject();
        assertFalse(json.has("trail"));
        assertEquals(shortWalk,RoadTrip.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        var journey=RoadTrip.CODEC.encodeStart(JsonOps.INSTANCE,route(Stop.FIRE)).getOrThrow().getAsJsonObject();
        journey.remove("trail");
        assertFalse(RoadTrip.CODEC.parse(JsonOps.INSTANCE,journey).getOrThrow().fits("courier",HERE));
        assertTrue(RoadStops.fits(FROM,FROM.east(RANGE)));
        assertFalse(RoadStops.fits(FROM,FROM.east(RANGE+1)));
        assertFalse(RoadStops.fits(FROM,FROM.above(8)));
    }

    @Test void memorySubjectsStayInsideTheExistingJournalAndOnlyReportRealDishes(){
        assertNull(RoadTale.parse("courier","road.courier.walk.river"));
        assertNull(RoadTale.parse("courier","road.courier.outing.fire.supper.unknown.3"));
        assertNull(RoadTale.parse("courier","road.courier.outing.wagon.met.-.yesterday"));
        for(var hand:RoadHand.values())for(var dish:CookingRules.RECIPES){
            var tale=new RoadTale(Stop.FIRE,RoadTale.Turn.SUPPER,dish.id(),31245);
            String subject=tale.subject(hand.id);
            assertTrue(subject.length()<=96);
            assertEquals(tale,RoadTale.parse(hand.id,subject));
            assertNull(RoadTale.parse("other",subject));
        }
    }

    @Test void eachTradeHasItsOwnWordsAndEachResultHasAReply() throws Exception {
        var path=Path.of("src/main/resources/assets/wildercord/lang/en_us.json");
        var files=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
        String prefix="company.wildercord.";
        for(String key:List.of("walk","camp","reply")){
            var distinct=new HashSet<String>();
            for(var job:RoadHand.values()){
                String line=files.get(prefix+job.id+"."+key).getAsString();
                assertTrue(line.length()<=240 && !line.isBlank() && distinct.add(line),job.id+" "+key);
            }
        }
        for(var stop:Stop.values())for(var turn:RoadTale.Turn.values()){
            var tale=new RoadTale(stop,turn,"-",1);
            assertTrue(files.has(prefix+tale.destination()));
            assertTrue(files.has(prefix+tale.reply()));
        }
    }
}
